package com.punhanaghayev.bimmerpro.core.bmw

import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage

enum class SensorCategory {
    AIR_BOOST,
    FUEL_INJECTION,
    IGNITION_TIMING,
    EXHAUST_EMISSIONS,
    COOLING_OIL,
    CHASSIS_BODY
}

enum class SensorIconType {
    PRESSURE_TMAP,
    SOLENOID_VANOS,
    HALL_CAM_CRANK,
    OXYGEN_LAMBDA,
    TEMPERATURE_NTC,
    WHEEL_SPEED_ABS,
    BATTERY_IBS
}

data class BmwSensorSpec(
    val id: String,
    val nameEn: String,
    val nameTr: String,
    val nameAz: String,
    val nameDe: String,
    val nameRu: String,
    val category: SensorCategory,
    val iconType: SensorIconType,
    val oemPartNumber: String,
    val locationEn: String,
    val locationTr: String,
    val locationAz: String,
    val locationDe: String,
    val locationRu: String,
    val pinout: String,
    val normalRange: String,
    val livePidId: String? = null,
    val mapX: Float,
    val mapY: Float,
    val dieselOnly: Boolean = false,
    val petrolOnly: Boolean = false
) {
    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> nameEn
        AppLanguage.TR -> nameTr
        AppLanguage.AZ -> nameAz
        AppLanguage.DE -> nameDe
        AppLanguage.RU -> nameRu
    }

    fun localizedLocation(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> locationEn
        AppLanguage.TR -> locationTr
        AppLanguage.AZ -> locationAz
        AppLanguage.DE -> locationDe
        AppLanguage.RU -> locationRu
    }
}

/**
 * Engine- and chassis-specific BMW Sensor Location, OEM Part Number, Pinout & Live PID Catalog.
 */
object BmwSensorCatalog {

