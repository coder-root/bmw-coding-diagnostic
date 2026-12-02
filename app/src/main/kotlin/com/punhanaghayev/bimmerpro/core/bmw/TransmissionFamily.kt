package com.punhanaghayev.bimmerpro.core.bmw

import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage

enum class TransmissionFamily(
    val shortTag: String,
    val displayTitle: String
) {
    ZF_8HP("ZF8HP", "ZF 8HP45 / 50 / 70 / 75 / 76"),
    ZF_8HP_HYBRID("ZF8HP Hybrid", "ZF 8HP PHEV (K0 E-Motor)"),
    ZF_6HP("ZF6HP", "ZF 6HP19 / 21 / 26 / 28"),
    GM_6L45("GM 6L45", "GM 6L45R 6-Speed Automatic"),
    M_DCT_DKG("M-DCT DKG", "Getrag 7DCI600 Dual-Clutch (DKG)"),
    AISIN_8AT("Aisin 8AT", "Aisin 6/8-Speed Transverse (UKL)"),
    GETRAG_7DCT300("Getrag 7DCT", "Getrag 7DCT300 Dual-Clutch");

    fun adaptationGuideSteps(lang: AppLanguage): List<String> = when (this) {
        ZF_6HP, ZF_8HP, ZF_8HP_HYBRID -> when (lang) {
            AppLanguage.TR -> listOf(
                "1. ATF yağ sıcaklığını 40°C–75°C aralığına getirin.",
                "2. Düz yolda 1→6. vites arası %20–30 gazla 15 sn sabit sürün.",
                "3. Gazı bırakıp frene basmadan 6→1. vitese kendi kendine düşmesini bekleyin.",
                "4. P/N bekleyip adaptasyonun kaydedilmesi için kontağı 30 sn kapatın."
            )
            AppLanguage.AZ -> listOf(
                "1. ATF yağ temperaturunu 40°C–75°C aralığına gətirin.",
                "2. Düz yolda 1→6 pillə arası 20–30% qazla 15 san sabit sürün.",
                "3. Qazı buraxıb əyləcə basmadan 6→1 pilləyə düşməsini gözləyin.",
                "4. P/N rejimində gözləyib adaptasiyanın yazılması üçün alışmanı 30 san söndürün."
            )
            AppLanguage.DE -> listOf(
                "1. ATF-Öltemperatur auf 40°C–75°C bringen.",
                "2. Auf ebener Strecke Gang 1→6 mit 20–30% Gas je 15s halten.",
                "3. Ohne Bremsen ausrollen lassen (6→1 Rückschaltung).",
                "4. In P/N Zündung für 30s ausschalten, um Werte zu speichern."
            )
            AppLanguage.RU -> listOf(
                "1. Прогрейте масло ATF до 40°C–75°C.",
                "2. На ровной дороге проедьте на передачах 1→6 при 20–30% газа по 15с.",
                "3. Отпустите газ и дайте КПП самой переключиться 6→1 без торможения.",
                "4. В P/N выключите зажигание на 30с для сохранения адаптаций."
            )
            AppLanguage.EN -> listOf(
                "1. Warm ATF oil temperature to 40°C–75°C.",
                "2. On a flat road, hold gears 1→6 at 20–30% throttle for 15s.",
                "3. Coast down from 6→1 without braking to learn downshift points.",
                "4. Park in P/N and switch ignition off for 30s to store adaptations."
            )
        }
        M_DCT_DKG, GETRAG_7DCT300 -> when (lang) {
            AppLanguage.TR -> listOf(
                "1. Motor rölantide, şanzıman yağı 35°C–80°C arasında olmalı.",
                "2. Kavrama Öpüşme Noktası (Kiss Point) öğrenme rutinini çalıştırın.",
                "3. Vites Çatalı (Shift Fork) senkronizasyon taramasını tamamlayın.",
                "4. Mekatronik hat basınç testinde K1/K2 sızdırmazlığını doğrulayın."
            )
            AppLanguage.AZ -> listOf(
                "1. Mühərrik rölantidə, yağ temperaturu 35°C–80°C olmalıdır.",
                "2. Mufta Öpüşmə Nöqtəsi (Kiss Point) öyrənmə rutinini işə salın.",
                "3. Ötürücü Çəngəl (Shift Fork) kalibrasiyasını tamamlayın.",
                "4. Mexatronik xətt təzyiq testində K1/K2 kipliyini yoxlayın."
            )
            AppLanguage.DE -> listOf(
                "1. Leerlauf, Getriebeöltemperatur zwischen 35°C–80°C.",
                "2. Kupplungsschleifpunkt (Kiss Point) Anlernroutine starten.",
                "3. Schaltgabel-Kalibrierung (Shift Fork) durchführen.",
                "4. Mechatronik-Systemdrucktest für K1/K2 bestätigen."
            )
            AppLanguage.RU -> listOf(
                "1. Двигатель на ХХ, температура масла 35°C–80°C.",
                "2. Запустите обучение точки схватывания сцепления (Kiss Point).",
                "3. Выполните калибровку вилок переключения (Shift Fork).",
                "4. Проверьте давление мехатроника для K1/K2."
            )
            AppLanguage.EN -> listOf(
                "1. Engine idling, gearbox oil between 35°C–80°C.",
                "2. Run Clutch Kiss Point (Biting-Point) learn routine.",
                "3. Execute Gear Shift Fork synchronization calibration.",
                "4. Verify K1/K2 mechatronic line pressure test."
            )
        }
        GM_6L45, AISIN_8AT -> when (lang) {
            AppLanguage.TR -> listOf(
                "1. Yağ sıcaklığı 50°C üzerindeyken adaptasyon sıfırlamayı çalıştırın.",
                "2. N→D ve N→R geçişlerinde 3'er saniye bekleyerek kavrama dolumu yaptırın.",
                "3. Hafif gazda tüm ileri viteslere bir kez geçip durun."
            )
            AppLanguage.AZ -> listOf(
                "1. Yağ temperaturu 50°C üzərində olduqda adaptasiyanı sıfırlayın.",
                "2. N→D və N→R keçidlərində 3 saniyə gözləyərək doldurmanı tamamlayın.",
                "3. Yüngül qazla bütün pillələrdən bir dəfə keçin."
            )
            AppLanguage.DE -> listOf(
                "1. Bei Öltemperatur > 50°C Adaption zurücksetzen.",
                "2. N→D und N→R je 3 Sekunden halten.",
                "3. Mit wenig Gas einmal alle Vorwärtsgänge durchschalten."
            )
            AppLanguage.RU -> listOf(
                "1. Сбросьте адаптации при температуре масла > 50°C.",
                "2. Удерживайте N→D и N→R по 3 секунды.",
                "3. Плавно пройдите все передние передачи."
            )
            AppLanguage.EN -> listOf(
                "1. Reset adaptations with ATF temperature above 50°C.",
                "2. Hold N→D and N→R for 3 seconds each to fill clutches.",
                "3. Drive gently through all forward gears once."
            )
        }
    }

    companion object {
        fun detect(
            chassis: BmwChassis,
            modelDisplayName: String,
            engineCode: String,
            egsSw: String? = null,
            egsVariant: String? = null
        ): TransmissionFamily {
            val m = "${modelDisplayName} ${engineCode} ${egsSw.orEmpty()} ${egsVariant.orEmpty()}".uppercase()
            return when {
                m.contains("DKG") || m.contains("DCT") || m.contains("7DCI600") ||
                    ((m.contains("M3") || m.contains("M4") || m.contains("M5") || m.contains("M6")) && chassis.family != SeriesFamily.G_SERIES) -> M_DCT_DKG
                m.contains("7DCT300") -> GETRAG_7DCT300
                m.contains("AISIN") || chassis.code.contains("F48") || chassis.code.contains("F45") || chassis.code.contains("U11") || m.contains("X1") -> AISIN_8AT
                m.contains("GM6") || m.contains("6L45") -> GM_6L45
                chassis.family == SeriesFamily.E_SERIES -> ZF_6HP
                m.contains("330E") || m.contains("530E") || m.contains("745E") || m.contains("PHEV") || m.contains("HYBRID") -> ZF_8HP_HYBRID
                else -> ZF_8HP
            }
        }
    }
}
