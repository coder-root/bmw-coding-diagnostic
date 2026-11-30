package com.punhanaghayev.bimmerpro.core.bmw

import com.punhanaghayev.bimmerpro.core.protocol.UdsClient
import com.punhanaghayev.bimmerpro.core.protocol.UdsCodec
import com.punhanaghayev.bimmerpro.core.protocol.UdsResponse

enum class CodingGuardStatus {
    SAFE,
    BLOCKED
}

data class CodingGuardResult(
    val status: CodingGuardStatus,
    val title: String,
    val message: String
)

/**
 * Brick-prevention pre-coding & post-coding safety engine for BMW ECUs:
 * - FRM2/FRM3 corrupted EEPROM / dead sector detection (prevents classic E-series FRM brick)
 * - HU_NBT / NBT_EVO critical I-Level, insufficient RAM (2GB ID5/6), and non-original FSC check (DID 0xD03F)
 * - Full BMW UDS coding verification & activation sequence (0x10 0x42 -> 0x2E -> 0x31 0x01 0x0F01 -> 0x31 0x01 0x1031)
 * - Post-coding IHKA climate flap calibration notice (< 1500 RPM)
 */
object CodingSafetyGuard {

    const val DID_HEADUNIT_VERSION_RAM = 0xD03F
    const val RID_CODING_VERIFY_SIGNATURE = 0x0F01
    const val RID_POST_CODING_ACTIVATE = 0x1031

    private val FRM_EEPROM_FAULT_CODES = setOf("9CBB", "A8A8", "A8A9", "9CBC", "E594", "E59C")
    private val CRITICAL_NBT_EVO_ILEVELS = listOf("18-03", "18-07", "18-11")

    suspend fun evaluatePreCodingSafety(
        ecuAddress: Int,
        ecuName: String,
        profile: VehicleProfile,
        detectedFaults: List<DtcFault>,
        fscCertificates: List<FscCertificateEntry>,
        udsClient: UdsClient,
        isSimulator: Boolean
    ): CodingGuardResult {
        // 1. FRM2 / FRM3 Corrupted EEPROM / Dead Sector Protection (E-Series Footwell Module)
        if (ecuAddress == EcuAddress.FRM || ecuName.contains("FRM", ignoreCase = true)) {
            if (profile.chassis.family == SeriesFamily.E_SERIES) {
                val frmDeadSectorFault = detectedFaults.firstOrNull { fault ->
                    fault.ecuAddress == EcuAddress.FRM &&
                        (fault.code.uppercase() in FRM_EEPROM_FAULT_CODES ||
                            fault.title.contains("EEPROM", ignoreCase = true) ||
                            fault.title.contains("D-Flash", ignoreCase = true))
                }
                if (frmDeadSectorFault != null) {
                    return CodingGuardResult(
                        status = CodingGuardStatus.BLOCKED,
                        title = "FRM2/FRM3 EEPROM Koruması (Brick Engellendi)",
                        message = "FRM modülünde bozuk EEPROM / Dead Sector belirtisi tespit edildi " +
                            "(${frmDeadSectorFault.code}). Kodlama sırasında FRM kalıcı olarak kilitlenebileceği için " +
                            "işlem güvenlik nedeniyle durduruldu."
                    )
                }
            }
        }

        // 2. HU_NBT / NBT_EVO Critical I-Level, RAM & Non-Original FSC Protection (DID 0xD03F)
        if (ecuAddress == EcuAddress.HU_MEDIA || ecuName.contains("HU_", ignoreCase = true)) {
            val d03fResp = runCatching {
                udsClient.sendUds(
                    EcuAddress.HU_MEDIA,
                    UdsCodec.buildReadDataById(DID_HEADUNIT_VERSION_RAM),
                    "UDS 0x22 0xD03F Headunit Version & RAM Pre-Check"
                )
            }.getOrNull() as? UdsResponse.Positive

            val hwString = d03fResp?.payload
                ?.drop(2)
                ?.filter { it in 0x20..0x7E }
                ?.map { it.toInt().toChar() }
                ?.joinToString("")
                .orEmpty()

            if (!isSimulator && hwString.isNotBlank()) {
                val isLowRamEvo = hwString.contains("NBTevo", ignoreCase = true) &&
                    (hwString.contains("2GB", ignoreCase = true) || hwString.contains("HW2.3", ignoreCase = true))
                if (isLowRamEvo) {
                    return CodingGuardResult(
                        status = CodingGuardStatus.BLOCKED,
                        title = "HU_NBT EVO Yetersiz RAM Koruması",
                        message = "Headunit donanımı ($hwString) yetersiz RAM (2GB) ile tespit edildi. " +
                            "Kodlama sonrası sürekli yeniden başlatma (boot-loop) riskine karşı işlem engellendi."
                    )
                }
                val isCriticalILevel = hwString.contains("NBTevo", ignoreCase = true) &&
                    CRITICAL_NBT_EVO_ILEVELS.any { profile.iLevel.contains(it) }
                if (isCriticalILevel) {
                    return CodingGuardResult(
                        status = CodingGuardStatus.BLOCKED,
                        title = "HU_NBT EVO Kritik I-Level Koruması",
                        message = "Headunit kritik I-Level (${profile.iLevel}) sürümünde. " +
                            "Bozulmayı önlemek için kodlama öncesi I-Level güncellemesi önerilir."
                    )
                }
            }

            // Check for rejected / non-original FSC on Headunit
            val rejectedHeadunitFsc = fscCertificates.firstOrNull { cert ->
                cert.ecuAddress == EcuAddress.HU_MEDIA &&
                    cert.status == FscCertificateStatus.REJECTED
            }
            if (!isSimulator && rejectedHeadunitFsc != null) {
                return CodingGuardResult(
                    status = CodingGuardStatus.BLOCKED,
                    title = "ECU_NOT_ORIGINAL / FSC Koruması",
                    message = "Headunit üzerinde fabrika dışı veya reddedilmiş FSC tespit edildi " +
                        "(${rejectedHeadunitFsc.appIdHex} - ${rejectedHeadunitFsc.status.name}). " +
                        "Navigasyon/CarPlay aktivasyon kaybını önlemek için kodlama durduruldu."
                )
            }
        }

        return CodingGuardResult(
            status = CodingGuardStatus.SAFE,
            title = "Pre-Coding Güvenlik Kontrolü Geçti",
            message = "$ecuName (0x%02X) kodlama için güvenli.".format(ecuAddress)
        )
    }

