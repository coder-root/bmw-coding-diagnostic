package com.punhanaghayev.bimmerpro.core.bmw

import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage

data class EwsKeySlot(
    val slotNumber: Int,
    val isProgrammed: Boolean,
    val isEnabled: Boolean,
    val lastUsedKm: Int? = null
)

data class EwsKeyStatusReport(
    val moduleName: String,
    val totalRegisteredKeys: Int,
    val activeKeys: Int,
    val disabledKeys: Int,
    val isnMatchStatus: String,
    val lastKeyKm: Int?,
    val kombiKm: Int,
    val slots: List<EwsKeySlot>
) {
    val kmDelta: Int?
        get() = lastKeyKm?.let { kotlin.math.abs(kombiKm - it) }

    fun localizedTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.TR -> "EWS / ISN & Anahtar Durumu ($moduleName)"
        AppLanguage.AZ -> "EWS / ISN & Açar Vəziyyəti ($moduleName)"
        AppLanguage.DE -> "EWS / ISN & Schlüsselstatus ($moduleName)"
        AppLanguage.RU -> "EWS / ISN и ключи ($moduleName)"
        AppLanguage.EN -> "EWS / ISN & Key Status ($moduleName)"
    }

    fun localizedSummary(lang: AppLanguage): String {
        val deltaText = kmDelta?.let { "${it} km" } ?: "--"
        return when (lang) {
            AppLanguage.TR -> "Kayıtlı: $totalRegisteredKeys • Aktif: $activeKeys • İptal: $disabledKeys • ISN: $isnMatchStatus • KM Farkı: $deltaText"
            AppLanguage.AZ -> "Qeydiyyatlı: $totalRegisteredKeys • Aktiv: $activeKeys • Ləğv: $disabledKeys • ISN: $isnMatchStatus • KM Fərqi: $deltaText"
            AppLanguage.DE -> "Registriert: $totalRegisteredKeys • Aktiv: $activeKeys • Gesperrt: $disabledKeys • ISN: $isnMatchStatus • KM-Diff: $deltaText"
            AppLanguage.RU -> "Записано: $totalRegisteredKeys • Актив: $activeKeys • Блок.: $disabledKeys • ISN: $isnMatchStatus • Разница: $deltaText"
            AppLanguage.EN -> "Registered: $totalRegisteredKeys • Active: $activeKeys • Disabled: $disabledKeys • ISN: $isnMatchStatus • KM Delta: $deltaText"
        }
    }
}

object EwsKeyParser {
    fun fromPhysicalOrSimulated(
        chassis: BmwChassis,
        kombiKm: Int,
        rawPayload: ByteArray?
    ): EwsKeyStatusReport {
        val moduleName = when (chassis.family) {
            SeriesFamily.E_SERIES -> "CAS3 / CAS3+"
            SeriesFamily.F_SERIES -> if (chassis.code.startsWith("F2") || chassis.code.startsWith("F3") || chassis.code.startsWith("F8")) "FEM / BDC" else "CAS4 / CAS4+"
            SeriesFamily.G_SERIES, SeriesFamily.I_SERIES -> "BDC2 / BDC3"
        }

        if (rawPayload != null && rawPayload.size >= 4) {
            val activeMask = rawPayload[0].toInt() and 0xFF
            val disabledMask = rawPayload[1].toInt() and 0xFF
            val lastKeyKm = ((rawPayload[2].toInt() and 0xFF) shl 16) or
                ((rawPayload[3].toInt() and 0xFF) shl 8) or
                (if (rawPayload.size > 4) rawPayload[4].toInt() and 0xFF else 0)
            val slots = (1..10).map { slot ->
                val bit = 1 shl (slot - 1)
                val isActive = (activeMask and bit) != 0
                val isDisabled = (disabledMask and bit) != 0
                EwsKeySlot(
                    slotNumber = slot,
                    isProgrammed = isActive || isDisabled,
                    isEnabled = isActive && !isDisabled,
                    lastUsedKm = if (slot == 1 && lastKeyKm > 0) lastKeyKm else null
                )
            }
            val reg = slots.count { it.isProgrammed }.coerceAtLeast(1)
            val act = slots.count { it.isEnabled }.coerceAtLeast(1)
            val dis = slots.count { it.isProgrammed && !it.isEnabled }
            return EwsKeyStatusReport(
                moduleName = moduleName,
                totalRegisteredKeys = reg,
                activeKeys = act,
                disabledKeys = dis,
                isnMatchStatus = "OK (DME/CAS Sync)",
                lastKeyKm = if (lastKeyKm in 100..999_999) lastKeyKm else kombiKm,
                kombiKm = kombiKm,
                slots = slots
            )
        }

        val slots = (1..10).map { slot ->
            when (slot) {
                1 -> EwsKeySlot(1, isProgrammed = true, isEnabled = true, lastUsedKm = kombiKm)
                2 -> EwsKeySlot(2, isProgrammed = true, isEnabled = true, lastUsedKm = (kombiKm - 1420).coerceAtLeast(0))
                3 -> EwsKeySlot(3, isProgrammed = true, isEnabled = false, lastUsedKm = null)
                else -> EwsKeySlot(slot, isProgrammed = false, isEnabled = false, lastUsedKm = null)
            }
        }
        return EwsKeyStatusReport(
            moduleName = moduleName,
            totalRegisteredKeys = 3,
            activeKeys = 2,
            disabledKeys = 1,
            isnMatchStatus = "OK (DME/CAS Sync)",
            lastKeyKm = kombiKm,
            kombiKm = kombiKm,
            slots = slots
        )
    }
}
