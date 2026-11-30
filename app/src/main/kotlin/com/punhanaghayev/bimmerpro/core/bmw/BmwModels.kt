package com.punhanaghayev.bimmerpro.core.bmw

enum class SeriesFamily(val label: String, val protocolStack: String) {
    E_SERIES("E-Serisi", "K+DCAN / KWP2000 / EDIABAS"),
    F_SERIES("F-Serisi", "ENET HSFZ / UDS ISO 14229"),
    G_SERIES("G-Serisi", "DoIP / HSFZ + NCD 2.0"),
    I_SERIES("I-Serisi", "ENET HSFZ / UDS ISO 14229")
}

enum class BmwChassis(
    val code: String,
    val modelRange: String,
    val family: SeriesFamily,
    val secureCodingNotice: String? = null
) {
    E60("E60", "5 Serisi (2003-2010)", SeriesFamily.E_SERIES),
    E90("E90", "3 Serisi (2005-2012)", SeriesFamily.E_SERIES),
    F10("F10", "5 Serisi (2010-2017)", SeriesFamily.F_SERIES),
    F30("F30", "3 Serisi (2012-2019)", SeriesFamily.F_SERIES),
    G30(
        "G30",
        "5 Serisi (2017-2023)",
        SeriesFamily.G_SERIES,
        secureCodingNotice = "LCI / iDrive 7+ bazÄ± modÃ¼ller Secure Coding 2.0 imzasÄ± gerektirir."
    ),
    G20(
        "G20",
        "3 Serisi (2019-GÃ¼nÃ¼mÃ¼z)",
        SeriesFamily.G_SERIES,
        secureCodingNotice = "MGU & BDC3 modÃ¼llerinde Secure Coding 2.0 kÄ±sÄ±tlamalarÄ± kontrol edilir."
    ),
    F20("F20", "1 Serisi (2011-2019)", SeriesFamily.F_SERIES),
    F22("F22", "2 Serisi (2013-2021)", SeriesFamily.F_SERIES),
    F32("F32", "4 Serisi (2013-2020)", SeriesFamily.F_SERIES),
    F15("F15", "X5 (2013-2018)", SeriesFamily.F_SERIES),
    F25("F25", "X3 (2010-2017)", SeriesFamily.F_SERIES),
    F48("F48", "X1 (2015-2022)", SeriesFamily.F_SERIES),
    G01("G01", "X3 (2017-2024)", SeriesFamily.G_SERIES),
    G05("G05", "X5 (2018-2023)", SeriesFamily.G_SERIES),
    G11("G11", "7 Serisi (2015-2022)", SeriesFamily.G_SERIES),
    G60(
        "G60",
        "5 Serisi (2023+)",
        SeriesFamily.G_SERIES,
        secureCodingNotice = "iDrive 8.5 / OS 9 ve yeni BDC modÃ¼llerinde Secure Coding 2.0 korumasÄ± devrededir."
    ),
    G70(
        "G70",
        "7 Serisi (2022+)",
        SeriesFamily.G_SERIES,
        secureCodingNotice = "iDrive 8/8.5 Theatre Screen ve BDC3 modÃ¼lÃ¼ imza gerektirir."
    ),
    I01("I01", "i3 (2013-2022)", SeriesFamily.I_SERIES),
    I12("I12", "i8 (2014-2020)", SeriesFamily.I_SERIES),
    I20(
        "I20",
        "iX (2021+)",
        SeriesFamily.I_SERIES,
        secureCodingNotice = "BDC3 ve MGU Ã¼nitelerinde Secure Coding 2.0 kontrol edilir."
    ),
    U06(
        "U06",
        "2 Serisi Active Tourer (2022+)",
        SeriesFamily.G_SERIES,
        secureCodingNotice = "OS 8/9 ve BCP (Basic Central Platform) Secure Coding 2.0 imzasÄ± gerektirir."
    ),
    U11(
        "U11",
        "X1 / iX1 (2022+)",
        SeriesFamily.G_SERIES,
        secureCodingNotice = "iDrive 9 (OS 9) ve BCP modÃ¼llerinde Secure Coding 2.0 korumasÄ± devrededir."
    ),
    E70("E70", "X5 (2006-2013)", SeriesFamily.E_SERIES),
    E87("E87", "1 Serisi (2004-2013)", SeriesFamily.E_SERIES),
    // New BMW M / G / I / F / U Series
    G26(
        "G26",
        "4 Serisi Gran CoupÃ© / i4 (2021+)",
        SeriesFamily.I_SERIES,
        secureCodingNotice = "iDrive 8 / BDC3 modÃ¼llerinde Secure Coding 2.0 kontrol edilir."
    ),
    G80("G80", "M3 Sedan (2021+)", SeriesFamily.G_SERIES),
    G81("G81", "M3 Touring (2022+)", SeriesFamily.G_SERIES),
    G82("G82", "M4 CoupÃ© (2021+)", SeriesFamily.G_SERIES),
    G09(
        "G09",
        "XM PHEV (2023+)",
        SeriesFamily.G_SERIES,
        secureCodingNotice = "M Hybrid & iDrive 8.5 Secure Coding 2.0 kontrol edilir."
    ),
    F70(
        "F70",
        "1 Serisi (2024+)",
        SeriesFamily.G_SERIES,
        secureCodingNotice = "OS 9 / BCP Secure Coding 2.0 korumasÄ± devrededir."
    ),
    F74(
        "F74",
        "2 Serisi Gran CoupÃ© (2025+)",
        SeriesFamily.G_SERIES,
        secureCodingNotice = "OS 9 / BCP Secure Coding 2.0 korumasÄ± devrededir."
    ),
    U10(
        "U10",
        "X2 / iX2 (2024+)",
        SeriesFamily.G_SERIES,
        secureCodingNotice = "iDrive 9 (OS 9) ve BCP Secure Coding 2.0 korumasÄ± devrededir."
    ),
    // MINI Series
    R56("R56", "MINI Cooper / S (2006-2013)", SeriesFamily.E_SERIES),
    F55("F55", "MINI 5-Door (2014-2024)", SeriesFamily.F_SERIES),
    F56("F56", "MINI 3-Door / SE (2014-2024)", SeriesFamily.F_SERIES),
    F60("F60", "MINI Countryman (2017-2023)", SeriesFamily.F_SERIES),
    U25(
        "U25",
        "MINI Countryman (2024+)",
        SeriesFamily.G_SERIES,
        secureCodingNotice = "MINI OS 9 / BCP Secure Coding 2.0 korumasÄ± devrededir."
    ),
    // Toyota GR Supra (BMW B48/B58 Architecture)
    J29("J29", "Toyota GR Supra (2019+)", SeriesFamily.G_SERIES),
    // BMW Motorrad Motorcycles
    K50("K50", "BMW Motorrad R1200GS / R1250GS", SeriesFamily.F_SERIES),
    K51("K51", "BMW Motorrad R1250GS Adventure", SeriesFamily.F_SERIES),
    K67("K67", "BMW Motorrad S1000RR / M1000RR", SeriesFamily.F_SERIES),
    K80("K80", "BMW Motorrad F750GS / F850GS", SeriesFamily.F_SERIES)
}

object EcuAddress {
    const val ACSM = 0x01
    const val ZGW_BDC = 0x10
    const val DME_DDE = 0x12
    const val EGS = 0x18
    const val VTG_TRANSFER = 0x19
    const val ACC_RADAR = 0x59
    const val DSC = 0x29
    const val ASD = 0x3C
    const val FEM_CAS = 0x40
    const val KAFAS_CAMERA = 0x5D
    const val KOMBI = 0x60
    const val HU_MEDIA = 0x63
    const val SME_HV_BATTERY = 0x6E
    const val FRM = 0x72
    const val REM = 0x73
    const val EHC_SUSPENSION = 0x76
    const val IHKA = 0x78
}

enum class CodingCapability(val label: String) {
    FULL_FDL_AND_VO("Tam FDL + VO Kodlama"),
    FDL_ONLY("FDL Kodlama"),
    SECURE_CODING_LOCKED("Secure Coding 2.0 KorumalÄ±")
}

data class EcuModule(
    val address: Int,
    val shortName: String,
    val fullName: String,
    val hardwareVersion: String,
    val softwareVersion: String,
    val cafdId: String?,
    val codingCapability: CodingCapability,
    val activeDtcCount: Int,
    val shadowDtcCount: Int,
    val reportedMileageKm: Int? = null,
    val variantName: String? = null,
    val svkSummary: String? = null
) {
    val addressHex: String get() = "0x%02X".format(address)
}

data class VehicleOrderOption(
    val code: String,
    val description: String
)

enum class TamperStatus(val label: String) {
    VERIFIED("DoÄŸrulandÄ± (ModÃ¼ller TutarlÄ±)"),
    MINOR_DRIFT("Normal Sapma (< 150 km)"),
    SUSPICIOUS_MISMATCH("KM UyumsuzluÄŸu Tespit Edildi!");

    fun localized(strings: com.punhanaghayev.bimmerpro.core.i18n.AppStrings): String = when (this) {
        VERIFIED -> strings.tamperVerified
        MINOR_DRIFT -> strings.tamperMinorDrift
        SUSPICIOUS_MISMATCH -> strings.tamperSuspicious
    }
}

data class MileageModuleReading(
    val moduleName: String,
    val mileageKm: Int,
    val engineHours: Int? = null
) {
    fun localizedModuleName(strings: com.punhanaghayev.bimmerpro.core.i18n.AppStrings): String = when {
        moduleName.contains("KOMBI", ignoreCase = true) -> strings.moduleKombi
        moduleName.contains("DME", ignoreCase = true) || moduleName.contains("Benzin", ignoreCase = true) -> strings.moduleDmePetrol
        moduleName.contains("DDE", ignoreCase = true) || moduleName.contains("Dizel", ignoreCase = true) -> strings.moduleDdeDiesel
        moduleName.contains("EGS", ignoreCase = true) || moduleName.contains("ZF", ignoreCase = true) -> strings.moduleZf8
        moduleName.contains("CAS", ignoreCase = true) -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "CAS4 (Key / Immobilizer)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "CAS4 (AÃ§ar / Ä°mmobilayzer)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "CAS4 (ÐšÐ»ÑŽÑ‡ / Ð˜Ð¼Ð¼Ð¾Ð±Ð¸Ð»Ð°Ð¹Ð·ÐµÑ€)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> moduleName
        }
        moduleName.contains("FEM", ignoreCase = true) -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "FEM (Front Electronic / Key)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "FEM (Ã–n Elektron / AÃ§ar)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "FEM (ÐŸÐµÑ€ÐµÐ´Ð½Ð¸Ð¹ ÑÐ»ÐµÐºÑ‚Ñ€Ð¾Ð½Ð½Ñ‹Ð¹ Ð¼Ð¾Ð´ÑƒÐ»ÑŒ)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> moduleName
        }
        moduleName.contains("BDC", ignoreCase = true) -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "BDC (Body Domain Controller)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "BDC (Kuzov Ä°darÉ™etmÉ™ Modulu)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "BDC (ÐšÐ¾Ð½Ñ‚Ñ€Ð¾Ð»Ð»ÐµÑ€ ÐºÑƒÐ·Ð¾Ð²Ð°)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> moduleName
        }
        else -> com.punhanaghayev.bimmerpro.core.i18n.GlobalTextLocalizer.localize(moduleName, strings.language)
    }
}