    fun sensorsFor(profile: VehicleProfile): List<BmwSensorSpec> {
        val eng = "${profile.engineCode} ${profile.modelDisplayName}".uppercase()
        val isDiesel = eng.contains("N47") || eng.contains("B47") || eng.contains("N57") ||
            eng.contains("B57") || eng.contains("M47") || eng.contains("M57") || eng.contains("DIESEL") ||
            Regex("\\b[1-8][0-9]{2}D\\b").containsMatchIn(eng)
        val isBSeries = eng.contains("B48") || eng.contains("B58") || eng.contains("B47") || eng.contains("B57") || eng.contains("S58")
        val isN55 = eng.contains("N55") || eng.contains("S55")

        val all = listOf(
            BmwSensorSpec(
                id = "tmap_chargepipe",
                nameEn = "Chargepipe Boost Pressure Sensor (TMAP)",
                nameTr = "Chargepipe Turbo Basınç Sensörü (TMAP)",
                nameAz = "Chargepipe Turbo Təzyiq Sensoru (TMAP)",
                nameDe = "Ladedrucksensor (TMAP am Ladeluftrohr)",
                nameRu = "Датчик давления наддува (TMAP)",
                category = SensorCategory.AIR_BOOST,
                iconType = SensorIconType.PRESSURE_TMAP,
                oemPartNumber = when {
                    isBSeries -> "13628644432"
                    isDiesel -> "13628570118"
                    else -> "13627599042"
                },
                locationEn = "Front-left of engine bay, mounted on intercooler-to-throttle chargepipe",
                locationTr = "Motor ön sol tarafında, intercooler-gaz kelebeği arası chargepipe borusu üzeri",
                locationAz = "Mühərrikin ön sol tərəfində, interkuler-drossel arası chargepipe borusu üzərində",
                locationDe = "Vorne links im Motorraum auf dem Ladeluftrohr vor der Drosselklappe",
                locationRu = "Спереди слева в моторном отсеке, на патрубке наддува перед дросселем",
                pinout = "Pin 1: 5V Supply | Pin 2: GND | Pin 3: Temp (NTC) | Pin 4: Boost Signal (0.5–4.5V)",
                normalRange = "KOEO: ~1.00 bar abs (~0.00 bar rel) | Idle: -0.6..0.1 bar",
                livePidId = "boost",
                mapX = 0.34f,
                mapY = 0.16f
            ),
            BmwSensorSpec(
                id = "map_manifold",
                nameEn = "Intake Manifold MAP Sensor",
                nameTr = "Emme Manifoldu Basınç Sensörü (MAP)",
                nameAz = "Giriş Kollektoru Təzyiq Sensoru (MAP)",
                nameDe = "Saugrohrdrucksensor (MAP)",
                nameRu = "Датчик давления во впускном коллекторе (MAP)",
                category = SensorCategory.AIR_BOOST,
                iconType = SensorIconType.PRESSURE_TMAP,
                oemPartNumber = if (isBSeries) "13628644433" else "13627599906",
                locationEn = "Top-center of intake manifold plenum under acoustic engine cover",
                locationTr = "Motor akustik kapağı altında, emme manifoldu üst orta kısmı",
                locationAz = "Mühərrik qapağı altında, giriş kollektorunun üst orta hissəsi",
                locationDe = "Oben mittig auf dem Saugrohr unter der Motorabdeckung",
                locationRu = "Сверху по центру впускного коллектора под крышкой ДВС",
                pinout = "Pin 1: GND | Pin 2: NTC | Pin 3: 5V | Pin 4: MAP Out",
                normalRange = "Idle: 0.30–0.45 bar abs (1.1–1.6V)",
                livePidId = "iat",
                mapX = 0.44f,
                mapY = 0.20f
            ),
            BmwSensorSpec(
                id = "maf_airbox",
                nameEn = "Mass Air Flow Sensor (HFM / MAF)",
                nameTr = "Hava Akış Metre Sensörü (MAF / HFM)",
                nameAz = "Hava Kütləsi Sensoru (MAF / HFM)",
                nameDe = "Luftmassenmesser (HFM)",
                nameRu = "Датчик массового расхода воздуха (ДМРВ / HFM)",
                category = SensorCategory.AIR_BOOST,
                iconType = SensorIconType.PRESSURE_TMAP,
                oemPartNumber = when {
                    isDiesel -> "13628570107"
                    isBSeries -> "13628605565"
                    else -> "13627602038"
                },
                locationEn = "Air filter box outlet duct, right side of engine bay",
                locationTr = "Hava filtresi kutusu çıkış boğazında, motor bölmesi sağ taraf",
                locationAz = "Hava filtri qutusunun çıxış borusunda, sağ tərəfdə",
                locationDe = "Am Ausgang des Luftfilterkastens rechts im Motorraum",
                locationRu = "На выходе корпуса воздушного фильтра, справа в моторном отсеке",
                pinout = "Pin 1: 12V | Pin 2: GND | Pin 3: IAT | Pin 4: SENT/Freq Signal",
                normalRange = "Idle: 2.5–4.5 g/s (Petrol) / 8–14 g/s (Diesel)",
                livePidId = "load",
                mapX = 0.68f,
                mapY = 0.14f
            ),
            BmwSensorSpec(
                id = "vanos_intake",
                nameEn = "VANOS Intake Camshaft Solenoid",
                nameTr = "VANOS Emme Eksantrik Selenoid Valfi",
                nameAz = "VANOS Giriş Paylayıcı Val Solenoidi",
                nameDe = "VANOS Einlass-Magnetventil",
                nameRu = "Электромагнитный клапан VANOS (впуск)",
                category = SensorCategory.IGNITION_TIMING,
                iconType = SensorIconType.SOLENOID_VANOS,
                oemPartNumber = if (isBSeries) "11368617692" else "11367585425",
                locationEn = "Front cylinder head cover, intake (left) side",
                locationTr = "Silindir kapağı ön yüzünde, emme (sol) tarafı",
                locationAz = "Silindr başlığının ön hissəsində, giriş (sol) tərəf",
                locationDe = "Stirnseitig am Zylinderkopf, Einlassseite",
                locationRu = "Спереди ГБЦ, сторона впуска",
                pinout = "Pin 1: 12V Switched (KL87) | Pin 2: DME PWM Ground",
                normalRange = "Coil: 8–12 Ω @ 20°C | Idle phase: ~14°CA",
                livePidId = "vanos_in",
                mapX = 0.42f,
                mapY = 0.12f,
                petrolOnly = true
            ),
            BmwSensorSpec(
                id = "cam_pos_intake",
                nameEn = "Intake Camshaft Position Sensor",
                nameTr = "Emme Eksantrik Mil Konum Sensörü",
                nameAz = "Giriş Paylayıcı Val Mövqe Sensoru",
                nameDe = "Nockenwellensensor Einlass",
                nameRu = "Датчик положения распредвала (впуск)",
                category = SensorCategory.IGNITION_TIMING,
                iconType = SensorIconType.HALL_CAM_CRANK,
                oemPartNumber = if (isBSeries) "13628650544" else "13627525014",
                locationEn = "Top-front of valve cover, intake camshaft gear",
                locationTr = "Külbütör kapağı ön üstünde, emme eksantrik dişlisi hizası",
                locationAz = "Klapan qapağının ön üst hissəsində",
                locationDe = "Oben vorne am Ventildeckel, Einlassnockenwelle",
                locationRu = "Сверху спереди клапанной крышки (впуск)",
                pinout = "Pin 1: 5V | Pin 2: GND | Pin 3: Hall Pulse (0–5V)",
                normalRange = "Cranking/Idle: Clean 0–5V square wave",
                livePidId = "rpm",
                mapX = 0.46f,
                mapY = 0.14f
            ),
            BmwSensorSpec(
                id = "crank_sensor",
                nameEn = "Crankshaft Position Sensor (CKP)",
                nameTr = "Krank Mili Devir / Konum Sensörü",
                nameAz = "Dirsəkli Val Dövr / Mövqe Sensoru",
                nameDe = "Kurbelwellensensor (KWS)",
                nameRu = "Датчик положения коленвала (ДПКВ)",
                category = SensorCategory.IGNITION_TIMING,
                iconType = SensorIconType.HALL_CAM_CRANK,
                oemPartNumber = if (isDiesel) "13628570123" else "13627595860",
                locationEn = "Lower rear-left of engine block near flywheel bellhousing",
                locationTr = "Motor bloğu alt arka sol tarafında, volan muhafazası yanı",
                locationAz = "Mühərrik blokunun alt arxa hissəsində, maxovik yaxınlığı",
                locationDe = "Unten hinten am Motorblock nahe Schwungrad",
                locationRu = "Снизу сзади блока цилиндров у маховика",
                pinout = "Pin 1: 5V/12V | Pin 2: GND | Pin 3: Hall Signal",
                normalRange = "Idle: 650–850 rpm",
                livePidId = "rpm",
                mapX = 0.50f,
                mapY = 0.25f
            ),
            BmwSensorSpec(
                id = "hpfp_rail_sensor",
                nameEn = "High-Pressure Fuel Rail Sensor",
                nameTr = "Yüksek Basınç Yakıt Rail Sensörü",
                nameAz = "Yüksək Təzyiqli Yanacaq Rail Sensoru",
                nameDe = "Kraftstoff-Raildrucksensor",
                nameRu = "Датчик давления в топливной рампе",
                category = SensorCategory.FUEL_INJECTION,
                iconType = SensorIconType.PRESSURE_TMAP,
                oemPartNumber = when {
                    isDiesel -> "13538577623"
                    isBSeries -> "13538643665"
                    else -> "13537620946"
                },
                locationEn = "Rear end of the high-pressure fuel rail under intake manifold",
                locationTr = "Emme manifoldu altında yüksek basınç yakıt kütüğünün arka ucu",
                locationAz = "Giriş kollektoru altında yanacaq rampasının arxa ucu",
                locationDe = "Hinten am Hochdruck-Kraftstoffverteilerrohr",
                locationRu = "На заднем торце топливной рампы под впуском",
                pinout = "Pin 1: GND | Pin 2: Signal (0.5–4.5V) | Pin 3: 5V",
                normalRange = "Idle: 120–200 bar (Petrol) / 280–360 bar (Diesel)",
                livePidId = "hpfp_actual",
                mapX = 0.48f,
                mapY = 0.22f
            ),
            BmwSensorSpec(
                id = "lambda_precat",
                nameEn = "Pre-Cat Oxygen / Lambda Sensor (Bank 1)",
                nameTr = "Katalizör Öncesi Geniş Bant Lambda Sensörü",
                nameAz = "Katalizator Öncəsi Lambda Sensoru (Bank 1)",
                nameDe = "Regelsonde vor Katalysator (Bank 1)",
                nameRu = "Широкополосный датчик кислорода (до катализатора)",
                category = SensorCategory.EXHAUST_EMISSIONS,
                iconType = SensorIconType.OXYGEN_LAMBDA,
                oemPartNumber = if (isN55) "11787589121" else "11787596907",
                locationEn = "Turbocharger downpipe upper bung, right side of engine bay",
                locationTr = "Turbo çıkış borusu (downpipe) üst boğazında, sağ taraf",
                locationAz = "Turbo çıxış borusunun (downpipe) üst hissəsində",
                locationDe = "Oben im Turbolader-Abgasrohr (Downpipe)",
                locationRu = "В верхней части приемной трубы (даунпайпа) турбины",
                pinout = "6-Pin Bosch LSU 4.9 (Heater + Pump/Nernst Cell)",
                normalRange = "Stoich: 0.98–1.02 λ (AFR 14.4–14.9)",
                livePidId = "lambda_afr",
                mapX = 0.62f,
                mapY = 0.23f
            ),
            BmwSensorSpec(
                id = "dpf_diff_pressure",
                nameEn = "DPF Differential Pressure Sensor",
                nameTr = "DPF Fark Basınç Sensörü",
                nameAz = "DPF Diferensial Təzyiq Sensoru",
                nameDe = "DPF Differenzdrucksensor",
                nameRu = "Датчик дифференциального давления DPF",
                category = SensorCategory.EXHAUST_EMISSIONS,
                iconType = SensorIconType.PRESSURE_TMAP,
                oemPartNumber = "13628570221",
                locationEn = "Right strut tower / firewall bracket with 2 rubber hoses to DPF",
                locationTr = "Sağ amortisör kulesi / göğüs duvarı braketi üzeri (2 hortumlu)",
                locationAz = "Sağ amortizator qülləsi yaxınlığında (2 şlanqlı)",
                locationDe = "Rechts an der Spritzwand / Federbeindom (2 Schläuche)",
                locationRu = "На правом стакане / перегородке моторного отсека (2 шланга)",
                pinout = "Pin 1: 5V | Pin 2: GND | Pin 3: Signal (0.5–4.5V)",
                normalRange = "Idle: 5–25 mbar | Full Load: < 180 mbar",
                livePidId = "dpf_diff",
                mapX = 0.72f,
                mapY = 0.26f,
                dieselOnly = true
            ),
            BmwSensorSpec(
                id = "coolant_temp_ect",
                nameEn = "Engine Coolant Temperature Sensor (ECT)",
                nameTr = "Motor Soğutma Suyu Sıcaklık Sensörü (ECT)",
                nameAz = "Soyutma Mayesi Temperatur Sensoru (ECT)",
                nameDe = "Kühlmitteltemperatursensor (ECT)",
                nameRu = "Датчик температуры охлаждающей жидкости (ДТОЖ)",
                category = SensorCategory.COOLING_OIL,
                iconType = SensorIconType.TEMPERATURE_NTC,
                oemPartNumber = "13621433077",
                locationEn = "Cylinder head rear coolant flange / thermostat housing",
                locationTr = "Silindir kapağı arka su flanşı / termostat gövdesi üzeri",
                locationAz = "Silindr başlığının arxa su flansı / termostat korpusu",
                locationDe = "Hinten am Zylinderkopf-Kühlmittelflansch",
                locationRu = "На заднем фланце ГБЦ / корпусе термостата",
                pinout = "2-Pin NTC Thermistor (DME Signal + GND)",
                normalRange = "Warm Engine: 88–105°C (200–350 Ω)",
                livePidId = "coolant",
                mapX = 0.54f,
                mapY = 0.24f
            ),
            BmwSensorSpec(
                id = "ibs_battery",
                nameEn = "Intelligent Battery Sensor (IBS)",
                nameTr = "Akıllı Akü Sensörü (IBS)",
                nameAz = "Ağıllı Akkumulyator Sensoru (IBS)",
                nameDe = "Intelligenter Batteriesensor (IBS)",
                nameRu = "Интеллектуальный датчик АКБ (IBS)",
                category = SensorCategory.CHASSIS_BODY,
                iconType = SensorIconType.BATTERY_IBS,
                oemPartNumber = "61219322900",
                locationEn = "Trunk battery negative (-) terminal post",
                locationTr = "Bagaj bölmesi akü eksi (-) kutup başı üzerinde",
                locationAz = "Baqajda akkumulyatorun mənfi (-) qütbündə",
                locationDe = "Am Minuspol der Batterie im Kofferraum",
                locationRu = "На минусовой клемме АКБ в багажнике",
                pinout = "2-Pin LIN/BSD Bus + Terminal Clamp",
                normalRange = "KOEO: 12.2–12.7V | Charging: 13.8–14.8V",
                livePidId = "batt",
                mapX = 0.66f,
                mapY = 0.84f
            ),
            BmwSensorSpec(
                id = "abs_wheel_fl",
                nameEn = "Front-Left ABS / DSC Wheel Speed Sensor",
                nameTr = "Sol Ön Tekerlek Hız Sensörü (ABS / DSC)",
                nameAz = "Sol Ön Təkər Sürət Sensoru (ABS / DSC)",
                nameDe = "Raddrehzahlsensor Vorne Links (ABS / DSC)",
                nameRu = "Датчик скорости колеса (передний левый ABS)",
                category = SensorCategory.CHASSIS_BODY,
                iconType = SensorIconType.WHEEL_SPEED_ABS,
                oemPartNumber = "34526869320",
                locationEn = "Front-left steering knuckle behind brake rotor",
                locationTr = "Sol ön taşıyıcı / fren diski arkası porya yuvası",
                locationAz = "Sol ön təkər stupitsası / əyləc diskinin arxası",
                locationDe = "Radträger vorne links hinter der Bremsscheibe",
                locationRu = "В поворотном кулаке спереди слева за тормозным диском",
                pinout = "2-Pin Active Hall Current Loop (7mA / 14mA)",
                normalRange = "Stationary: 0 km/h | Matches vehicle speed",
                livePidId = "speed",
                mapX = 0.22f,
                mapY = 0.22f
            )
        )

        return all.filter { s ->
            (!s.dieselOnly || isDiesel) && (!s.petrolOnly || !isDiesel)
        }
    }

