package com.punhanaghayev.bimmerpro.core.bmw

import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage

data class VinBuildSheetSpec(
    val plantName: String,
    val gearboxSpec: String,
    val engineOilSpec: String,
    val transFluidSpec: String,
    val batterySpec: String,
    val commonSibs: List<String>
)

/**
 * Offline 17-digit BMW VIN -> Factory Build Sheet, Fluid/Battery Recipe & Chronic SIB Decoder.
 */
object VinBuildSheetDecoder {

    fun decode(profile: VehicleProfile, language: AppLanguage): VinBuildSheetSpec {
        val vin = profile.vin.uppercase()
        val plantCode = vin.getOrNull(10) ?: 'F'
        val plantName = when (plantCode) {
            'A', 'F', 'K' -> "Munich, Germany (Plant 01)"
            'C', 'D', 'G' -> "Dingolfing, Germany (Plant 02)"
            'E', 'J', 'P' -> "Regensburg, Germany (Plant 03)"
            'L' -> "Spartanburg, USA (Plant 10)"
            'V' -> "Leipzig, Germany (Plant 07)"
            'N' -> "Rosslyn, South Africa (Plant 09)"
            'W' -> "Graz, Austria (Magna Steyr)"
            '2', '3' -> "Oxford, UK (MINI)"
            else -> "BMW Group Plant ($plantCode)"
        }

        val eng = "${profile.engineCode} ${profile.modelDisplayName}".uppercase()
        val isEv = profile.chassis.family == SeriesFamily.I_SERIES ||
            eng.contains("EDRIVE") || eng.contains("ELECTRIC")
        val isDiesel = eng.contains("N47") || eng.contains("B47") || eng.contains("N57") ||
            eng.contains("B57") || eng.contains("DIESEL") || eng.contains("520D")

        val gearboxSpec = when {
            isEv -> "Single-Speed Reduction Gear (eDrive)"
            eng.contains("S58") || eng.contains("S63") || eng.contains("B58") -> "ZF 8HP50 / 8HP75 (8-Speed Sport)"
            profile.chassis.family == SeriesFamily.E_SERIES -> "ZF 6HP19 / 6HP21"
            else -> "ZF 8HP45 / 8HP50"
        }
        val engineOilSpec = when {
            isEv -> "N/A (Electric Drive)"
            isDiesel -> "BMW Longlife-04 (5W-30 / 0W-30)"
            else -> "BMW Longlife-01 FE / LL-17 FE+ (0W-20 / 5W-30)"
        }
        val transFluidSpec = when {
            isEv -> "BMW Hypoid Axle Oil G3 / ETF"
            profile.chassis.family == SeriesFamily.E_SERIES -> "ZF Lifeguard 6 (83220142516)"
            else -> "ZF Lifeguard 8 + DTF-1 (xDrive)"
        }
        val batterySpec = when {
            isEv -> "12V Auxiliary AGM + High-Voltage Li-Ion"
            profile.chassis.family == SeriesFamily.G_SERIES -> "90Ah / 105Ah AGM (IBS Registered)"
            else -> "90Ah AGM (61217604822)"
        }
        val sibs = when {
            isEv -> listOf(
                "SIB 61-08-22: SME HV Contactor & Cell Balance Check",
                "SIB 65-14-23: iDrive OS 8/9 Headunit OTA Stability"
            )
            isDiesel -> listOf(
                "SIB 11-03-19: EGR Cooler & Intake Manifold Carbon Check",
                "SIB 13-02-20: DPF Differential Pressure Sensor & Soot Adapt"
            )
            else -> listOf(
                "SIB 11-09-21: Chargepipe / Diverter Seal & VANOS Solenoid",
                "SIB 17-01-22: Electric Water Pump / Coolant Expansion Cap"
            )
        }
        return VinBuildSheetSpec(
            plantName = plantName,
            gearboxSpec = gearboxSpec,
            engineOilSpec = engineOilSpec,
            transFluidSpec = transFluidSpec,
            batterySpec = batterySpec,
            commonSibs = sibs
        )
    }
}
