package com.punhanaghayev.bimmerpro.data.managers

import com.punhanaghayev.bimmerpro.core.bmw.CodingGuardStatus
import com.punhanaghayev.bimmerpro.core.bmw.CodingSafetyGuard
import com.punhanaghayev.bimmerpro.core.bmw.DtcFault
import com.punhanaghayev.bimmerpro.core.bmw.FscCertificateEntry
import com.punhanaghayev.bimmerpro.core.bmw.VehicleProfile
import com.punhanaghayev.bimmerpro.core.protocol.BmwSecurityAccess
import com.punhanaghayev.bimmerpro.core.protocol.UdsClient
import com.punhanaghayev.bimmerpro.core.protocol.UdsCodec
import com.punhanaghayev.bimmerpro.core.protocol.UdsNegativeResponseCode
import com.punhanaghayev.bimmerpro.core.protocol.UdsResponse
import com.punhanaghayev.bimmerpro.core.protocol.UdsSessionType

/**
 * Dedicated Coding Execution Manager extracted from BimmerRepository.
 * Handles brick-prevention pre-checks, UDS 0x10 0x42 coding sessions, 0x27 Seed/Key unlock,
 * UDS 0x2E writes, and post-write 0x31 0x01 0x0F01 / 0x1031 verification & activation.
 */
class CodingExecutionManager(
    private val udsClient: UdsClient,
    private val minSafeVoltage: Double = 12.2
) {

    suspend fun unlockSecurityAccess(targetAddress: Int, level: Int = 0x01): Boolean {
        val seedResp = udsClient.sendUds(
            targetAddress,
            UdsCodec.buildSecurityRequestSeed(level),
            "UDS 0x27 Security Access Request Seed (Level $level)"
        )
        if (seedResp !is UdsResponse.Positive) return false
        val seed = seedResp.payload.drop(1).toByteArray()
        if (seed.isEmpty() || BmwSecurityAccess.isAlreadyUnlocked(seed)) return true
        val key = BmwSecurityAccess.calculateKey(targetAddress, seed, level)
        val keyResp = udsClient.sendUds(
            targetAddress,
            UdsCodec.buildSecuritySendKey(level + 1, key),
            "UDS 0x27 Security Access Send Key (Level ${level + 1})"
        )
        return keyResp is UdsResponse.Positive
    }

    suspend fun executeStudioWrite(
        ecuAddress: Int,
        ecuName: String,
        featureTitle: String,
        did: Int,
        payload: ByteArray,
        profile: VehicleProfile,
        dtcs: List<DtcFault>,
        fscCertificates: List<FscCertificateEntry>,
        isSimulator: Boolean,
        isPhysicalWriteBlocked: Boolean,
        safeModeMsg: String
    ): Result<String> {
        if (profile.batteryVoltage < minSafeVoltage) {
            return Result.failure(
                IllegalStateException("Güvenlik Kilidi: Akü voltajı %.1f V (< %.1f V)!".format(profile.batteryVoltage, minSafeVoltage))
            )
        }
        if (isPhysicalWriteBlocked) {
            return Result.failure(IllegalStateException(safeModeMsg))
        }
        val guard = CodingSafetyGuard.evaluatePreCodingSafety(
            ecuAddress = ecuAddress,
            ecuName = ecuName,
            profile = profile,
            detectedFaults = dtcs,
            fscCertificates = fscCertificates,
            udsClient = udsClient,
            isSimulator = isSimulator
        )
        if (guard.status == CodingGuardStatus.BLOCKED) {
            return Result.failure(IllegalStateException(guard.message))
        }
        return runCatching {
            udsClient.sendUds(
                ecuAddress,
                UdsCodec.buildSessionControl(UdsSessionType.CODING),
                "UDS 0x10 0x42 Studio Session ($ecuName)"
            )
            var resp = udsClient.sendUds(
                ecuAddress,
                UdsCodec.buildWriteDataById(did, payload),
                "UDS 0x2E Studio Write: $featureTitle"
            )
            if (resp is UdsResponse.Negative && resp.nrc == UdsNegativeResponseCode.SECURITY_ACCESS_DENIED) {
                if (unlockSecurityAccess(ecuAddress, 0x01)) {
                    resp = udsClient.sendUds(
                        ecuAddress,
                        UdsCodec.buildWriteDataById(did, payload),
                        "UDS 0x2E Studio Retry: $featureTitle"
                    )
                }
            }
            if (resp is UdsResponse.Negative) {
                error("ECU Reddi (NRC 0x%02X): ${resp.nrc.description}".format(resp.nrc.code))
            }
            CodingSafetyGuard.executePostWriteVerificationAndActivation(ecuAddress, ecuName, udsClient)
            val hexBytes = payload.joinToString(" ") { "%02X".format(it) }
            val postNotice = CodingSafetyGuard.getPostCodingNotice(ecuAddress, ecuName)
            buildString {
                append("$featureTitle -> $ecuName (0x%02X) yazıldı [$hexBytes].".format(ecuAddress))
                if (postNotice != null) append(" $postNotice")
            }
        }
    }
}