data class MileageVerificationResult(
    val readings: List<MileageModuleReading>,
    val maxDifferenceKm: Int,
    val status: TamperStatus,
    val summary: String
) {
    fun localizedSummary(strings: com.punhanaghayev.bimmerpro.core.i18n.AppStrings): String = when (status) {
        TamperStatus.VERIFIED -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "All ${readings.size} primary control units consistent (Â±$maxDifferenceKm km)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "BÃ¼tÃ¼n ${readings.size} É™sas idarÉ™etmÉ™ bloku uyÄŸundur (Â±$maxDifferenceKm km)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð’ÑÐµ ${readings.size} Ð±Ð»Ð¾ÐºÐ° ÑƒÐ¿Ñ€Ð°Ð²Ð»ÐµÐ½Ð¸Ñ ÑÐ¾Ð³Ð»Ð°ÑÐ¾Ð²Ð°Ð½Ñ‹ (Â±$maxDifferenceKm ÐºÐ¼)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> summary
        }
        TamperStatus.SUSPICIOUS_MISMATCH -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Odometer mismatch detected across ECUs (Î” $maxDifferenceKm km)!"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "ECU-lar arasÄ±nda yÃ¼rÃ¼ÅŸ uyÄŸunsuzluÄŸu aÅŸkarlandÄ± (Î” $maxDifferenceKm km)!"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐžÐ±Ð½Ð°Ñ€ÑƒÐ¶ÐµÐ½Ð¾ Ñ€Ð°ÑÑ…Ð¾Ð¶Ð´ÐµÐ½Ð¸Ðµ Ð¿Ñ€Ð¾Ð±ÐµÐ³Ð° Ð¼ÐµÐ¶Ð´Ñƒ Ð­Ð‘Ð£ (Î” $maxDifferenceKm ÐºÐ¼)!"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> summary
        }
        TamperStatus.MINOR_DRIFT -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Minor odometer drift across ECUs (Â±$maxDifferenceKm km, within normal tolerance)."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "ECU-lar arasÄ±nda kiÃ§ik yÃ¼rÃ¼ÅŸ fÉ™rqi (Â±$maxDifferenceKm km, normal hÉ™dd daxilindÉ™)."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐÐµÐ·Ð½Ð°Ñ‡Ð¸Ñ‚ÐµÐ»ÑŒÐ½Ð¾Ðµ Ñ€Ð°ÑÑ…Ð¾Ð¶Ð´ÐµÐ½Ð¸Ðµ Ð¿Ñ€Ð¾Ð±ÐµÐ³Ð° Ð¼ÐµÐ¶Ð´Ñƒ Ð­Ð‘Ð£ (Â±$maxDifferenceKm ÐºÐ¼, Ð² Ð¿Ñ€ÐµÐ´ÐµÐ»Ð°Ñ… Ð½Ð¾Ñ€Ð¼Ñ‹)."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> summary
        }
    }
}

data class VehicleProfile(
    val vin: String,
    val chassis: BmwChassis,
    val modelDisplayName: String,
    val engineCode: String,
    val productionYear: Int,
    val iLevel: String,
    val factoryILevel: String = iLevel,
    val typeCode: String = "5C31",
    val productionDate: String = "01.03.$productionYear",
    val paintCode: String = "475 Black Sapphire Metallic",
    val upholsteryCode: String = "LCSW Dakota Leather Black",
    val batteryVoltage: Double,
    val odometerKm: Int,
    val faOptions: List<VehicleOrderOption>,
    val mileageVerification: MileageVerificationResult
)

enum class DtcSeverity(val label: String) {
    CRITICAL("Kritik"),
    WARNING("UyarÄ±"),
    INFO("Bilgi"),
    SHADOW("GÃ¶lge (Shadow)")
}

enum class DtcStatus(val label: String) {
    ACTIVE("Aktif"),
    STORED("KayÄ±tlÄ±"),
    INTERMITTENT("AralÄ±klÄ±"),
    PENDING("Beklemede"),
    SHADOW("GÃ¶lge / Bilgi");

    fun localized(strings: com.punhanaghayev.bimmerpro.core.i18n.AppStrings): String = when (this) {
        ACTIVE -> strings.dtcStatusActive
        STORED -> strings.dtcStatusStored
        INTERMITTENT -> strings.dtcStatusIntermittent
        PENDING -> strings.dtcStatusPending
        SHADOW -> strings.dtcStatusShadow
    }
}

enum class DtcMemoryType(val label: String) {
    ERROR_MEMORY("Hata HafÄ±zasÄ± (Error)"),
    INFO_MEMORY("Bilgi HafÄ±zasÄ± (Info)"),
    PERMANENT_MEMORY("KalÄ±cÄ± HafÄ±za (Permanent)");

    fun localizedLabel(): String = label
}

data class FreezeFrameData(
    val mileageKm: Int,
    val batteryVoltage: Double,
    val coolantTempC: Int,
    val engineRpm: Int,
    val occurrenceCount: Int
)

