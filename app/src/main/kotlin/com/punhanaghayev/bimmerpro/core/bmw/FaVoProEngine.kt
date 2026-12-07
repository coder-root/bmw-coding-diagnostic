package com.punhanaghayev.bimmerpro.core.bmw

import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage

enum class RetrofitCompatibilityLevel { COMPATIBLE, MISSING_FSC, HARDWARE_REQUIRED }

data class RetrofitCheckResult(
    val voCode: String,
    val level: RetrofitCompatibilityLevel,
    val detectedHeadUnit: String,
    val headline: String,
    val detail: String,
    val affectedEcus: List<String>,
    val hardwareRequirements: List<String>
)

data class FaFactoryDiff(
    val addedCodes: List<String>,
    val removedCodes: List<String>
)

/**
 * E-Sys / BimmerUtility grade FA/VO engine:
 * - Standard BMW FA.xml export & import
 * - Factory FA vs Current FA diff (+ Added / - Removed)
 * - Automatic CarPlay (6CP), Android Auto (8A2), SLI (8TH), 6WB, 5AT hardware & FSC Pre-Check
 */
object FaVoProEngine {

    fun exportFaXml(profile: VehicleProfile): String {
        val cleanCodes = profile.faOptions
            .map { BmwFaOptionDictionary.normalizeCode(it.code) }
            .filter { it.length == 3 && it != "LIV" }
            .distinct()
        return buildString {
            appendLine("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            appendLine("""<faList xmlns="http://bmw.com/2005/psdz.data.fa">""")
            appendLine("""  <fa id="1" name="BMW_Expert_PRO_${profile.chassis.code}">""")
            appendLine("""    <header createdBy="BMW Expert PRO" vinLong="${profile.vin}" />""")
            appendLine("""    <standardFA typeKey="${profile.typeCode}" paintCode="${profile.paintCode.take(4).trim()}" upholsteryCode="${profile.upholsteryCode.take(4).trim()}" timeCriteria="${profile.productionYear}">""")
            appendLine("""      <eCodes>""")
            cleanCodes.forEach { code ->
                appendLine("""        <eCode>$code</eCode>""")
            }
            appendLine("""      </eCodes>""")
            appendLine("""    </standardFA>""")
            appendLine("""  </fa>""")
            appendLine("""</faList>""")
        }
    }

    fun parseFaXmlCodes(xmlContent: String): List<String> {
        val matches = Regex("""<eCode>\s*S?([0-9A-Za-z]{3})\s*</eCode>""", RegexOption.IGNORE_CASE)
            .findAll(xmlContent)
            .map { it.groupValues[1].uppercase() }
            .distinct()
            .toList()
        if (matches.isNotEmpty()) return matches
        return Regex("""\bS?([1-9][0-9A-Z]{2})\b""")
            .findAll(xmlContent.uppercase())
            .map { it.groupValues[1] }
            .distinct()
            .filter { BmwFaOptionDictionary.lookup(it, AppLanguage.EN) != null }
            .toList()
    }

    fun computeFactoryDiff(factoryCodes: List<String>, currentCodes: List<String>): FaFactoryDiff {
        val factorySet = factoryCodes.map { BmwFaOptionDictionary.normalizeCode(it) }.filter { it.length == 3 }.toSet()
        val currentSet = currentCodes.map { BmwFaOptionDictionary.normalizeCode(it) }.filter { it.length == 3 }.toSet()
        return FaFactoryDiff(
            addedCodes = (currentSet - factorySet).sorted(),
            removedCodes = (factorySet - currentSet).sorted()
        )
    }

    fun detectHeadUnitType(profile: VehicleProfile, ecus: List<EcuModule>): String {
        val hu = ecus.firstOrNull { it.address == EcuAddress.HU_MEDIA }
        val huText = "${hu?.shortName.orEmpty()} ${hu?.fullName.orEmpty()} ${profile.chassis.code}".uppercase()
        return when {
            huText.contains("MGU") || profile.chassis.family == SeriesFamily.G_SERIES || profile.chassis.family == SeriesFamily.I_SERIES ->
                "HU_MGU (iDrive 7/8/9)"
            huText.contains("EVO") || (profile.chassis.family == SeriesFamily.F_SERIES && profile.productionYear >= 2017) ->
                "NBT_EVO (iDrive 5/6)"
            huText.contains("NBT") || profile.chassis.family == SeriesFamily.F_SERIES ->
                "HU_NBT (iDrive 4)"
            else -> "CIC / CCC (E-Series)"
        }
    }

    fun evaluateRetrofitCompatibility(
        rawCode: String,
        profile: VehicleProfile,
        ecus: List<EcuModule>,
        fscCertificates: List<FscCertificateEntry>,
        language: AppLanguage
    ): RetrofitCheckResult {
        val code = BmwFaOptionDictionary.normalizeCode(rawCode)
        val huType = detectHeadUnitType(profile, ecus)
        val isMgu = huType.startsWith("HU_MGU")
        val isEvo = huType.startsWith("NBT_EVO")
        val carplayFscAccepted = fscCertificates.any {
            (it.appIdHex.contains("0143", true) || it.title.contains("CarPlay", true)) &&
                it.status == FscCertificateStatus.ACCEPTED
        }
        val sliFscAccepted = fscCertificates.any {
            (it.appIdHex.contains("007E", true) || it.title.contains("Speed Limit", true)) &&
                it.status == FscCertificateStatus.ACCEPTED
        }

        return when (code) {
            "6CP" -> when {
                !isMgu && !isEvo -> RetrofitCheckResult(
                    voCode = "S6CP",
                    level = RetrofitCompatibilityLevel.HARDWARE_REQUIRED,
                    detectedHeadUnit = huType,
                    headline = when (language) {
                        AppLanguage.EN, AppLanguage.DE -> "Hardware Incompatible ($huType)"
                        AppLanguage.AZ -> "Avadanlıq Uyğun Deyil ($huType)"
                        AppLanguage.RU -> "Несовместимое ГУ ($huType)"
                        AppLanguage.TR -> "Donanım Uyumsuz ($huType)"
                    },
                    detail = when (language) {
                        AppLanguage.EN, AppLanguage.DE -> "Native Apple CarPlay requires NBT EVO (ID5/6) or HU_MGU (ID7+) + Wi-Fi antenna. $huType requires NBT EVO retrofit or MMI box."
                        AppLanguage.AZ -> "Orijinal Apple CarPlay üçün NBT EVO (ID5/6) və ya HU_MGU (ID7+) + Wi-Fi antenası lazımdır. $huType üçün MMI və ya NBT EVO lazımdır."
                        AppLanguage.RU -> "Штатный Apple CarPlay требует NBT EVO (ID5/6) или HU_MGU (ID7+) и Wi-Fi антенну. Для $huType нужен NBT EVO или MMI."
                        AppLanguage.TR -> "Orijinal Apple CarPlay için NBT EVO (ID5/6) veya HU_MGU (ID7+) + Wi-Fi anteni şarttır. $huType ünitesinde kodlama tek başına CarPlay açmaz (NBT EVO / MMI gerekir)."
                    },
                    affectedEcus = listOf("HU_NBT_EVO / HU_MGU"),
                    hardwareRequirements = listOf("NBT EVO (ID5/6) or HU_MGU", "OEM Wi-Fi Antenna (61119372321)", "OEM FSC 0x0143")
                )
                !carplayFscAccepted -> RetrofitCheckResult(
                    voCode = "S6CP",
                    level = RetrofitCompatibilityLevel.MISSING_FSC,
                    detectedHeadUnit = huType,
                    headline = when (language) {
                        AppLanguage.EN, AppLanguage.DE -> "Head Unit Compatible — Missing CarPlay FSC (0x0143)"
                        AppLanguage.AZ -> "Baş Qurğu Uyğundur — CarPlay FSC (0x0143) Çatışmır"
                        AppLanguage.RU -> "ГУ совместимо — нет FSC CarPlay (0x0143)"
                        AppLanguage.TR -> "Donanım Uyumlu — CarPlay FSC (0x0143) Eksik"
                    },
                    detail = when (language) {
                        AppLanguage.EN, AppLanguage.DE -> "$huType supports fullscreen CarPlay. Import OEM FSC 0x0143 via FSC Manager below, then code +6CP."
                        AppLanguage.AZ -> "$huType tam ekran CarPlay dəstəkləyir. Aşağıdan rəsmi FSC 0x0143 yükləyin, sonra +6CP kodlayın."
                        AppLanguage.RU -> "$huType поддерживает полноэкранный CarPlay. Загрузите OEM FSC 0x0143 ниже, затем кодируйте +6CP."
                        AppLanguage.TR -> "$huType tam ekran CarPlay destekler. Aşağıdaki FSC bölümünden resmi 0x0143 .fsc dosyasını yükleyip +6CP kodlayabilirsiniz."
                    },
                    affectedEcus = listOf("HU_NBT_EVO / HU_MGU"),
                    hardwareRequirements = listOf("OEM Wi-Fi Antenna", "OEM FSC 0x0143 (.fsc + .der)")
                )
                else -> RetrofitCheckResult(
                    voCode = "S6CP",
                    level = RetrofitCompatibilityLevel.COMPATIBLE,
                    detectedHeadUnit = huType,
                    headline = when (language) {
                        AppLanguage.EN, AppLanguage.DE -> "Ready — Hardware & FSC 0x0143 Verified!"
                        AppLanguage.AZ -> "Hazırdır — Avadanlıq və FSC 0x0143 Təsdiqləndi!"
                        AppLanguage.RU -> "Готово — ГУ и FSC 0x0143 подтверждены!"
                        AppLanguage.TR -> "Donanım & FSC 0x0143 Uyumlu — 1 Tıkla Aktif Edilebilir!"
                    },
                    detail = when (language) {
                        AppLanguage.EN, AppLanguage.DE -> "$huType and CarPlay FSC 0x0143 are active. Proceed to add +6CP and enable CARPLAY_FULLSCREEN."
                        AppLanguage.AZ -> "$huType və CarPlay FSC 0x0143 aktivdir. +6CP əlavə edib CARPLAY_FULLSCREEN aktivləşdirə bilərsiniz."
                        AppLanguage.RU -> "$huType и FSC 0x0143 активны. Можно добавлять +6CP и включать CARPLAY_FULLSCREEN."
                        AppLanguage.TR -> "$huType ve CarPlay FSC 0x0143 onaylı. +6CP ekleyip tam ekran CarPlay'i hemen aktif edebilirsiniz."
                    },
                    affectedEcus = listOf("HU_MGU / HU_NBT_EVO"),
                    hardwareRequirements = listOf("Wi-Fi Antenna (Installed)")
                )
            }

            "8A2" -> if (isMgu) {
                RetrofitCheckResult(
                    voCode = "S8A2",
                    level = RetrofitCompatibilityLevel.COMPATIBLE,
                    detectedHeadUnit = huType,
                    headline = when (language) {
                        AppLanguage.EN, AppLanguage.DE -> "Android Auto Compatible ($huType)"
                        AppLanguage.AZ -> "Android Auto Uyğundur ($huType)"
                        AppLanguage.RU -> "Android Auto совместим ($huType)"
                        AppLanguage.TR -> "Android Auto Uyumlu ($huType)"
                    },
                    detail = when (language) {
                        AppLanguage.EN, AppLanguage.DE -> "HU_MGU (iDrive 7+) supports native wireless Android Auto via VO +8A2 + FDL coding."
                        AppLanguage.AZ -> "HU_MGU (iDrive 7+) simsiz Android Auto-nu +8A2 VO kodlaşdırması ilə dəstəkləyir."
                        AppLanguage.RU -> "HU_MGU (iDrive 7+) поддерживает беспроводной Android Auto через VO +8A2."
                        AppLanguage.TR -> "HU_MGU (iDrive 7+) kablosuz Android Auto'yu VO +8A2 ile doğrudan destekler."
                    },
                    affectedEcus = listOf("HU_MGU", "BDC_BODY"),
                    hardwareRequirements = listOf("iDrive 7+ (Software 07/2020 or newer)")
                )
            } else {
                RetrofitCheckResult(
                    voCode = "S8A2",
                    level = RetrofitCompatibilityLevel.HARDWARE_REQUIRED,
                    detectedHeadUnit = huType,
                    headline = when (language) {
                        AppLanguage.EN, AppLanguage.DE -> "Requires iDrive 7+ (HU_MGU)"
                        AppLanguage.AZ -> "iDrive 7+ (HU_MGU) Tələb Olunur"
                        AppLanguage.RU -> "Требуется iDrive 7+ (HU_MGU)"
                        AppLanguage.TR -> "iDrive 7+ (HU_MGU) Donanımı Gerekir"
                    },
                    detail = when (language) {
                        AppLanguage.EN, AppLanguage.DE -> "Detected $huType. Native BMW Android Auto is only supported on HU_MGU (iDrive 7/8/9)."
                        AppLanguage.AZ -> "Aşkarlanan: $huType. Orijinal BMW Android Auto yalnız HU_MGU (iDrive 7/8/9) ünitələrində işləyir."
                        AppLanguage.RU -> "Обнаружено $huType. Штатный Android Auto поддерживается только на HU_MGU (iDrive 7/8/9)."
                        AppLanguage.TR -> "Algılanan ünite: $huType. Orijinal BMW Android Auto yalnızca HU_MGU (iDrive 7/8/9) ünitelerinde desteklenir."
                    },
                    affectedEcus = listOf("HU_MGU"),
                    hardwareRequirements = listOf("HU_MGU Head Unit (iDrive 7+)")
                )
            }

            "6WB" -> RetrofitCheckResult(
                voCode = "S6WB",
                level = RetrofitCompatibilityLevel.COMPATIBLE,
                detectedHeadUnit = huType,
                headline = when (language) {
                    AppLanguage.EN, AppLanguage.DE -> "6WB Digital Cluster Retrofit Checklist"
                    AppLanguage.AZ -> "6WB Rəqəmsal Panel Retrofit Siyahısı"
                    AppLanguage.RU -> "Чек-лист дооснащения 6WB"
                    AppLanguage.TR -> "6WB Hayalet Gösterge Retrofit Kontrol Listesi"
                },
                detail = when (language) {
                    AppLanguage.EN, AppLanguage.DE -> "VO-code KOMBI + HU_NBT/MGU + FEM/BDC after installing virginized 6WB cluster with MOST fiber optic bus."
                    AppLanguage.AZ -> "MOST fiber-optik xəttli sıfırlanmış 6WB panelini quraşdırdıqdan sonra KOMBI + HU + FEM/BDC kodlayın."
                    AppLanguage.RU -> "После установки обнуленной приборки 6WB с шиной MOST закодируйте KOMBI + HU + FEM/BDC."
                    AppLanguage.TR -> "Sıfırlanmış (virginized) 6WB kadran ve MOST fiber kablo montajı sonrası KOMBI + HU + FEM/BDC VO-kodlanmalıdır."
                },
                affectedEcus = listOf("KOMBI", "HU_NBT / HU_MGU", "CAS4 / FEM / BDC"),
                hardwareRequirements = listOf("6WB Digital Cluster (Virginized VIN/KM)", "MOST Fiber Optic Cable")
            )

            "5AT" -> RetrofitCheckResult(
                voCode = "S5AT",
                level = RetrofitCompatibilityLevel.HARDWARE_REQUIRED,
                detectedHeadUnit = huType,
                headline = when (language) {
                    AppLanguage.EN, AppLanguage.DE -> "5AT Driving Assistant Plus Dependencies"
                    AppLanguage.AZ -> "5AT Driving Assistant Plus Tələbləri"
                    AppLanguage.RU -> "Требования дооснащения 5AT"
                    AppLanguage.TR -> "5AT Driving Assistant Plus Bağımlılıkları"
                },
                detail = when (language) {
                    AppLanguage.EN, AppLanguage.DE -> "Requires KAFAS2/3 windshield camera, FRR front radar sensor, ACC steering switches, and VO-coding 5 ECUs."
                    AppLanguage.AZ -> "KAFAS ön kamera, FRR ön radar, ACC sükan düymələri və 5 ECU-nun VO kodlaşdırılması tələb olunur."
                    AppLanguage.RU -> "Требуются камера KAFAS, передний радар FRR, кнопки ACC на руле и VO-кодирование 5 ЭБУ."
                    AppLanguage.TR -> "KAFAS ön cam kamerası, FRR ön radar, ACC direksiyon tuş takımı ve 5 ECU'nun VO-kodlanması gerekir."
                },
                affectedEcus = listOf("KAFAS", "FRR / ACC", "DSC", "ICM", "KOMBI", "HU"),
                hardwareRequirements = listOf("KAFAS Windshield Camera", "FRR Front Radar + Bracket", "ACC Steering Wheel Buttons")
            )

            "8TH" -> RetrofitCheckResult(
                voCode = "S8TH",
                level = if (sliFscAccepted) RetrofitCompatibilityLevel.COMPATIBLE else RetrofitCompatibilityLevel.MISSING_FSC,
                detectedHeadUnit = huType,
                headline = if (sliFscAccepted) "SLI FSC 0x007E Active — Ready" else "Requires KAFAS Camera + OEM FSC 0x007E",
                detail = when (language) {
                    AppLanguage.EN, AppLanguage.DE -> "Speed Limit Info requires KAFAS camera + OEM FSC 0x007E, then VO-code KAFAS, KOMBI and HU."
                    AppLanguage.AZ -> "Sürət Həddi (SLI) üçün KAFAS kamera + FSC 0x007E lazımdır, sonra KAFAS, KOMBI və HU kodlanır."
                    AppLanguage.RU -> "Для SLI нужны камера KAFAS и FSC 0x007E, затем кодирование KAFAS, KOMBI и HU."
                    AppLanguage.TR -> "Trafik İşareti Okuma (SLI) için KAFAS kamera + resmi 0x007E FSC gerekir; ardından KAFAS, KOMBI ve HU kodlanır."
                },
                affectedEcus = listOf("KAFAS", "KOMBI", "HU_NBT / HU_MGU"),
                hardwareRequirements = listOf("KAFAS Front Camera", "OEM FSC 0x007E (.fsc)")
            )

            "823" -> RetrofitCheckResult(
                voCode = "S823",
                level = RetrofitCompatibilityLevel.COMPATIBLE,
                detectedHeadUnit = huType,
                headline = when (language) {
                    AppLanguage.EN -> "S823A Hot-Climate Version — Ready"
                    AppLanguage.DE -> "S823A Heißland-Ausführung — Bereit"
                    AppLanguage.AZ -> "S823A İsti İqlim Versiyası — Hazır"
                    AppLanguage.RU -> "S823A Исполнение для жарких стран — Готово"
                    AppLanguage.TR -> "S823A Sıcak İklim Versiyonu — Hazır"
                },
                detail = when (language) {
                    AppLanguage.EN -> "Configures IHKA climate & fan priority curves for hot climates. Note: Permanent 95°C thermostat target requires DME flash."
                    AppLanguage.DE -> "Passt IHKA-Klima- und Lüfterkennlinie für Heißländer an. Hinweis: Dauerhaft 95°C erfordert DME-Flash."
                    AppLanguage.AZ -> "İsti iqlim üçün IHKA kondisioner və fan öncəliyini tənzimləyir. Qeyd: Daimi 95°C hədəfi üçün DME flash lazımdır."
                    AppLanguage.RU -> "Настраивает приоритет климата IHKA и вентилятора для жаркого климата. Прим.: постоянные 95°C требуют прошивки DME."
                    AppLanguage.TR -> "Sıcak iklim için IHKA klima ve fan öncelik eğrisini ayarlar. Not: Kalıcı 95°C termostat hedefi için DME flash gerekir."
                },
                affectedEcus = listOf("IHKA", "FEM / CAS / BDC", "DME / DDE"),
                hardwareRequirements = emptyList()
            )

            "823" -> RetrofitCheckResult(
                voCode = "S823",
                level = RetrofitCompatibilityLevel.COMPATIBLE,
                detectedHeadUnit = huType,
                headline = when (language) {
                    AppLanguage.EN -> "S823A Hot-Climate Version — Ready"
                    AppLanguage.DE -> "S823A Heißland-Ausführung — Bereit"
                    AppLanguage.AZ -> "S823A İsti İqlim Versiyası — Hazır"
                    AppLanguage.RU -> "S823A Исполнение для жарких стран — Готово"
                    AppLanguage.TR -> "S823A Sıcak İklim Versiyonu — Hazır"
                },
                detail = when (language) {
                    AppLanguage.EN -> "Configures IHKA climate & fan priority curves for hot climates. Note: Permanent 95°C thermostat target requires DME flash."
                    AppLanguage.DE -> "Passt IHKA-Klima- und Lüfterkennlinie für Heißländer an. Hinweis: Dauerhaft 95°C erfordert DME-Flash."
                    AppLanguage.AZ -> "İsti iqlim üçün IHKA kondisioner və fan öncəliyini tənzimləyir. Qeyd: Daimi 95°C hədəfi üçün DME flash lazımdır."
                    AppLanguage.RU -> "Настраивает приоритет климата IHKA и вентилятора для жаркого климата. Прим.: постоянные 95°C требуют прошивки DME."
                    AppLanguage.TR -> "Sıcak iklim için IHKA klima ve fan öncelik eğrisini ayarlar. Not: Kalıcı 95°C termostat hedefi için DME flash gerekir."
                },
                affectedEcus = listOf("IHKA", "FEM / CAS / BDC", "DME / DDE"),
                hardwareRequirements = emptyList()
            )

            else -> RetrofitCheckResult(
                voCode = "S$code",
                level = RetrofitCompatibilityLevel.COMPATIBLE,
                detectedHeadUnit = huType,
                headline = "S$code • ${BmwFaOptionDictionary.lookupOrFallback(code, language)}",
                detail = when (language) {
                    AppLanguage.EN, AppLanguage.DE -> "Ready to calculate VO Hex Diff and apply to affected ECUs."
                    AppLanguage.AZ -> "VO Hex fərqini hesablamağa və müvafiq ECU-lara tətbiq etməyə hazırdır."
                    AppLanguage.RU -> "Готово к расчету VO Hex Diff и применению к затронутым ЭБУ."
                    AppLanguage.TR -> "VO Hex farkı hesaplanıp ilgili ECU modüllerine uygulanmaya hazır."
                },
                affectedEcus = VoDependencyMapper.affectedEcusFor(code).map { it.second },
                hardwareRequirements = emptyList()
            )
        }
    }
}