    fun matchSensorForDtc(dtc: DtcFault, profile: VehicleProfile): BmwSensorSpec? {
        val text = "${dtc.code} ${dtc.title} ${dtc.technicalDetail}".uppercase()
        val list = sensorsFor(profile)
        return when {
            text.contains("BOOST") || text.contains("CHARGE") || text.contains("TMAP") || text.contains("28A0") || text.contains("120308") ->
                list.firstOrNull { it.id == "tmap_chargepipe" }
            text.contains("VANOS") || text.contains("2A82") || text.contains("130104") ->
                list.firstOrNull { it.id == "vanos_intake" }
            text.contains("CAM") || text.contains("EKSANTRİK") ->
                list.firstOrNull { it.id == "cam_pos_intake" }
            text.contains("CRANK") || text.contains("KRANK") ->
                list.firstOrNull { it.id == "crank_sensor" }
            text.contains("RAIL") || text.contains("HPFP") || text.contains("FUEL") || text.contains("YAKIT") ->
                list.firstOrNull { it.id == "hpfp_rail_sensor" }
            text.contains("LAMBDA") || text.contains("O2") || text.contains("OXYGEN") ->
                list.firstOrNull { it.id == "lambda_precat" }
            text.contains("DPF") || text.contains("SOOT") || text.contains("KURUM") ->
                list.firstOrNull { it.id == "dpf_diff_pressure" }
            text.contains("COOLANT") || text.contains("SOĞUTMA") ->
                list.firstOrNull { it.id == "coolant_temp_ect" }
            text.contains("IBS") || text.contains("BATTERY") || text.contains("AKÜ") ->
                list.firstOrNull { it.id == "ibs_battery" }
            text.contains("ABS") || text.contains("DSC") || text.contains("WHEEL") || text.contains("TEKERLEK") ->
                list.firstOrNull { it.id == "abs_wheel_fl" }
            text.contains("MAF") || text.contains("HFM") || text.contains("AIR MASS") ->
                list.firstOrNull { it.id == "maf_airbox" }
            else -> null
        }
    }
}