data class DtcFault(
    val id: String,
    val code: String,
    val ecuAddress: Int,
    val ecuName: String,
    val title: String,
    val technicalDetail: String,
    val severity: DtcSeverity,
    val status: DtcStatus,
    val freezeFrame: FreezeFrameData,
    val istaGuidance: String,
    val memoryType: DtcMemoryType = DtcMemoryType.ERROR_MEMORY
) {
    fun localizedTitle(strings: com.punhanaghayev.bimmerpro.core.i18n.AppStrings): String = when (strings.language) {
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> when (code) {
            "120308" -> "Charging Pressure Control: Pressure Too Low (Boost Underboost)"
            "101F01" -> "Throttle Valve Angle - Intake Manifold Absolute Pressure Plausibility"
            "B7F805" -> "USB Connection Port 1: Communication Line Interruption"
            "245700" -> "Particulate Filter System: Soot Mass Exceeded"
            "244800" -> "Particulate Filter System: Maximum Service Life Reached"
            "290900" -> "Air Mass System: Measured Air Mass Flow Too High (EGR)"
            "255000" -> "Fuel Rail Pressure Control: Deviation Too High"
            "26CF00" -> "Glow Plug Cylinder 1-4 Activation Error"
            "8040B9" -> "De-energize / Parasitic Sleep Current Violation"
            "8041A8" -> "Interior / Welcome Light Output Short Circuit Protection"
            "CD9304" -> "LIN Bus: Active Air Flap Communication Interruption"
            "E1C447" -> "MOST Ring Temporary Synchronization Loss"
            "D35A53" -> "DSC: Dynamic Stability Missing Engine Torque Signal"
            "480A11" -> "Brake Pad Wear Sensor (Front Axle) Reached"
            "420311" -> "EGS ZF8 Transmission: Oil Degradation / Adaptation Warning"
            "30FF" -> "Exhaust Turbocharger: Low Boost Pressure Underboost"
            "B7F8C3" -> "RAM / TCB Emergency Call Antenna High Impedance"
            "278F00" -> "Alternator Communication / BSD Bus Error"
            "28A000" -> "Throttle Valve Angle - Intake Pressure Correlation"
            "140010" -> "Combustion Misfire Detected on Multiple Cylinders"
            "P2002" -> "Diesel Particulate Filter Efficiency Below Threshold"
            else -> title
        }
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> when (code) {
            "120308" -> "Turbo TÉ™zyiq NÉ™zarÉ™ti: TÉ™zyiq Ã‡ox AÅŸaÄŸÄ±dÄ±r (Boost Low)"
            "101F01" -> "Qaz QapaÄŸÄ± BucaÄŸÄ± â€” Kollektor TÉ™zyiqi UyÄŸunsuzluÄŸu"
            "B7F805" -> "USB BaÄŸlantÄ± Portu 1 RabitÉ™ XÉ™tasÄ±"
            "245700" -> "DPF PartikÃ¼l Filtri: Qurum HÉ™ddi AÅŸÄ±ldÄ±"
            "244800" -> "DPF PartikÃ¼l Filtri: Maksimal Resurs Bitdi"
            "290900" -> "Hava KÃ¼tlÉ™si Sistemi: Ã–lÃ§Ã¼lÉ™n Hava KÃ¼tlÉ™si Ã‡ox YÃ¼ksÉ™kdir (EGR)"
            "255000" -> "Yanacaq Rail TÉ™zyiq NÉ™zarÉ™ti: MeyletmÉ™ Ã‡ox YÃ¼ksÉ™kdir"
            "26CF00" -> "QÄ±zdÄ±rma ÅžamÄ± Silindr 1-4 Ä°darÉ™etmÉ™ XÉ™tasÄ±"
            "8040B9" -> "Akkumulyator Parazit BoÅŸalma / Yuxu CÉ™rÉ™yanÄ± XÉ™tasÄ±"
            "8041A8" -> "Ä°Ã§ AydÄ±nlatma Ã‡Ä±xÄ±ÅŸÄ± QÄ±sa Qapanma QorumasÄ±"
            "CD9304" -> "LIN Bus: Aktiv Radiator JalÃ¼zÃ¼ RabitÉ™ XÉ™tasÄ±"
            "E1C447" -> "MOST Ring MÃ¼vÉ™qqÉ™ti Sinxronizasiya Ä°tkisi"
            "D35A53" -> "DSC: Ã‡atÄ±ÅŸmayan MÃ¼hÉ™rrik FÄ±rlanma AnÄ± SiqnalÄ±"
            "480A11" -> "ÆylÉ™c BÉ™ndi AÅŸÄ±nma Sensoru (Ã–n Ox) HÉ™ddÉ™dir"
            "420311" -> "EGS ZF8: YaÄŸ Resursu / Adaptasiya XÉ™bÉ™rdarlÄ±ÄŸÄ±"
            "30FF" -> "Turbo TÉ™zyiqi HÉ™dÉ™fdÉ™n AÅŸaÄŸÄ±dÄ±r (Underboost)"
            "B7F8C3" -> "RAM / TCB TÉ™cili ZÉ™ng AntenasÄ±nda YÃ¼ksÉ™k MÃ¼qavimÉ™t"
            "278F00" -> "Generator / BSD Veri Yolu XÉ™tasÄ±"
            "28A000" -> "Qaz QapaÄŸÄ± BucaÄŸÄ± - QÉ™bul TÉ™zyiqi KorrelyasiyasÄ±"
            "140010" -> "MÃ¼hÉ™rrikdÉ™ AlÄ±ÅŸma KÉ™silmÉ™si (Misfire)"
            "P2002" -> "DPF Dizel PartikÃ¼l Filtri Effektivliyi AÅŸaÄŸÄ±dÄ±r"
            else -> title
        }
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> when (code) {
            "120308" -> "Ð ÐµÐ³ÑƒÐ»Ð¸Ñ€Ð¾Ð²ÐºÐ° Ð´Ð°Ð²Ð»ÐµÐ½Ð¸Ñ Ð½Ð°Ð´Ð´ÑƒÐ²Ð°: Ð´Ð°Ð²Ð»ÐµÐ½Ð¸Ðµ ÑÐ»Ð¸ÑˆÐºÐ¾Ð¼ Ð½Ð¸Ð·ÐºÐ¾Ðµ"
            "101F01" -> "Ð£Ð³Ð¾Ð» Ð´Ñ€Ð¾ÑÑÐµÐ»ÑŒÐ½Ð¾Ð¹ Ð·Ð°ÑÐ»Ð¾Ð½ÐºÐ¸ â€” Ð½ÐµÐ´Ð¾ÑÑ‚Ð¾Ð²ÐµÑ€Ð½Ð¾ÑÑ‚ÑŒ Ð´Ð°Ð²Ð»ÐµÐ½Ð¸Ñ Ð²Ð¾ Ð²Ð¿ÑƒÑÐºÐ½Ð¾Ð¼ ÐºÐ¾Ð»Ð»ÐµÐºÑ‚Ð¾Ñ€Ðµ"
            "B7F805" -> "USB-Ñ€Ð°Ð·ÑŠÐµÐ¼ 1: Ð¾ÑˆÐ¸Ð±ÐºÐ° ÑÐ²ÑÐ·Ð¸"
            "245700" -> "Ð¡Ð°Ð¶ÐµÐ²Ñ‹Ð¹ Ñ„Ð¸Ð»ÑŒÑ‚Ñ€ DPF: Ð¿Ñ€ÐµÐ´ÐµÐ»ÑŒÐ½Ð°Ñ Ð¼Ð°ÑÑÐ° ÑÐ°Ð¶Ð¸"
            "244800" -> "Ð¡Ð°Ð¶ÐµÐ²Ñ‹Ð¹ Ñ„Ð¸Ð»ÑŒÑ‚Ñ€ DPF: Ð¸ÑÑ‡ÐµÑ€Ð¿Ð°Ð½ Ñ€ÐµÑÑƒÑ€Ñ Ñ„Ð¸Ð»ÑŒÑ‚Ñ€Ð°"
            "290900" -> "Ð¡Ð¸ÑÑ‚ÐµÐ¼Ð° Ð¿Ð¾Ð´Ð°Ñ‡Ð¸ Ð²Ð¾Ð·Ð´ÑƒÑ…Ð°: ÑÐ»Ð¸ÑˆÐºÐ¾Ð¼ Ð±Ð¾Ð»ÑŒÑˆÐ¾Ð¹ Ñ€Ð°ÑÑ…Ð¾Ð´ Ð²Ð¾Ð·Ð´ÑƒÑ…Ð° (EGR)"
            "255000" -> "Ð ÐµÐ³ÑƒÐ»Ð¸Ñ€Ð¾Ð²ÐºÐ° Ð´Ð°Ð²Ð»ÐµÐ½Ð¸Ñ Ð² Rail: ÑÐ»Ð¸ÑˆÐºÐ¾Ð¼ Ð±Ð¾Ð»ÑŒÑˆÐ¾Ðµ Ð¾Ñ‚ÐºÐ»Ð¾Ð½ÐµÐ½Ð¸Ðµ"
            "26CF00" -> "Ð¡Ð²ÐµÑ‡Ð° Ð½Ð°ÐºÐ°Ð»Ð¸Ð²Ð°Ð½Ð¸Ñ Ñ†Ð¸Ð»Ð¸Ð½Ð´Ñ€Ð¾Ð² 1-4: Ð¾ÑˆÐ¸Ð±ÐºÐ° Ð°ÐºÑ‚Ð¸Ð²Ð°Ñ†Ð¸Ð¸"
            "8040B9" -> "Ð¢Ð¾Ðº Ð¿Ð¾ÐºÐ¾Ñ: Ð¾Ð±Ð½Ð°Ñ€ÑƒÐ¶ÐµÐ½ Ð¿Ð°Ñ€Ð°Ð·Ð¸Ñ‚Ð½Ñ‹Ð¹ Ñ€Ð°Ð·Ñ€ÑÐ´ ÐÐšÐ‘"
            "8041A8" -> "Ð—Ð°Ñ‰Ð¸Ñ‚Ð° Ð¾Ñ‚ ÐºÐ¾Ñ€Ð¾Ñ‚ÐºÐ¾Ð³Ð¾ Ð·Ð°Ð¼Ñ‹ÐºÐ°Ð½Ð¸Ñ Ñ†ÐµÐ¿Ð¸ Ð¾ÑÐ²ÐµÑ‰ÐµÐ½Ð¸Ñ ÑÐ°Ð»Ð¾Ð½Ð°"
            "CD9304" -> "Ð¨Ð¸Ð½Ð° LIN: Ð·Ð°Ð´ÐµÑ€Ð¶ÐºÐ° ÑÐ²ÑÐ·Ð¸ Ñ Ð°ÐºÑ‚Ð¸Ð²Ð½Ñ‹Ð¼Ð¸ Ð¶Ð°Ð»ÑŽÐ·Ð¸ Ñ€Ð°Ð´Ð¸Ð°Ñ‚Ð¾Ñ€Ð°"
            "E1C447" -> "Ð¨Ð¸Ð½Ð° MOST: ÐºÑ€Ð°Ñ‚ÐºÐ¾Ð²Ñ€ÐµÐ¼ÐµÐ½Ð½Ð°Ñ Ð¿Ð¾Ñ‚ÐµÑ€Ñ ÑÐ¸Ð½Ñ…Ñ€Ð¾Ð½Ð¸Ð·Ð°Ñ†Ð¸Ð¸"
            "D35A53" -> "DSC: Ð¾Ñ‚ÑÑƒÑ‚ÑÑ‚Ð²ÑƒÐµÑ‚ ÑÐ¸Ð³Ð½Ð°Ð» ÐºÑ€ÑƒÑ‚ÑÑ‰ÐµÐ³Ð¾ Ð¼Ð¾Ð¼ÐµÐ½Ñ‚Ð° Ð´Ð²Ð¸Ð³Ð°Ñ‚ÐµÐ»Ñ"
            "480A11" -> "Ð”Ð°Ñ‚Ñ‡Ð¸Ðº Ð¸Ð·Ð½Ð¾ÑÐ° Ñ‚Ð¾Ñ€Ð¼Ð¾Ð·Ð½Ñ‹Ñ… ÐºÐ¾Ð»Ð¾Ð´Ð¾Ðº (Ð¿ÐµÑ€ÐµÐ´Ð½ÑÑ Ð¾ÑÑŒ)"
            "420311" -> "ÐÐšÐŸÐŸ ZF8: Ð¿Ñ€ÐµÐ´ÑƒÐ¿Ñ€ÐµÐ¶Ð´ÐµÐ½Ð¸Ðµ Ð¾ ÑÑ‚Ð°Ñ€ÐµÐ½Ð¸Ð¸ Ð¼Ð°ÑÐ»Ð° / Ð°Ð´Ð°Ð¿Ñ‚Ð°Ñ†Ð¸Ð¸"
            "30FF" -> "Ð¢ÑƒÑ€Ð±Ð¾Ð½Ð°Ð³Ð½ÐµÑ‚Ð°Ñ‚ÐµÐ»ÑŒ: Ð´Ð°Ð²Ð»ÐµÐ½Ð¸Ðµ Ð½Ð°Ð´Ð´ÑƒÐ²Ð° Ð½Ð¸Ð¶Ðµ Ð½Ð¾Ñ€Ð¼Ñ‹ (Underboost)"
            "B7F8C3" -> "ÐÐ½Ñ‚ÐµÐ½Ð½Ð° ÑÐºÑÑ‚Ñ€ÐµÐ½Ð½Ð¾Ð³Ð¾ Ð²Ñ‹Ð·Ð¾Ð²Ð° RAM / TCB: Ð²Ñ‹ÑÐ¾ÐºÐ¾Ðµ ÑÐ¾Ð¿Ñ€Ð¾Ñ‚Ð¸Ð²Ð»ÐµÐ½Ð¸Ðµ"
            "278F00" -> "Ð¡Ð²ÑÐ·ÑŒ Ñ Ð³ÐµÐ½ÐµÑ€Ð°Ñ‚Ð¾Ñ€Ð¾Ð¼ / Ð¾ÑˆÐ¸Ð±ÐºÐ° ÑˆÐ¸Ð½Ñ‹ BSD"
            "28A000" -> "ÐšÐ¾Ñ€Ñ€ÐµÐ»ÑÑ†Ð¸Ñ ÑƒÐ³Ð»Ð° Ð´Ñ€Ð¾ÑÑÐµÐ»Ñ Ð¸ Ð´Ð°Ð²Ð»ÐµÐ½Ð¸Ñ Ð²Ð¾ Ð²Ð¿ÑƒÑÐºÐ½Ð¾Ð¼ ÐºÐ¾Ð»Ð»ÐµÐºÑ‚Ð¾Ñ€Ðµ"
            "140010" -> "ÐŸÑ€Ð¾Ð¿ÑƒÑÐºÐ¸ Ð·Ð°Ð¶Ð¸Ð³Ð°Ð½Ð¸Ñ Ð² Ð½ÐµÑÐºÐ¾Ð»ÑŒÐºÐ¸Ñ… Ñ†Ð¸Ð»Ð¸Ð½Ð´Ñ€Ð°Ñ…"
            "P2002" -> "Ð­Ñ„Ñ„ÐµÐºÑ‚Ð¸Ð²Ð½Ð¾ÑÑ‚ÑŒ ÑÐ°Ð¶ÐµÐ²Ð¾Ð³Ð¾ Ñ„Ð¸Ð»ÑŒÑ‚Ñ€Ð° DPF Ð½Ð¸Ð¶Ðµ Ð¿Ð¾Ñ€Ð¾Ð³Ð°"
            else -> title
        }
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
    }
}