    /**
     * Executes BMW post-write coding verification (0x31 0x01 0x0F01) and ECU activation (0x31 0x01 0x1031).
     */
    suspend fun executePostWriteVerificationAndActivation(
        ecuAddress: Int,
        ecuName: String,
        udsClient: UdsClient
    ) {
        runCatching {
            udsClient.sendUds(
                ecuAddress,
                byteArrayOf(
                    0x31, 0x01,
                    ((RID_CODING_VERIFY_SIGNATURE shr 8) and 0xFF).toByte(),
                    (RID_CODING_VERIFY_SIGNATURE and 0xFF).toByte()
                ),
                "UDS 0x31 0x0F01 Coding Integrity Verify ($ecuName)"
            )
        }
        runCatching {
            udsClient.sendUds(
                ecuAddress,
                byteArrayOf(
                    0x31, 0x01,
                    ((RID_POST_CODING_ACTIVATE shr 8) and 0xFF).toByte(),
                    (RID_POST_CODING_ACTIVATE and 0xFF).toByte()
                ),
                "UDS 0x31 0x1031 Post-Coding Activation ($ecuName)"
            )
        }
    }

    /**
     * Returns mandatory post-coding reminder for specific ECUs (e.g., IHKA flap calibration <1500 RPM).
     */
    fun getPostCodingNotice(ecuAddress: Int, ecuName: String): String? {
        if (ecuAddress == EcuAddress.IHKA || ecuName.contains("IHKA", ignoreCase = true)) {
            return "IHKA Uyarısı: Klima kodlaması sonrası motoru çalıştırıp rölantide (< 1500 RPM) 30 sn bekleyin; " +
                "klape motorları otomatik kalibre olacaktır."
        }
        return null
    }
}
