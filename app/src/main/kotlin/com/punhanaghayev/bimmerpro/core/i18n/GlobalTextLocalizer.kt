package com.punhanaghayev.bimmerpro.core.i18n

/**
 * Global domain text localizer ensuring that dynamic vehicle data, simulator records,
 * DTC descriptions, ECU long names, service history items, ZF8 clutch labels,
 * coding presets, and chassis compatibility notes render in the user's selected language.
 */
object GlobalTextLocalizer {

    fun localize(text: String, language: AppLanguage): String {
        if (text.isBlank()) return text

        // 1. Exact match lookup (including EN->TR for English Easy Mode catalog items)
        val exact = when (language) {
            AppLanguage.EN, AppLanguage.DE -> exactEn[text]
            AppLanguage.AZ -> exactAz[text]
            AppLanguage.RU -> exactRu[text]
            AppLanguage.TR -> exactTr[text]
        }
        if (exact != null) return exact
        if (language == AppLanguage.TR) return text

        // 2. Dynamic pattern translations (e.g. scan summary, NCD snapshot, compound backup "Title: Old -> New")
        val scanSummaryMatch = Regex("""(\d+) ECU tarandı, (\d+) arıza kaydı tespit edildi\.""").find(text)
        if (scanSummaryMatch != null) {
            val ecuCount = scanSummaryMatch.groupValues[1]
            val dtcCount = scanSummaryMatch.groupValues[2]
            return when (language) {
                AppLanguage.EN, AppLanguage.DE -> "$ecuCount ECUs scanned, $dtcCount fault(s) detected."
                AppLanguage.AZ -> "$ecuCount ECU skan edildi, $dtcCount xəta qeydi aşkarlandı."
                AppLanguage.RU -> "Просканировано $ecuCount ЭБУ, обнаружено $dtcCount ошибок."
                AppLanguage.TR -> text
            }
        }

        val ncdSnapMatch = Regex("""Tam Araç NCD Snapshot \((\d+) parametre, SHA:([^)]+)\)""").find(text)
        if (ncdSnapMatch != null) {
            val cnt = ncdSnapMatch.groupValues[1]
            val sha = ncdSnapMatch.groupValues[2]
            return when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Full Vehicle NCD Snapshot ($cnt parameters, SHA:$sha)"
                AppLanguage.AZ -> "Tam Avtomobil NCD Ehtiyat Nüsxəsi ($cnt parametr, SHA:$sha)"
                AppLanguage.RU -> "Полный снимок авто NCD ($cnt параметров, SHA:$sha)"
                AppLanguage.TR -> text
            }
        }

        val kmReadMatch = Regex("""(\d+) ECU'dan KM okundu \(maks fark: (\d+) km\)\.""").find(text)
        if (kmReadMatch != null) {
            val ecus = kmReadMatch.groupValues[1]
            val diff = kmReadMatch.groupValues[2]
            return when (language) {
                AppLanguage.EN, AppLanguage.DE -> "Mileage read from $ecus ECUs (max delta: $diff km)."
                AppLanguage.AZ -> "$ecus ECU-dan yürüş oxundu (maks fərq: $diff km)."
                AppLanguage.RU -> "Пробег считан с $ecus ЭБУ (макс. разница: $diff км)."
                AppLanguage.TR -> text
            }
        }

        val dtcTitleMatch = Regex("""^(.*?) Arıza Kodu \(([^)]+)\)$""").find(text)
        if (dtcTitleMatch != null) {
            val ecu = dtcTitleMatch.groupValues[1]
            val code = dtcTitleMatch.groupValues[2]
            return when (language) {
                AppLanguage.EN -> "$ecu Fault Code ($code)"
                AppLanguage.DE -> "$ecu Fehlercode ($code)"
                AppLanguage.AZ -> "$ecu Xəta Kodu ($code)"
                AppLanguage.RU -> "$ecu Код ошибки ($code)"
                AppLanguage.TR -> text
            }
        }

        val physReadMatch = Regex("""^Fiziksel ECU üzerinden UDS 0x19 ile okundu \(Status=([^,]+), (.+)\)\.$""").find(text)
        if (physReadMatch != null) {
            val status = physReadMatch.groupValues[1]
            val mem = physReadMatch.groupValues[2]
            return when (language) {
                AppLanguage.EN -> "Read from physical ECU via UDS 0x19 (Status=$status, $mem)."
                AppLanguage.DE -> "Über UDS 0x19 vom physischen Steuergerät gelesen (Status=$status, $mem)."
                AppLanguage.AZ -> "Fiziki ECU-dan UDS 0x19 ilə oxundu (Status=$status, $mem)."
                AppLanguage.RU -> "Считано с физического ЭБУ по UDS 0x19 (Статус=$status, $mem)."
                AppLanguage.TR -> text
            }
        }

        val testPlanMatch = Regex("""^Detaylı test planı için (.*?) canlı sensör verilerini kontrol edin\.$""").find(text)
        if (testPlanMatch != null) {
            val ecu = testPlanMatch.groupValues[1]
            return when (language) {
                AppLanguage.EN -> "Check $ecu live sensor data for detailed test plan."
                AppLanguage.DE -> "Live-Sensordaten von $ecu für den detaillierten Prüfplan prüfen."
                AppLanguage.AZ -> "Ətraflı test planı üçün $ecu canlı sensor məlumatlarını yoxlayın."
                AppLanguage.RU -> "Проверьте текущие данные датчиков $ecu для детального плана проверки."
                AppLanguage.TR -> text
            }
        }

        if (text == "ECU ağacı taranıyor...") {
            return when (language) {
                AppLanguage.EN -> "Scanning ECU tree..."
                AppLanguage.DE -> "ECU-Baum wird gescannt..."
                AppLanguage.AZ -> "ECU ağacı skan edilir..."
                AppLanguage.RU -> "Сканирование дерева ЭБУ..."
                AppLanguage.TR -> text
            }
        }

        val dtcKmReadMatch = Regex("""^(.*?) DTC & KM okunuyor\.\.\.$""").find(text)
        if (dtcKmReadMatch != null) {
            val ecu = dtcKmReadMatch.groupValues[1]
            return when (language) {
                AppLanguage.EN -> "Reading $ecu DTC & mileage..."
                AppLanguage.DE -> "Lese $ecu Fehler & KM..."
                AppLanguage.AZ -> "$ecu DTC & yürüş oxunur..."
                AppLanguage.RU -> "Чтение ошибок и пробега $ecu..."
                AppLanguage.TR -> text
            }
        }

        val dtcSvtQueryMatch = Regex("""^(.*?) DTC & SVT sorgulanıyor\.\.\.$""").find(text)
        if (dtcSvtQueryMatch != null) {
            val ecu = dtcSvtQueryMatch.groupValues[1]
            return when (language) {
                AppLanguage.EN -> "Querying $ecu DTC & SVT..."
                AppLanguage.DE -> "Abfrage $ecu DTC & SVT..."
                AppLanguage.AZ -> "$ecu DTC & SVT sorğulanır..."
                AppLanguage.RU -> "Запрос DTC и SVT от $ecu..."
                AppLanguage.TR -> text
            }
        }

        val scanDoneMatch = Regex("""^Tarama tamamlandı \((\d+) kayıt\)$""").find(text)
        if (scanDoneMatch != null) {
            val cnt = scanDoneMatch.groupValues[1]
            return when (language) {
                AppLanguage.EN -> "Scan completed ($cnt record(s))"
                AppLanguage.DE -> "Scan abgeschlossen ($cnt Einträge)"
                AppLanguage.AZ -> "Skan tamamlandı ($cnt qeyd)"
                AppLanguage.RU -> "Сканирование завершено (записей: $cnt)"
                AppLanguage.TR -> text
            }
        }

        val physScanDoneMatch = Regex("""^Fiziksel tarama tamamlandı \((\d+) ECU, (\d+) kayıt\)$""").find(text)
        if (physScanDoneMatch != null) {
            val ecus = physScanDoneMatch.groupValues[1]
            val dtcs = physScanDoneMatch.groupValues[2]
            return when (language) {
                AppLanguage.EN -> "Physical scan completed ($ecus ECUs, $dtcs record(s))"
                AppLanguage.DE -> "Physischer Scan abgeschlossen ($ecus Steuergeräte, $dtcs Einträge)"
                AppLanguage.AZ -> "Fiziki skan tamamlandı ($ecus ECU, $dtcs qeyd)"
                AppLanguage.RU -> "Физическое сканирование завершено ($ecus ЭБУ, записей: $dtcs)"
                AppLanguage.TR -> text
            }
        }

        // Compound coding backup summary: "<Preset Title>: <Old Option> -> <New Option>"
        if (text.contains(": ") && text.contains(" -> ")) {
            val colonIdx = text.indexOf(": ")
            val arrowIdx = text.indexOf(" -> ", startIndex = colonIdx + 2)
            if (colonIdx > 0 && arrowIdx > colonIdx + 2) {
                val partTitle = localize(text.substring(0, colonIdx), language)
                val partFrom = localize(text.substring(colonIdx + 2, arrowIdx), language)
                val partTo = localize(text.substring(arrowIdx + 4), language)
                return "$partTitle: $partFrom → $partTo"
            }
        }

        // Dynamic ViewModel / Repository Snackbar & Notification patterns
        Regex("""(\d+) / (\d+) kodlama başarıyla uygulandı\.""").find(text)?.let { m ->
            val ok = m.groupValues[1]; val tot = m.groupValues[2]
            return when (language) {
                AppLanguage.EN -> "$ok / $tot coding changes applied successfully."
                AppLanguage.DE -> "$ok / $tot Codierungen erfolgreich angewendet."
                AppLanguage.AZ -> "$ok / $tot kodlaşdırma uğurla tətbiq edildi."
                AppLanguage.RU -> "$ok / $tot кодировок успешно применено."
                AppLanguage.TR -> text
            }
        }
        Regex("""(.+) hata kodları temizlendi\.""").find(text)?.let { m ->
            val ecu = m.groupValues[1]
            return when (language) {
                AppLanguage.EN -> "$ecu fault codes cleared."
                AppLanguage.DE -> "$ecu Fehlerspeicher gelöscht."
                AppLanguage.AZ -> "$ecu xəta kodları təmizləndi."
                AppLanguage.RU -> "Ошибки $ecu очищены."
                AppLanguage.TR -> text
            }
        }
        Regex("""FA/VO opsiyonu eklendi: (.+)""").find(text)?.let { m ->
            val opt = m.groupValues[1]
            return when (language) {
                AppLanguage.EN -> "FA/VO option added: $opt"
                AppLanguage.DE -> "FA/VO-Option hinzugefügt: $opt"
                AppLanguage.AZ -> "FA/VO opsiyası əlavə edildi: $opt"
                AppLanguage.RU -> "Опция FA/VO добавлена: $opt"
                AppLanguage.TR -> text
            }
        }
        Regex("""Trace Playback: (\d+) UDS frame yüklendi\.""").find(text)?.let { m ->
            val cnt = m.groupValues[1]
            return when (language) {
                AppLanguage.EN -> "Trace Playback: $cnt UDS frames loaded."
                AppLanguage.DE -> "Trace-Wiedergabe: $cnt UDS-Frames geladen."
                AppLanguage.AZ -> "Trace Oxutma: $cnt UDS çərçivəsi yükləndi."
                AppLanguage.RU -> "Trace Playback: загружено $cnt UDS-кадров."
                AppLanguage.TR -> text
            }
        }
        Regex("""(.+) kodlandı \((.+)\)\. Yedek alındı\.(.*)""").find(text)?.let { m ->
            val ecu = m.groupValues[1]; val opt = localize(m.groupValues[2], language); val tail = m.groupValues[3]
            val tailLoc = if (tail.isNotBlank()) " " + localize(tail.trim(), language) else ""
            return when (language) {
                AppLanguage.EN -> "$ecu coded ($opt). Backup saved.$tailLoc"
                AppLanguage.DE -> "$ecu codiert ($opt). Backup gespeichert.$tailLoc"
                AppLanguage.AZ -> "$ecu kodlaşdırıldı ($opt). Ehtiyat nüsxə alındı.$tailLoc"
                AppLanguage.RU -> "$ecu закодирован ($opt). Резервная копия сохранена.$tailLoc"
                AppLanguage.TR -> text
            }
        }
        Regex("""Expert FDL doğrulandı & yazıldı: (.+) -> (.+)""").find(text)?.let { m ->
            val fn = m.groupValues[1]; val v = localize(m.groupValues[2], language)
            return when (language) {
                AppLanguage.EN -> "Expert FDL verified & written: $fn -> $v"
                AppLanguage.DE -> "Experten-FDL geprüft & geschrieben: $fn -> $v"
                AppLanguage.AZ -> "Expert FDL doğrulandı & yazıldı: $fn -> $v"
                AppLanguage.RU -> "Expert FDL проверен и записан: $fn -> $v"
                AppLanguage.TR -> text
            }
        }
        Regex("""(.+) -> (.+) yazıldı \[(.+)\]\.(.*)""").find(text)?.let { m ->
            val feat = m.groupValues[1]; val ecu = m.groupValues[2]; val hex = m.groupValues[3]
            return when (language) {
                AppLanguage.EN -> "$feat -> $ecu written [$hex]."
                AppLanguage.DE -> "$feat -> $ecu geschrieben [$hex]."
                AppLanguage.AZ -> "$feat -> $ecu yazıldı [$hex]."
                AppLanguage.RU -> "$feat -> $ecu записано [$hex]."
                AppLanguage.TR -> text
            }
        }
        Regex("""ECU Reddi \(NRC ([^)]+)\): (.+)""").find(text)?.let { m ->
            val nrc = m.groupValues[1]; val desc = m.groupValues[2]
            return when (language) {
                AppLanguage.EN -> "ECU Rejected (NRC $nrc): $desc"
                AppLanguage.DE -> "Steuergerät abgelehnt (NRC $nrc): $desc"
                AppLanguage.AZ -> "ECU Rəddi (NRC $nrc): $desc"
                AppLanguage.RU -> "Отказ ЭБУ (NRC $nrc): $desc"
                AppLanguage.TR -> text
            }
        }
        Regex("""Başarısız: (.+)""").find(text)?.let { m ->
            val reason = m.groupValues[1]
            return when (language) {
                AppLanguage.EN -> "Failed: $reason"
                AppLanguage.DE -> "Fehlgeschlagen: $reason"
                AppLanguage.AZ -> "Uğursuz: $reason"
                AppLanguage.RU -> "Ошибка: $reason"
                AppLanguage.TR -> text
            }
        }
        Regex("""(.+): (.+) üzerinde başarıyla çalıştırıldı\.""").find(text)?.let { m ->
            val titlePart = localize(m.groupValues[1], language)
            val ecuPart = m.groupValues[2]
            return when (language) {
                AppLanguage.EN -> "$titlePart: Executed successfully on $ecuPart."
                AppLanguage.DE -> "$titlePart: Erfolgreich auf $ecuPart ausgeführt."
                AppLanguage.AZ -> "$titlePart: $ecuPart üzərində uğurla icra edildi."
                AppLanguage.RU -> "$titlePart: Успешно выполнено на $ecuPart."
                AppLanguage.TR -> text
            }
        }
        Regex("""(.+) üzerinde başarıyla çalıştırıldı\.""").find(text)?.let { m ->
            val ecuPart = m.groupValues[1]
            return when (language) {
                AppLanguage.EN -> "Executed successfully on $ecuPart."
                AppLanguage.DE -> "Erfolgreich auf $ecuPart ausgeführt."
                AppLanguage.AZ -> "$ecuPart üzərində uğurla icra edildi."
                AppLanguage.RU -> "Успешно выполнено на $ecuPart."
                AppLanguage.TR -> text
            }
        }
        Regex("""Silindir (\d+) IMA kodu yazıldı\.""").find(text)?.let { m ->
            val cyl = m.groupValues[1]
            return when (language) {
                AppLanguage.EN -> "Cylinder $cyl IMA code written."
                AppLanguage.DE -> "Zylinder $cyl IMA-Code geschrieben."
                AppLanguage.AZ -> "Silindr $cyl IMA kodu yazıldı."
                AppLanguage.RU -> "IMA-код цилиндра $cyl записан."
                AppLanguage.TR -> text
            }
        }
        Regex("""(.+) reset/uyku komutu gönderildi\.""").find(text)?.let { m ->
            val ecu = m.groupValues[1]
            return when (language) {
                AppLanguage.EN -> "$ecu reset/sleep command sent."
                AppLanguage.DE -> "$ecu Reset-/Ruhebefehl gesendet."
                AppLanguage.AZ -> "$ecu sıfırlama/yuxu əmri göndərildi."
                AppLanguage.RU -> "Команда сброса/сна отправлена на $ecu."
                AppLanguage.TR -> text
            }
        }
        Regex("""(\d+) yedek içe aktarıldı\.""").find(text)?.let { m ->
            val cnt = m.groupValues[1]
            return when (language) {
                AppLanguage.EN -> "$cnt backup(s) imported."
                AppLanguage.DE -> "$cnt Backup(s) importiert."
                AppLanguage.AZ -> "$cnt ehtiyat nüsxə idxal edildi."
                AppLanguage.RU -> "Импортировано резервных копий: $cnt."
                AppLanguage.TR -> text
            }
        }
        Regex("""(.+) — (.+) aktüatör testi aktif edildi\.""").find(text)?.let { m ->
            val t = localize(m.groupValues[1], language); val ecu = m.groupValues[2]
            return when (language) {
                AppLanguage.EN -> "$t — $ecu actuator test activated."
                AppLanguage.DE -> "$t — $ecu Stellgliedtest aktiviert."
                AppLanguage.AZ -> "$t — $ecu icraçı mexanizm testi aktiv edildi."
                AppLanguage.RU -> "$t — тест исполнительного механизма $ecu запущен."
                AppLanguage.TR -> text
            }
        }