data class LiveSensorChannel(
    val id: String,
    val name: String,
    val unit: String,
    val currentValue: Double,
    val minExpected: Double,
    val maxExpected: Double,
    val history: List<Float>
) {
    fun localizedName(strings: com.punhanaghayev.bimmerpro.core.i18n.AppStrings): String = when (strings.language) {
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> when (id) {
            "rpm" -> "Engine Speed"
            "speed" -> "Vehicle Speed"
            "boost", "boost_press" -> "Turbo Boost Pressure"
            "coolant" -> "Coolant Temperature"
            "oil_temp" -> "Engine Oil Temperature"
            "iat" -> "Intake Air Temperature (IAT)"
            "rail" -> "Fuel Rail Pressure"
            "load" -> "Engine Load"
            "throttle" -> "Throttle Position"
            "batt" -> "Battery / Alternator Voltage"
            "trans_temp" -> "ZF8 Transmission Fluid Temp"
            "dpf_diff" -> "DPF Differential Pressure"
            "dpf_soot" -> "DPF Soot Mass"
            "dpf_regen_km" -> "Distance Since Last Regen"
            "inj_1" -> "Injector 1 Deviation"
            "inj_2" -> "Injector 2 Deviation"
            "inj_3" -> "Injector 3 Deviation"
            "inj_4" -> "Injector 4 Deviation"
            "turbo_target" -> "Target Boost Pressure"
            "alt_load" -> "Alternator Load"
            "timing_corr" -> "Ignition Timing Correction (Cyl 1)"
            "timing_corr_2" -> "Ignition Timing Correction (Cyl 2)"
            "timing_corr_3" -> "Ignition Timing Correction (Cyl 3)"
            "timing_corr_4" -> "Ignition Timing Correction (Cyl 4)"
            "timing_corr_5" -> "Ignition Timing Correction (Cyl 5)"
            "timing_corr_6" -> "Ignition Timing Correction (Cyl 6)"
            "ltft" -> "Long Term Fuel Trim (LTFT)"
            "stft" -> "Short Term Fuel Trim (STFT)"
            "lambda_afr" -> "Air-Fuel Ratio (Lambda)"
            "vanos_in_target" -> "VANOS Intake Target Angle"
            "vanos_in" -> "VANOS Intake Actual Angle"
            "hpfp_target" -> "HPFP Target Pressure"
            "hpfp_actual" -> "HPFP Actual Pressure"
            "misfire_total" -> "Total Misfire Counter"
            else -> name
        }
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> when (id) {
            "rpm" -> "MÃ¼hÉ™rrik DÃ¶vriyyÉ™si"
            "speed" -> "Avtomobil SÃ¼rÉ™ti"
            "boost", "boost_press" -> "Turbo Boost TÉ™zyiqi"
            "coolant" -> "Soyutma Mayesi Temperaturu"
            "oil_temp" -> "MÃ¼hÉ™rrik YaÄŸÄ± Temperaturu"
            "iat" -> "QÉ™bul HavasÄ± (IAT)"
            "rail" -> "Yanacaq Rail TÉ™zyiqi"
            "load" -> "MÃ¼hÉ™rrik YÃ¼kÃ¼"
            "throttle" -> "Qaz QapaÄŸÄ± VÉ™ziyyÉ™ti"
            "batt" -> "Akkumulyator VoltajÄ±"
            "trans_temp" -> "ZF8 SÃ¼rÉ™tlÉ™r Qutusu YaÄŸÄ±"
            "dpf_diff" -> "DPF Diferensial TÉ™zyiqi"
            "dpf_soot" -> "DPF Qurum KÃ¼tlÉ™si"
            "dpf_regen_km" -> "Son Regenerasiyadan BÉ™ri"
            "inj_1" -> "Farsunka 1 MeyletmÉ™"
            "inj_2" -> "Farsunka 2 MeyletmÉ™"
            "inj_3" -> "Farsunka 3 MeyletmÉ™"
            "inj_4" -> "Farsunka 4 MeyletmÉ™"
            "turbo_target" -> "HÉ™dÉ™f Boost TÉ™zyiqi"
            "alt_load" -> "Generator YÃ¼kÃ¼"
            "timing_corr" -> "AlÄ±ÅŸma AvansÄ± DÃ¼zÉ™liÅŸi (Sil 1)"
            "timing_corr_2" -> "AlÄ±ÅŸma AvansÄ± DÃ¼zÉ™liÅŸi (Sil 2)"
            "timing_corr_3" -> "AlÄ±ÅŸma AvansÄ± DÃ¼zÉ™liÅŸi (Sil 3)"
            "timing_corr_4" -> "AlÄ±ÅŸma AvansÄ± DÃ¼zÉ™liÅŸi (Sil 4)"
            "timing_corr_5" -> "AlÄ±ÅŸma AvansÄ± DÃ¼zÉ™liÅŸi (Sil 5)"
            "timing_corr_6" -> "AlÄ±ÅŸma AvansÄ± DÃ¼zÉ™liÅŸi (Sil 6)"
            "ltft" -> "Uzun MÃ¼ddÉ™tli Yanacaq Trimi (LTFT)"
            "stft" -> "QÄ±sa MÃ¼ddÉ™tli Yanacaq Trimi (STFT)"
            "lambda_afr" -> "Hava-Yanacaq NisbÉ™ti (Lambda)"
            "vanos_in_target" -> "VANOS GiriÅŸ HÉ™dÉ™f BucaÄŸÄ±"
            "vanos_in" -> "VANOS GiriÅŸ Faktiki BucaÄŸÄ±"
            "hpfp_target" -> "HPFP HÉ™dÉ™f TÉ™zyiq"
            "hpfp_actual" -> "HPFP Faktiki TÉ™zyiq"
            "misfire_total" -> "Ãœmumi Misfire SayÄŸacÄ±"
            else -> name
        }
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> when (id) {
            "rpm" -> "ÐžÐ±Ð¾Ñ€Ð¾Ñ‚Ñ‹ Ð´Ð²Ð¸Ð³Ð°Ñ‚ÐµÐ»Ñ"
            "speed" -> "Ð¡ÐºÐ¾Ñ€Ð¾ÑÑ‚ÑŒ Ð°Ð²Ñ‚Ð¾Ð¼Ð¾Ð±Ð¸Ð»Ñ"
            "boost", "boost_press" -> "Ð”Ð°Ð²Ð»ÐµÐ½Ð¸Ðµ Ð½Ð°Ð´Ð´ÑƒÐ²Ð°"
            "coolant" -> "Ð¢ÐµÐ¼Ð¿ÐµÑ€Ð°Ñ‚ÑƒÑ€Ð° ÐžÐ–"
            "oil_temp" -> "Ð¢ÐµÐ¼Ð¿ÐµÑ€Ð°Ñ‚ÑƒÑ€Ð° Ð¼Ð¾Ñ‚Ð¾Ñ€Ð½Ð¾Ð³Ð¾ Ð¼Ð°ÑÐ»Ð°"
            "iat" -> "Ð¢ÐµÐ¼Ð¿ÐµÑ€Ð°Ñ‚ÑƒÑ€Ð° Ð²Ð¾Ð·Ð´ÑƒÑ…Ð° Ð½Ð° Ð²Ð¿ÑƒÑÐºÐµ"
            "rail" -> "Ð”Ð°Ð²Ð»ÐµÐ½Ð¸Ðµ Ð² Ñ‚Ð¾Ð¿Ð»Ð¸Ð²Ð½Ð¾Ð¹ Ñ€Ð°Ð¼Ð¿Ðµ"
            "load" -> "ÐÐ°Ð³Ñ€ÑƒÐ·ÐºÐ° Ð½Ð° Ð´Ð²Ð¸Ð³Ð°Ñ‚ÐµÐ»ÑŒ"
            "throttle" -> "ÐŸÐ¾Ð»Ð¾Ð¶ÐµÐ½Ð¸Ðµ Ð´Ñ€Ð¾ÑÑÐµÐ»ÑŒÐ½Ð¾Ð¹ Ð·Ð°ÑÐ»Ð¾Ð½ÐºÐ¸"
            "batt" -> "ÐÐ°Ð¿Ñ€ÑÐ¶ÐµÐ½Ð¸Ðµ ÐÐšÐ‘ / Ð³ÐµÐ½ÐµÑ€Ð°Ñ‚Ð¾Ñ€Ð°"
            "trans_temp" -> "Ð¢ÐµÐ¼Ð¿ÐµÑ€Ð°Ñ‚ÑƒÑ€Ð° Ð¼Ð°ÑÐ»Ð° ZF8"
            "dpf_diff" -> "ÐŸÐµÑ€ÐµÐ¿Ð°Ð´ Ð´Ð°Ð²Ð»ÐµÐ½Ð¸Ñ DPF"
            "dpf_soot" -> "ÐœÐ°ÑÑÐ° ÑÐ°Ð¶Ð¸ Ð² DPF"
            "dpf_regen_km" -> "ÐŸÑ€Ð¾Ð±ÐµÐ³ Ñ Ð¿Ð¾ÑÐ». Ñ€ÐµÐ³ÐµÐ½ÐµÑ€Ð°Ñ†Ð¸Ð¸"
            "inj_1" -> "ÐšÐ¾Ñ€Ñ€ÐµÐºÑ†Ð¸Ñ Ñ„Ð¾Ñ€ÑÑƒÐ½ÐºÐ¸ 1"
            "inj_2" -> "ÐšÐ¾Ñ€Ñ€ÐµÐºÑ†Ð¸Ñ Ñ„Ð¾Ñ€ÑÑƒÐ½ÐºÐ¸ 2"
            "inj_3" -> "ÐšÐ¾Ñ€Ñ€ÐµÐºÑ†Ð¸Ñ Ñ„Ð¾Ñ€ÑÑƒÐ½ÐºÐ¸ 3"
            "inj_4" -> "ÐšÐ¾Ñ€Ñ€ÐµÐºÑ†Ð¸Ñ Ñ„Ð¾Ñ€ÑÑƒÐ½ÐºÐ¸ 4"
            "turbo_target" -> "Ð¦ÐµÐ»ÐµÐ²Ð¾Ðµ Ð´Ð°Ð²Ð»ÐµÐ½Ð¸Ðµ Ð½Ð°Ð´Ð´ÑƒÐ²Ð°"
            "alt_load" -> "ÐÐ°Ð³Ñ€ÑƒÐ·ÐºÐ° Ð³ÐµÐ½ÐµÑ€Ð°Ñ‚Ð¾Ñ€Ð°"
            "timing_corr" -> "ÐšÐ¾Ñ€Ñ€ÐµÐºÑ†Ð¸Ñ Ð£ÐžÐ— (Ð¦Ð¸Ð». 1)"
            "timing_corr_2" -> "ÐšÐ¾Ñ€Ñ€ÐµÐºÑ†Ð¸Ñ Ð£ÐžÐ— (Ð¦Ð¸Ð». 2)"
            "timing_corr_3" -> "ÐšÐ¾Ñ€Ñ€ÐµÐºÑ†Ð¸Ñ Ð£ÐžÐ— (Ð¦Ð¸Ð». 3)"
            "timing_corr_4" -> "ÐšÐ¾Ñ€Ñ€ÐµÐºÑ†Ð¸Ñ Ð£ÐžÐ— (Ð¦Ð¸Ð». 4)"
            "timing_corr_5" -> "ÐšÐ¾Ñ€Ñ€ÐµÐºÑ†Ð¸Ñ Ð£ÐžÐ— (Ð¦Ð¸Ð». 5)"
            "timing_corr_6" -> "ÐšÐ¾Ñ€Ñ€ÐµÐºÑ†Ð¸Ñ Ð£ÐžÐ— (Ð¦Ð¸Ð». 6)"
            "ltft" -> "Ð”Ð¾Ð»Ð³Ð¾ÑÑ€Ð¾Ñ‡Ð½Ð°Ñ ÐºÐ¾Ñ€Ñ€ÐµÐºÑ†Ð¸Ñ Ñ‚Ð¾Ð¿Ð»Ð¸Ð²Ð° (LTFT)"
            "stft" -> "ÐšÑ€Ð°Ñ‚ÐºÐ¾ÑÑ€Ð¾Ñ‡Ð½Ð°Ñ ÐºÐ¾Ñ€Ñ€ÐµÐºÑ†Ð¸Ñ Ñ‚Ð¾Ð¿Ð»Ð¸Ð²Ð° (STFT)"
            "lambda_afr" -> "Ð¡Ð¾ÑÑ‚Ð°Ð² ÑÐ¼ÐµÑÐ¸ (Lambda)"
            "vanos_in_target" -> "Ð¦ÐµÐ»ÐµÐ²Ð¾Ð¹ ÑƒÐ³Ð¾Ð» VANOS Ð²Ð¿ÑƒÑÐº"
            "vanos_in" -> "Ð¤Ð°ÐºÑ‚Ð¸Ñ‡ÐµÑÐºÐ¸Ð¹ ÑƒÐ³Ð¾Ð» VANOS Ð²Ð¿ÑƒÑÐº"
            "hpfp_target" -> "Ð¦ÐµÐ»ÐµÐ²Ð¾Ðµ Ð´Ð°Ð²Ð»ÐµÐ½Ð¸Ðµ Ð¢ÐÐ’Ð” (HPFP)"
            "hpfp_actual" -> "Ð¤Ð°ÐºÑ‚Ð¸Ñ‡ÐµÑÐºÐ¾Ðµ Ð´Ð°Ð²Ð»ÐµÐ½Ð¸Ðµ Ð¢ÐÐ’Ð” (HPFP)"
            "misfire_total" -> "Ð¡Ñ‡ÐµÑ‚Ñ‡Ð¸Ðº Ð¿Ñ€Ð¾Ð¿ÑƒÑÐºÐ¾Ð² Ð·Ð°Ð¶Ð¸Ð³Ð°Ð½Ð¸Ñ"
            else -> name
        }
        com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> name
    }
}

