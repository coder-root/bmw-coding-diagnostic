package com.punhanaghayev.bimmerpro.core.bmw

data class DecodedBmwVin(
    val vin: String,
    val chassis: BmwChassis,
    val modelName: String,
    val engineCode: String,
    val typeCode: String,
    val productionYear: Int,
    val plantName: String,
    val bodyStyle: String
)

/**
 * Decodes 17-character BMW VINs (WMI + VDS Model/Type Code + ISO 3779 Year + BMW Plant Code)
 * to automatically resolve chassis, engine family, production year, and assembly plant on physical connect.
 */
object BmwVinDecoder {

    private data class VdsSpec(
        val chassis: BmwChassis,
        val model: String,
        val engine: String,
        val body: String
    )

    private val vdsTable: Map<String, VdsSpec> = mapOf(
        // F10 / F11 5 Series
        "5C3" to VdsSpec(BmwChassis.F10, "BMW 528i", "N20B20A (2.0L Turbo)", "Sedan"),
        "5A5" to VdsSpec(BmwChassis.F10, "BMW 528i", "N20B20A (2.0L Turbo)", "Sedan"),
        "XG5" to VdsSpec(BmwChassis.F10, "BMW 528i", "N20B20A (2.0L Turbo)", "Sedan"),
        "5A1" to VdsSpec(BmwChassis.F10, "BMW 520i", "N20B20B (2.0L Turbo)", "Sedan"),
        "5C1" to VdsSpec(BmwChassis.F10, "BMW 520d", "N47D20C (2.0L Diesel)", "Sedan"),
        "FW1" to VdsSpec(BmwChassis.F10, "BMW 520d", "N47D20C (2.0L Diesel)", "Sedan"),
        "5E5" to VdsSpec(BmwChassis.F10, "BMW 520d LCI", "B47D20A (2.0L Diesel)", "Sedan"),
        "FR7" to VdsSpec(BmwChassis.F10, "BMW 535i", "N55B30A (3.0L I6 Turbo)", "Sedan"),
        "5B1" to VdsSpec(BmwChassis.F10, "BMW 535i", "N55B30A (3.0L I6 Turbo)", "Sedan"),
        "FW5" to VdsSpec(BmwChassis.F10, "BMW 530d", "N57D30A (3.0L I6 Diesel)", "Sedan"),
        "FV9" to VdsSpec(BmwChassis.F10, "BMW M5", "S63B44T0 (4.4L V8 BiTurbo)", "Sedan"),
        // F30 / F31 3 Series
        "3B1" to VdsSpec(BmwChassis.F30, "BMW 320i", "N20B20B (2.0L Turbo)", "Sedan"),
        "3A5" to VdsSpec(BmwChassis.F30, "BMW 328i", "N20B20A (2.0L Turbo)", "Sedan"),
        "3D3" to VdsSpec(BmwChassis.F30, "BMW 320d", "N47D20C (2.0L Diesel)", "Sedan"),
        "8E5" to VdsSpec(BmwChassis.F30, "BMW 320i LCI", "B48B20A (2.0L Turbo)", "Sedan"),
        "8A9" to VdsSpec(BmwChassis.F30, "BMW 330i LCI", "B48B20O0 (2.0L Turbo)", "Sedan"),
        "8B3" to VdsSpec(BmwChassis.F30, "BMW 340i LCI", "B58B30M0 (3.0L I6 Turbo)", "Sedan"),
        "3A9" to VdsSpec(BmwChassis.F30, "BMW 335i", "N55B30A (3.0L I6 Turbo)", "Sedan"),
        // G30 / G31 5 Series
        "JA5" to VdsSpec(BmwChassis.G30, "BMW 530i", "B48B20O0 (2.0L Turbo)", "Sedan"),
        "JR3" to VdsSpec(BmwChassis.G30, "BMW 530i xDrive", "B48B20O1 (2.0L Turbo)", "Sedan"),
        "JB3" to VdsSpec(BmwChassis.G30, "BMW 540i", "B58B30M0 (3.0L I6 Turbo)", "Sedan"),
        "JC3" to VdsSpec(BmwChassis.G30, "BMW 520d", "B47D20A (2.0L Diesel)", "Sedan"),
        "JD1" to VdsSpec(BmwChassis.G30, "BMW 530d", "B57D30A (3.0L I6 Diesel)", "Sedan"),
        "JA9" to VdsSpec(BmwChassis.G30, "BMW 530e iPerformance", "B48B20A + eDrive (PHEV)", "Sedan"),
        // G20 / G21 3 Series
        "5F3" to VdsSpec(BmwChassis.G20, "BMW 320i", "B48B20A (2.0L Turbo)", "Sedan"),
        "5R1" to VdsSpec(BmwChassis.G20, "BMW 330i", "B48B20O1 (2.0L Turbo)", "Sedan"),
        "5U7" to VdsSpec(BmwChassis.G20, "BMW M340i xDrive", "B58B30O1 (3.0L I6 Turbo)", "Sedan"),
        "5V5" to VdsSpec(BmwChassis.G20, "BMW 320d", "B47D20B (2.0L Diesel)", "Sedan"),
        "5X7" to VdsSpec(BmwChassis.G20, "BMW 330e", "B48B20A + eDrive (PHEV)", "Sedan"),
        // F20 1 Series
        "1A1" to VdsSpec(BmwChassis.F20, "BMW 116i", "N13B16A (1.6L Turbo)", "Hatchback"),
        "1A3" to VdsSpec(BmwChassis.F20, "BMW 118i", "N13B16A (1.6L Turbo)", "Hatchback"),
        "1C3" to VdsSpec(BmwChassis.F20, "BMW 120d", "N47D20C (2.0L Diesel)", "Hatchback"),
        // X3 / X5 (F25, G01, F15, G05)
        "WX3" to VdsSpec(BmwChassis.F25, "BMW X3 xDrive28i", "N20B20A (2.0L Turbo)", "SAV"),
        "WY3" to VdsSpec(BmwChassis.F25, "BMW X3 xDrive20d", "N47D20C (2.0L Diesel)", "SAV"),
        "TX3" to VdsSpec(BmwChassis.G01, "BMW X3 xDrive30i", "B48B20O0 (2.0L Turbo)", "SAV"),
        "KS4" to VdsSpec(BmwChassis.F15, "BMW X5 xDrive30d", "N57D30A (3.0L I6 Diesel)", "SAV"),
        "KR0" to VdsSpec(BmwChassis.F15, "BMW X5 xDrive35i", "N55B30A (3.0L I6 Turbo)", "SAV"),
        "CR6" to VdsSpec(BmwChassis.G05, "BMW X5 xDrive40i", "B58B30M1 (3.0L I6 Turbo)", "SAV"),
        "CV6" to VdsSpec(BmwChassis.G05, "BMW X5 xDrive30d", "B57D30A (3.0L I6 Diesel)", "SAV"),
        "TA6" to VdsSpec(BmwChassis.G05, "BMW X5 xDrive45e", "B58B30M1 + eDrive (PHEV)", "SAV"),
        // E90 / E60 / E70 / E87
        "VA7" to VdsSpec(BmwChassis.E90, "BMW 320i", "N46B20B (2.0L)", "Sedan"),
        "VC3" to VdsSpec(BmwChassis.E90, "BMW 320d", "M47D20 / N47D20 (2.0L Diesel)", "Sedan"),
        "VB7" to VdsSpec(BmwChassis.E90, "BMW 335i", "N54B30A (3.0L I6 BiTurbo)", "Sedan"),
        "PG9" to VdsSpec(BmwChassis.E90, "BMW 328i LCI", "N52B30A (3.0L I6)", "Sedan"),
        "NA5" to VdsSpec(BmwChassis.E60, "BMW 525i", "M54B25 (2.5L I6)", "Sedan"),
        "NE5" to VdsSpec(BmwChassis.E60, "BMW 525i", "N52B25 (2.5L I6)", "Sedan"),
        "NU5" to VdsSpec(BmwChassis.E60, "BMW 528i LCI", "N52B30 (3.0L I6)", "Sedan"),
        "FE4" to VdsSpec(BmwChassis.E70, "BMW X5 3.0si", "N52B30A (3.0L I6)", "SAV"),
        "FF4" to VdsSpec(BmwChassis.E70, "BMW X5 3.0d", "M57D30 (3.0L I6 Diesel)", "SAV"),
        // i-Series & U-Series
        "1Z2" to VdsSpec(BmwChassis.I01, "BMW i3 (BEV)", "IB1P25B Electric", "Hatchback"),
        "1Z4" to VdsSpec(BmwChassis.I01, "BMW i3 REx", "IB1P25B + W20K06 (REx)", "Hatchback"),
        "21E" to VdsSpec(BmwChassis.U06, "BMW 2 Series Active Tourer", "B48 / B38 (FAAR)", "MPV"),
        "61E" to VdsSpec(BmwChassis.U11, "BMW X1 (U11)", "B48 / B38 (FAAR)", "SAV")
    )