        // 3. Phrase-based deterministic translation for compound strings
        var result = text
        val replacements = when (language) {
            AppLanguage.EN, AppLanguage.DE -> phrasesEn
            AppLanguage.AZ -> phrasesAz
            AppLanguage.RU -> phrasesRu
            AppLanguage.TR -> emptyList()
        }
        for ((src, dst) in replacements) {
            if (result.contains(src)) {
                result = result.replace(src, dst)
            }
        }
        return result
    }

    private val exactTr: Map<String, String> = mapOf(
        "Off (Factory)" to "Kapalı (Fabrika)",
        "Off" to "Kapalı",
        "Active" to "Aktif",
        "Active (Factory)" to "Aktif (Fabrika)",
        "Active (Launch Control)" to "Aktif (Kalkış Kontrolü)",
        "Active (Eco-Pro)" to "Aktif (Eco-Pro)",
        "Active (Wireless)" to "Aktif (Kablosuz)",
        "Active (Cluster + HUD)" to "Aktif (Gösterge + HUD)",
        "Split-Screen (Factory)" to "Bölünmüş Ekran (Fabrika)",
        "Fullscreen Active" to "Tam Ekran Aktif",
        "Factory DSP" to "Fabrika DSP",
        "Bowers & Wilkins DSP" to "Bowers & Wilkins DSP",
        "Off (No Warning)" to "Kapalı (Uyarı Yok)",
        "1 Phone (Factory)" to "1 Telefon (Fabrika)",
        "2 Phones Active" to "2 Telefon Aktif",
        "Manual (Factory)" to "Manuel (Fabrika)",
        "GPS Auto Sync" to "GPS Otomatik Eşitleme",
        "Show D1-D8 / S1-S8" to "D1-D8 / S1-S8 Göster",
        "Factory Halogen" to "Fabrika Halojen",
        "LED Active (No Error)" to "LED Aktif (Hatasız)",
        "Factory" to "Fabrika",
        "Standard BMW" to "Standart BMW",
        "M-Performance (330 km/h)" to "M-Performance (330 km/s)",
        "Alpina Blue/Green" to "Alpina Mavi/Yeşil",
        "Silent" to "Sessiz",
        "50 km (Factory)" to "50 km (Fabrika)",
        "15 km/h (Factory)" to "15 km/s (Fabrika)",
        "Unlimited (255 km/h)" to "Limitsiz (255 km/s)",
        "50m (Factory)" to "50m (Fabrika)",
        "255m (Unlimited)" to "255m (Limitsiz)",
        "40 km/h (Factory)" to "40 km/s (Fabrika)",
        "Medium (Factory)" to "Orta (Fabrika)",
        "Strong" to "Güçlü",
        "Soft" to "Yumuşak",
        "Enhanced" to "Gelişmiş",
        "Standard (2s)" to "Standart (2 sn)",
        "Extended (4s)" to "Uzatılmış (4 sn)",
        "Standard (40mm)" to "Standart (40mm)",
        "Maximum (80mm)" to "Maksimum (80mm)",
        "15 Min (Factory)" to "15 Dk (Fabrika)",
        "Always Remember" to "Her Zaman Hatırla",
        "32°C (Factory)" to "32°C (Fabrika)"
    )

    private val exactEn = mapOf(
        // Scan & modal status
        "BMW Diagnostik Taraması" to "BMW Diagnostic Scan",
        "Tarama Başarıyla Tamamlandı!" to "Scan Completed Successfully!",
        "Fiziksel Tarama Tamamlandı!" to "Physical Scan Completed!",
        "Tüm kontrol üniteleri taranıyor..." to "Scanning all control units...",
        "Bağlantı koptu. Otomatik kurtarma devrede..." to "Connection lost. Auto-recovery active...",
        "Bağlantı kesildi." to "Disconnected.",
        "Fiziksel OBD/UDS Bağlantısı" to "Physical OBD/UDS Connection",
        "E-Serisi" to "E-Series",
        "F-Serisi" to "F-Series",
        "G-Serisi" to "G-Series",
        "I-Serisi" to "I-Series",
        "U-Serisi" to "U-Series",
        "Aydınlatma" to "Lighting",
        "Tümü" to "All",
        "Kapalı" to "Off",
        "Açık" to "On",
        // ViewModel / Repository / CodingSafetyGuard / ModelSupportCatalog notifications & labels
        "Tüm hata kodları temizlendi." to "All fault codes cleared.",
        "Kodlama tamamlandı ve yedek oluşturuldu." to "Coding completed and backup saved.",
        "Expert FDL parametresi yazıldı." to "Expert FDL parameter written.",
        "Önceki ECU kodlama yedeği geri yüklendi." to "Previous ECU coding backup restored.",
        "Tam ECU NCD Snapshot kaydedildi." to "Full ECU NCD Snapshot saved.",
        "ZF8 EGS adaptasyonları sıfırlandı." to "ZF8 EGS adaptations reset.",
        "iDrive servis geçmişi kaydı yazıldı." to "iDrive service history record written.",
        "Android Auto sensörleri güncellendi." to "Android Auto sensors updated.",
        "Geçersiz JSON yedek dosyası." to "Invalid JSON backup file.",
        "Bu sürümde indirilebilir APK dosyası bulunamadı." to "No downloadable APK found in this release.",
        "Dışa aktarılacak paket logu yok." to "No packet logs to export.",
        "Geçerli bir VO kodu girin (örn: 6WB veya 2TB)." to "Enter a valid VO code (e.g. 6WB or 2TB).",
        "Konfor & Kilit" to "Comfort & Lock",
        "Gösterge & M/Alpina" to "Cluster & M/Alpina",
        "iDrive & Video" to "iDrive & Video",
        "Sürüş & Start-Stop" to "Driving & Start-Stop",
        "Kodlama başarısız" to "Coding failed",
        "FDL yazma hatası" to "FDL write error",
        "Araç bağlı değil" to "Vehicle not connected",
        "BMW Kodlama Motoru (Easy Mode)" to "BMW Coding Engine (Easy Mode)",
        "BMW Expert CAFD/FDL Motoru" to "BMW Expert CAFD/FDL Engine",
        "Kodlama Başarıyla Tamamlandı!" to "Coding Completed Successfully!",
        "Kodlama Başarıyla Tamamlandı & Doğrulandı!" to "Coding Completed & Verified!",
        "Kodlama Reddedildi" to "Coding Rejected",
        "Yazma Reddedildi" to "Write Rejected",
        "Fiziksel Güvenli Mod Kilitli" to "Physical Safe Mode Locked",
        "Voltaj Yetersiz" to "Insufficient Voltage",
        "Kodlama Güvenlik Kilidi" to "Coding Safety Lock",
        "Akü Voltajı ve Güvenlik Doğrulanıyor..." to "Verifying Battery Voltage & Safety...",
        "Otomatik CAFD Güvenlik Yedeği Alınıyor..." to "Creating Automatic CAFD Safety Backup...",
        "UDS 0x10 Kodlama Oturumu Başlatılıyor..." to "Starting UDS 0x10 Coding Session...",
        "UDS 0x2E FDL Parametresi Yazılıyor & Doğrulanıyor..." to "Writing & Verifying UDS 0x2E FDL Parameter...",
        "UDS 0x22 Mevcut FDL Buffer Okunuyor..." to "Reading Current FDL Buffer (UDS 0x22)...",
        "CAFD Bitmask Hesaplanıyor & Buffer Yamalanıyor..." to "Calculating CAFD Bitmask & Patching Buffer...",
        "UDS 0x2E FDL Parametresi Yazılıyor..." to "Writing UDS 0x2E FDL Parameter...",
        "UDS 0x22 Doğrulama (Verify) Yapılıyor..." to "Verifying Written Byte (UDS 0x22)...",
        "Geri okunan byte kontrol ediliyor..." to "Checking read-back byte...",
        "Güvenlik Kalkanı (Salt-Okunur Mod): Fiziksel araçta doğrulanmamış yazma kilitlidir. Developer ekranından kilidi açabilir veya Trace logu alabilirsiniz." to "Safety Shield (Read-Only Mode): Unverified physical writes are locked. Unlock in Settings or capture a Trace log.",
        "Tam Desteklendi" to "Full Support",
        "Kısmi (2023+ Secure Coding 2.0)" to "Partial (2023+ Secure Coding 2.0)",
        "K-Line Donanım Gerekli (2001-2007)" to "K-Line Hardware Required (2001-2007)",
        "Tam Destek (DoIP ISO 13400)" to "Full Support (DoIP ISO 13400)",
        "Tam Destek (DoIP ISO 13400 / UDS)" to "Full Support (DoIP ISO 13400 / UDS)",
        "Tam Destek (ENET HSFZ / UDS ISO 14229)" to "Full Support (ENET HSFZ / UDS ISO 14229)",
        "Tam Destek (DoIP / ENET HSFZ)" to "Full Support (DoIP / ENET HSFZ)",
        "Tam Destek (D-CAN / KWP2000)" to "Full Support (D-CAN / KWP2000)",
        "Tam Destek (UDS CAN / Euro-5 OBD2)" to "Full Support (UDS CAN / Euro-5 OBD2)",
        "Tam Destek (UDS CAN / 10-Pin -> OBD2 Adaptör)" to "Full Support (UDS CAN / 10-Pin -> OBD2 Adapter)",
        "Tam Destek (ENET HSFZ / DoIP / UDS — BMW G29 Mimarisi)" to "Full Support (ENET HSFZ / DoIP / UDS — BMW G29 Architecture)",
        "Kısmi Destek (Secure Coding 2.0)" to "Partial Support (Secure Coding 2.0)",
        "Kısmi Destek (Secure Coding 2.0 Korumalı)" to "Partial Support (Secure Coding 2.0 Protected)",
        "Kısmi Destek (MINI OS 9 / Secure Coding 2.0)" to "Partial Support (MINI OS 9 / Secure Coding 2.0)",
        "Tam FDL + Easy Mode + FA/VO" to "Full FDL + Easy Mode + FA/VO",
        "Tam FDL + Easy Mode + VO" to "Full FDL + Easy Mode + VO",
        "Tam FDL & TRC Kodlama (CAS3, FRM2/3, KOMBI)" to "Full FDL & TRC Coding (CAS3, FRM2/3, KOMBI)",
        "Tam FDL + Easy Mode + FA/VO (BDC, KOMBI, HU_NBT/EVO)" to "Full FDL + Easy Mode + FA/VO (BDC, KOMBI, HU_NBT/EVO)",
        "Tam FDL + Easy Mode + ASD / Start-Stop / iDrive Kodlama" to "Full FDL + Easy Mode + ASD / Start-Stop / iDrive Coding",
        "TFT Gösterge, Sport Ekran, Yatış Açısı & LED Kodlama" to "TFT Cluster, Sport Display, Lean Angle & LED Coding",
        "TFT M-Sport Ekran, Isıtmalı Elcik & Aydınlatma Kodlama" to "TFT M-Sport Display, Heated Grips & Lighting Coding",
        "TFT Gösterge, Servis Sıfırlama & Aydınlatma Kodlama" to "TFT Cluster, Service Reset & Lighting Coding",
        "Diagnostik, canlı veriler ve servis rutinleri %100 desteklenir." to "Diagnostics, live data, and service routines are 100% supported.",
        "MINI OS 9 ve BCP modülleri Secure Coding 2.0 imzası gerektirir." to "MINI OS 9 and BCP modules require Secure Coding 2.0 signatures.",
        "BMW - i Series (Elektrikli i3, i4, i5, i7, i8, iX, iX1-3)" to "BMW - i Series (Electric i3, i4, i5, i7, i8, iX, iX1-3)",
        "i Series (Elektrikli i3, i4, i5, i7, i8, iX, iX1-3)" to "i Series (Electric i3, i4, i5, i7, i8, iX, iX1-3)",
        // Complete BmwCodingCatalog Preset Titles, Descriptions & Options (Exact Match - zero partial corruption)
        "Uzunlar Açılınca Sis Farını Kapat" to "Turn Off Fog Lights with High Beams",
        "Uzun far selektöründe sis farlarının otomatik sönmesini sağlar." to "Automatically switches off front fog lights when high beams are activated.",
        "Aktif (Sisi Söndür)" to "Active (Fog Off)",
        "Gündüz Farı Karşılama Yumuşak Açılış" to "DRL Welcome Soft-On Fade",
        "Gündüz farlarının yumuşak bir parlama animasyonuyla açılmasını sağlar." to "Fades daytime running lights on smoothly when unlocking.",
        "Yumuşak Açılış (Soft On)" to "Soft Fade-On",
        "Sis Farı Karşılama Aydınlatması" to "Fog Lights as Welcome Lights",
        "Kilit açıldığında ön sis farlarının da karşılama ışığına katılmasını sağlar." to "Illuminates front fog lights together with welcome lights on unlock.",
        "Viraj Aydınlatması (Sis Farları)" to "Cornering Lights (Fog Lights)",
        "Düşük hızda direksiyon çevrildiğinde ilgili taraf sis farını viraj içi yakar." to "Activates corresponding front fog light as cornering light at low speed.",
        "Aktif (Viraj Aydınlatma)" to "Active (Cornering)",
        "Aktif (Turuncu/Kırmızı)" to "Active (Amber/Red)",
        "Sis Farı LED Dönüşümü & Arıza Lambası" to "Fog Light LED Conversion & Bulb Check Disable",
        "Sis farlarına LED ampul takıldığında soğuk/sıcak kontrolü kapatır." to "Disables cold/warm bulb monitoring for aftermarket LED fog lights.",
        "Uzun Far LED Dönüşümü & Arıza İptali" to "High Beam LED Conversion & Bulb Check Disable",
        "Uzun farlara LED ampul takıldığında uyarı lambasını engeller." to "Prevents bulb-out warning when aftermarket LED high beams are installed.",
        "Koltuk Isıtma Son Seviye Hafızası" to "Heated Seats Last Level Memory",
        "Araçtan inildikten sonra koltuk ısıtma kademesini hatırlar." to "Remembers the last seat heating level across ignition cycles.",
        "Koltuk Isıtma 3. Kademe Sıcaklık Limiti" to "Heated Seats Level 3 Temperature Limit",
        "Ön koltuk ısıtmasının en yüksek (3. kademe) hedef sıcaklığını ayarlar." to "Adjusts target maximum temperature for front seat heating level 3.",
        "Kilitlemede Otomatik Ayna Katlama" to "Auto Fold Mirrors on Lock",
        "Kumandadan kilitleyince yan aynaları otomatik katlar." to "Automatically folds side mirrors when locking via key fob.",
        "Kumandadan Tek Basışta Ayna Katlama" to "One-Click Mirror Fold Delay",
        "Konfor kapatma gecikmesini sıfıra indirir." to "Reduces comfort closing mirror fold delay to zero.",
        "Kumandadan Bagaj Kapatma" to "Close Tailgate via Key Fob",
        "Lastik Basıncı ve Sıcaklığı Gösterimi" to "Tire Pressure & Temperature Display (TPMS)",
        "iDrive araç durumu menüsünde lastik basıncı yanında sıcaklık değerini (°C) de gösterir." to "Displays tire temperature (°C) alongside pressure in iDrive Vehicle Status.",
        "Motor Stop Edince Kapıları Otomatik Aç" to "Auto Unlock Doors on Engine Stop",
        "Start-Stop düğmesiyle motor kapatılınca tüm kilitleri açar." to "Automatically unlocks all doors when engine is turned off via Start-Stop button.",
        "Motor stop edildikten sonra sürücü kapısı açılınca multimedyayı kapatır." to "Turns off iDrive and radio when driver door opens after engine stop.",
        "Ses Seviyesi Değişim Çubuğu (Volume Popup)" to "Audio Volume Popup Bar",
        "Ses açıp kaparken ekranda anlık ses seviyesi çubuğunu gösterir." to "Shows on-screen volume level bar when adjusting audio volume.",
        "Spor Gösterge Renk Teması" to "Sport Displays Color Theme",
        "Spor kadranların rengini M Gümüş veya BMW Turuncu yapar." to "Switches Sport Displays gauge color between M Silver and BMW Amber.",
        "Tek Dokunuş Sinyal Sayısı (3x / 5x / 7x)" to "One-Touch Turn Signal Blinks (3x / 5x / 7x)",
        "Sinyal koluna hafif dokunuşta yanıp sönme sayısını değiştirir." to "Changes blink count for one-touch lane change signal.",
        "USB Bellekten Video Oynatma" to "USB Video Playback",
        "iDrive multimedya menüsünden USB video seçeneğini aktif eder." to "Enables USB video playback option in iDrive media menu.",
        "USB Video Formatları (XviD / MP4 / MKV)" to "USB Video Codecs (XviD / MP4 / MKV)",
        "USB bellekten ek video kodeklerinin oynatılmasını açar." to "Enables additional video codecs for playback from USB drives.",
        "Yol Bilgisayarı Tarih Gösterimi" to "Board Computer (BC) Date Display",
        "Yol bilgisayarı menü döngüsüne güncel tarihi ekler." to "Adds current date readout to the instrument cluster BC cycle.",
        "Yol bilgisayarı (BC) döngüsüne büyük dijital hız ekler." to "Adds large digital speed readout to the instrument cluster BC cycle.",
        "HUD Medya & Telefon Listesi" to "HUD Media & Phone List",
        "Direksiyon tekerleğinden değişen şarkı/rehber listesini HUD'a yansıtır." to "Displays media track and contact lists on Head-Up Display via steering wheel scroll.",
        "Sinyal oklarını ön cam HUD yansıtmasına ekler." to "Displays turn signal arrows in Head-Up Display.",
        "Kör Nokta Uyarı Aktivasyon Hızı" to "Blind Spot Detection Activation Speed",
        "Yan ayna kör nokta uyarısının (SWW) devreye girme hız eşiğini düşürür." to "Lowers the minimum speed threshold for Blind Spot Warning (SWW).",
        "Ön far yıkama motorunu devre dışı bırakıp cam suyu tasarrufu sağlar." to "Disables headlight washer pump to save windshield washer fluid.",
        "Park sensörü ve sistem ikaz seslerinin tonunu değiştirir." to "Changes chime tone for PDC parking sensors and system alerts.",
        "Sport sürüş modunda egzoz susturucu klapesini sürekli açık tutar." to "Keeps exhaust muffler flap fully open in Sport driving mode.",
        "Klima ve A/C kompresör durumunu kontak sonrası hatırlar." to "Remembers A/C and climate control state across ignition cycles.",
        "İç hava sirkülasyon modunun kontak sonrası korunmasını sağlar." to "Remembers air recirculation state across ignition cycles.",
        "Kilit açıldığında karşılama ışıklarının yanmasını kontrol eder." to "Controls whether welcome lights illuminate on vehicle unlock.",
        "Kilit açıldığında LED halkaların yanma süresini belirler." to "Sets duration for welcome light LED rings on unlock.",
        "Far Anahtarı Otomatikte Açık" to "Headlight Switch on Auto",
        "%50 Çok Parlak" to "50% Extra Bright",
        // DTC Status & Severity
        "Aktif" to "Active",
        "Kayıtlı" to "Stored",
        "Gölge" to "Shadow",
        "Kritik" to "Critical",
        "Uyarı" to "Warning",
        "Pasif" to "Inactive",
        // ZF8 Clutches
        "Kavrama A" to "Clutch A",
        "Kavrama B" to "Clutch B",
        "Kavrama C" to "Clutch C",
        "Kavrama D" to "Clutch D",
        "Kavrama E" to "Clutch E",
        "Sapma yok." to "No deviation.",
        "FDL Kodlama" to "FDL Coding",
        // Model Support Levels
        "Tam Destek" to "Full Support",
        "Kısmi Destek (Secure Coding 2.0)" to "Partial Support (Secure Coding 2.0)",
        "K-Line Donanım Gerekli (2001-2007)" to "K-Line Hardware Required (2001-2007)",
        // HV / ADAS
        "HV Kontaktör & İzolasyon Sağlam (>500 kOhm)" to "HV Contactor & Insulation OK (>500 kOhm)",
        "Dinamik Sürüş Kalibrasyonu Aktif (40-70 km/h)" to "Dynamic Driving Calibration Active (40-70 km/h)",
        "Kalibre Edildi (Aktif)" to "Calibrated (Active)",
        "Yüksek voltaj batarya hücre dengesi sağlıklı (Delta < 25 mV)" to "HV battery cell balance healthy (Delta < 25 mV)",
        // Service History Items
        "Motor Yağı" to "Engine Oil",
        "Motor Yağı 5W-30" to "Engine Oil 5W-30",
        "Buji Seti (4x)" to "Spark Plug Set (4x)",
        "Buji Seti" to "Spark Plug Set",
        "Mikrofiltre" to "Microfilter",
        "Fren Hidroliği" to "Brake Fluid",
        "Hava Filtresi" to "Air Filter",
        "Araç Kontrolü" to "Vehicle Check",
        // F10 528i & Common DTCs
        "Şarj Basıncı Kontrolü: Basınç Çok Düşük (Boost Pressure Low)" to "Charge-Air Pressure Control: Pressure Too Low (Boost Pressure Low)",
        "Gaz Kelebeği Açısı — Emme Manifoldu Mutlak Basıncı Tutarsızlığı" to "Throttle Valve Angle — Intake Manifold Pressure Plausibility",
        "USB Bağlantı Soketi 1 İletişim Hatası" to "USB Connection Port 1 Communication Fault",
        "İstenen basınç ile ölçülen basınç sapması > 350 mbar (N20 Diverter valf kontrolü)." to "Target vs. actual boost pressure deviation > 350 mbar (Check N20 diverter valve).",
        // ECU Long Names
        "DME Motor Yönetimi (N20 TwinPower Turbo)" to "DME Engine Management (N20 TwinPower Turbo)",
        "Elektronik Şanzıman Yönetimi (ZF 8HP45)" to "Electronic Transmission Control (ZF 8HP45)",
        "Dinamik Denge Kontrolü" to "Dynamic Stability Control",
        "Elektronik Güç Destekli Direksiyon" to "Electric Power Steering",
        "Gösterge Tablosu" to "Instrument Cluster",
        "Entegre Otomatik Isıtma/Klima" to "Integrated Automatic Heating / A/C",
        "Ayak Bölmesi Modülü (Footwell Module 3)" to "Footwell Module 3 (FRM)",
        "Merkezi Ağ Geçidi (Central Gateway)" to "Central Gateway Module (ZGW)",
        // Coding Capabilities
        "Tam FDL + VO Kodlama" to "Full FDL + VO Coding",
        "Sadece FDL Kodlama" to "FDL Coding Only",
        "Salt Okunur (Secure Coding 2.0)" to "Read-Only (Secure Coding 2.0)",
        "Salt Okunur" to "Read-Only",
        // Extended Coding Presets & Options
        "Auto Start-Stop Son Durum Hafızası" to "Auto Start-Stop Last State Memory",
        "Motor kapatıldığında Start-Stop tercihini hatırlar." to "Remembers Auto Start-Stop setting across ignition cycles.",
        "Auto Start-Stop Varsayılan Kapalı" to "Auto Start-Stop Default Off",
        "Her çalıştırmada Start-Stop otomatik kapalı başlar." to "Starts with Auto Start-Stop turned off by default.",
        "Başlangıç Sürüş Modu (Eco/Comfort/Sport)" to "Default Driving Mode (Eco/Comfort/Sport)",
        "Kontak açıldığında aracın başlayacağı sürüş modunu seçer." to "Selects default driving mode on vehicle startup.",
        "Direksiyon Vites Kulakçıkları (Paddle Shift)" to "Steering Wheel Paddle Shifters",
        "Direksiyondaki F1 vites kulakçığı fonksiyonunu aktif eder." to "Activates F1 paddle shift retrofit functionality.",
        "2TB Sport Otomatik Şanzıman & Launch Control" to "2TB Sport Automatic Transmission & Launch Control",
        "Daha hızlı vites geçişleri, sport vites algoritması ve kalkış kontrolü (LC) açar." to "Enables faster shifts, sport shift map and Launch Control.",
        "Akü Tipi & Kapasitesi Tanıtımı" to "Battery Type & Capacity Registration",
        "Araç enerji yönetimine yeni akü sınıfını kaydeder." to "Codes new battery capacity & chemistry into power management.",
        "Kumandadan Tek Basışta Ayna Katlama" to "One-Touch Mirror Fold via Keyfob",
        "Konfor kapatma gecikmesini sıfıra indirir." to "Reduces comfort mirror fold delay to zero.",
        "Kilitlemede Otomatik Ayna Katlama" to "Auto Fold Mirrors on Lock",
        "Kumandadan kilitleyince yan aynaları otomatik katlar." to "Automatically folds side mirrors when locking via keyfob.",
        "Akustik Kilitleme / Kilit Açma Bip Sesi" to "Acoustic Lock / Unlock Confirmation Beep",
        "DWA sireninden kilitlemede 1 bip, açmada 2 bip onayı verir." to "Enables 1 beep on lock and 2 beeps on unlock via alarm siren.",
        "Geri Viteste Sağ Ayna Eğilme Açısı" to "Passenger Mirror Tilt Angle in Reverse",
        "Kaldırım parkında sağ aynanın aşağı eğilme oranını ayarlar." to "Adjusts downward tilt angle of passenger mirror in reverse.",
        "Kapı Açılınca Cam Kapanmasını Durdurma" to "Disable Window Roll-Up Interrupt on Door Open",
        "Kapı açıldığında tek dokunuş cam kalkışını kesmez." to "Prevents one-touch window closing from stopping when opening door.",
        "Far Yıkama Fıskiyesini Kapat" to "Disable Headlight Washers",
        "Ön far yıkama motorunu devre dışı bırakıp cam suyu tasarrufu sağlar." to "Disables headlight washer jets to save washer fluid.",
        "Kumandadan Bagaj Kapatma" to "Close Trunk via Keyfob (One-Touch)",
        "Elektrikli bagajı kumandadan basılı tutmadan tek basışla kapatır." to "Closes power tailgate with one click without holding button.",
        "Motor Stop Edince Kapıları Otomatik Aç" to "Auto Unlock Doors on Engine Stop",
        "Start-Stop düğmesiyle motor kapatılınca tüm kilitleri açar." to "Unlocks all doors automatically when stopping the engine.",
        "Kapı Açılınca iDrive & Radyoyu Kapat" to "Turn Off iDrive & Radio When Door Opens",
        "Motor stop edildikten sonra sürücü kapısı açılınca multimedyayı kapatır." to "Shuts down iDrive and audio when driver door opens after engine off.",
        "Easy Entry Koltuk Geri Çekilme" to "Easy Entry Driver Seat Retract",
        "İniş ve binişi kolaylaştırmak için koltuğu otomatik geriye alır." to "Moves seat back automatically for easier entry and exit.",
        "Koltuk Isıtma Son Seviye Hafızası" to "Seat Heating Last Level Memory",
        "Araçtan inildikten sonra koltuk ısıtma kademesini hatırlar." to "Remembers last seat heating stage after parking.",
        "Emniyet Kemeri İkaz Sesi (Sürücü)" to "Seatbelt Reminder Chime (Driver)",
        "ACSM sürücü emniyet kemeri sesli uyarısını yönetir." to "Controls ACSM driver seatbelt audible warning.",
        "Emniyet Kemeri İkaz Sesi (Yolcu)" to "Seatbelt Reminder Chime (Passenger)",
        "ACSM ön yolcu emniyet kemeri sesli uyarısını yönetir." to "Controls ACSM front passenger seatbelt audible warning.",
        "Klima (IHKA) Son Durum Hafızası" to "Climate Control (IHKA) Last State Memory",
        "Klima ve A/C kompresör durumunu kontak sonrası hatırlar." to "Remembers A/C and climate state across ignition cycles.",
        "İç Hava Sirkülasyon Hafızası" to "Air Recirculation Memory",
        "İç hava sirkülasyon modunun kontak sonrası korunmasını sağlar." to "Preserves cabin air recirculation setting after restart.",
        "Angel Eyes / DRL Gündüz Parlaklığı" to "Angel Eyes / DRL Brightness",
        "Kısalar açıkken LED halkaların parlaklık oranını ayarlar." to "Adjusts LED halo brightness when low beams are active.",
        "Karşılama Işıkları (Welcome Lights)" to "Welcome Lights Activation",
        "Kilit açıldığında karşılama ışıklarının yanmasını kontrol eder." to "Controls welcome lights when unlocking the car.",
        "Karşılama Işıkları Süresi" to "Welcome Lights Duration",
        "Kilit açıldığında LED halkaların yanma süresini belirler." to "Sets how long welcome lights stay illuminated.",
        "Arka Stop LED'leri Gündüz Aktif" to "Rear Tail Lights Active with DRL",
        "Gündüz farlarıyla birlikte arka stopların da yanmasını sağlar." to "Enables rear LED tail lights alongside front DRLs.",
        "Ambiyans Aydınlatması Özel Renkleri" to "Custom Interior Ambient Lighting Colors",
        "İç konsol ve kapı LED'leri için fabrika dışı özel renk profillerini aktif eder." to "Unlocks custom interior ambient LED color presets.",
        "Acil Frende Çakar Stop Lambaları (BFD)" to "Brake Force Display (Flashing Brake Lights)",
        "Ani ve sert frenlemede arka fren lambalarını hızlı çakar moduna geçirir." to "Flashes rear brake lights rapidly during hard emergency braking.",
        "Tek Dokunuş Sinyal Sayısı (3x / 5x / 7x)" to "One-Touch Turn Signal Blinks (3x / 5x / 7x)",
        "Sinyal koluna hafif dokunuşta yanıp sönme sayısını değiştirir." to "Changes blink count for one-touch lane change signal.",
        "Geri Viteste Kapı Kolu LED'leri" to "Door Handle LEDs in Reverse",
        "Geri vitese takıldığında dış kapı kolu aydınlatmalarını yakar." to "Illuminates exterior door handle LEDs when reversing.",
        "Gösterge Açılış & Tema Logosu" to "Instrument Cluster Startup Logo & Theme",
        "Gösterge paneli açılış logosunu ve yazı tipini değiştirir." to "Changes instrument cluster boot logo and gauge styling.",
        "Kadranda Gerçek Dijital Hız (km/h)" to "Digital Speedometer in Cluster (km/h)",
        "Yol bilgisayarı (BC) döngüsüne büyük dijital hız ekler." to "Adds digital speed display to the instrument cluster BC cycle.",
        "Head-Up Display (HUD) Sinyal Gösterimi" to "Head-Up Display (HUD) Turn Signals",
        "Sinyal oklarını ön cam HUD yansıtmasına ekler." to "Shows turn signal indicators on the windshield HUD.",
        "iDrive Spor Göstergeler (HP & Nm)" to "iDrive Sport Displays (HP & Nm)",
        "iDrive ekranında anlık beygir gücü ve tork kadranlarını aktif eder." to "Activates live horsepower and torque gauges in iDrive.",
        "iDrive Açılış Yasal Uyarı Ekranını Kapat" to "Disable iDrive Startup Legal Disclaimer",
        "Her çalıştırmada çıkan güvenlik uyarısını kaldırır." to "Removes the startup safety disclaimer screen.",
        "Aktif Ses Tasarımı (ASD) Yapay Motor Sesi" to "Active Sound Design (ASD) Cabin Engine Sound",
        "Hoparlörlerden verilen yapay motor sesini kapatır veya M-Power profiline alır." to "Disables artificial speaker engine sound or sets M-Power profile.",
        "Koltuk Isıtma 3. Kademe Sıcaklık Limiti" to "Seat Heating Stage 3 Temperature Limit",
        "Ön koltuk ısıtmasının en yüksek (3. kademe) hedef sıcaklığını ayarlar." to "Sets target temperature for stage 3 front seat heating.",
        "Viraj Aydınlatması (Sis Farları)" to "Cornering Fog Lights",
        "Düşük hızda direksiyon çevrildiğinde ilgili taraf sis farını viraj içi yakar." to "Turns on inner fog light when cornering at low speeds.",
        "Kör Nokta Uyarı Aktivasyon Hızı" to "Blind Spot Detection Activation Speed",
        "Yan ayna kör nokta uyarısının (SWW) devreye girme hız eşiğini düşürür." to "Lowers activation speed threshold for blind spot warnings.",
        "Egzoz Valfi Sport Modda Tam Açık" to "Exhaust Flap Permanently Open in Sport",
        "Sport sürüş modunda egzoz susturucu klapesini sürekli açık tutar." to "Keeps exhaust flap open continuously in Sport mode.",
        // Common coding options
        "Kapalı (Fabrika)" to "Off (Factory)",
        "Aktif (Fabrika)" to "Active (Factory)",
        "Pasif (Fabrika)" to "Inactive (Factory)",
        "Kapalı" to "Off",
        "Son Durumu Hatırla" to "Remember Last State",
        "Varsayılan Kapalı" to "Default Off",
        "Fabrika (Açık)" to "Factory (On)",
        "Tamamen Kapalı" to "Completely Off",
        "Sport Modda Tam Açık" to "Fully Open in Sport",
        "Fabrika Haritası" to "Factory Map",
        "Başarılı" to "Success",
        "Başarısız" to "Failed",
        // FA/VO & Vehicle Equipment Options (BmwSimulatorCatalog + BimmerRepository + VoDependencyMapper)
        "Sport Otomatik Şanzıman (ZF 8HP)" to "Sport Automatic Transmission (ZF 8HP)",
        "Sport Otomatik Şanzıman" to "Sport Automatic Transmission",
        "Otomatik Şanzıman" to "Automatic Transmission",
        "Steptronic 8 İleri Otomatik Şanzıman" to "Steptronic 8-Speed Automatic Transmission",
        "Elektrikli Cam Sunroof" to "Electric Glass Sunroof",
        "Cam Açılır Tavan (Sunroof)" to "Electric Glass Sunroof",
        "Adaptive LED Farlar" to "Adaptive LED Headlights",
        "Bi-Xenon Farlar" to "Bi-Xenon Headlights",
        "Multifunctional Instrument Display (Hayalet)" to "Multifunctional Instrument Display (Digital Cluster)",
        "Otomatik Start/Stop Fonksiyonu (Auto Start/Stop)" to "Auto Start/Stop Function",
        "Direksiyon Simidi Isıtma" to "Steering Wheel Heating",
        "Spor Deri Direksiyon" to "Sport Leather Steering Wheel",
        "M Deri Direksiyon" to "M Leather Steering Wheel",
        "M Sport Paket" to "M Sport Package",
        "İç ve Dış Otomatik Kararan Elektrokrom Aynalar" to "Interior & Exterior Auto-Dimming Mirrors",
        "Konfor Koltuklar, Elektrikli Hafızalı" to "Comfort Seats with Electric Memory",
        "Park Mesafe Kontrolü (PDC Ön/Arka)" to "Park Distance Control (PDC Front/Rear)",
        "Gelişmiş 2 Bölgeli Otomatik Klima" to "Dual-Zone Automatic Climate Control",
        "Navigasyon Sistemi Professional (HU_NBT)" to "Navigation System Professional (HU_NBT)",
        "HiFi Hoparlör Ses Sistemi" to "HiFi Loudspeaker Sound System",
        "Akustik Yaya Koruma (IconicSounds / ASD)" to "Acoustic Pedestrian Protection (IconicSounds / ASD)",
        "Canlı ECU Okuması Aktif" to "Live ECU Reading Active",
        "Özel VO Opsiyonu" to "Custom VO Option",
        "FEM/SZL (Direksiyon Isıtma)" to "FEM/SZL (Steering Wheel Heating)",
        "FEM/BDC (Ambiyans Aydınlatma)" to "FEM/BDC (Ambient Lighting)",
        "IHKA (2-Bölge Otomatik Klima)" to "IHKA (Dual-Zone Auto Climate)",
        // Coding Catalog Options
        "Tam Eğilme (%90)" to "Full Tilt (90%)",
        "Tek Dokunuş Kapat" to "One-Touch Close",
        "Sürekli Hatırla" to "Always Remember",
        "Sürekli Açık" to "Always On",
        "Saf Kırmızı" to "Pure Red",
        "LED Aktif (Arıza İptal)" to "LED Active (Bulb Check Off)",
        "Tüm Kodekler Aktif (XviD/MKV/VCD)" to "All Codecs Active (XviD/MKV/VCD)",
        "M Gümüş/Gri Kadran" to "M Silver/Grey Gauges",
        "Yalnızca Basınç (Fabrika)" to "Pressure Only (Factory)",
        "Sıcak (42°C)" to "Hot (42°C)",
        // Simulator Mileage, DTC, Service & Chassis Notices
        "KOMBI (Gösterge)" to "KOMBI (Instrument Cluster)",
        "CAS4 (Karosseri)" to "CAS4 (Body / Access)",
        "DDE7 (Motor ECU)" to "DDE7 (Engine ECU)",
        "MEVD1724 (DME Benzin)" to "MEVD1724 (DME Petrol)",
        "Tüm 4 ana kontrol ünitesi tutarlı (±8 km normal senkron farkı)." to "All 4 main control units are consistent (±8 km normal sync delta).",
        "Tüm 4 ana kontrol ünitesi tutarlı (±6 km senkronizasyon)" to "All 4 main control units are consistent (±6 km sync delta).",
        "Tüm F30 modülleri tutarlı (±5 km)." to "All F30 modules are consistent (±5 km).",
        "Tüm G20 modülleri doğrulandı (±3 km)." to "All G20 modules verified (±3 km).",
        "Tüm G30 modülleri doğrulandı (±4 km)." to "All G30 modules verified (±4 km).",
        "Tüm U11 / OS 9 kontrol üniteleri doğrulandı (±2 km)." to "All U11 / OS 9 control units verified (±2 km).",
        "DİKKAT: Gösterge/CAS (186.400 km) ile DME/DSC (264.890 km) arasında 78.490 km fark tespit edildi!" to "WARNING: 78,490 km mismatch detected between Cluster/CAS (186,400 km) and DME/DSC (264,890 km)!",
        "Doğrulandı (Modüller Tutarlı)" to "Verified (Modules Consistent)",
        "KM Uyumsuzluğu Tespit Edildi!" to "Mileage Discrepancy Detected!",
        "Gölge (Shadow)" to "Shadow",
        "Aralıklı" to "Intermittent",
        "Gölge / Bilgi" to "Shadow / Info",
        "Hata Hafızası (Error)" to "Fault Memory (Error)",
        "Bilgi Hafızası (Info)" to "Info Memory",
        "Kalıcı Hafıza (Permanent)" to "Permanent Memory",
        "Hafif Aşınma" to "Mild Wear",
        "Kritik Aşınma" to "Critical Wear",
        "Dolum basıncı ve süresi fabrika toleransında." to "Fill pressure and time are within factory tolerance.",
        "Normal çalışma seviyesi." to "Normal operating level.",
        "Mükemmel sürtünme yüzeyi." to "Excellent friction surface.",
        "Geçişler hızlı ve pürüzsüz." to "Shifts are fast and smooth.",
        "Araç Kontrol" to "Vehicle Check",
        "Secure Coding 2.0 Korumalı" to "Secure Coding 2.0 Protected",
        "LCI / iDrive 7+ bazı modüller Secure Coding 2.0 imzası gerektirir." to "Some LCI / iDrive 7+ modules require Secure Coding 2.0 digital signature.",
        "MGU & BDC3 modüllerinde Secure Coding 2.0 kısıtlamaları kontrol edilir." to "Secure Coding 2.0 restrictions apply on MGU & BDC3 modules.",
        "iDrive 8.5 / OS 9 ve yeni BDC modüllerinde Secure Coding 2.0 koruması devrededir." to "Secure Coding 2.0 protection is active on iDrive 8.5 / OS 9 and newer BDC modules.",
        "iDrive 8/8.5 Theatre Screen ve BDC3 modülü imza gerektirir." to "iDrive 8/8.5 Theatre Screen and BDC3 module require digital signature.",
        "BDC3 ve MGU ünitelerinde Secure Coding 2.0 kontrol edilir." to "Secure Coding 2.0 is enforced on BDC3 and MGU units.",
        "OS 8/9 ve BCP (Basic Central Platform) Secure Coding 2.0 imzası gerektirir." to "OS 8/9 and BCP (Basic Central Platform) require Secure Coding 2.0 signature.",
        "iDrive 9 (OS 9) ve BCP modüllerinde Secure Coding 2.0 koruması devrededir." to "Secure Coding 2.0 protection is active on iDrive 9 (OS 9) and BCP modules.",
        "Partikül Filtresi Sistemi: Sınırlı Kalan Mesafe / Kurum Yükü" to "Particulate Filter System: Limited Remaining Distance / Soot Load",
        "Akü Deşarj / Enerji Yönetimi Uyku Akımı İhlali" to "Battery Discharge / Power Management Quiescent Current Violation",
        "LIN Bus: Aktif Radyatör Panjuru Haberleşme Gecikmesi" to "LIN Bus: Active Radiator Shutter Communication Delay",
        "MOST Ring Geçici Senkronizasyon Kaybı" to "MOST Ring Temporary Synchronization Loss",
        "RAM / TCB Acil Çağrı Anteni Yüksek Empedans" to "RAM / TCB Emergency Call Antenna High Impedance",
        "Valvetronic Limit Pozisyonu Soğuk Öğrenme" to "Valvetronic Limit Position Cold Learning",
        "TCB / eSIM Acil Çağrı Anteni Yüksek Empedans" to "TCB / eSIM Emergency Call Antenna High Impedance",
        "Karşılama Halı Aydınlatması Kısa Devre Bilgisi" to "Welcome Light Carpet Short Circuit Info",
        "Boost Pressure Control: Hedef Basınç Altında (Turbo Underboost)" to "Boost Pressure Control: Below Target Pressure (Turbo Underboost)",
        "Katalitik Konvertör Verimliliği Bank 1 Eşik Altı" to "Catalytic Converter Efficiency Bank 1 Below Threshold"
    )

    private val exactAz = mapOf(
        "BMW Diagnostik Taraması" to "BMW Diaqnostik Skanı",
        "Tarama Başarıyla Tamamlandı!" to "Skan Uğurla Tamamlandı!",
        "Tüm hata kodları temizlendi." to "Bütün xəta kodları təmizləndi.",
        "Kodlama tamamlandı ve yedek oluşturuldu." to "Kodlaşdırma tamamlandı və ehtiyat nüsxə yaradıldı.",
        "Expert FDL parametresi yazıldı." to "Expert FDL parametri yazıldı.",
        "Önceki ECU kodlama yedeği geri yüklendi." to "Əvvəlki ECU kodlaşdırma ehtiyat nüsxəsi bərpa edildi.",
        "Tam ECU NCD Snapshot kaydedildi." to "Tam ECU NCD Snapshot yadda saxlanıldı.",
        "Güvenlik Kalkanı (Salt-Okunur Mod): Fiziksel araçta doğrulanmamış yazma kilitlidir. Developer ekranından kilidi açabilir veya Trace logu alabilirsiniz." to "Təhlükəsizlik Qalxanı (Yalnız-Oxu Rejimi): Fiziki avtomobildə təsdiqlənməmiş yazma kilidlidir. Ayarlardan kilidi aça bilərsiniz.",
        "ZF8 EGS adaptasyonları sıfırlandı." to "ZF8 EGS adaptasiyaları sıfırlandı.",
        "iDrive servis geçmişi kaydı yazıldı." to "iDrive servis tarixçəsi qeydi yazıldı.",
        "Android Auto sensörleri güncellendi." to "Android Auto sensorları yeniləndi.",
        "Geçersiz JSON yedek dosyası." to "Yanlış JSON ehtiyat nüsxə faylı.",
        "Bu sürümde indirilebilir APK dosyası bulunamadı." to "Bu buraxılışda yüklənə bilən APK faylı tapılmadı.",
        "Dışa aktarılacak paket logu yok." to "İxrac ediləcək paket jurnalı yoxdur.",
        "Geçerli bir VO kodu girin (örn: 6WB veya 2TB)." to "Etibarlı VO kodu daxil edin (məs: 6WB və ya 2TB).",
        "BMW Kodlama Motoru (Easy Mode)" to "BMW Kodlaşdırma Mühərriki (Asan Rejim)",
        "BMW Expert CAFD/FDL Motoru" to "BMW Expert CAFD/FDL Mühərriki",
        "Kodlama Başarıyla Tamamlandı!" to "Kodlaşdırma Uğurla Tamamlandı!",
        "Kodlama Başarıyla Tamamlandı & Doğrulandı!" to "Kodlaşdırma Tamamlandı & Doğrulandı!",
        "Tam Desteklendi" to "Tam Dəstəklənir",
        "Kısmi (2023+ Secure Coding 2.0)" to "Qismən (2023+ Secure Coding 2.0)",
        "K-Line Donanım Gerekli (2001-2007)" to "K-Line Avadanlıq Lazımdır (2001-2007)",
        "BMW - i Series (Elektrikli i3, i4, i5, i7, i8, iX, iX1-3)" to "BMW - i Series (Elektrikli i3, i4, i5, i7, i8, iX, iX1-3)",
        "Tüm kontrol üniteleri taranıyor..." to "Bütün idarəetmə blokları skan edilir...",
        "Aktif" to "Aktiv",
        "Kayıtlı" to "Yaddaşda",
        "Gölge" to "Kölgə",
        "Kritik" to "Kritik",
        "Uyarı" to "Xəbərdarlıq",
        "Pasif" to "Passiv",
        "Kavrama A" to "Mufta A",
        "Kavrama B" to "Mufta B",
        "Kavrama C" to "Mufta C",
        "Kavrama D" to "Mufta D",
        "Kavrama E" to "Mufta E",
        "Sapma yok." to "Sapma yoxdur.",
        "FDL Kodlama" to "FDL Kodlaşdırma",
        "Off (Factory)" to "Sönülü (Zavod)",
        "Off" to "Sönülü",
        "Active" to "Aktiv",
        "Active (Factory)" to "Aktiv (Zavod)",
        "Active (Launch Control)" to "Aktiv (Launch Control)",
        "Active (Wireless)" to "Aktiv (Simsiz)",
        "Split-Screen (Factory)" to "Bölünmüş Ekran (Zavod)",
        "Fullscreen Active" to "Tam Ekran Aktiv",
        "Off (No Warning)" to "Sönülü (Xəbərdarlıqsız)",
        "Factory Halogen" to "Zavod Halojen",
        "LED Active (No Error)" to "LED Aktiv (Xətasız)",
        "Silent" to "Səssiz",
        "Medium (Factory)" to "Orta (Zavod)",
        "Strong" to "Güclü",
        "Soft" to "Yumşaq",
        "Always Remember" to "Həmişə Yadda Saxla",
        "Tam Destek" to "Tam Dəstək",
        "Kısmi Destek (Secure Coding 2.0)" to "Qismən Dəstək (Secure Coding 2.0)",
        "K-Line Donanım Gerekli (2001-2007)" to "K-Line Avadanlıq Tələb Olunur (2001-2007)",
        "HV Kontaktör & İzolasyon Sağlam (>500 kOhm)" to "HV Kontaktor və İzolyasiya Sağlam (>500 kOhm)",
        "Dinamik Sürüş Kalibrasyonu Aktif (40-70 km/h)" to "Dinamik Sürüş Kalibrasiyası Aktiv (40-70 km/saat)",
        "Motor Yağı" to "Mühərrik Yağı",
        "Motor Yağı 5W-30" to "Mühərrik Yağı 5W-30",
        "Buji Seti (4x)" to "Şam Dəsti (4x)",
        "Mikrofiltre" to "Mikrofiltr",
        "Fren Hidroliği" to "Əyləc Mayesi",
        "Hava Filtresi" to "Hava Filtri",
        "Araç Kontrolü" to "Avtomobil Yoxlanışı",
        "Tam FDL + VO Kodlama" to "Tam FDL + VO Kodlaşdırma",
        "Sadece FDL Kodlama" to "Yalnız FDL Kodlaşdırma",
        "Salt Okunur (Secure Coding 2.0)" to "Yalnız Oxuma (Secure Coding 2.0)",
        "Şarj Basıncı Kontrolü: Basınç Çok Düşük (Boost Pressure Low)" to "Turbo Təzyiq Nəzarəti: Təzyiq Çox Aşağıdır (Boost Pressure Low)",
        "Gaz Kelebeği Açısı — Emme Manifoldu Mutlak Basıncı Tutarsızlığı" to "Qaz Kəpənəyi Bucağı — Giriş Kollektoru Təzyiq Uyğunsuzluğu",
        "USB Bağlantı Soketi 1 İletişim Hatası" to "USB Bağlantı Portu 1 Əlaqə Xətası",
        // FA/VO & Vehicle Equipment (AZ)
        "Sport Otomatik Şanzıman (ZF 8HP)" to "İdman Avtomatik Sürətlər Qutusu (ZF 8HP)",
        "Sport Otomatik Şanzıman" to "İdman Avtomatik Sürətlər Qutusu",
        "Otomatik Şanzıman" to "Avtomatik Sürətlər Qutusu",
        "Steptronic 8 İleri Otomatik Şanzıman" to "Steptronic 8 Pilləli Avtomatik Sürətlər Qutusu",
        "Elektrikli Cam Sunroof" to "Elektrikli Şüşə Lyuk (Sunroof)",
        "Cam Açılır Tavan (Sunroof)" to "Elektrikli Şüşə Lyuk (Sunroof)",
        "Adaptive LED Farlar" to "Adaptiv LED Faralar",
        "Bi-Xenon Farlar" to "Bi-Xenon Faralar",
        "Multifunctional Instrument Display (Hayalet)" to "Çoxfunksiyalı Rəqəmsal Cihaz Paneli",
        "Otomatik Start/Stop Fonksiyonu (Auto Start/Stop)" to "Avtomatik Start/Stop Funksiyası",
        "Direksiyon Simidi Isıtma" to "Sükan Qızdırıcısı",
        "Spor Deri Direksiyon" to "İdman Dəri Sükan",
        "M Deri Direksiyon" to "M Dəri Sükan",
        "M Sport Paket" to "M Sport Paketi",
        "İç ve Dış Otomatik Kararan Elektrokrom Aynalar" to "Avtomatik Qaralan Daxili və Xarici Güzgülər",
        "Konfor Koltuklar, Elektrikli Hafızalı" to "Elektrikli Yaddaşlı Komfort Oturacaqlar",
        "Park Mesafe Kontrolü (PDC Ön/Arka)" to "Park Məsafə Nəzarəti (PDC Ön/Arxa)",
        "Gelişmiş 2 Bölgeli Otomatik Klima" to "2 Zonalı Avtomatik İqlim Nəzarəti",
        "Navigasyon Sistemi Professional (HU_NBT)" to "Naviqasiya Sistemi Professional (HU_NBT)",
        "HiFi Hoparlör Ses Sistemi" to "HiFi Dinamik Səs Sistemi",
        "Akustik Yaya Koruma (IconicSounds / ASD)" to "Akustik Piyada Qorunması (IconicSounds / ASD)",
        "Canlı ECU Okuması Aktif" to "Canlı ECU Oxuması Aktivdir",
        "Özel VO Opsiyonu" to "Xüsusi VO Opsiyası",
        "FEM/SZL (Direksiyon Isıtma)" to "FEM/SZL (Sükan Qızdırıcısı)",
        "FEM/BDC (Ambiyans Aydınlatma)" to "FEM/BDC (Ambiyans İşıqlandırma)",
        "IHKA (2-Bölge Otomatik Klima)" to "IHKA (2 Zonalı Avtomatik Klima)",
        "Doğrulandı (Modüller Tutarlı)" to "Təsdiqləndi (Modullar Uyğundur)",
        "KM Uyumsuzluğu Tespit Edildi!" to "Yürüş Uyğunsuzluğu Aşkarlandı!",
        "Araç Kontrol" to "Avtomobil Yoxlanışı",
        "Hafif Aşınma" to "Yüngül Aşınma",
        "Kritik Aşınma" to "Kritik Aşınma",
        "Dolum basıncı ve süresi fabrika toleransında." to "Dolum təzyiqi və müddəti zavod normasındadır.",
        "Normal çalışma seviyesi." to "Normal işləmə səviyyəsi.",
        "Mükemmel sürtünme yüzeyi." to "Əla sürtünmə səthi.",
        "Geçişler hızlı ve pürüzsüz." to "Keçidlər sürətli və yumşaqdır.",
        "Fiziksel OBD/UDS Bağlantısı" to "Fiziki OBD/UDS Bağlantısı",
        "E-Serisi" to "E-Seriyası",
        "F-Serisi" to "F-Seriyası",
        "G-Serisi" to "G-Seriyası",
        "I-Serisi" to "I-Seriyası",
        "U-Serisi" to "U-Seriyası"
    )

    private val exactRu = mapOf(
        "BMW Diagnostik Taraması" to "Диагностическое сканирование BMW",
        "Tarama Başarıyla Tamamlandı!" to "Сканирование успешно завершено!",
        "Tüm hata kodları temizlendi." to "Все коды неисправностей очищены.",
        "Kodlama tamamlandı ve yedek oluşturuldu." to "Кодирование завершено, резервная копия создана.",
        "Expert FDL parametresi yazıldı." to "Параметр Expert FDL записан.",
        "Önceki ECU kodlama yedeği geri yüklendi." to "Предыдущая резервная копия кодировки восстановлена.",
        "Tam ECU NCD Snapshot kaydedildi." to "Полный снимок ECU NCD сохранён.",
        "Güvenlik Kalkanı (Salt-Okunur Mod): Fiziksel araçta doğrulanmamış yazma kilitlidir. Developer ekranından kilidi açabilir veya Trace logu alabilirsiniz." to "Щит безопасности (Только чтение): запись на физическом авто заблокирована. Разблокируйте в Настройках.",
        "ZF8 EGS adaptasyonları sıfırlandı." to "Адаптации АКПП ZF8 EGS сброшены.",
        "iDrive servis geçmişi kaydı yazıldı." to "Запись истории ТО iDrive сохранена.",
        "Android Auto sensörleri güncellendi." to "Датчики Android Auto обновлены.",
        "Geçersiz JSON yedek dosyası." to "Неверный файл резервной копии JSON.",
        "Bu sürümde indirilebilir APK dosyası bulunamadı." to "В этом релизе не найден APK для скачивания.",
        "Dışa aktarılacak paket logu yok." to "Нет журналов пакетов для экспорта.",
        "Geçerli bir VO kodu girin (örn: 6WB veya 2TB)." to "Введите корректный код VO (напр.: 6WB или 2TB).",
        "BMW Kodlama Motoru (Easy Mode)" to "Движок кодирования BMW (Простой режим)",
        "BMW Expert CAFD/FDL Motoru" to "Экспертный движок CAFD/FDL",
        "Kodlama Başarıyla Tamamlandı!" to "Кодирование успешно завершено!",
        "Kodlama Başarıyla Tamamlandı & Doğrulandı!" to "Кодирование завершено и проверено!",
        "Tam Desteklendi" to "Полная поддержка",
        "Kısmi (2023+ Secure Coding 2.0)" to "Частично (2023+ Secure Coding 2.0)",
        "K-Line Donanım Gerekli (2001-2007)" to "Требуется K-Line адаптер (2001-2007)",
        "BMW - i Series (Elektrikli i3, i4, i5, i7, i8, iX, iX1-3)" to "BMW - i Series (Электро i3, i4, i5, i7, i8, iX, iX1-3)",
        "Tüm kontrol üniteleri taranıyor..." to "Сканирование всех блоков управления...",
        "Aktif" to "Активная",
        "Kayıtlı" to "Сохраненная",
        "Gölge" to "Теневая",
        "Kritik" to "Критическая",
        "Uyarı" to "Предупреждение",
        "Pasif" to "Выкл.",
        "Kavrama A" to "Муфта A",
        "Kavrama B" to "Муфта B",
        "Kavrama C" to "Муфта C",
        "Kavrama D" to "Муфта D",
        "Kavrama E" to "Муфта E",
        "Sapma yok." to "Без отклонений.",
        "FDL Kodlama" to "FDL кодирование",
        "Off (Factory)" to "Выкл (Завод)",
        "Off" to "Выкл",
        "Active" to "Активно",
        "Active (Factory)" to "Активно (Завод)",
        "Active (Launch Control)" to "Активно (Launch Control)",
        "Active (Wireless)" to "Активно (Беспроводной)",
        "Split-Screen (Factory)" to "Разделённый экран (Завод)",
        "Fullscreen Active" to "Полный экран",
        "Off (No Warning)" to "Выкл (Без предупреждения)",
        "Factory Halogen" to "Заводской галоген",
        "LED Active (No Error)" to "LED Активно (Без ошибок)",
        "Silent" to "Без звука",
        "Medium (Factory)" to "Средне (Завод)",
        "Strong" to "Сильно",
        "Soft" to "Мягко",
        "Always Remember" to "Всегда запоминать",
        "Tam Destek" to "Полная поддержка",
        "Kısmi Destek (Secure Coding 2.0)" to "Частичная поддержка (Secure Coding 2.0)",
        "K-Line Donanım Gerekli (2001-2007)" to "Требуется K-Line адаптер (2001-2007)",
        "HV Kontaktör & İzolasyon Sağlam (>500 kOhm)" to "Контактор и изоляция HV в норме (>500 кОм)",
        "Dinamik Sürüş Kalibrasyonu Aktif (40-70 km/h)" to "Активна динамическая калибровка (40-70 км/ч)",
        "Motor Yağı" to "Моторное масло",
        "Motor Yağı 5W-30" to "Моторное масло 5W-30",
        "Buji Seti (4x)" to "Комплект свечей (4x)",
        "Mikrofiltre" to "Микрофильтр",
        "Fren Hidroliği" to "Тормозная жидкость",
        // FA/VO & Vehicle Equipment (RU)
        "Sport Otomatik Şanzıman (ZF 8HP)" to "Спортивная АКПП (ZF 8HP)",
        "Sport Otomatik Şanzıman" to "Спортивная АКПП",
        "Otomatik Şanzıman" to "Автоматическая КПП",
        "Steptronic 8 İleri Otomatik Şanzıman" to "8-ступенчатая АКПП Steptronic",
        "Elektrikli Cam Sunroof" to "Электрический стеклянный люк",
        "Cam Açılır Tavan (Sunroof)" to "Электрический стеклянный люк",
        "Adaptive LED Farlar" to "Адаптивные светодиодные фары",
        "Bi-Xenon Farlar" to "Биксеноновые фары",
        "Multifunctional Instrument Display (Hayalet)" to "Многофункциональная цифровая приборная панель",
        "Otomatik Start/Stop Fonksiyonu (Auto Start/Stop)" to "Функция Auto Start/Stop",
        "Direksiyon Simidi Isıtma" to "Обогрев рулевого колеса",
        "Spor Deri Direksiyon" to "Спортивное кожаное рулевое колесо",
        "M Deri Direksiyon" to "Кожаное рулевое колесо M",
        "M Sport Paket" to "Пакет M Sport",
        "İç ve Dış Otomatik Kararan Elektrokrom Aynalar" to "Внутреннее и наружные зеркала с автозатемнением",
        "Konfor Koltuklar, Elektrikli Hafızalı" to "Комфортные сиденья с электрорегулировкой и памятью",
        "Park Mesafe Kontrolü (PDC Ön/Arka)" to "Сигнализация аварийного сближения (PDC перед/зад)",
        "Gelişmiş 2 Bölgeli Otomatik Klima" to "2-зонный автоматический климат-контроль",
        "Navigasyon Sistemi Professional (HU_NBT)" to "Навигационная система Professional (HU_NBT)",
        "HiFi Hoparlör Ses Sistemi" to "Аудиосистема HiFi",
        "Akustik Yaya Koruma (IconicSounds / ASD)" to "Акустическая защита пешеходов (IconicSounds / ASD)",
        "Canlı ECU Okuması Aktif" to "Чтение ЭБУ в реальном времени активно",
        "Özel VO Opsiyonu" to "Пользовательская опция VO",
        "FEM/SZL (Direksiyon Isıtma)" to "FEM/SZL (Обогрев руля)",
        "FEM/BDC (Ambiyans Aydınlatma)" to "FEM/BDC (Атмосферная подсветка)",
        "IHKA (2-Bölge Otomatik Klima)" to "IHKA (2-зонный климат-контроль)",
        "Doğrulandı (Modüller Tutarlı)" to "Подтверждено (блоки согласованы)",
        "KM Uyumsuzluğu Tespit Edildi!" to "Обнаружено расхождение пробега!",
        "Araç Kontrol" to "Осмотр автомобиля",
        "Hafif Aşınma" to "Легкий износ",
        "Kritik Aşınma" to "Критический износ",
        "Dolum basıncı ve süresi fabrika toleransında." to "Давление и время наполнения в заводском допуске.",
        "Normal çalışma seviyesi." to "Нормальный рабочий уровень.",
        "Mükemmel sürtünme yüzeyi." to "Отличная фрикционная поверхность.",
        "Geçişler hızlı ve pürüzsüz." to "Переключения быстрые и плавные.",
        "Fiziksel OBD/UDS Bağlantısı" to "Физическое подключение OBD/UDS",
        "E-Serisi" to "E-Серия",
        "F-Serisi" to "F-Серия",
        "G-Serisi" to "G-Серия",
        "I-Serisi" to "I-Серия",
        "U-Serisi" to "U-Серия",
        "Hava Filtresi" to "Воздушный фильтр",
        "Araç Kontrolü" to "Проверка автомобиля",
        "Tam FDL + VO Kodlama" to "Полное FDL + VO кодирование",
        "Sadece FDL Kodlama" to "Только FDL кодирование",
        "Salt Okunur (Secure Coding 2.0)" to "Только чтение (Secure Coding 2.0)",
        "Şarj Basıncı Kontrolü: Basınç Çok Düşük (Boost Pressure Low)" to "Контроль давления наддува: слишком низкое давление",
        "Gaz Kelebeği Açısı — Emme Manifoldu Mutlak Basıncı Tutarsızlığı" to "Угол дроссельной заслонки — несоответствие давления во впуске",
        "USB Bağlantı Soketi 1 İletişim Hatası" to "Ошибка связи USB-порта 1"
    )

    private val phrasesEn = listOf(
        "Tam Destek (K-Line / KWP2000)" to "Full Support (K-Line / KWP2000)",
        "Tam Destek (D-CAN / KWP2000)" to "Full Support (D-CAN / KWP2000)",
        "Tam Destek (ENET / DoIP / UDS)" to "Full Support (ENET / DoIP / UDS)",
        "Tam Destek (DoIP / UDS)" to "Full Support (DoIP / UDS)",
        "Tam Destek" to "Full Support",
        "Tam FDL & TRC Kodlama" to "Full FDL & TRC Coding",
        "Tam FDL & VO Kodlama" to "Full FDL & VO Coding",
        "Tam FDL Kodlama" to "Full FDL Coding",
        "Kısıtlı (Secure Coding 2.0 — X.509 Sertifika Gerekli)" to "Restricted (Secure Coding 2.0 — X.509 Certificate Required)",
        "Pin 7+8 Köprülü Anahtarlı Adaptör" to "Pin 7+8 Bridged Switch Adapter",
        "2007 öncesi araçlarda OBD soketinde D-CAN hattı yoktur; teşhis Pin 7 ve 8 üzerinden K-Line ile yürütülür." to "Pre-2007 vehicles lack D-CAN on OBD pins 6/14; diagnostics run over dual K-Line on Pins 7 & 8.",
        "2007/03 öncesi araçlar K-Line haberleşmesi kullanır." to "Pre-03/2007 vehicles communicate over K-Line.",
        "2007/03 öncesi araçlarda D-CAN protokolü bulunmaz." to "Pre-03/2007 vehicles do not have D-CAN protocol.",
        "2017-2022 Tam / 2023+ LCI Kısmi" to "2017-2022 Full / 2023+ LCI Partial",
        "2018-2022 Tam / 2023+ Kısmi" to "2018-2022 Full / 2023+ Partial",
        "2018-2022 Tam / 2023+ LCI Secure Coding 2.0" to "2018-2022 Full / 2023+ LCI Secure Coding 2.0",
        "2019-2022 Tam Kodlama / 2023+ LCI Secure Coding 2.0" to "2019-2022 Full Coding / 2023+ LCI Secure Coding 2.0",
        "2020-2022 Tam / 2023+ LCI Secure Coding 2.0" to "2020-2022 Full / 2023+ LCI Secure Coding 2.0",
        "2021-2022 Tam / 2023+ iDrive 8 Secure Coding 2.0" to "2021-2022 Full / 2023+ iDrive 8 Secure Coding 2.0",
        "2021-2022 Tam / 2023+ Secure Coding 2.0" to "2021-2022 Full / 2023+ Secure Coding 2.0",
        "Standart ENET çalışmaz. Üzerinde switch bulunan ve Pin 7+8 köprüleyen K+DCAN USB adaptörü kullanılmalıdır." to "Standard ENET will not work. Use a K+DCAN USB adapter with Pin 7+8 bridged switch.",
        "2023 sonrası iDrive 8/8.5 MGU ekran ve BDC3 modülü kodlama kilidine sahiptir." to "2023+ iDrive 8/8.5 MGU & BDC3 modules are protected by BMW Secure Coding 2.0.",
        "iDrive 8.5 ekran ve BDC3 modülü kodlama kilidi içerir." to "iDrive 8.5 headunit & BDC3 module use BMW Secure Coding 2.0 lock.",
        "BMW AOS imzalı JWT token gereklidir; ancak teşhis, arıza silme, canlı veri ve servis rutinleri %100 çalışır." to "Requires BMW AOS signed JWT token for FDL coding; diagnostics, fault clearing, live data & service routines work 100%.",
        "Arıza tespit ve servis fonksiyonları tam etkindir." to "Diagnostics and service functions are fully supported.",
        "BDC3 ve MGU üniteleri imza gerektirir." to "BDC3 and MGU units require BMW digital signature.",
        "BMW OS 8.5 güvenlik koruması devrededir." to "BMW OS 8.5 security protection is active.",
        "BMW OS 9 bulut güvenlik protokolü devrededir." to "BMW OS 9 cloud security protocol is active.",
        "BMW OS 9 ve yeni BDC modülleri, FDL kodlama yazımında BMW merkezi sunucu imzası (X.509 token) talep eder." to "BMW OS 9 and new BDC modules require BMW central server signature (X.509 token) for FDL coding.",
        "Diagnostik %100 desteklenir." to "Diagnostics 100% supported.",
        "Diagnostik ve canlı sensörler tam açıktır." to "Diagnostics and live sensors are fully unlocked.",
        "Diagnostik ve yüksek voltaj batarya analizi tam çalışır." to "Diagnostics and high-voltage battery analysis work 100%.",
        "Diagnostik, DTC silme ve canlı telemetri %100 çalışır. Kodlama için BMW AOS sunucu oturum tokeni veya korumasız alt ECU'lar kodlanabilir." to "Diagnostics, DTC clearing & live telemetry work 100%. FDL coding requires BMW AOS server token or unprotected sub-ECUs.",
        "Diagnostik, hata analizi ve servis fonksiyonları tam etkindir." to "Diagnostics, fault analysis and service functions are fully enabled.",
        "DoIP teşhis tam fonksiyoneldir." to "DoIP diagnostics are fully functional.",
        "E85 Z4 modelleri K-Line üzerinden haberleşir." to "E85 Z4 models communicate over K-Line.",
        "Erken E65 modelleri çift K-Line hattı ve ZGM ağ geçidi kullanır." to "Early E65 models use dual K-Line and ZGM central gateway.",
        "FAAR OS 9 imza koruması vardır." to "FAAR OS 9 signature protection is active.",
        "FAAR platformu iDrive 8 eğlence ve gövde kontrol ünitesi imza gerektirir." to "FAAR platform iDrive 8 headunit and body controller require signature.",
        "iDrive 8 kavisli ekran modülü imza korumalıdır." to "iDrive 8 Curved Display module is signature protected.",
        "iDrive 8.5 imza koruması devrededir." to "iDrive 8.5 signature protection is active.",
        "iDrive 8/8.5 imza korumalıdır." to "iDrive 8/8.5 is signature protected.",
        "iDrive 8/8.5 Theatre Screen ve BDC3 modülü imza korumalıdır." to "iDrive 8/8.5 Theatre Screen and BDC3 module are signature protected.",
        "iDrive 8/9 FAAR mimarisi imza korumalıdır." to "iDrive 8/9 FAAR architecture is signature protected.",
        "K-Line haberleşmesi gerektirir." to "Requires K-Line communication.",
        "LCI (iDrive 8 Curved Display) modellerde BDC3 ve MGU üniteleri Secure Coding 2.0 korumalıdır." to "LCI (iDrive 8 Curved Display) BDC3 and MGU units use Secure Coding 2.0 protection.",
        "MGU ve BDC3 Secure Coding 2.0 korumalıdır." to "MGU and BDC3 are protected by Secure Coding 2.0.",
        "OS 9 güvenlik koruması devrededir." to "OS 9 security protection is active.",
        "OS 9 koruması devrededir." to "OS 9 protection is active.",
        "Pin 7 ve 8'i köprüleyen K+DCAN donanımı gereklidir." to "Requires K+DCAN hardware bridging Pin 7 & 8.",
        "Pin 7+8 köprülü adaptör ile bağlanılır." to "Connect using a Pin 7+8 bridged adapter.",
        "Pin 7+8 köprülü adaptör ile teşhis ve kodlama yapılabilir." to "Diagnostics and coding work via a Pin 7+8 bridged adapter.",
        "Pin 7+8 köprülü adaptör kullanılmalıdır." to "Use a Pin 7+8 bridged adapter.",
        "Pin 7+8 köprülü adaptör takılmalıdır." to "Attach a Pin 7+8 bridged adapter.",
        "Pin 7+8 switchli K+DCAN adaptörü gereklidir." to "Requires a K+DCAN adapter with Pin 7+8 switch.",
        "Pre-LCI %100 tam kodlanır. LCI modellerde teşhis ve servis %100 aktiftir." to "Pre-LCI supports 100% coding. LCI models support 100% diagnostics and service.",
        "Teşhis tam etkindir." to "Diagnostics fully enabled.",
        "Teşhis ve arıza tespiti tam açıktır." to "Diagnostics and fault detection are fully unlocked.",
        "Teşhis ve bakım tam desteklenir." to "Diagnostics and maintenance are fully supported.",
        "Teşhis ve batarya sağlık analizi tam desteklenir." to "Diagnostics and battery health analysis are fully supported.",
        "Teşhis ve servis tam açıktır." to "Diagnostics and service are fully unlocked.",
        "Teşhis, arıza analizi ve DPF/şebeke sağlık kontrolü tam açıktır." to "Diagnostics, fault analysis and DPF/network health checks are fully unlocked.",
        "Teşhis, DPF rejenerasyonu ve ZF8 analizi tam desteklenir." to "Diagnostics, DPF regeneration and ZF8 analysis are fully supported.",
        "Tüm arıza kodları, canlı veriler ve servis işlemleri aktiftir." to "All fault codes, live telemetry and service functions are active.",
        "Tüm ECU arıza tarama, canlı sensörler, CBS sıfırlama %100 açıktır." to "All ECU fault scans, live sensors and CBS resets are 100% unlocked.",
        "Yeni 5 Serisi (iDrive 8.5) tüm kontrol ünitelerinde sertifika koruması kullanır." to "New 5 Series (iDrive 8.5) uses certificate protection across all control units.",
        "Yeni X3 OS 9 işletim sistemi kullanır." to "New X3 runs BMW OS 9 operating system.",
        "Yüksek voltajlı batarya sağlığı ve teşhis tam etkindir." to "High-voltage battery health and diagnostics are fully enabled.",
        "Tam FDL + Easy Mode (2020-2022) / 2023+ Kısmi" to "Full FDL + Easy Mode (2020-2022) / 2023+ Partial",
        "Tam FDL + Easy Mode + FA/VO (CAS4, NBT, 2TB, vb.)" to "Full FDL + Easy Mode + FA/VO (CAS4, NBT, 2TB, etc.)",
        "Tam FDL + Easy Mode + FA/VO (M2 Dahil)" to "Full FDL + Easy Mode + FA/VO (Incl. M2)",
        "Tam FDL + Easy Mode + FA/VO (M3 Dahil)" to "Full FDL + Easy Mode + FA/VO (Incl. M3)",
        "Tam FDL + Easy Mode + FA/VO (M4 Dahil)" to "Full FDL + Easy Mode + FA/VO (Incl. M4)",
        "Tam FDL + Easy Mode + FA/VO (M5 Dahil)" to "Full FDL + Easy Mode + FA/VO (Incl. M5)",
        "Tam FDL + Easy Mode + FA/VO Sipariş Kodlama" to "Full FDL + Easy Mode + FA/VO Order Coding",
        "Tam FDL + Easy Mode + VO (2019-2022) / 2023+ Kısmi" to "Full FDL + Easy Mode + VO (2019-2022) / 2023+ Partial",
        "Tam FDL + Easy Mode + VO (Rex / BEV Dahil)" to "Full FDL + Easy Mode + VO (Incl. REx / BEV)",
        "Tam FDL + Easy Mode + VO" to "Full FDL + Easy Mode + VO",
        "Kısmi Destek (Secure Coding 2.0 Korumalı)" to "Partial Support (Secure Coding 2.0 Protected)",
        "Kısmi Destek (Secure Coding 2.0)" to "Partial Support (Secure Coding 2.0)",
        "Kısmi Destek (iDrive 8/9)" to "Partial Support (iDrive 8/9)",
        "K-Line Donanım Gerekli (2001-2007)" to "K-Line Hardware Required (2001-2007)",
        "DoIP / ENET Wi-Fi Adaptörü (MHD, BM3, Thor)" to "DoIP / ENET Wi-Fi Adapter (MHD, BM3, Thor)",
        "DoIP / ENET Wi-Fi Adaptörü" to "DoIP / ENET Wi-Fi Adapter",
        "DoIP Wi-Fi / Ethernet Adaptörü" to "DoIP Wi-Fi / Ethernet Adapter",
        "ENET Kablo / Wi-Fi ENET / vLinker BM Wi-Fi" to "ENET Cable / Wi-Fi ENET / vLinker BM Wi-Fi",
        "K+DCAN USB (Pin 7+8 Köprülü)" to "K+DCAN USB (Pin 7+8 Bridged)",
        "Güncelleme ve Sürümler" to "Update & Releases",
        "Geliştirici Bilgileri" to "Developer Info",
        "Performans & Dyno" to "Performance & Dyno",
        "Tümü" to "All",
        // HV Battery Health & Diagnostics
        "96 Hücre Dengelemesi Kusursuz (Delta: 24 mV < 25 mV) — SOH %97.4 Yüksek Sağlık" to "96-Cell Balance Excellent (Delta: 24 mV < 25 mV) — SOH 97.4% High Health",
        "HV Kontaktör & İzolasyon Sağlam (>500 kOhm)" to "HV Contactor & Insulation Healthy (>500 kOhm)",
        "96 Hücre Dengelemesi Kusursuz" to "96-Cell Balance Excellent",
        "Yüksek Sağlık" to "High Health",
        // ViewModel & Repository Snackbars / Operation Messages
        "Egzoz valfi modu güncellendi:" to "Exhaust flap mode updated:",
        "Egzoz valfi komutu reddedildi:" to "Exhaust flap command rejected:",
        "Active Sound Design (ASD): Açık" to "Active Sound Design (ASD): On",
        "Active Sound Design (ASD): Kapalı" to "Active Sound Design (ASD): Off",
        "kısa devre sayacı sıfırlandı ve çıkış kilidi açıldı." to "short-circuit counter reset and output unlocked.",
        "Tüm hata kodları temizlendi." to "All fault codes cleared.",
        "Tüm hata ve gölge hafızaları temizlendi." to "All error and shadow memories cleared.",
        "modülünün hata hafızası temizlendi." to "module fault memory cleared.",
        "hata kodları temizlendi." to "fault codes cleared.",
        "Kodlama tamamlandı ve yedek oluşturuldu." to "Coding completed and backup created.",
        "Kodlama başarısız" to "Coding failed",
        "kodlama başarıyla uygulandı." to "coding changes applied successfully.",
        "Kodlama sırasında hata:" to "Coding error:",
        "Expert FDL parametresi yazıldı." to "Expert FDL parameter written.",
        "FDL yazma hatası" to "FDL write error",
        "Önceki ECU kodlama yedeği geri yüklendi." to "Previous ECU coding backup restored.",
        "için önceki kodlama yedeği geri yüklendi" to "previous coding backup restored",
        "FA/VO opsiyonu eklendi:" to "FA/VO option added:",
        "Tam ECU NCD Snapshot kaydedildi." to "Full ECU NCD Snapshot saved.",
        "ZF8 EGS adaptasyonları sıfırlandı." to "ZF8 EGS adaptations reset.",
        "iDrive servis geçmişi kaydı yazıldı." to "iDrive service history record written.",
        "Android Auto sensörleri güncellendi." to "Android Auto sensors updated.",
        "Geçersiz JSON yedek dosyası." to "Invalid JSON backup file.",
        "Bu sürümde indirilebilir APK dosyası bulunamadı." to "No downloadable APK found in this release.",
        "Dışa aktarılacak paket logu yok." to "No packet logs to export.",
        "Geçerli bir VO kodu girin (örn: 6WB veya 2TB)." to "Enter a valid VO code (e.g. 6WB or 2TB).",
        "Konfor & Kilit" to "Comfort & Lock",
        "Gösterge & M/Alpina" to "Cluster & M/Alpina",
        "iDrive & Video" to "iDrive & Video",
        "Sürüş & Start-Stop" to "Driving & Start-Stop",
        "Tam araç NCD Snapshot alındı" to "Full vehicle NCD Snapshot created",
        "iDrive servis geçmişi kaydı yazıldı." to "iDrive digital service history written.",
        "iDrive dijital servis geçmişine yeni bakım kaydı işlendi" to "New service entry written to iDrive history",
        "enjektör IMA kodu" to "injector IMA code",
        "DME/DDE'ye yazıldı." to "written to DME/DDE.",
        "IMA kodu yazıldı." to "IMA code written.",
        "Silindir " to "Cylinder ",
        "ZF8 EGS adaptasyonları sıfırlandı." to "ZF8 EGS adaptations reset.",
        "ZF8 EGS şanzıman adaptasyonları sıfırlandı (ilk 50 km öğrenme sürüşü yapın)." to "ZF8 EGS transmission adaptations reset (drive 50 km to relearn).",
        "için UDS 0x11 reset/uyku komutu gönderildi." to "UDS 0x11 reset/sleep command sent.",
        "reset/uyku komutu gönderildi." to "reset/sleep command sent.",
        "adet kodlama yedeği JSON'dan içe aktarıldı." to "coding backups imported from JSON.",
        "yedek içe aktarıldı." to "backups imported.",
        "Geçersiz JSON yedek dosyası." to "Invalid JSON backup file.",
        "Bu sürümde indirilebilir APK dosyası bulunamadı." to "No downloadable APK found in this release.",
        "Android Auto sensörleri güncellendi." to "Android Auto sensors updated.",
        "Dışa aktarılacak paket logu yok." to "No packet logs to export.",
        "Geçerli bir VO kodu girin (örn: 6WB veya 2TB)." to "Enter a valid VO code (e.g. 6WB or 2TB).",
        "üzerinde başarıyla çalıştırıldı." to "executed successfully.",
        "Başarısız:" to "Failed:",
        "başarıyla bağlandı." to "connected successfully.",
        "Bağlantı kesildi." to "Disconnected.",
        "Bağlantı koptu. Otomatik kurtarma devrede..." to "Connection lost. Auto-reconnect active...",
        "Bağlantı başarıyla kurtarıldı" to "Connection recovered successfully",
        "Elektronik Park Freni (EPB) Servis Modu:" to "Electronic Parking Brake (EPB) Service Mode:",
        "Araç Kontrolü" to "Vehicle Check",
        // FA / VO Option Descriptions
        "Sport Otomatik Şanzıman (Steptronic Sport / Kulakçık & Hızlı Vites)" to "Sport Automatic Transmission (Steptronic Sport / Paddles)",
        "Direksiyondan Vites Değiştirme Kulakçıkları" to "Steering Wheel Shift Paddles",
        "Adaptif M Süspansiyon (EDC)" to "Adaptive M Suspension (EDC)",
        "Değişken Spor Direksiyon (Variable Sport Steering)" to "Variable Sport Steering",
        "Geri Görüş Kamerası (Reversing Camera)" to "Reversing Camera",
        "Otomatik Bagaj Kapağı (Automatic Tailgate)" to "Automatic Tailgate",
        "Konfor Erişim Sistemi (Comfort Access / Anahtarsız Giriş)" to "Comfort Access (Keyless Entry)",
        "Elektrikli Cam Tavan / Sunroof" to "Electric Glass Sunroof",
        "Hafızalı Elektrikli Konfor Koltuklar (Comfort Seats)" to "Electric Comfort Seats with Memory",
        "Sürücü & Yolcu Spor Koltuklar (Sport Seats)" to "Front Sport Seats",
        "Gelişmiş Ortam Ambiyans Aydınlatması (Ambient Light)" to "Ambient Interior Lighting",
        "Ön ve Arka Park Mesafe Kontrolü (PDC)" to "Front & Rear Park Distance Control (PDC)",
        "Gelişmiş Otomatik Klima (2-Bölge IHKA)" to "2-Zone Automatic Climate Control (IHKA)",
        "Adaptif LED Farlar (Adaptive Full LED Headlights)" to "Adaptive Full LED Headlights",
        "LED Sis Farları (LED Fog Lights)" to "LED Fog Lights",
        "Otomatik Uzun Far Asistanı (High-Beam Assistant)" to "High-Beam Assistant",
        "Sürüş Asistanı (Driving Assistant - Şerit Takip / Çarpışma Önleme)" to "Driving Assistant (Lane Departure / Collision Warning)",
        "Sürüş Asistanı Plus (Driving Assistant Plus / Stop&Go ACC)" to "Driving Assistant Plus (Stop&Go ACC)",
        "Stop&Go Fonksiyonlu Aktif Hız Sabitleyici (Active Cruise Control)" to "Active Cruise Control with Stop&Go",
        "Çevre Görüş Kamera Sistemi (Surround View)" to "Surround View Camera System",
        "Navigasyon Sistemi Business (Navigation Business)" to "Navigation System Business",
        "Navigasyon Sistemi Professional (NBT / MGU Professional)" to "Navigation System Professional (NBT / MGU)",
        "Head-Up Display (Ön Cama Bilgi Yansıtma)" to "Head-Up Display (HUD)",
        "HiFi Hoparlör Sistemi (HiFi Audio System)" to "HiFi Loudspeaker System",
        "Harman Kardon Surround Ses Sistemi (Harman Kardon Top HiFi)" to "Harman Kardon Surround Sound System",
        "Apple CarPlay Hazırlığı & Entegrasyonu" to "Apple CarPlay Preparation",
        "Gelişmiş Akıllı Telefon Bağlantısı & Bluetooth Audio" to "Enhanced Smartphone Connectivity & Bluetooth Audio",
        "Genişletilmiş Gösterge Paneli (Extended Black Panel)" to "Instrument Cluster with Extended Contents (6WA)",
        "Çok Fonksiyonlu Dijital Hayalet Gösterge (Multifunctional Digital Display)" to "Multifunctional Digital Instrument Display (6WB)",
        "Canlı ECU Okuması Aktif" to "Live ECU Readout Active",
        "Özel VO Opsiyonu" to "Custom VO Option",
        "BMW Fabrika Opsiyonu" to "BMW Factory Option",
        "Elektrikli Bagaj" to "Power Tailgate",
        "Direksiyon Isıtma" to "Heated Steering Wheel",
        "Cam Sunroof" to "Glass Sunroof",
        "Konfor Koltuk" to "Comfort Seats",
        "Spor Koltuk" to "Sport Seats",
        "Ambiyans Aydınlatma" to "Ambient Lighting",
        "2-Bölge Otomatik Klima" to "2-Zone Auto Climate",
        // Coding Categories & FSC Status & Coding Presets
        "Konfor & Kilit" to "Comfort & Locks",
        "Konfor & Aynalar" to "Comfort & Mirrors",
        "Gösterge & M/Alpina" to "Cluster & M/Alpina",
        "Multimedya & iDrive" to "Multimedia & iDrive",
        "Sürüş & Start-Stop" to "Driving & Start-Stop",
        "Güvenlik & İkaz" to "Safety & Warnings",
        "LED Dönüşüm (Ampul Arıza)" to "LED Conversion (Bulb Checks)",
        "Speed Limit Info (SLI / Trafik İşareti)" to "Speed Limit Info (SLI / Traffic Sign)",
        "Voice Recognition (Sprachverarbeitung)" to "Voice Recognition",
        "Kalibre Edildi (Dinamik Öğrenme %100)" to "Calibrated (Dynamic Learning 100%)",
        "Dinamik Kalibrasyon Aktif (%100)" to "Dynamic Calibration Active (100%)",
        "Dinamik Kalibrasyon Başlatıldı" to "Dynamic Calibration Started",
        "USB Bağlantı Soketi 1 İletişim Hatası" to "USB Connection Port 1 Communication Fault",
        "Kolçak içi USB arabiriminde geçici hat kesintisi kaydedildi." to "Temporary line interruption logged on center console USB interface.",
        "Gölge arıza kaydı — doğrudan işlevsel arıza yoksa silinebilir." to "Shadow fault record — safe to clear if no functional issue is present.",
        "1) Canlı veriden DPF Egzoz Karşı Basıncı ve Kül Miktarını kontrol edin.\n2) Akü/yakıt yeterliyse Servis sekmesinden zorunlu DPF Rejenerasyonu başlatın." to "1) Check DPF Exhaust Backpressure and Ash Mass in Live Data.\n2) If fuel/battery allow, start forced DPF Regeneration from Service tab.",
        "1) Diverter valf (hava tahliye) diyaframında yırtık kontrolü yapın.\n2) Elektronik wastegate aktüatör kolunun hareket serbestliğini doğrulayın." to "1) Inspect diverter valve diaphragm for tears.\n2) Verify electronic wastegate actuator rod moves freely.",
        "1) Emme manifoldu ve intercooler boru bağlantılarında duman testi ile hava kaçağı arayın.\n2) Gaz kelebeği gövdesi karbon temizliği yapın." to "1) Smoke-test intake manifold and intercooler pipes for air leaks.\n2) Clean carbon buildup from throttle body.",
        "1) Kapı kolu Comfort Access sensörlerinde nem/kısa devre kontrolü yapın.\n2) Akü yaşı > 4 yıl ise IBS akü sağlık ölçümünü doğrulayın." to "1) Check Comfort Access door handle sensors for moisture/short.\n2) Verify IBS battery health if battery is older than 4 years.",
        "1) Vakum hatları ve basınç dönüştürücü selenoidleri (boost solenoids) test edin.\n2) Charge-pipe çatlağı ve wastegate rattle boşluğunu kontrol edin." to "1) Test vacuum lines and boost pressure converter solenoids.\n2) Inspect charge-pipe for cracks and wastegate play.",
        "Araç kilitliyken 80 mA üzeri parazit akım çekimi tespit edildi (muhtemel Comfort Access kapı kolu)." to "Parasitic draw over 80 mA detected while locked (likely Comfort Access door handle).",
        "Bilgi / Gölge hafıza (Info Memory) — geçici LIN veri yolu cevapsızlığı." to "Info / Shadow memory — temporary LIN bus timeout.",
        "Bilgi hafızası — soğuk başlangıçta Valvetronic eksantrik mili kalibrasyonu yenilendi." to "Info memory — Valvetronic eccentric shaft calibration refreshed on cold start.",
        "Bilgi hafızası: Sağ kapı altı projeksiyon LED devresinde anlık akım piki." to "Info memory: momentary current spike on right puddle projection LED circuit.",
        "Downpipe/katalizör durumu ve arka O2 sensör tepkisini canlı veride inceleyin." to "Inspect downpipe/catalyst condition and post-cat O2 sensor response in Live Data.",
        "DPF diferansiyel basınç değeri nominal aralığın üst sınırına yaklaştı (kurum yükü 34.8 g)." to "DPF differential pressure approached upper nominal limit (soot mass 34.8 g).",
        "Hava kütlesi hesaplama modeli ile MAP sensörü okuması arasında sapma." to "Deviation between calculated air mass model and MAP sensor reading.",
        "İstenen 0.62 bar takviye basıncına ulaşılamadı (ölçülen 0.34 bar)." to "Requested 0.62 bar boost pressure not reached (measured 0.34 bar).",
        "İstenen basınç ile ölçülen basınç sapması > 350 mbar (N20 Diverter valf kontrolü)." to "Target vs. actual boost pressure deviation > 350 mbar (check N20 diverter valve).",
        "Lambda sonrası sensör salınımı katalizör yaşlanmasına işaret ediyor." to "Post-cat lambda sensor oscillation indicates catalyst aging.",
        "Mekanik takılma yoksa ve hata aktifleşmiyorsa yalnızca bilgi amaçlı kayıttır; temizlenebilir." to "Informational log if no mechanical binding occurs; safe to clear.",
        "Normal adaptasyon kaydıdır; rölanti dalgalanması yoksa işlem gerekmez." to "Normal adaptation record; no action needed if idle is stable.",
        "Ses/iDrive kesintisi yaşanmıyorsa temizlenip izlenebilir." to "Safe to clear and monitor if no audio/iDrive dropout occurs.",
        "Soğuk çalıştırmada MOST fiber optik halka geçici olarak yeniden başlatıldı." to "MOST fiber-optic ring temporarily restarted during cold start.",
        "Soket nemi kontrol edilebilir; kalıcı kilit oluşmamışsa temizlenebilir." to "Check connector for moisture; safe to clear if no permanent lock is set.",
        "Tavan anten bağlantısı ve TCB yedek batarya voltajını kontrol edin." to "Check roof antenna connection and TCB backup battery voltage.",
        "Tavan köpekbalığı anten (Shark Fin) su sızdırmazlığı ve TCB yedek pil durumunu kontrol edin." to "Inspect roof shark-fin antenna water seal and TCB backup battery health.",
        "Telematik bağlantı anten devresinde geçici yüksek direnç algılandı." to "Temporary high resistance detected in telematics antenna circuit.",
        "Telematik bağlantı anten devresinde geçici yüksek empedans kaydedildi." to "Temporary high impedance logged in telematics antenna circuit.",
        // Scan All ECUs Operation Dialog & Progress Messages
        "BMW Diagnostik Taraması" to "BMW Diagnostic Scan",
        "Tarama Başarıyla Tamamlandı!" to "Scan Completed Successfully!",
        "Fiziksel Tarama Tamamlandı!" to "Physical Scan Completed!",
        "ECU İletişimi Başlatılıyor..." to "Initializing ECU Communication...",
        "ECU ağacı taranıyor..." to "Scanning ECU tree...",
        "UDS 0x19 Arıza Hafızası, SWE ve KM DID okunuyor..." to "Reading UDS 0x19 Fault Memory, SWE & Mileage DID...",
        "UDS 0x19 Fiziksel DTC, SWE ve KM DID okunuyor..." to "Reading Physical UDS 0x19 DTC, SWE & Mileage DID...",
        "DTC & KM okunuyor..." to "reading DTC & Mileage...",
        "DTC & SVT sorgulanıyor..." to "querying DTC & SVT...",
        "modül sorgulanacak" to "modules queued",
        "ECU tarandı," to "ECUs scanned,",
        "ECU yanıt verdi," to "ECUs responded,",
        "arıza kaydı tespit edildi." to "fault code(s) detected.",
        "Tarama tamamlandı" to "Scan completed",
        "kayıt)" to "faults)",
        // Live Sensor & PID Names (Select Modules & Live Sensors dialog)
        "Motor Devri" to "Engine RPM",
        "Araç Hızı" to "Vehicle Speed",
        "Turbo Boost Basıncı" to "Turbo Boost Pressure",
        "Soğutma Suyu Sıcaklığı" to "Coolant Temperature",
        "Motor Yağı Sıcaklığı" to "Engine Oil Temperature",
        "Emme Havası (IAT)" to "Intake Air Temp (IAT)",
        "Yakıt Rail Basıncı" to "Fuel Rail Pressure",
        "Motor Yükü" to "Engine Load",
        "Gaz Kelebeği Pozisyonu" to "Throttle Position",
        "Akü / Alternatör Voltajı" to "Battery / Alternator Voltage",
        "ZF8 Şanzıman Yağı" to "ZF8 Transmission Oil Temp",
        "DPF Fark Basıncı" to "DPF Differential Pressure",
        "DPF Kurum Yükü (Soot)" to "DPF Soot Mass",
        "Son DPF Rejenerasyonu" to "Distance Since Last DPF Regen",
        "Enjektör 1 Sapması" to "Injector 1 Correction",
        "Enjektör 2 Sapması" to "Injector 2 Correction",
        "Enjektör 3 Sapması" to "Injector 3 Correction",
        "Enjektör 4 Sapması" to "Injector 4 Correction",
        "Hedef Boost Basıncı" to "Target Boost Pressure",
        "Alternatör Yükü" to "Alternator Load",
        "Ateşleme Avans Düzeltme (Cyl 1)" to "Ignition Timing Correction (Cyl 1)",
        "Ateşleme Avans Düzeltme (Cyl 2)" to "Ignition Timing Correction (Cyl 2)",
        "Ateşleme Avans Düzeltme (Cyl 3)" to "Ignition Timing Correction (Cyl 3)",
        "Ateşleme Avans Düzeltme (Cyl 4)" to "Ignition Timing Correction (Cyl 4)",
        "Ateşleme Avans Düzeltme (Cyl 5)" to "Ignition Timing Correction (Cyl 5)",
        "Ateşleme Avans Düzeltme (Cyl 6)" to "Ignition Timing Correction (Cyl 6)",
        "Uzun Yakıt Trimi (LTFT)" to "Long-Term Fuel Trim (LTFT)",
        "Kısa Yakıt Trimi (STFT)" to "Short-Term Fuel Trim (STFT)",
        "Lambda / AFR Karışım" to "Lambda / AFR Mixture",
        "VANOS Emme Hedef Açısı" to "VANOS Intake Target Angle",
        "VANOS Emme Gerçek Açısı" to "VANOS Intake Actual Angle",
        "HPFP Hedef Yakıt Basıncı" to "HPFP Target Fuel Pressure",
        "HPFP Gerçek Yakıt Basıncı" to "HPFP Actual Fuel Pressure",
        "Toplam Misfire Sayacı" to "Total Misfire Counter",
        // FRM / FEM / BDC Short-Circuit Channels
        "Sol Kısa Far (Low Beam L)" to "Left Low Beam Headlight",
        "Sağ Kısa Far (Low Beam R)" to "Right Low Beam Headlight",
        "Sol Angel Eyes / DRL Çıkışı" to "Left Angel Eyes / DRL Output",
        "Arka Plaka Aydınlatması" to "Rear License Plate Lighting",
        "Sağ Ön Sis Farı Çıkışı" to "Right Front Fog Light Output",
        // FSC Read Status & Actuator Test Snackbars
        "FSC aktivasyon sertifikası durumu okundu." to "FSC activation certificate statuses read.",
        "aktüatör testi aktif edildi." to "actuator test activated (UDS 0x2F).",
        "Reddedildi:" to "Rejected:",
        "Radyatör Soğutma Fanı (%80 Test)" to "Radiator Cooling Fan (80% Test)",
        "Düşük Basınç Yakıt Pompası (EKPS)" to "Low Pressure Fuel Pump (EKPS)",
        "Egzoz Flapı Aç/Kapa Testi" to "Exhaust Flap Open/Close Test",
        "Gösterge İbre & LED Testi (Sweep)" to "Instrument Cluster Gauge & LED Sweep",
        "Angel Eyes & Far Selamlama Testi" to "Angel Eyes & DRL Welcome Test",
        "KAFAS Kamera Isıtıcısı (Defrost)" to "KAFAS Camera Heater (Defrost)",
        "ACC Radar Sensörü Açı & Sapma Ölçümü" to "ACC Radar Angular Offset Readout",
        "HV Piromekanik Güvenlik Sigortası Kontrolü" to "HV Pyro-Fuse Safety Circuit Check",
        "Kabul Edildi" to "Accepted",
        "Accepted (Aktif)" to "Accepted (Active)",
        "Rejected (Reddedildi)" to "Rejected",
        "Expired (Süresi Doldu)" to "Expired",
        "Not Loaded (Yüklü Değil)" to "Not Loaded",
        "ZF 8HP Adaptasyonları Mükemmel — Sürtünme balataları ve mekatronik valf gövdesi nominal aralıkta." to "ZF 8HP Adaptations Excellent — Clutch packs and mechatronic valve body within nominal range.",
        "Reddedildi" to "Rejected",
        "Süresi Doldu" to "Expired",
        "Yüklü Değil" to "Not Loaded",
        "2TB Sport Otomatik Şanzıman & Launch Control" to "2TB Sport Automatic Transmission & Launch Control",
        "Daha hızlı vites geçişleri, sport vites algoritması ve kalkış kontrolü (LC) açar." to "Enables faster shifts, sport shift map and Launch Control (LC).",
        "Direksiyon Vites Kulakçıkları (Paddle Shift)" to "Steering Wheel Shift Paddles",
        "Direksiyondaki F1 vites kulakçığı fonksiyonunu aktif eder." to "Activates steering wheel F1 paddle shifters.",
        "Acil Frende Çakar Stop Lambaları (BFD)" to "Brake Force Display (Flashing Brake Lights)",
        "Ani ve sert frenlemede arka fren lambalarını hızlı çakar moduna geçirir." to "Flashes rear brake lights rapidly during hard emergency braking.",
        "Aktif Ses Tasarımı (ASD) Yapay Motor Sesi" to "Active Sound Design (ASD) Synthetic Engine Sound",
        "Hoparlörlerden verilen yapay motor sesini kapatır veya M-Power profiline alır." to "Disables synthetic cabin engine sound or switches to M-Power profile.",
        "Akustik Kilitleme / Kilit Açma Bip Sesi" to "Acoustic Lock / Unlock Beep Confirmation",
        "DWA sireninden kilitlemede 1 bip, açmada 2 bip onayı verir." to "Sounds 1 beep on lock and 2 beeps on unlock via DWA alarm siren.",
        "Ambiyans Aydınlatması Özel Renkleri" to "Custom Ambient Lighting Colors",
        "İç konsol ve kapı LED'leri için fabrika dışı özel renk profillerini aktif eder." to "Enables custom non-factory color profiles for interior ambient LEDs.",
        "Angel Eyes / DRL Gündüz Parlaklığı" to "Angel Eyes / DRL Brightness",
        "Kısalar açıkken LED halkaların parlaklık oranını ayarlar." to "Adjusts LED halo ring brightness when low beams are on.",
        "Arka Stop LED'leri Gündüz Aktif" to "Rear Taillights Active with DRL",
        "Gündüz farlarıyla birlikte arka stopların da yanmasını sağlar." to "Keeps rear LED taillights illuminated together with front DRLs.",
        "Auto Start-Stop Son Durum Hafızası" to "Auto Start-Stop Last State Memory",
        "Auto Start-Stop Varsayılan Kapalı" to "Auto Start-Stop Off by Default",
        "Her çalıştırmada Start-Stop otomatik kapalı başlar." to "Starts with Auto Start-Stop disabled on every ignition cycle.",
        "Başlangıç Sürüş Modu (Eco/Comfort/Sport)" to "Default Startup Driving Mode (Eco/Comfort/Sport)",
        "Emniyet Kemeri İkaz Sesi (Sürücü)" to "Seatbelt Reminder Chime (Driver)",
        "Emniyet Kemeri İkaz Sesi (Yolcu)" to "Seatbelt Reminder Chime (Passenger)",
        "ACSM sürücü emniyet kemeri sesli uyarısını yönetir." to "Controls ACSM driver seatbelt audible warning.",
        "ACSM ön yolcu emniyet kemeri sesli uyarısını yönetir." to "Controls ACSM front passenger seatbelt audible warning.",
        "Geri Viteste Kapı Kolu LED'leri" to "Door Handle LEDs in Reverse",
        "Geri vitese takıldığında dış kapı kolu aydınlatmalarını yakar." to "Turns on exterior door handle LEDs when reverse gear is engaged.",
        "Geri Viteste Sağ Ayna Eğilme Açısı" to "Passenger Mirror Tilt Angle in Reverse",
        "Kaldırım parkında sağ aynanın aşağı eğilme oranını ayarlar." to "Adjusts downward tilt angle of passenger mirror when reversing.",
        "Gösterge Açılış & Tema Logosu" to "Cluster Startup Logo & Theme",
        "Gösterge paneli açılış logosunu ve yazı tipini değiştirir." to "Changes instrument cluster boot logo and gauge styling.",
        "Kadranda Gerçek Dijital Hız (km/h)" to "Digital Speedometer in Cluster (km/h)",
        "Gerçek Hız Sapma Düzeltmesi" to "True Speedometer Correction",
        "Kadran hızının GPS hızına yakın gerçek değer göstermesini sağlar." to "Removes factory speedometer over-read to match true GPS speed.",
        "iDrive Açılış Yasal Uyarı Ekranını Kapat" to "Disable iDrive Startup Legal Disclaimer",
        "Her çalıştırmada çıkan güvenlik uyarısını kaldırır." to "Removes the startup safety disclaimer popup on iDrive.",
        "iDrive Başlangıç Animasyonu" to "iDrive Boot Animation",
        "Ekran açılış logosunu M Performance veya Alpina yapar." to "Sets iDrive startup screen animation to M Performance or Alpina.",
        "iDrive Spor Göstergeler (HP & Nm)" to "iDrive Sport Displays (HP & Nm)",
        "iDrive ekranında anlık beygir gücü ve tork kadranlarını aktif eder." to "Enables live horsepower and torque gauges on iDrive screen.",
        "iDrive Uyarı Sesi Paketi (BMW / Rolls-Royce)" to "iDrive Warning Chime Pack (BMW / Rolls-Royce)",
        "Karşılama Işıkları (Welcome Lights)" to "Welcome Lights",
        "Karşılama Işıkları Süresi" to "Welcome Lights Duration",
        "Kısa Far LED Dönüşümü & Arıza İptali" to "Low Beam LED Conversion & Bulb Check Disable",
        "Kısa farlara takılan LED ampullerin titremesini ve arızasını önler." to "Prevents flickering and bulb-out errors for aftermarket LED low beams.",
        "Klima (IHKA) Son Durum Hafızası" to "Climate Control (IHKA) Last State Memory",
        "İç Hava Sirkülasyon Hafızası" to "Air Recirculation Memory",
        "Kapı Açılınca Cam Kapanmasını Durdurma" to "Keep Windows Closing When Door Opens",
        "Kapı açıldığında tek dokunuş cam kalkışını kesmez." to "Prevents one-touch window roll-up from stopping when opening a door.",
        "Kapı Açılınca iDrive & Radyoyu Kapat" to "Turn Off iDrive & Radio on Door Open",
        "Easy Entry Koltuk Geri Çekilme" to "Easy Entry Seat Slide Back",
        "İniş ve binişi kolaylaştırmak için koltuğu otomatik geriye alır." to "Automatically slides driver seat back for easier entry and exit.",
        "Egzoz Valfi Sport Modda Tam Açık" to "Exhaust Flap Fully Open in Sport Mode",
        "Head-Up Display (HUD) Sinyal Gösterimi" to "Turn Signals in Head-Up Display (HUD)",
        "Ayak Bölmesi Düğmesinden Bagaj Kapatma" to "Close Tailgate from Footwell Switch",
        "İç konsol düğmesinden elektrikli bagajı kapatır." to "Allows closing power tailgate from interior footwell switch.",
        "Elektrikli bagajı kumandadan basılı tutmadan tek basışla kapatır." to "Closes power tailgate with one click on key fob without holding.",
        "Far Yıkama Fıskiyesini Kapat" to "Disable Headlight Washers",
        "Akü Tipi & Kapasitesi Tanıtımı" to "Battery Type & Capacity Coding",
        "Araç enerji yönetimine yeni akü sınıfını kaydeder." to "Registers new battery class in vehicle energy management.",
        "Fabrika (Açık)" to "Factory (On)",
        "Fabrika (Sıfırla)" to "Factory (Reset)",
        "Fabrika Halojen Kontrolü" to "Factory Halogen Check",
        "Fabrika Haritası" to "Factory Map",
        "Kapalı (Fabrika)" to "Off (Factory)",
        "Kapalı (0 sn)" to "Off (0s)",
        "Anında (0.0 sn)" to "Instant (0.0s)",
        "0.5 sn Hızlı" to "0.5s Fast",
        "Basılı Tut (Fabrika)" to "Hold (Factory)",
        "Devre Dışı (Tasarruf)" to "Disabled (Economy)",
        "Gerçek Hız (0 Sapma)" to "True Speed (0 Offset)",
        "Çakar Flaşör Aktif (5 Hz)" to "Rapid Flash Active (5 Hz)",
        "Basınç ve Sıcaklık Aktif (°C)" to "Pressure & Temp Active (°C)",
        "Buz Beyazı" to "Ice White",
        "Klasik Turuncu/Kırmızı" to "Classic Amber/Red",
        "90Ah Kurşun-Asit" to "90Ah Lead-Acid",
        "E-Serisi" to "E-Series",
        "F-Serisi" to "F-Series",
        "G-Serisi" to "G-Series",
        "I-Serisi" to "I-Series",
        "U-Serisi" to "U-Series",
        "Fiziksel OBD/UDS Bağlantısı" to "Physical OBD/UDS Connection",
        "Kilit Açmada Otomatik Ayna Açma" to "Auto Unfold Mirrors on Unlock",
        "Araç kilidi açıldığında yan aynaları otomatik açar." to "Automatically unfolds side mirrors when unlocking the vehicle.",
        "Hareket Halinde Video (Video in Motion)" to "Video in Motion (VIM)",
        "iDrive ekranında sürüş esnasında USB video oynatım kilidini açar." to "Unlocks USB video playback on iDrive screen while driving.",
        "Fabrika Kilidi (3 km/h)" to "Factory Lock (3 km/h)",
        "Limitsiz (255 km/h)" to "Unlimited (255 km/h)",
        "Otomatik Start/Stop Hafızası" to "Auto Start/Stop Memory",
        "Son Start/Stop durumunu kontak kapatıldığında hafızada tutar." to "Remembers the last Auto Start/Stop setting across ignition cycles.",
        "Dijital Hız Göstergesi (KOMBI)" to "Digital Speedometer (KOMBI)",
        "Gösterge panelinde anlık dijital hız bilgisini etkinleştirir." to "Enables real-time digital speed readout on the instrument cluster.",
        "M Performance Açılış Animasyonu" to "M Performance Startup Animation",
        "iDrive açılışında M Performance animasyonunu gösterir." to "Displays M Performance boot animation on iDrive startup.",
        "Sinyal Sayısı (Tek Dokunuş)" to "One-Touch Turn Signal Count",
        "Tek dokunuşta yanıp sönen sinyal sayısını ayarlar." to "Configures blink count for one-touch lane change signal.",
        "3 Sinyal" to "3 Blinks",
        "5 Sinyal" to "5 Blinks",
        "Ayak Bölmesi Modülü" to "Footwell Module",
        "Motor Yönetimi" to "Engine Management",
        "Elektronik Şanzıman Yönetimi" to "Electronic Transmission Control",
        "Dinamik Denge Kontrolü" to "Dynamic Stability Control",
        "Gösterge Tablosu" to "Instrument Cluster",
        "Merkezi Ağ Geçidi" to "Central Gateway",
        "Kavrama " to "Clutch ",
        "Motor Yağı" to "Engine Oil",
        "Buji Seti" to "Spark Plug Set",
        "Mikrofiltre" to "Microfilter",
        "Fren Hidroliği" to "Brake Fluid",
        "Hava Filtresi" to "Air Filter",
        "Kayıtlı" to "Stored",
        "Aktif" to "Active",
        "Pasif" to "Inactive",
        "Tam ECU NCD Snapshot" to "Full ECU NCD Snapshot",
        "Toplu kodlama öncesi otomatik yedek" to "Auto-backup before batch coding",
        "Kodlama öncesi otomatik yedek" to "Auto-backup before coding",
        "Expert FDL öncesi otomatik yedek" to "Auto-backup before Expert FDL coding",
        "VO kodlama öncesi otomatik yedek" to "Auto-backup before VO coding",
        "öncesi otomatik yedek" to "auto-backup before write",
        "öncesi yedek" to "pre-write backup",
        "VO Eklendi" to "VO Option Added",
        "Canlı NCD okuma yedeği" to "Live NCD read backup"
    )

    private val phrasesAz = listOf(
        "Tam Destek" to "Tam Dəstək",
        "Tam FDL & TRC Kodlama" to "Tam FDL və TRC Kodlaşdırma",
        "Tam FDL & VO Kodlama" to "Tam FDL və VO Kodlaşdırma",
        "Pin 7+8 Köprülü Anahtarlı Adaptör" to "Pin 7+8 Körpülü Açarlı Adapter",
        "K+DCAN USB (Pin 7+8 Köprülü)" to "K+DCAN USB (Pin 7+8 Körpülü)",
        "DoIP / ENET Wi-Fi Adaptörü" to "DoIP / ENET Wi-Fi Adapteri",
        "DoIP Wi-Fi / Ethernet Adaptörü" to "DoIP Wi-Fi / Ethernet Adapteri",
        "ENET Kablo / Wi-Fi ENET / vLinker BM Wi-Fi" to "ENET Kabel / Wi-Fi ENET / vLinker BM Wi-Fi",
        "Kısmi Destek (Secure Coding 2.0 Korumalı)" to "Qismən Dəstək (Secure Coding 2.0 Qorumalı)",
        "Kısmi Destek (Secure Coding 2.0)" to "Qismən Dəstək (Secure Coding 2.0)",
        "Kısmi Destek (iDrive 8/9)" to "Qismən Dəstək (iDrive 8/9)",
        "K-Line Donanım Gerekli (2001-2007)" to "K-Line Avadanlıq Tələb Olunur (2001-2007)",
        "Güncelleme ve Sürümler" to "Yeniləmə & Buraxılışlar",
        "Geliştirici Bilgileri" to "Tərtibatçı Məlumatları",
        "Performans & Dyno" to "Performans & Dyno",
        "Tümü" to "Hamısı",
        "96 Hücre Dengelemesi Kusursuz (Delta: 24 mV < 25 mV) — SOH %97.4 Yüksek Sağlık" to "96 Hüceyrə Balansı Mükəmməl (Delta: 24 mV < 25 mV) — SOH 97.4% Yüksək Sağlamlıq",
        "HV Kontaktör & İzolasyon Sağlam (>500 kOhm)" to "HV Kontaktor və İzolyasiya Sağlamdır (>500 kOhm)",
        "Egzoz valfi modu güncellendi:" to "Səsboğucu qapağı rejimi yeniləndi:",
        "Active Sound Design (ASD): Açık" to "Active Sound Design (ASD): Açıq",
        "Active Sound Design (ASD): Kapalı" to "Active Sound Design (ASD): Bağlı",
        "Tüm hata kodları temizlendi." to "Bütün xəta kodları təmizləndi.",
        "Kodlama tamamlandı ve yedek oluşturuldu." to "Kodlaşdırma tamamlandı və ehtiyat nüsxə yaradıldı.",
        "Expert FDL parametresi yazıldı." to "Expert FDL parametri yazıldı.",
        "ZF8 EGS adaptasyonları sıfırlandı." to "ZF8 EGS adaptasiyaları sıfırlandı.",
        "iDrive servis geçmişi kaydı yazıldı." to "iDrive xidmət tarixçəsi qeydi yazıldı.",
        "Silindir " to "Silindr ",
        "IMA kodu yazıldı." to "IMA kodu yazıldı.",
        "üzerinde başarıyla çalıştırıldı." to "üzərində uğurla icra edildi.",
        "başarıyla bağlandı." to "uğurla qoşuldu.",
        "Bağlantı kesildi." to "Bağlantı kəsildi.",
        "Araç Kontrolü" to "Avtomobil Yoxlanışı",
        "Konfor & Kilit" to "Komfort və Kilid",
        "Aydınlatma" to "İşıqlandırma",
        "Gösterge & M/Alpina" to "Cihaz Paneli & M/Alpina",
        "Sürüş & Start-Stop" to "Sürüş & Start-Stop",
        "Speed Limit Info (SLI / Trafik İşareti)" to "Sürət Həddi Məlumatı (SLI / Yol Nişanı)",
        "Kalibre Edildi (Dinamik Öğrenme %100)" to "Kalibrləndi (Dinamik Öyrənmə 100%)",
        "USB Bağlantı Soketi 1 İletişim Hatası" to "USB Bağlantı Portu 1 Rabitə Xətası",
        "Kolçak içi USB arabiriminde geçici hat kesintisi kaydedildi." to "Qoltuqaltı USB interfeysində müvəqqəti xətt kəsilməsi qeydə alındı.",
        "Gölge arıza kaydı — doğrudan işlevsel arıza yoksa silinebilir." to "Kölgə xəta qeydi — birbaşa funksional problem yoxdursa silinə bilər.",
        "BMW Diagnostik Taraması" to "BMW Diaqnostika Skanı",
        "Tarama Başarıyla Tamamlandı!" to "Skan Uğurla Tamamlandı!",
        "Fiziksel Tarama Tamamlandı!" to "Fiziki Skan Tamamlandı!",
        "ECU tarandı," to "ECU skan edildi,",
        "ECU yanıt verdi," to "ECU cavab verdi,",
        "arıza kaydı tespit edildi." to "xəta qeydi aşkarlandı.",
        "Motor Devri" to "Mühərrik Dövriyyəsi",
        "Araç Hızı" to "Avtomobil Sürəti",
        "Turbo Boost Basıncı" to "Turbo Təzyiqi (Boost)",
        "Soğutma Suyu Sıcaklığı" to "Soyutma Mayesi Temperaturu",
        "Motor Yağı Sıcaklığı" to "Mühərrik Yağı Temperaturu",
        "Akü / Alternatör Voltajı" to "Akkumulyator / Generator Gərginliyi",
        "Sol Kısa Far (Low Beam L)" to "Sol Yaxın İşıq Farası",
        "Sağ Kısa Far (Low Beam R)" to "Sağ Yaxın İşıq Farası",
        "Sol Angel Eyes / DRL Çıkışı" to "Sol Angel Eyes / DRL Çıxışı",
        "Arka Plaka Aydınlatması" to "Arxa Nömrə İşıqlandırması",
        "Sağ Ön Sis Farı Çıkışı" to "Sağ Ön Duman Farası Çıxışı",
        "FSC aktivasyon sertifikası durumu okundu." to "FSC aktivasiya sertifikatı statusu oxundu.",
        "aktüatör testi aktif edildi." to "aktuator testi aktiv edildi (UDS 0x2F).",
        "Reddedildi:" to "Rədd edildi:",
        "Kapalı" to "Bağlı",
        "Açık" to "Açıq",
        "Kısmi" to "Qismən",
        "Kodlama" to "Kodlaşdırma",
        "Teşhis" to "Diaqnostika",
        "Adaptörü" to "Adapteri",
        "Dahil" to "Daxil",
        "2007 öncesi araçlarda OBD soketinde D-CAN hattı yoktur; teşhis Pin 7 ve 8 üzerinden K-Line ile yürütülür." to "2007-dən əvvəlki avtomobillərdə D-CAN xətti yoxdur; diaqnostika Pin 7 və 8 üzərindən K-Line ilə aparılır.",
        "Standart ENET çalışmaz. Üzerinde switch bulunan ve Pin 7+8 köprüleyen K+DCAN USB adaptörü kullanılmalıdır." to "Standart ENET işləmir. Pin 7+8 açarı körpülənmiş K+DCAN USB adapteri istifadə olunmalıdır.",
        "Kavrama " to "Mufta ",
        "Motor Yağı" to "Mühərrik Yağı",
        "Buji Seti" to "Şam Dəsti",
        "Mikrofiltre" to "Mikrofiltr",
        "Fren Hidroliği" to "Əyləc Mayesi",
        "Hava Filtresi" to "Hava Filtri",
        "Kayıtlı" to "Yaddaşda",
        "Aktif" to "Aktiv",
        "Pasif" to "Passiv",
        // Extended Technical DTC & ISTA Guidance (AZ)
        "DPF diferansiyel basınç değeri nominal aralığın üst sınırına yaklaştı" to "DPF diferensial təzyiq dəyəri nominal həddin yuxarı sərhədinə yaxınlaşdı",
        "Araç kilitliyken 80 mA üzeri parazit akım çekimi tespit edildi" to "Avtomobil kilidli olarkən 80 mA-dan yuxarı parazit cərəyan sərfi aşkarlandı",
        "Bilgi / Gölge hafıza (Info Memory)" to "Məlumat / Kölgə yaddaşı (Info Memory)",
        "Soğuk çalıştırmada MOST fiber optik halka geçici olarak yeniden başlatıldı." to "Soyuq işəsalmada MOST fiber-optik halqa müvəqqəti yenidən başladıldı.",
        "İstenen basınç ile ölçülen basınç sapması > 350 mbar" to "Tələb olunan təzyiq ilə ölçülən təzyiq fərqi > 350 mbar",
        "Hava kütlesi hesaplama modeli ile MAP sensörü okuması arasında sapma." to "Hava kütləsi hesablama modeli ilə MAP sensoru göstəricisi arasında sapma.",
        "Canlı veriden DPF Egzoz Karşı Basıncı ve Kül Miktarını kontrol edin." to "Canlı məlumatlardan DPF əks təzyiqini və kül miqdarını yoxlayın.",
        "Servis sekmesinden zorunlu DPF Rejenerasyonu başlatın." to "Servis bölməsindən məcburi DPF rejenerasiyasını başladın.",
        "Diverter valf (hava tahliye) diyaframında yırtık kontrolü yapın." to "Diverter klapanının diyaframında yırtıq olub-olmadığını yoxlayın.",
        "Emme manifoldu ve intercooler boru bağlantılarında duman testi ile hava kaçağı arayın." to "Giriş kollektoru və interkuler borularında tüstü testi ilə hava sızmasını yoxlayın.",
        "Ses/iDrive kesintisi yaşanmıyorsa temizlenip izlenebilir." to "Səs/iDrive kəsilməsi yoxdursa təmizlənib izlənilə bilər.",
        "Mekanik takılma yoksa ve hata aktifleşmiyorsa yalnızca bilgi amaçlı kayıttır; temizlenebilir." to "Mexaniki ilişmə yoxdursa və xəta aktivləşmirsə, yalnız məlumat qeydidir; təmizlənə bilər.",
        "Tam ECU NCD Snapshot" to "Tam ECU NCD Ehtiyat Nüsxəsi",
        "Toplu kodlama öncesi otomatik yedek" to "Toplu kodlaşdırma öncəsi avtomatik ehtiyat",
        "Kodlama öncesi otomatik yedek" to "Kodlaşdırma öncəsi avtomatik ehtiyat",
        "Expert FDL öncesi otomatik yedek" to "Expert FDL öncəsi avtomatik ehtiyat",
        "VO kodlama öncesi otomatik yedek" to "VO kodlaşdırma öncəsi avtomatik ehtiyat",
        "öncesi otomatik yedek" to "öncəsi avtomatik ehtiyat",
        "öncesi yedek" to "öncəsi ehtiyat",
        "VO Eklendi" to "VO Opsiyası Əlavə Edildi",
        "Canlı NCD okuma yedeği" to "Canlı NCD oxuma ehtiyatı"
    )

    private val phrasesRu = listOf(
        "Tam Destek" to "Полная поддержка",
        "Tam FDL & TRC Kodlama" to "Полное кодирование FDL и TRC",
        "Tam FDL & VO Kodlama" to "Полное кодирование FDL и VO",
        "Pin 7+8 Köprülü Anahtarlı Adaptör" to "Адаптер с перемычкой Pin 7+8",
        "K+DCAN USB (Pin 7+8 Köprülü)" to "K+DCAN USB (перемычка Pin 7+8)",
        "DoIP / ENET Wi-Fi Adaptörü" to "DoIP / ENET Wi-Fi адаптер",
        "DoIP Wi-Fi / Ethernet Adaptörü" to "DoIP Wi-Fi / Ethernet адаптер",
        "ENET Kablo / Wi-Fi ENET / vLinker BM Wi-Fi" to "Кабель ENET / Wi-Fi ENET / vLinker BM Wi-Fi",
        "Kısmi Destek (Secure Coding 2.0 Korumalı)" to "Частичная поддержка (Защита Secure Coding 2.0)",
        "Kısmi Destek (Secure Coding 2.0)" to "Частичная поддержка (Secure Coding 2.0)",
        "Kısmi Destek (iDrive 8/9)" to "Частичная поддержка (iDrive 8/9)",
        "K-Line Donanım Gerekli (2001-2007)" to "Требуется адаптер K-Line (2001-2007)",
        "Güncelleme ve Sürümler" to "Обновления и релизы",
        "Geliştirici Bilgileri" to "О разработчике",
        "Performans & Dyno" to "Динамика и Dyno",
        "Tümü" to "Все",
        "96 Hücre Dengelemesi Kusursuz (Delta: 24 mV < 25 mV) — SOH %97.4 Yüksek Sağlık" to "Баланс 96 ячеек отличный (Delta: 24 mV < 25 mV) — SOH 97.4% Отличное состояние",
        "HV Kontaktör & İzolasyon Sağlam (>500 kOhm)" to "Контактор HV и изоляция в норме (>500 кОм)",
        "Egzoz valfi modu güncellendi:" to "Режим заслонки глушителя обновлен:",
        "Active Sound Design (ASD): Açık" to "Active Sound Design (ASD): Вкл.",
        "Active Sound Design (ASD): Kapalı" to "Active Sound Design (ASD): Выкл.",
        "Tüm hata kodları temizlendi." to "Все коды неисправностей очищены.",
        "Kodlama tamamlandı ve yedek oluşturuldu." to "Кодирование завершено, резервная копия создана.",
        "Expert FDL parametresi yazıldı." to "Параметр Expert FDL записан.",
        "ZF8 EGS adaptasyonları sıfırlandı." to "Адаптации АКПП ZF8 EGS сброшены.",
        "iDrive servis geçmişi kaydı yazıldı." to "Запись истории ТО iDrive сохранена.",
        "Silindir " to "Цилиндр ",
        "IMA kodu yazıldı." to "код IMA записан.",
        "üzerinde başarıyla çalıştırıldı." to "успешно выполнено.",
        "başarıyla bağlandı." to "успешно подключен.",
        "Bağlantı kesildi." to "Отключено.",
        "Araç Kontrolü" to "Осмотр автомобиля",
        "Konfor & Kilit" to "Комфорт и замки",
        "Aydınlatma" to "Освещение",
        "Gösterge & M/Alpina" to "Приборная панель и M/Alpina",
        "Sürüş & Start-Stop" to "Вождение и Start-Stop",
        "Speed Limit Info (SLI / Trafik İşareti)" to "Ограничение скорости (SLI / Дорожные знаки)",
        "Kalibre Edildi (Dinamik Öğrenme %100)" to "Калибровка выполнена (Динамическое обучение 100%)",
        "USB Bağlantı Soketi 1 İletişim Hatası" to "Ошибка связи USB-порта 1",
        "Kolçak içi USB arabiriminde geçici hat kesintisi kaydedildi." to "Зафиксирован временный обрыв линии USB-интерфейса в подлокотнике.",
        "Gölge arıza kaydı — doğrudan işlevsel arıza yoksa silinebilir." to "Теневая ошибка — можно удалить при отсутствии функциональных нарушений.",
        "BMW Diagnostik Taraması" to "Диагностическое сканирование BMW",
        "Tarama Başarıyla Tamamlandı!" to "Сканирование успешно завершено!",
        "Fiziksel Tarama Tamamlandı!" to "Физическое сканирование завершено!",
        "ECU tarandı," to "ЭБУ просканировано,",
        "ECU yanıt verdi," to "ЭБУ ответило,",
        "arıza kaydı tespit edildi." to "ошибок обнаружено.",
        "Motor Devri" to "Обороты двигателя",
        "Araç Hızı" to "Скорость автомобиля",
        "Turbo Boost Basıncı" to "Давление наддува",
        "Soğutma Suyu Sıcaklığı" to "Температура ОЖ",
        "Motor Yağı Sıcaklığı" to "Температура масла двигателя",
        "Akü / Alternatör Voltajı" to "Напряжение АКБ / генератора",
        "Sol Kısa Far (Low Beam L)" to "Левая фара ближнего света",
        "Sağ Kısa Far (Low Beam R)" to "Правая фара ближнего света",
        "Sol Angel Eyes / DRL Çıkışı" to "Левый выход Angel Eyes / ДХО",
        "Arka Plaka Aydınlatması" to "Подсветка заднего номерного знака",
        "Sağ Ön Sis Farı Çıkışı" to "Правая передняя ПТФ",
        "FSC aktivasyon sertifikası durumu okundu." to "Статусы сертификатов активации FSC считаны.",
        "aktüatör testi aktif edildi." to "тест исполнительного механизма активирован (UDS 0x2F).",
        "Reddedildi:" to "Отклонено:",
        "Kapalı" to "Выкл.",
        "Açık" to "Вкл.",
        "Kısmi" to "Частично",
        "Kodlama" to "Кодирование",
        "Teşhis" to "Диагностика",
        "Adaptörü" to "Адаптер",
        "Dahil" to "вкл.",
        "2007 öncesi araçlarda OBD soketinde D-CAN hattı yoktur; teşhis Pin 7 ve 8 üzerinden K-Line ile yürütülür." to "Автомобили до 2007 года не имеют шины D-CAN; диагностика выполняется по K-Line (контакты 7 и 8).",
        "Standart ENET çalışmaz. Üzerinde switch bulunan ve Pin 7+8 köprüleyen K+DCAN USB adaptörü kullanılmalıdır." to "Стандартный ENET не работает. Используйте K+DCAN USB адаптер с переключателем контактов 7+8.",
        "Kavrama " to "Муфта ",
        "Motor Yağı" to "Моторное масло",
        "Buji Seti" to "Комплект свечей",
        "Mikrofiltre" to "Микрофильтр",
        "Fren Hidroliği" to "Тормозная жидкость",
        // FA/VO & Vehicle Equipment (RU)
        "Sport Otomatik Şanzıman (ZF 8HP)" to "Спортивная АКПП (ZF 8HP)",
        "Sport Otomatik Şanzıman" to "Спортивная АКПП",
        "Otomatik Şanzıman" to "Автоматическая КПП",
        "Steptronic 8 İleri Otomatik Şanzıman" to "8-ступенчатая АКПП Steptronic",
        "Elektrikli Cam Sunroof" to "Электрический стеклянный люк",
        "Cam Açılır Tavan (Sunroof)" to "Электрический стеклянный люк",
        "Adaptive LED Farlar" to "Адаптивные светодиодные фары",
        "Bi-Xenon Farlar" to "Биксеноновые фары",
        "Multifunctional Instrument Display (Hayalet)" to "Многофункциональная цифровая приборная панель",
        "Otomatik Start/Stop Fonksiyonu (Auto Start/Stop)" to "Функция Auto Start/Stop",
        "Direksiyon Simidi Isıtma" to "Обогрев рулевого колеса",
        "Spor Deri Direksiyon" to "Спортивное кожаное рулевое колесо",
        "M Deri Direksiyon" to "Кожаное рулевое колесо M",
        "M Sport Paket" to "Пакет M Sport",
        "İç ve Dış Otomatik Kararan Elektrokrom Aynalar" to "Внутреннее и наружные зеркала с автозатемнением",
        "Konfor Koltuklar, Elektrikli Hafızalı" to "Комфортные сиденья с электрорегулировкой и памятью",
        "Park Mesafe Kontrolü (PDC Ön/Arka)" to "Сигнализация аварийного сближения (PDC перед/зад)",
        "Gelişmiş 2 Bölgeli Otomatik Klima" to "2-зонный автоматический климат-контроль",
        "Navigasyon Sistemi Professional (HU_NBT)" to "Навигационная система Professional (HU_NBT)",
        "HiFi Hoparlör Ses Sistemi" to "Аудиосистема HiFi",
        "Akustik Yaya Koruma (IconicSounds / ASD)" to "Акустическая защита пешеходов (IconicSounds / ASD)",
        "Canlı ECU Okuması Aktif" to "Чтение ЭБУ в реальном времени активно",
        "Özel VO Opsiyonu" to "Пользовательская опция VO",
        "FEM/SZL (Direksiyon Isıtma)" to "FEM/SZL (Обогрев руля)",
        "FEM/BDC (Ambiyans Aydınlatma)" to "FEM/BDC (Атмосферная подсветка)",
        "IHKA (2-Bölge Otomatik Klima)" to "IHKA (2-зонный климат-контроль)",
        "Doğrulandı (Modüller Tutarlı)" to "Подтверждено (блоки согласованы)",
        "KM Uyumsuzluğu Tespit Edildi!" to "Обнаружено расхождение пробега!",
        "Araç Kontrol" to "Осмотр автомобиля",
        "Hafif Aşınma" to "Легкий износ",
        "Kritik Aşınma" to "Критический износ",
        "Dolum basıncı ve süresi fabrika toleransında." to "Давление и время наполнения в заводском допуске.",
        "Normal çalışma seviyesi." to "Нормальный рабочий уровень.",
        "Mükemmel sürtünme yüzeyi." to "Отличная фрикционная поверхность.",
        "Geçişler hızlı ve pürüzsüz." to "Переключения быстрые и плавные.",
        "Fiziksel OBD/UDS Bağlantısı" to "Физическое подключение OBD/UDS",
        "E-Serisi" to "E-Серия",
        "F-Serisi" to "F-Серия",
        "G-Serisi" to "G-Серия",
        "I-Serisi" to "I-Серия",
        "U-Serisi" to "U-Серия",
        "Hava Filtresi" to "Воздушный фильтр",
        "Kayıtlı" to "Сохраненная",
        "Aktif" to "Активная",
        "Pasif" to "Выкл.",
        // Extended Technical DTC & ISTA Guidance (RU)
        "DPF diferansiyel basınç değeri nominal aralığın üst sınırına yaklaştı" to "Дифференциальное давление DPF приблизилось к верхнему пределу нормы",
        "Araç kilitliyken 80 mA üzeri parazit akım çekimi tespit edildi" to "Обнаружена утечка тока покоя свыше 80 мА при закрытом автомобиле",
        "Bilgi / Gölge hafıza (Info Memory)" to "Информационная / Теневая память (Info Memory)",
        "Soğuk çalıştırmada MOST fiber optik halka geçici olarak yeniden başlatıldı." to "При холодном запуске оптическое кольцо MOST было временно перезапущено.",
        "İstenen basınç ile ölçülen basınç sapması > 350 mbar" to "Отклонение фактического давления наддува от заданного > 350 мбар",
        "Hava kütlesi hesaplama modeli ile MAP sensörü okuması arasında sapma." to "Расхождение между расчетной моделью расхода воздуха и датчиком MAP.",
        "Canlı veriden DPF Egzoz Karşı Basıncı ve Kül Miktarını kontrol edin." to "Проверьте противодавление DPF и массу золы в живых данных.",
        "Servis sekmesinden zorunlu DPF Rejenerasyonu başlatın." to "Запустите принудительную регенерацию DPF во вкладке Сервис.",
        "Diverter valf (hava tahliye) diyaframında yırtık kontrolü yapın." to "Проверьте мембрану перепускного клапана (diverter valve) на разрыв.",
        "Emme manifoldu ve intercooler boru bağlantılarında duman testi ile hava kaçağı arayın." to "Проверьте впускной тракт и патрубки интеркулера дымогенератором на утечки.",
        "Ses/iDrive kesintisi yaşanmıyorsa temizlenip izlenebilir." to "Если прерываний звука/iDrive нет, ошибку можно стереть и наблюдать.",
        "Mekanik takılma yoksa ve hata aktifleşmiyorsa yalnızca bilgi amaçlı kayıttır; temizlenebilir." to "При отсутствии механического заедания запись носит информационный характер; можно очистить.",
        "Tam ECU NCD Snapshot" to "Полный снимок ECU NCD",
        "Toplu kodlama öncesi otomatik yedek" to "Авто-бэкап перед пакетным кодированием",
        "Kodlama öncesi otomatik yedek" to "Авто-бэкап перед кодированием",
        "Expert FDL öncesi otomatik yedek" to "Авто-бэкап перед Expert FDL",
        "VO kodlama öncesi otomatik yedek" to "Авто-бэкап перед VO кодированием",
        "öncesi otomatik yedek" to "авто-бэкап перед записью",
        "öncesi yedek" to "бэкап перед записью",
        "VO Eklendi" to "Опция VO добавлена",
        "Canlı NCD okuma yedeği" to "Резервная копия живого NCD"
    )
}