enum class ServiceRoutineType {
    BATTERY_REGISTRATION,
    DPF_REGENERATION,
    EPB_SERVICE_MODE,
    CBS_OIL_RESET,
    EXHAUST_VALVE_OPEN,
    STEERING_ANGLE_CALIBRATION,
    KAFAS_CAMERA_CALIBRATION,
    ACC_RADAR_CALIBRATION,
    HV_BATTERY_CONTACTOR_CHECK,
    SHORT_CIRCUIT_RESET,
    COOLANT_BLEEDING,
    DSC_ABS_BLEED,
    VTG_TRANSFER_CASE_RESET,
    VALVETRONIC_LIMIT_LEARN,
    EHC_AIR_SUSPENSION_CAL
}

data class ServiceRoutine(
    val type: ServiceRoutineType,
    val title: String,
    val targetEcu: String,
    val targetAddress: Int,
    val routineId: Int,
    val description: String,
    val warningNote: String
) {
    fun localizedTitle(strings: com.punhanaghayev.bimmerpro.core.i18n.AppStrings): String = when (type) {
        ServiceRoutineType.BATTERY_REGISTRATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Battery Registration & Capacity (IBS)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Akkumulyator QeydiyyatÄ± & Tutum (IBS)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð ÐµÐ³Ð¸ÑÑ‚Ñ€Ð°Ñ†Ð¸Ñ ÐÐšÐ‘ Ð¸ Ð¿Ñ€Ð¾Ñ„Ð¸Ð»Ñ (IBS)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.DPF_REGENERATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Trigger Forced DPF Regeneration"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "MÉ™cburi DPF RejenerasiyasÄ±nÄ± BaÅŸlat"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð—Ð°Ð¿ÑƒÑÐº Ð¿Ñ€Ð¸Ð½ÑƒÐ´Ð¸Ñ‚ÐµÐ»ÑŒÐ½Ð¾Ð¹ Ñ€ÐµÐ³ÐµÐ½ÐµÑ€Ð°Ñ†Ð¸Ð¸ DPF"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.EPB_SERVICE_MODE -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "EPB Parking Brake Service Mode"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Elektron ÆylÉ™c (EPB) Servis Rejimi"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¡ÐµÑ€Ð²Ð¸ÑÐ½Ñ‹Ð¹ Ñ€ÐµÐ¶Ð¸Ð¼ ÑÑ‚Ð¾ÑÐ½Ð¾Ñ‡Ð½Ð¾Ð³Ð¾ Ñ‚Ð¾Ñ€Ð¼Ð¾Ð·Ð° (EPB)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.CBS_OIL_RESET -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "CBS Maintenance Reset (Oil / Brake)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "CBS Servis SÄ±fÄ±rlama (YaÄŸ / ÆylÉ™c)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¡Ð±Ñ€Ð¾Ñ Ð¢Ðž CBS (ÐœÐ°ÑÐ»Ð¾ / Ð¢Ð¾Ñ€Ð¼Ð¾Ð·Ð°)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.EXHAUST_VALVE_OPEN -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Exhaust Flap Actuation (Open / OEM)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Qaz QapaÄŸÄ±nÄ±n Ä°darÉ™si (AÃ§Ä±q / Zavod)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð£Ð¿Ñ€Ð°Ð²Ð»ÐµÐ½Ð¸Ðµ Ð·Ð°ÑÐ»Ð¾Ð½ÐºÐ¾Ð¹ Ð²Ñ‹Ñ…Ð»Ð¾Ð¿Ð° (ÐžÑ‚ÐºÑ€Ñ‹Ñ‚ÑŒ / Ð—Ð°Ð²Ð¾Ð´)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.STEERING_ANGLE_CALIBRATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Steering Angle Sensor Calibration (LWS)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "SÃ¼kan BucaÄŸÄ± Sensorunun KalibrasiyasÄ±"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐšÐ°Ð»Ð¸Ð±Ñ€Ð¾Ð²ÐºÐ° Ð´Ð°Ñ‚Ñ‡Ð¸ÐºÐ° ÑƒÐ³Ð»Ð° Ñ€ÑƒÐ»Ñ (LWS)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.KAFAS_CAMERA_CALIBRATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "KAFAS Windshield Camera Dynamic Calibration"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "KAFAS Ã–n ÅžÃ¼ÅŸÉ™ Kamera Dinamik KalibrasiyasÄ±"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð”Ð¸Ð½Ð°Ð¼Ð¸Ñ‡ÐµÑÐºÐ°Ñ ÐºÐ°Ð»Ð¸Ð±Ñ€Ð¾Ð²ÐºÐ° ÐºÐ°Ð¼ÐµÑ€Ñ‹ KAFAS Ð½Ð° Ð»Ð¾Ð±Ð¾Ð²Ð¾Ð¼ ÑÑ‚ÐµÐºÐ»Ðµ"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.ACC_RADAR_CALIBRATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "ACC / FRR Radar Sensor Offset Reset & Calibration"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "ACC / FRR Radar Bucaq MeyletmÉ™si SÄ±fÄ±rlama & Kalibrasiya"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¡Ð±Ñ€Ð¾Ñ ÑƒÐ³Ð»Ð¾Ð²Ð¾Ð³Ð¾ ÑÐ¼ÐµÑ‰ÐµÐ½Ð¸Ñ Ð¸ ÐºÐ°Ð»Ð¸Ð±Ñ€Ð¾Ð²ÐºÐ° Ñ€Ð°Ð´Ð°Ñ€Ð° ACC / FRR"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.HV_BATTERY_CONTACTOR_CHECK -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "HV Battery Contactor & Insulation Diagnostic Routine"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "HV Batareya Kontaktor & Ä°zolyasiya Diaqnostika Rutini"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð”Ð¸Ð°Ð³Ð½Ð¾ÑÑ‚Ð¸Ñ‡ÐµÑÐºÐ°Ñ Ð¿Ñ€Ð¾Ñ†ÐµÐ´ÑƒÑ€Ð° ÐºÐ¾Ð½Ñ‚Ð°ÐºÑ‚Ð¾Ñ€Ð¾Ð² Ð¸ Ð¸Ð·Ð¾Ð»ÑÑ†Ð¸Ð¸ Ð±Ð°Ñ‚Ð°Ñ€ÐµÐ¸ HV"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.SHORT_CIRCUIT_RESET -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "FRM / FEM Short-Circuit Counter Reset"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "FRM / FEM QÄ±sa Qapanma Kilidinin SÄ±fÄ±rlanmasÄ±"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¡Ð±Ñ€Ð¾Ñ Ð±Ð»Ð¾ÐºÐ¸Ñ€Ð¾Ð²ÐºÐ¸ ÐºÐ¾Ñ€Ð¾Ñ‚ÐºÐ¾Ð³Ð¾ Ð·Ð°Ð¼Ñ‹ÐºÐ°Ð½Ð¸Ñ FRM / FEM"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.COOLANT_BLEEDING -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Electric Water Pump Coolant Bleeding (12 Min)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Elektrikli Su Nasosu Hava Alma (12 DÉ™q)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐŸÑ€Ð¾ÐºÐ°Ñ‡ÐºÐ° ÑÐ»ÐµÐºÑ‚Ñ€Ð¾Ð¿Ð¾Ð¼Ð¿Ñ‹ Ð¾Ñ…Ð»Ð°Ð¶Ð´ÐµÐ½Ð¸Ñ (12 Ð¼Ð¸Ð½)"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.DSC_ABS_BLEED -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "DSC / ABS Hydraulic Brake Bleed Routine"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "DSC / ABS ÆylÉ™c Hidravlik Hava Alma Rutini"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐŸÑ€Ð¾ÐºÐ°Ñ‡ÐºÐ° Ñ‚Ð¾Ñ€Ð¼Ð¾Ð·Ð½Ð¾Ð¹ ÑÐ¸ÑÑ‚ÐµÐ¼Ñ‹ DSC / ABS"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.VTG_TRANSFER_CASE_RESET -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "xDrive VTG Transfer Case Oil Reset & Servo Cal"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "xDrive VTG Razdatka YaÄŸ SÄ±fÄ±rlama & Kalibrasiya"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¡Ð±Ñ€Ð¾Ñ Ð¸Ð·Ð½Ð¾ÑÐ° Ð¼Ð°ÑÐ»Ð° Ð¸ ÐºÐ°Ð»Ð¸Ð±Ñ€Ð¾Ð²ÐºÐ° VTG xDrive"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.VALVETRONIC_LIMIT_LEARN -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Valvetronic & Throttle Stop-Limit Learning"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Valvetronic & Qaz QapaÄŸÄ± Limit Ã–yrÉ™nmÉ™"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐžÐ±ÑƒÑ‡ÐµÐ½Ð¸Ðµ ÑƒÐ¿Ð¾Ñ€Ð¾Ð² Valvetronic Ð¸ Ð´Ñ€Ð¾ÑÑÐµÐ»Ñ"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
        ServiceRoutineType.EHC_AIR_SUSPENSION_CAL -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "EHC Air Suspension Ride Height Calibration"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "EHC Pnevmatik AsqÄ± HÃ¼ndÃ¼rlÃ¼k KalibrasiyasÄ±"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐšÐ°Ð»Ð¸Ð±Ñ€Ð¾Ð²ÐºÐ° Ð²Ñ‹ÑÐ¾Ñ‚Ñ‹ Ð¿Ð½ÐµÐ²Ð¼Ð¾Ð¿Ð¾Ð´Ð²ÐµÑÐºÐ¸ EHC"
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> title
        }
    }

    fun localizedDescription(strings: com.punhanaghayev.bimmerpro.core.i18n.AppStrings): String = when (type) {
        ServiceRoutineType.BATTERY_REGISTRATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Resets alternator charging curve after battery replacement (e.g. 90Ah AGM)."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Yeni akkumulyatordan sonra ÅŸarj profilini sÄ±fÄ±rlayÄ±r (MÉ™s. 90Ah AGM)."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¡Ð±Ñ€Ð¾Ñ Ð¿Ñ€Ð¾Ñ„Ð¸Ð»Ñ Ð·Ð°Ñ€ÑÐ´ÐºÐ¸ Ð¿Ð¾ÑÐ»Ðµ Ð·Ð°Ð¼ÐµÐ½Ñ‹ ÐÐšÐ‘ (Ð½Ð°Ð¿Ñ€. 90Ah AGM)."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        ServiceRoutineType.DPF_REGENERATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Requests soot burn-off regeneration cycle in DPF filter during driving."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "SÃ¼rÃ¼ÅŸ zamanÄ± DPF hissi filtrindÉ™ qurumun yandÄ±rÄ±lmasÄ±nÄ± aktivlÉ™ÅŸdirir."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð—Ð°Ð¿Ñ€Ð¾Ñ Ñ†Ð¸ÐºÐ»Ð° Ð¿Ñ€Ð¾Ð¶Ð¸Ð³Ð° ÑÐ°Ð¶ÐµÐ²Ð¾Ð³Ð¾ Ñ„Ð¸Ð»ÑŒÑ‚Ñ€Ð° Ð²Ð¾ Ð²Ñ€ÐµÐ¼Ñ Ð´Ð²Ð¸Ð¶ÐµÐ½Ð¸Ñ."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        ServiceRoutineType.EPB_SERVICE_MODE -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Retracts rear caliper EMF actuator pistons for brake pad replacement."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Arxa É™ylÉ™c bÉ™ndlÉ™rini dÉ™yiÅŸmÉ™k Ã¼Ã§Ã¼n kaliper porÅŸenini geri Ã§É™kir."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð Ð°Ð·Ð²ÐµÐ´ÐµÐ½Ð¸Ðµ ÑÑƒÐ¿Ð¿Ð¾Ñ€Ñ‚Ð¾Ð² Ð´Ð»Ñ Ð·Ð°Ð¼ÐµÐ½Ñ‹ Ð·Ð°Ð´Ð½Ð¸Ñ… Ñ‚Ð¾Ñ€Ð¼Ð¾Ð·Ð½Ñ‹Ñ… ÐºÐ¾Ð»Ð¾Ð´Ð¾Ðº."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        ServiceRoutineType.CBS_OIL_RESET -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Resets iDrive service counter and writes log to digital service history."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "iDrive servis sayÄŸacÄ±nÄ± sÄ±fÄ±rlayÄ±r vÉ™ rÉ™qÉ™msal tarixÃ§É™yÉ™ qeyd edir."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¡Ð±Ñ€Ð¾Ñ ÑÐµÑ€Ð²Ð¸ÑÐ½Ð¾Ð³Ð¾ Ð¸Ð½Ñ‚ÐµÑ€Ð²Ð°Ð»Ð° iDrive Ð¸ Ð·Ð°Ð¿Ð¸ÑÑŒ Ð² Ð¸ÑÑ‚Ð¾Ñ€Ð¸ÑŽ Ð¾Ð±ÑÐ»ÑƒÐ¶Ð¸Ð²Ð°Ð½Ð¸Ñ."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        ServiceRoutineType.KAFAS_CAMERA_CALIBRATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Initiates dynamic camera learning following windshield replacement or LDW/SLI errors."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Ã–n ÅŸÃ¼ÅŸÉ™ dÉ™yiÅŸimi vÉ™ ya zolaq nÉ™zarÉ™t xÉ™tasÄ± sonrasÄ± kameranÄ±n dinamik Ã¶yrÉ™nmÉ™sini baÅŸladÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð—Ð°Ð¿ÑƒÑÐº Ð´Ð¸Ð½Ð°Ð¼Ð¸Ñ‡ÐµÑÐºÐ¾Ð³Ð¾ Ð¾Ð±ÑƒÑ‡ÐµÐ½Ð¸Ñ ÐºÐ°Ð¼ÐµÑ€Ñ‹ Ð¿Ð¾ÑÐ»Ðµ Ð·Ð°Ð¼ÐµÐ½Ñ‹ ÑÑ‚ÐµÐºÐ»Ð° Ð¸Ð»Ð¸ ÑÐ±Ð¾Ñ LDW/SLI."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        ServiceRoutineType.ACC_RADAR_CALIBRATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Resets radar mounting offset angles and activates alignment drive cycle."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Radar montaj meyletmÉ™ bucaqlarÄ±nÄ± sÄ±fÄ±rlayÄ±r vÉ™ kalibrasiya sÃ¼rÃ¼ÅŸÃ¼nÃ¼ aktivlÉ™ÅŸdirir."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¡Ð±Ñ€Ð¾Ñ ÑƒÐ³Ð»Ð¾Ð²Ñ‹Ñ… ÑÐ¼ÐµÑ‰ÐµÐ½Ð¸Ð¹ Ð¼Ð¾Ð½Ñ‚Ð°Ð¶Ð° Ñ€Ð°Ð´Ð°Ñ€Ð° Ð¸ Ð·Ð°Ð¿ÑƒÑÐº ÑŽÑÑ‚Ð¸Ñ€Ð¾Ð²Ð¾Ñ‡Ð½Ð¾Ð¹ Ð¿Ð¾ÐµÐ·Ð´ÐºÐ¸."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        ServiceRoutineType.HV_BATTERY_CONTACTOR_CHECK -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Tests main HV contactors and insulation integrity (>500 kOhm) for EV/PHEV safety."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "EV/PHEV tÉ™hlÃ¼kÉ™sizliyi Ã¼Ã§Ã¼n É™sas HV kontaktorlarÄ±nÄ± vÉ™ izolyasiya mÃ¼qavimÉ™tini yoxlayÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐŸÑ€Ð¾Ð²ÐµÑ€ÐºÐ° Ð³Ð»Ð°Ð²Ð½Ñ‹Ñ… Ð²Ñ‹ÑÐ¾ÐºÐ¾Ð²Ð¾Ð»ÑŒÑ‚Ð½Ñ‹Ñ… ÐºÐ¾Ð½Ñ‚Ð°ÐºÑ‚Ð¾Ñ€Ð¾Ð² Ð¸ ÑÐ¾Ð¿Ñ€Ð¾Ñ‚Ð¸Ð²Ð»ÐµÐ½Ð¸Ñ Ð¸Ð·Ð¾Ð»ÑÑ†Ð¸Ð¸ (>500 ÐºÐžÐ¼)."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        ServiceRoutineType.SHORT_CIRCUIT_RESET -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Clears FRM/FEM/BDC short-circuit output lock counters after lamp/wiring repair."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Lampa vÉ™ ya naqil tÉ™mirindÉ™n sonra FRM/FEM/BDC qÄ±sa qapanma blokunu sÄ±fÄ±rlayÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¡Ð±Ñ€Ð¾Ñ ÑÑ‡ÐµÑ‚Ñ‡Ð¸ÐºÐ¾Ð² Ð±Ð»Ð¾ÐºÐ¸Ñ€Ð¾Ð²ÐºÐ¸ Ð²Ñ‹Ñ…Ð¾Ð´Ð° FRM/FEM/BDC Ð¿Ð¾ÑÐ»Ðµ ÑƒÑÑ‚Ñ€Ð°Ð½ÐµÐ½Ð¸Ñ Ð·Ð°Ð¼Ñ‹ÐºÐ°Ð½Ð¸Ñ."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        ServiceRoutineType.COOLANT_BLEEDING -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Activates electric coolant pump cycling (12 min) after thermostat, radiator, or pump service."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Termostat, radiator vÉ™ ya nasos tÉ™mirindÉ™n sonra elektrikli su nasosunu 12 dÉ™q dÃ¶vriyyÉ™yÉ™ salÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð—Ð°Ð¿ÑƒÑÐºÐ°ÐµÑ‚ 12-Ð¼Ð¸Ð½ÑƒÑ‚Ð½Ñ‹Ð¹ Ñ†Ð¸ÐºÐ» Ð¿Ñ€Ð¾ÐºÐ°Ñ‡ÐºÐ¸ ÑÐ»ÐµÐºÑ‚Ñ€Ð¾Ð¿Ð¾Ð¼Ð¿Ñ‹ Ð¿Ð¾ÑÐ»Ðµ Ð¾Ð±ÑÐ»ÑƒÐ¶Ð¸Ð²Ð°Ð½Ð¸Ñ ÑÐ¸ÑÑ‚ÐµÐ¼Ñ‹ Ð¾Ñ…Ð»Ð°Ð¶Ð´ÐµÐ½Ð¸Ñ."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        ServiceRoutineType.DSC_ABS_BLEED -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Cycles DSC hydraulic valves & ABS pump per wheel circuit for brake fluid bleeding."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "ÆylÉ™c mayesinin havasÄ±nÄ± almaq Ã¼Ã§Ã¼n DSC klapanlarÄ±nÄ± vÉ™ ABS nasosunu iÅŸÉ™ salÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐÐºÑ‚Ð¸Ð²Ð°Ñ†Ð¸Ñ ÐºÐ»Ð°Ð¿Ð°Ð½Ð¾Ð² DSC Ð¸ Ð½Ð°ÑÐ¾ÑÐ° ABS Ð´Ð»Ñ Ð¿Ñ€Ð¾ÐºÐ°Ñ‡ÐºÐ¸ Ñ‚Ð¾Ñ€Ð¼Ð¾Ð·Ð½Ñ‹Ñ… ÐºÐ¾Ð½Ñ‚ÑƒÑ€Ð¾Ð²."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        ServiceRoutineType.VTG_TRANSFER_CASE_RESET -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Resets VTG transfer case oil wear counter and runs actuator angle calibration."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "VTG razdatka yaÄŸ aÅŸÄ±nma sayÄŸacÄ±nÄ± sÄ±fÄ±rlayÄ±r vÉ™ servo bucaq kalibrasiyasÄ±nÄ± icra edir."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¡Ð±Ñ€Ð¾Ñ ÑÑ‡ÐµÑ‚Ñ‡Ð¸ÐºÐ° ÑÑ‚Ð°Ñ€ÐµÐ½Ð¸Ñ Ð¼Ð°ÑÐ»Ð° Ñ€Ð°Ð·Ð´Ð°Ñ‚ÐºÐ¸ VTG Ð¸ ÐºÐ°Ð»Ð¸Ð±Ñ€Ð¾Ð²ÐºÐ° ÑÐµÑ€Ð²Ð¾Ð¿Ñ€Ð¸Ð²Ð¾Ð´Ð°."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        ServiceRoutineType.VALVETRONIC_LIMIT_LEARN -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Re-learns Valvetronic eccentric shaft minimum/maximum stops and throttle adaptation."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Valvetronic eksentrik valÄ±nÄ±n min/maks limitlÉ™rini vÉ™ qaz qapaÄŸÄ±nÄ± yenidÉ™n Ã¶yrÉ™dir."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐÐ´Ð°Ð¿Ñ‚Ð°Ñ†Ð¸Ñ ÐºÑ€Ð°Ð¹Ð½Ð¸Ñ… Ð¿Ð¾Ð»Ð¾Ð¶ÐµÐ½Ð¸Ð¹ Ð²Ð°Ð»Ð° Valvetronic Ð¸ Ð´Ñ€Ð¾ÑÑÐµÐ»ÑŒÐ½Ð¾Ð¹ Ð·Ð°ÑÐ»Ð¾Ð½ÐºÐ¸."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        ServiceRoutineType.EHC_AIR_SUSPENSION_CAL -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Calibrates left/right rear air spring ride height offsets via EHC level sensors."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "EHC sÉ™viyyÉ™ sensorlarÄ± ilÉ™ saÄŸ/sol pnevmatik asqÄ± hÃ¼ndÃ¼rlÃ¼k dÉ™yÉ™rlÉ™rini kalibrlÉ™yir."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐšÐ°Ð»Ð¸Ð±Ñ€Ð¾Ð²ÐºÐ° Ð´Ð°Ñ‚Ñ‡Ð¸ÐºÐ¾Ð² ÑƒÑ€Ð¾Ð²Ð½Ñ Ð¿Ð½ÐµÐ²Ð¼Ð¾Ð¿Ð¾Ð´Ð²ÐµÑÐºÐ¸ EHC (Ð»ÐµÐ²Ñ‹Ð¹/Ð¿Ñ€Ð°Ð²Ñ‹Ð¹ ÐºÐ¾Ð½Ñ‚ÑƒÑ€)."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> description
        }
        else -> description
    }

    fun localizedWarning(strings: com.punhanaghayev.bimmerpro.core.i18n.AppStrings): String = when (type) {
        ServiceRoutineType.BATTERY_REGISTRATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Selecting incorrect battery capacity or chemistry may cause premature battery failure."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "SÉ™hv akkumulyator nÃ¶vÃ¼/tutumu seÃ§ilÉ™rsÉ™ akkumulyator tez sÄ±radan Ã§Ä±xa bilÉ™r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐÐµÐ²ÐµÑ€Ð½Ñ‹Ð¹ Ð²Ñ‹Ð±Ð¾Ñ€ Ñ‚Ð¸Ð¿Ð° Ð¸Ð»Ð¸ ÐµÐ¼ÐºÐ¾ÑÑ‚Ð¸ ÐÐšÐ‘ Ð¼Ð¾Ð¶ÐµÑ‚ Ð¿Ñ€Ð¸Ð²ÐµÑÑ‚Ð¸ Ðº Ð¿Ñ€ÐµÐ¶Ð´ÐµÐ²Ñ€ÐµÐ¼ÐµÐ½Ð½Ð¾Ð¼Ñƒ Ð¸Ð·Ð½Ð¾ÑÑƒ."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.DPF_REGENERATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Fuel level must be > 1/4, coolant temp > 75Â°C, and no critical engine errors present."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Yanacaq > 1/4 olmalÄ±, soyutma mayesi > 75Â°C vÉ™ kritik mÃ¼hÉ™rrik xÉ™tasÄ± olmamalÄ±dÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð£Ñ€Ð¾Ð²ÐµÐ½ÑŒ Ñ‚Ð¾Ð¿Ð»Ð¸Ð²Ð° > 1/4, Ñ‚ÐµÐ¼Ð¿. Ð¾Ñ…Ð»Ð°Ð¶Ð´Ð°ÑŽÑ‰ÐµÐ¹ Ð¶Ð¸Ð´ÐºÐ¾ÑÑ‚Ð¸ > 75Â°C, Ð¾Ñ‚ÑÑƒÑ‚ÑÑ‚Ð²Ð¸Ðµ ÐºÑ€Ð¸Ñ‚Ð¸Ñ‡ÐµÑÐºÐ¸Ñ… Ð¾ÑˆÐ¸Ð±Ð¾Ðº."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.EPB_SERVICE_MODE -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Vehicle must be parked on level ground with wheel chocks applied."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Avtomobil dÃ¼z yerdÉ™ vÉ™ tÉ™kÉ™r dayaqlarÄ± qoyulmuÅŸ olmalÄ±dÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐÐ²Ñ‚Ð¾Ð¼Ð¾Ð±Ð¸Ð»ÑŒ Ð´Ð¾Ð»Ð¶ÐµÐ½ ÑÑ‚Ð¾ÑÑ‚ÑŒ Ð½Ð° Ñ€Ð¾Ð²Ð½Ð¾Ð¹ Ð¿Ð¾Ð²ÐµÑ€Ñ…Ð½Ð¾ÑÑ‚Ð¸ Ñ Ð¿Ñ€Ð¾Ñ‚Ð¸Ð²Ð¾Ð¾Ñ‚ÐºÐ°Ñ‚Ð½Ñ‹Ð¼Ð¸ ÑƒÐ¿Ð¾Ñ€Ð°Ð¼Ð¸."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.CBS_OIL_RESET -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Reset only after physical maintenance service has been performed."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "YalnÄ±z xidmÉ™t iÅŸi faktiki baÅŸa Ã§atdÄ±qdan sonra sÄ±fÄ±rlayÄ±n."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¡Ð±Ñ€Ð°ÑÑ‹Ð²Ð°Ð¹Ñ‚Ðµ Ñ‚Ð¾Ð»ÑŒÐºÐ¾ Ð¿Ð¾ÑÐ»Ðµ Ñ„Ð°ÐºÑ‚Ð¸Ñ‡ÐµÑÐºÐ¾Ð³Ð¾ Ð²Ñ‹Ð¿Ð¾Ð»Ð½ÐµÐ½Ð¸Ñ Ñ‚ÐµÑ…Ð¾Ð±ÑÐ»ÑƒÐ¶Ð¸Ð²Ð°Ð½Ð¸Ñ."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.EXHAUST_VALVE_OPEN -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Ignition must be ON (PAD mode) or engine idling."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "AÃ§ar aÃ§Ä±q (PAD rejimi) vÉ™ ya mÃ¼hÉ™rrik rÃ¶lantidÉ™ olmalÄ±dÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð—Ð°Ð¶Ð¸Ð³Ð°Ð½Ð¸Ðµ Ð´Ð¾Ð»Ð¶Ð½Ð¾ Ð±Ñ‹Ñ‚ÑŒ Ð²ÐºÐ»ÑŽÑ‡ÐµÐ½Ð¾ (Ñ€ÐµÐ¶Ð¸Ð¼ PAD) Ð¸Ð»Ð¸ Ð´Ð²Ð¸Ð³Ð°Ñ‚ÐµÐ»ÑŒ Ð½Ð° Ñ…Ð¾Ð»Ð¾ÑÑ‚Ð¾Ð¼ Ñ…Ð¾Ð´Ñƒ."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.STEERING_ANGLE_CALIBRATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Steering wheel must be kept in exact straight-ahead center position."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "SÃ¼kan tam dÃ¼z vÉ™ziyyÉ™tdÉ™ saxlanÄ±lmalÄ±dÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð ÑƒÐ»ÐµÐ²Ð¾Ðµ ÐºÐ¾Ð»ÐµÑÐ¾ Ð´Ð¾Ð»Ð¶Ð½Ð¾ ÑƒÐ´ÐµÑ€Ð¶Ð¸Ð²Ð°Ñ‚ÑŒÑÑ ÑÑ‚Ñ€Ð¾Ð³Ð¾ Ð² Ñ†ÐµÐ½Ñ‚Ñ€Ð°Ð»ÑŒÐ½Ð¾Ð¼ Ð¿Ð¾Ð»Ð¾Ð¶ÐµÐ½Ð¸Ð¸."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.KAFAS_CAMERA_CALIBRATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Requires a 10-15 min drive on well-marked road at 40-70 km/h."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "DÃ¼z vÉ™ aydÄ±n zolaqlÄ± yolda 40-70 km/saat sÃ¼rÉ™tlÉ™ 10-15 dÉ™qiqÉ™ sÃ¼rÃ¼ÅŸ tÉ™lÉ™b edir."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¢Ñ€ÐµÐ±ÑƒÐµÑ‚ÑÑ Ð¿Ð¾ÐµÐ·Ð´ÐºÐ° 10-15 Ð¼Ð¸Ð½ÑƒÑ‚ Ð¿Ð¾ Ð´Ð¾Ñ€Ð¾Ð³Ðµ Ñ Ñ‡ÐµÑ‚ÐºÐ¾Ð¹ Ñ€Ð°Ð·Ð¼ÐµÑ‚ÐºÐ¾Ð¹ ÑÐ¾ ÑÐºÐ¾Ñ€Ð¾ÑÑ‚ÑŒÑŽ 40-70 ÐºÐ¼/Ñ‡."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.ACC_RADAR_CALIBRATION -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Radar dome must be clean and free of physical collision damage."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Radar sÉ™thi tÉ™miz olmalÄ± vÉ™ mexaniki zÉ™dÉ™lÉ™nmÉ™ olmamalÄ±dÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐŸÐ¾Ð²ÐµÑ€Ñ…Ð½Ð¾ÑÑ‚ÑŒ Ñ€Ð°Ð´Ð°Ñ€Ð° Ð´Ð¾Ð»Ð¶Ð½Ð° Ð±Ñ‹Ñ‚ÑŒ Ñ‡Ð¸ÑÑ‚Ð¾Ð¹ Ð¸ Ð±ÐµÐ· Ð¼ÐµÑ…Ð°Ð½Ð¸Ñ‡ÐµÑÐºÐ¸Ñ… Ð¿Ð¾Ð²Ñ€ÐµÐ¶Ð´ÐµÐ½Ð¸Ð¹."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.HV_BATTERY_CONTACTOR_CHECK -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Charging cable must be disconnected, transmission in Park (P)."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Åžarj kabeli ayrÄ±lmalÄ±, Ã¶tÃ¼rmÉ™ qutusu Park (P) rejimindÉ™ olmalÄ±dÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð—Ð°Ñ€ÑÐ´Ð½Ñ‹Ð¹ ÐºÐ°Ð±ÐµÐ»ÑŒ Ð´Ð¾Ð»Ð¶ÐµÐ½ Ð±Ñ‹Ñ‚ÑŒ Ð¾Ñ‚ÐºÐ»ÑŽÑ‡ÐµÐ½, ÑÐµÐ»ÐµÐºÑ‚Ð¾Ñ€ ÐšÐŸÐŸ Ð² Ð¿Ð¾Ð»Ð¾Ð¶ÐµÐ½Ð¸Ð¸ Park (P)."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.SHORT_CIRCUIT_RESET -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Ensure bulb/wiring short circuit is physically repaired before resetting counter."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "SÄ±fÄ±rlamadan É™vvÉ™l lampa/naqil qÄ±sa qapanmasÄ±nÄ±n aradan qaldÄ±rÄ±ldÄ±ÄŸÄ±ndan É™min olun."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð£Ð±ÐµÐ´Ð¸Ñ‚ÐµÑÑŒ, Ñ‡Ñ‚Ð¾ ÐºÐ¾Ñ€Ð¾Ñ‚ÐºÐ¾Ðµ Ð·Ð°Ð¼Ñ‹ÐºÐ°Ð½Ð¸Ðµ ÑƒÑÑ‚Ñ€Ð°Ð½ÐµÐ½Ð¾ Ñ„Ð¸Ð·Ð¸Ñ‡ÐµÑÐºÐ¸ Ð¿ÐµÑ€ÐµÐ´ ÑÐ±Ñ€Ð¾ÑÐ¾Ð¼."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.COOLANT_BLEEDING -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Connect a battery charger (>12.5V), ignition ON, engine OFF, heater set to max temperature."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Åžarj cihazÄ± qoÅŸun (>12.5V), aÃ§ar ON, mÃ¼hÉ™rrik SÃ–NÃœLÃœ, salon isitmÉ™sini maksimuma qoyun."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐŸÐ¾Ð´ÐºÐ»ÑŽÑ‡Ð¸Ñ‚Ðµ Ð—Ð£ (>12.5V), Ð·Ð°Ð¶Ð¸Ð³Ð°Ð½Ð¸Ðµ Ð’ÐšÐ›, Ð´Ð²Ð¸Ð³Ð°Ñ‚ÐµÐ»ÑŒ Ð’Ð«ÐšÐ›, Ð¿ÐµÑ‡ÐºÐ° Ð½Ð° Ð¼Ð°ÐºÑÐ¸Ð¼ÑƒÐ¼."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.DSC_ABS_BLEED -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Use a brake bleeder pressurizing reservoir and keep fluid level above MIN."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "ÆylÉ™c maye qabÄ±na tÉ™zyiq verÉ™n cihaz qoÅŸun vÉ™ sÉ™viyyÉ™ni MIN Ã¼zÉ™rindÉ™ saxlayÄ±n."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð˜ÑÐ¿Ð¾Ð»ÑŒÐ·ÑƒÐ¹Ñ‚Ðµ ÑƒÑÑ‚Ð°Ð½Ð¾Ð²ÐºÑƒ Ð¿Ð¾Ð´ Ð´Ð°Ð²Ð»ÐµÐ½Ð¸ÐµÐ¼ Ð¸ ÑÐ»ÐµÐ´Ð¸Ñ‚Ðµ, Ñ‡Ñ‚Ð¾Ð±Ñ‹ ÑƒÑ€Ð¾Ð²ÐµÐ½ÑŒ Ð¶Ð¸Ð´ÐºÐ¾ÑÑ‚Ð¸ Ð½Ðµ ÑƒÐ¿Ð°Ð» Ð½Ð¸Ð¶Ðµ MIN."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.VTG_TRANSFER_CASE_RESET -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Perform oil reset only after filling fresh BMW DTF-1 transfer case oil."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "YalnÄ±z yeni BMW DTF-1 razdatka yaÄŸÄ± doldurduqdan sonra sÄ±fÄ±rlama edin."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð¡Ð±Ñ€Ð°ÑÑ‹Ð²Ð°Ð¹Ñ‚Ðµ Ñ‚Ð¾Ð»ÑŒÐºÐ¾ Ð¿Ð¾ÑÐ»Ðµ Ð·Ð°Ð»Ð¸Ð²ÐºÐ¸ ÑÐ²ÐµÐ¶ÐµÐ³Ð¾ Ð¼Ð°ÑÐ»Ð° BMW DTF-1."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.VALVETRONIC_LIMIT_LEARN -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Ignition ON, engine OFF; battery voltage must remain steady above 12.2V."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "AÃ§ar ON, mÃ¼hÉ™rrik SÃ–NÃœLÃœ; akkumulyator gÉ™rginliyi 12.2V Ã¼zÉ™rindÉ™ sabit olmalÄ±dÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "Ð—Ð°Ð¶Ð¸Ð³Ð°Ð½Ð¸Ðµ Ð’ÐšÐ›, Ð´Ð²Ð¸Ð³Ð°Ñ‚ÐµÐ»ÑŒ Ð’Ð«ÐšÐ›; Ð½Ð°Ð¿Ñ€ÑÐ¶ÐµÐ½Ð¸Ðµ ÐÐšÐ‘ ÑÑ‚Ð°Ð±Ð¸Ð»ÑŒÐ½Ð¾ Ð²Ñ‹ÑˆÐµ 12.2V."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
        ServiceRoutineType.EHC_AIR_SUSPENSION_CAL -> when (strings.language) {
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.EN, com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.DE -> "Vehicle must be unloaded on a completely flat surface; doors closed."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.AZ -> "Avtomobil tam dÃ¼z sÉ™thdÉ™ yÃ¼ksÃ¼z olmalÄ± vÉ™ qapÄ±lar baÄŸlÄ± qalmalÄ±dÄ±r."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.RU -> "ÐÐ²Ñ‚Ð¾Ð¼Ð¾Ð±Ð¸Ð»ÑŒ Ð±ÐµÐ· Ð½Ð°Ð³Ñ€ÑƒÐ·ÐºÐ¸ Ð½Ð° Ñ€Ð¾Ð²Ð½Ð¾Ð¹ Ð¿Ð»Ð¾Ñ‰Ð°Ð´ÐºÐµ, Ð²ÑÐµ Ð´Ð²ÐµÑ€Ð¸ Ð·Ð°ÐºÑ€Ñ‹Ñ‚Ñ‹."
            com.punhanaghayev.bimmerpro.core.i18n.AppLanguage.TR -> warningNote
        }
    }
}