    private val yearMap: Map<Char, Int> = mapOf(
        '1' to 2001, '2' to 2002, '3' to 2003, '4' to 2004, '5' to 2005,
        '6' to 2006, '7' to 2007, '8' to 2008, '9' to 2009,
        'A' to 2010, 'B' to 2011, 'C' to 2012, 'D' to 2013, 'E' to 2014,
        'F' to 2015, 'G' to 2016, 'H' to 2017, 'J' to 2018, 'K' to 2019,
        'L' to 2020, 'M' to 2021, 'N' to 2022, 'P' to 2023, 'R' to 2024,
        'S' to 2025, 'T' to 2026
    )

    private val plantMap: Map<Char, String> = mapOf(
        'A' to "Munich, Germany",
        'F' to "Munich, Germany",
        'K' to "Munich, Germany",
        'B' to "Dingolfing, Germany",
        'C' to "Dingolfing, Germany",
        'D' to "Dingolfing, Germany",
        'G' to "Dingolfing, Germany",
        'E' to "Regensburg, Germany",
        'J' to "Regensburg, Germany",
        'P' to "Regensburg, Germany",
        'V' to "Leipzig, Germany",
        'L' to "Spartanburg, USA",
        'M' to "Spartanburg, USA",
        'W' to "Graz, Austria (Magna)",
        'N' to "Rosslyn, South Africa",
        '0' to "Berlin, Germany"
    )

    fun decode(vin: String, fallbackChassis: BmwChassis = BmwChassis.F10): DecodedBmwVin? {
        val clean = vin.trim().uppercase()
        if (clean.length != 17 || clean.contains("UNREADABLE") || clean.contains("PHYSICAL")) return null

        val vds4 = clean.substring(3, 7)
        val vds3 = clean.substring(3, 6)
        val spec = vdsTable[vds3]
        val chassis = spec?.chassis ?: fallbackChassis
        val year = yearMap[clean[9]] ?: when (chassis.family) {
            SeriesFamily.E_SERIES -> 2009
            SeriesFamily.F_SERIES -> 2015
            SeriesFamily.G_SERIES -> 2020
            SeriesFamily.I_SERIES -> 2022
            else -> 2024
        }
        val plant = plantMap[clean[10]] ?: "BMW AG Germany"

        return DecodedBmwVin(
            vin = clean,
            chassis = chassis,
            modelName = spec?.model ?: "BMW ${chassis.code}",
            engineCode = spec?.engine ?: "BMW Powertrain ($vds4)",
            typeCode = vds4,
            productionYear = year,
            plantName = plant,
            bodyStyle = spec?.body ?: "BMW"
        )
    }
}