data class ServiceExecutionResult(
    val success: Boolean,
    val title: String,
    val message: String,
    val timestamp: String
)

data class ServiceHistoryRecord(
    val id: String,
    val date: String,
    val mileageKm: Int,
    val dealerCode: String,
    val performedItems: List<String>
)

data class ZfClutchAdaptation(
    val clutchName: String,
    val pressureMbar: Int,
    val fillTimeMs: Int
)

data class DpfHealthStatus(
    val sootMassGrams: Double,
    val ashMassGrams: Double,
    val backpressureMbar: Double,
    val distanceSinceLastRegenKm: Int,
    val exhaustTempPreDpfC: Int,
    val exhaustTempPostDpfC: Int,
    val isRegenActive: Boolean,
    val isRegenRequested: Boolean,
    val lastRegenDate: String
)

enum class ClutchWearLevel(val label: String) {
    OPTIMAL("Optimal"),
    MODERATE_WEAR("Hafif AÅŸÄ±nma"),
    CRITICAL_WEAR("Kritik AÅŸÄ±nma")
}

data class ZfClutchDetail(
    val clutchName: String,
    val pressureMbar: Int,
    val fillTimeMs: Int,
    val wearLevel: ClutchWearLevel,
    val diagnosticNote: String
)

data class ZfGearboxHealth(
    val clutches: List<ZfClutchDetail>,
    val oilTemperatureC: Int,
    val oilDegradationScorePercent: Int,
    val overallHealthScorePercent: Int,
    val wearSummary: String
)

data class InjectorCalibration(
    val cylinder: Int,
    val imaCode: String
)

enum class CodingCategory(val label: String) {
    COMFORT("Konfor & Kilit"),
    INSTRUMENT("GÃ¶sterge & M/Alpina"),
    LIGHTING("AydÄ±nlatma"),
    MULTIMEDIA("iDrive & Video"),
    DRIVETRAIN("SÃ¼rÃ¼ÅŸ & Start-Stop")
}

data class CodingPreset(
    val id: String,
    val title: String,
    val description: String,
    val category: CodingCategory,
    val targetEcu: String,
    val targetAddress: Int,
    val cafdKey: String,
    val options: List<String>,
    val currentOptionIndex: Int,
    val isLockedBySecureCoding: Boolean = false
)

data class CafdParameter(
    val id: String,
    val ecuName: String,
    val ecuAddress: Int,
    val cafdFile: String,
    val section: String,
    val functionName: String,
    val byteOffset: Int,
    val bitMask: Int,
    val currentHex: String,
    val availableOptions: Map<String, String>,
    val selectedOptionLabel: String,
    val isLockedBySecureCoding: Boolean = false
)

data class CodingBackupSnapshot(
    val id: String,
    val timestamp: String,
    val ecuName: String,
    val ecuAddress: Int,
    val cafdFile: String,
    val summary: String,
    val previousValues: Map<String, Int>,
    val cafdByteSnapshot: Map<Int, String> = emptyMap()
)

data class HvCellVoltage(
    val cellIndex: Int,
    val voltageMv: Int
)

data class HvBatteryHealth(
    val stateOfChargePercent: Double,
    val stateOfHealthPercent: Double,
    val grossCapacityKwh: Double,
    val netAvailableCapacityKwh: Double,
    val maxCellVoltageMv: Int,
    val minCellVoltageMv: Int,
    val cellDeltaMv: Int,
    val avgCellVoltageMv: Int,
    val cellCount: Int,
    val cellVoltages: List<HvCellVoltage>,
    val minModuleTempC: Double,
    val maxModuleTempC: Double,
    val avgModuleTempC: Double,
    val insulationResistanceKOhm: Int,
    val contactorClosed: Boolean,
    val healthAssessment: String
)

data class AdasCalibrationStatus(
    val kafasStatus: String,
    val kafasProgressPercent: Int,
    val accYawOffsetMrad: Double,
    val accPitchOffsetMrad: Double,
    val isAccWithinTolerance: Boolean
)

data class ShortCircuitChannel(
    val id: String,
    val channelName: String,
    val ecuName: String,
    val ecuAddress: Int,
    val channelIndex: Int,
    val faultCounter: Int,
    val isLocked: Boolean
)

enum class ExhaustFlapMode(val optionByte: Byte) {
    OEM_AUTO(0x00),
    FORCE_OPEN(0x01),
    FORCE_CLOSED(0x02)
}

data class SoundTuningState(
    val exhaustFlapMode: ExhaustFlapMode = ExhaustFlapMode.OEM_AUTO,
    val asdEnabled: Boolean = true,
    val asdSupported: Boolean = true,
    val asdVolumePercent: Int = 100
)

enum class EpbServiceState {
    NORMAL,
    SERVICE_MODE_OPEN
}
