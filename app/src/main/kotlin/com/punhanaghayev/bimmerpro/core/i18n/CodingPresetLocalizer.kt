package com.punhanaghayev.bimmerpro.core.i18n

import com.punhanaghayev.bimmerpro.core.bmw.CodingPreset

data class LocalizedPresetText(
    val title: String,
    val description: String,
    val options: List<String>
)

/**
 * Complete 5-language (EN, DE, AZ, RU, TR) localizer for every Easy Mode CodingPreset
 * in BmwCodingCatalog so no module (CAS4/FEM, BDC_BODY, ICM, EGS, KOMBI, HU_NBT/MGU, etc.)
 * ever shows mixed or untranslated strings.
 */
object CodingPresetLocalizer {

    fun title(preset: CodingPreset, language: AppLanguage): String =
        translations[preset.id]?.get(language)?.title
            ?: GlobalTextLocalizer.localize(preset.title, language)

    fun description(preset: CodingPreset, language: AppLanguage): String =
        translations[preset.id]?.get(language)?.description
            ?: GlobalTextLocalizer.localize(preset.description, language)

    fun option(preset: CodingPreset, index: Int, fallback: String, language: AppLanguage): String =
        translations[preset.id]?.get(language)?.options?.getOrNull(index)
            ?: GlobalTextLocalizer.localize(fallback, language)

    private fun entry(
        en: Triple<String, String, List<String>>,
        de: Triple<String, String, List<String>>,
        az: Triple<String, String, List<String>>,
        ru: Triple<String, String, List<String>>,
        tr: Triple<String, String, List<String>>
    ): Map<AppLanguage, LocalizedPresetText> = mapOf(
        AppLanguage.EN to LocalizedPresetText(en.first, en.second, en.third),
        AppLanguage.DE to LocalizedPresetText(de.first, de.second, de.third),
        AppLanguage.AZ to LocalizedPresetText(az.first, az.second, az.third),
        AppLanguage.RU to LocalizedPresetText(ru.first, ru.second, ru.third),
        AppLanguage.TR to LocalizedPresetText(tr.first, tr.second, tr.third)
    )

    private val translations: Map<String, Map<AppLanguage, LocalizedPresetText>> = mapOf(
        "start_stop_mem" to entry(
            Triple("Auto Start-Stop Last State Memory", "Remembers the last Start-Stop button state when the engine is turned off.", listOf("Off (Factory)", "Remember Last State")),
            Triple("Start-Stopp-Automatik Memory", "Merkt sich die letzte Start-Stopp-Einstellung nach dem Abstellen.", listOf("Aus (Werk)", "Letzten Zustand merken")),
            Triple("Auto Start-Stop Son Vəziyyət Yaddaşı", "Mühərrik söndürüldükdə Start-Stop seçimini yadda saxlayır.", listOf("Söndülü (Zavod)", "Son Vəziyyəti Yadda Saxla")),
            Triple("Память последнего состояния Start-Stop", "Запоминает состояние кнопки Start-Stop после выключения двигателя.", listOf("Выкл (Завод)", "Запомнить последнее")),
            Triple("Auto Start-Stop Son Durum Hafızası", "Motor kapatıldığında Start-Stop tercihini hatırlar.", listOf("Kapalı (Fabrika)", "Son Durumu Hatırla"))
        ),
        "start_stop_off" to entry(
            Triple("Auto Start-Stop Default Off", "Starts with Auto Start-Stop disabled on every ignition cycle.", listOf("Factory (On)", "Default Off")),
            Triple("Start-Stopp standardmäßig Aus", "Deaktiviert Start-Stopp automatisch bei jedem Fahrzeugstart.", listOf("Werk (Ein)", "Standardmäßig Aus")),
            Triple("Auto Start-Stop Başlanğıcda Söndülü", "Hər işə salmada Start-Stop avtomatik söndülü başlayır.", listOf("Zavod (Aktiv)", "Başlanğıcda Söndülü")),
            Triple("Start-Stop по умолчанию выключен", "Отключает систему Start-Stop при каждом запуске двигателя.", listOf("Завод (Вкл)", "Выкл по умолчанию")),
            Triple("Auto Start-Stop Varsayılan Kapalı", "Her çalıştırmada Start-Stop otomatik kapalı başlar.", listOf("Fabrika (Açık)", "Varsayılan Kapalı"))
        ),
        "icm_drive_mode" to entry(
            Triple("Startup Drive Mode (Eco/Comfort/Sport)", "Selects the default driving mode when switching on ignition.", listOf("Comfort (Factory)", "Eco Pro", "Sport")),
            Triple("Start-Fahrmodus (Eco/Comfort/Sport)", "Wählt den Standard-Fahrmodus beim Einschalten der Zündung.", listOf("Comfort (Werk)", "Eco Pro", "Sport")),
            Triple("Başlanğıc Sürüş Rejimi (Eco/Comfort/Sport)", "Alışdırma açıldıqda avtomobilin başlanğıc sürüş rejimini seçir.", listOf("Comfort (Zavod)", "Eco Pro", "Sport")),
            Triple("Режим движения при запуске", "Выбирает режим вождения, активируемый при включении зажигания.", listOf("Comfort (Завод)", "Eco Pro", "Sport")),
            Triple("Başlangıç Sürüş Modu (Eco/Comfort/Sport)", "Kontak açıldığında aracın başlayacağı sürüş modunu seçer.", listOf("Comfort (Fabrika)", "Eco Pro", "Sport"))
        ),
        "paddles_retrofit" to entry(
            Triple("Steering Wheel Paddle Shifters", "Activates F1-style steering wheel shift paddles.", listOf("Inactive", "Active")),
            Triple("Lenkrad-Schaltwippen (Paddle Shift)", "Aktiviert die Schaltwippen am Lenkrad.", listOf("Inaktiv", "Aktiv")),
            Triple("Sükan Arxası Ötürücü Qulaqcıqları", "Sükandakı F1 ötürücü qulaqcıqlarını aktivləşdirir.", listOf("Passiv", "Aktiv")),
            Triple("Подрулевые лепестки переключения", "Активирует функцию подрулевых лепестков (Paddle Shift).", listOf("Выкл", "Вкл")),
            Triple("Direksiyon Vites Kulakçıkları (Paddle Shift)", "Direksiyondaki F1 vites kulakçığı fonksiyonunu aktif eder.", listOf("Pasif", "Aktif"))
        ),
        "sport_transmission_2tb" to entry(
            Triple("2TB Sport Automatic & Launch Control", "Enables faster shifts, sport shift map, and Launch Control (LC).", listOf("Standard Auto (205)", "2TB Sport Auto & Launch Control")),
            Triple("2TB Sport-Automatik & Launch Control", "Aktiviert schnellere Schaltzeiten, Sport-Kennfeld und Launch Control.", listOf("Standard-Automatik (205)", "2TB Sport-Automatik & LC")),
            Triple("2TB Sport Avtomat & Launch Control", "Daha sürətli ötürmə keçidləri, sport alqoritm və Launch Control açır.", listOf("Standart Avtomat (205)", "2TB Sport Avtomat & Launch Control")),
            Triple("2TB Спорт-АКПП и Launch Control", "Ускоряет переключения, включает спорт-алгоритм и Launch Control.", listOf("Стандарт (205)", "2TB Спорт-АКПП и LC")),
            Triple("2TB Sport Otomatik Şanzıman & Launch Control", "Daha hızlı vites geçişleri, sport vites algoritması ve kalkış kontrolü (LC) açar.", listOf("Standart Otomatik (205)", "2TB Sport Otomatik & Launch Control"))
        ),
        "battery_class" to entry(
            Triple("Battery Type & Capacity Coding", "Registers the new battery class in vehicle energy management.", listOf("80Ah AGM (Factory)", "90Ah AGM", "105Ah AGM", "70Ah AGM", "90Ah Lead-Acid")),
            Triple("Batterietyp & Kapazität codieren", "Speichert die neue Batterieklasse im Energiemanagement.", listOf("80Ah AGM (Werk)", "90Ah AGM", "105Ah AGM", "70Ah AGM", "90Ah Blei-Säure")),
            Triple("Akkumulyator Növü və Tutumu", "Avtomobilin enerji idarəetməsinə yeni akkumulyator sinfini yazır.", listOf("80Ah AGM (Zavod)", "90Ah AGM", "105Ah AGM", "70Ah AGM", "90Ah Qurğuşun-Turşu")),
            Triple("Кодирование типа и емкости АКБ", "Записывает новый класс аккумулятора в систему управления энергией.", listOf("80Ah AGM (Завод)", "90Ah AGM", "105Ah AGM", "70Ah AGM", "90Ah Кислотная")),
            Triple("Akü Tipi & Kapasitesi Tanıtımı", "Araç enerji yönetimine yeni akü sınıfını kaydeder.", listOf("80Ah AGM (Fabrika)", "90Ah AGM", "105Ah AGM", "70Ah AGM", "90Ah Kurşun-Asit"))
        ),
        "mirror_fold" to entry(
            Triple("One-Touch Keyfob Mirror Folding", "Reduces comfort-closing delay to zero when locking with keyfob.", listOf("1.5s Delay (Factory)", "0.5s Fast", "Instant (0.0s)")),
            Triple("Spiegelanklappen per Funkschlüssel", "Verringert die Komfortschließ-Verzögerung beim Verriegeln.", listOf("1,5s Verzögerung (Werk)", "0,5s Schnell", "Sofort (0,0s)")),
            Triple("Pultdan Tək Basışla Güzgü Qatlanması", "Komfort bağlanma gecikməsini sıfıra endirir.", listOf("1.5 san Gecikmə (Zavod)", "0.5 san Sürətli", "Dərhal (0.0 san)")),
            Triple("Складывание зеркал одним нажатием", "Уменьшает задержку комфортного закрытия с брелока.", listOf("Задержка 1.5с (Завод)", "Быстро 0.5с", "Мгновенно (0.0с)")),
            Triple("Kumandadan Tek Basışta Ayna Katlama", "Konfor kapatma gecikmesini sıfıra indirir.", listOf("1.5 sn Gecikme (Fabrika)", "0.5 sn Hızlı", "Anında (0.0 sn)"))
        ),
        "mirror_fold_lock" to entry(
            Triple("Auto Fold Mirrors on Lock", "Automatically folds side mirrors when locking the vehicle.", listOf("Inactive", "Active")),
            Triple("Spiegel beim Verriegeln anklappen", "Klappt die Außenspiegel beim Verriegeln automatisch an.", listOf("Inaktiv", "Aktiv")),
            Triple("Kilidlədikdə Avtomatik Güzgü Qatlanması", "Avtomobili kilidlədikdə yan güzgüləri avtomatik qatlayır.", listOf("Passiv", "Aktiv")),
            Triple("Автоскладывание зеркал при закрытии", "Автоматически складывает боковые зеркала при запирании.", listOf("Выкл", "Вкл")),
            Triple("Kilitlemede Otomatik Ayna Katlama", "Kumandadan kilitleyince yan aynaları otomatik katlar.", listOf("Pasif", "Aktif"))
        ),
        "mirror_unfold_unlock" to entry(
            Triple("Auto Unfold Mirrors on Unlock", "Automatically unfolds side mirrors when unlocking the vehicle.", listOf("Inactive", "Active")),
            Triple("Spiegel beim Entriegeln ausklappen", "Klappt die Außenspiegel beim Entriegeln automatisch aus.", listOf("Inaktiv", "Aktiv")),
            Triple("Kilid Açıldıqda Avtomatik Güzgü Açılması", "Avtomobilin kilidi açıldıqda yan güzgüləri avtomatik açır.", listOf("Passiv", "Aktiv")),
            Triple("Автораскладывание зеркал при открытии", "Автоматически раскладывает боковые зеркала при отпирании.", listOf("Выкл", "Вкл")),
            Triple("Kilit Açmada Otomatik Ayna Açma", "Araç kilidi açıldığında yan aynaları otomatik açar.", listOf("Pasif", "Aktif"))
        ),
        "acoustic_lock_chirp" to entry(
            Triple("Acoustic Lock / Unlock Chirp", "Emits 1 beep on lock and 2 beeps on unlock via DWA alarm siren.", listOf("Silent (Factory)", "Acoustic Chirp Active")),
            Triple("Akustische Ver-/Entriegelungsquittierung", "Gibt 1 Signalton beim Verriegeln und 2 beim Entriegeln über DWA aus.", listOf("Stumm (Werk)", "Akustisch Aktiv")),
            Triple("Akustik Kilidləmə / Açma Siqnalı", "Siqnalizasiya sirenindən kilidləmədə 1, açmada 2 səsli təsdiq verir.", listOf("Səssiz (Zavod)", "Akustik Təsdiq Aktiv")),
            Triple("Звуковое подтверждение закрытия", "Подает 1 сигнал при закрытии и 2 при открытии через сирену DWA.", listOf("Тихо (Завод)", "Звук включен")),
            Triple("Akustik Kilitleme / Kilit Açma Bip Sesi", "DWA sireninden kilitlemede 1 bip, açmada 2 bip onayı verir.", listOf("Sessiz (Fabrika)", "Akustik Onay Aktif"))
        ),
        "reverse_mirror_tilt" to entry(
            Triple("Passenger Mirror Tilt Angle in Reverse", "Adjusts how far the right mirror tilts down during reverse parking.", listOf("Factory (70%)", "Mild (40%)", "Full Tilt (90%)")),
            Triple("Bordsteinautomatik Neigungswinkel", "Stellt den Absenkwinkel des rechten Spiegels im Rückwärtsgang ein.", listOf("Werk (70%)", "Leicht (40%)", "Voll (90%)")),
            Triple("Arxa Gedişdə Sağ Güzgü Əyilmə Bucağı", "Arxa parka zamanı sağ güzgünün aşağı əyilmə dərəcəsini tənzimləyir.", listOf("Zavod (70%)", "Yüngül (40%)", "Tam Əyilmə (90%)")),
            Triple("Угол наклона правого зеркала (ЗХ)", "Настраивает угол опускания правого зеркала при движении задним ходом.", listOf("Завод (70%)", "Слабый (40%)", "Полный (90%)")),
            Triple("Geri Viteste Sağ Ayna Eğilme Açısı", "Kaldırım parkında sağ aynanın aşağı eğilme oranını ayarlar.", listOf("Fabrika (%70)", "Hafif (%40)", "Tam Eğilme (%90)"))
        ),
        "window_door_interrupt" to entry(
            Triple("Keep Window Roll-Up When Door Opens", "Prevents opening a door from interrupting one-touch window closing.", listOf("Interrupt (Factory)", "Continuous Close")),
            Triple("Fensterheber bei Türöffnung nicht stoppen", "Unterbricht die Fensterheber-Mautfunktion beim Türöffnen nicht.", listOf("Stoppen (Werk)", "Durchgehend schließen")),
            Triple("Qapı Açıldıqda Şüşə Qalxmasını Dayandırmamaq", "Qapı açıldıqda tək toxunuşla şüşə qaldırmanı kəsmir.", listOf("Dayandır (Zavod)", "Fasiləsiz Bağla")),
            Triple("Не прерывать доводчик стекол при открытии двери", "Позволяет стеклам закрыться до конца даже при открытой двери.", listOf("Прерывать (Завод)", "Непрерывное закрытие")),
            Triple("Kapı Açılınca Cam Kapanmasını Durdurma", "Kapı açıldığında tek dokunuş cam kalkışını kesmez.", listOf("Durdur (Fabrika)", "Kesintisiz Kapat"))
        ),
        "headlight_washer_disable" to entry(
            Triple("Disable Headlight Washers", "Disables headlight washer jets to save windshield washer fluid.", listOf("Active (Factory)", "Disabled (Fluid Saver)")),
            Triple("Scheinwerferreinigung deaktivieren", "Deaktiviert die Scheinwerfer-Waschdüsen zum Sparen von Wischwasser.", listOf("Aktiv (Werk)", "Deaktiviert")),
            Triple("Fara Yuyucularını Söndür", "Ön fara yuyucu nasosunu söndürərək şüşə suyuna qənaət edir.", listOf("Aktiv (Zavod)", "Söndürülüb (Qənaət)")),
            Triple("Отключить омыватель фар", "Отключает форсунки омывателя фар для экономии жидкости.", listOf("Вкл (Завод)", "Отключен")),
            Triple("Far Yıkama Fıskiyesini Kapat", "Ön far yıkama motorunu devre dışı bırakıp cam suyu tasarrufu sağlar.", listOf("Aktif (Fabrika)", "Devre Dışı (Tasarruf)"))
        ),
        "trunk_keyfob_close" to entry(
            Triple("Close Tailgate with Keyfob", "Closes power tailgate with one press on keyfob without holding.", listOf("Hold Button (Factory)", "One-Touch Close")),
            Triple("Heckklappe per Funkschlüssel schließen", "Schließt die elektrische Heckklappe mit kurzem Tastendruck.", listOf("Gedrückt halten (Werk)", "Einmal drücken")),
            Triple("Pultdan Baqajı Bağlama", "Elektrikli baqajı pult düyməsini basılı saxlamadan bağlayır.", listOf("Basılı Saxla (Zavod)", "Tək Toxunuşla Bağla")),
            Triple("Закрытие багажника с брелока", "Закрывает электропривод багажника одним нажатием без удержания.", listOf("Удержание (Завод)", "Одно нажатие")),
            Triple("Kumandadan Bagaj Kapatma", "Elektrikli bagajı kumandadan basılı tutmadan tek basışla kapatır.", listOf("Basılı Tut (Fabrika)", "Tek Dokunuş Kapat"))
        ),
        "trunk_button_close" to entry(
            Triple("Close Tailgate from Footwell Button", "Allows closing the power tailgate using the interior footwell switch.", listOf("Inactive", "Active")),
            Triple("Heckklappe per Fußraumtaster schließen", "Schließt die elektrische Heckklappe über den Innenraumschalter.", listOf("Inaktiv", "Aktiv")),
            Triple("Salon Düyməsindən Baqajı Bağlama", "Ayaqaltı konsol düyməsindən elektrikli baqajı bağlayır.", listOf("Passiv", "Aktiv")),
            Triple("Закрытие багажника кнопкой в салоне", "Позволяет закрывать крышку багажника кнопкой в ногах водителя.", listOf("Выкл", "Вкл")),
            Triple("Ayak Bölmesi Düğmesinden Bagaj Kapatma", "İç konsol düğmesinden elektrikli bagajı kapatır.", listOf("Pasif", "Aktif"))
        ),
        "unlock_engine_off" to entry(
            Triple("Auto Unlock Doors on Engine Off", "Unlocks all doors automatically when stopping the engine via Start-Stop.", listOf("Inactive", "Active")),
            Triple("Türen bei Motor-Aus entriegeln", "Entriegelt alle Türen automatisch beim Abstellen des Motors.", listOf("Inaktiv", "Aktiv")),
            Triple("Mühərrik Söndükdə Qapıları Aç", "Start-Stop düyməsi ilə mühərrik söndürüləndə bütün kilidləri açır.", listOf("Passiv", "Aktiv")),
            Triple("Автооткрытие дверей при остановке двигателя", "Снимает блокировку всех дверей при глушении мотора.", listOf("Выкл", "Вкл")),
            Triple("Motor Stop Edince Kapıları Otomatik Aç", "Start-Stop düğmesiyle motor kapatılınca tüm kilitleri açar.", listOf("Pasif", "Aktif"))
        ),
        "radio_off_door" to entry(
            Triple("Turn Off iDrive & Radio on Door Open", "Powers down iDrive and radio when opening driver door after engine off.", listOf("Inactive", "Active")),
            Triple("iDrive & Radio bei Türöffnung aus", "Schaltet iDrive/Radio beim Öffnen der Fahrertür nach Motor-Aus ab.", listOf("Inaktiv", "Aktiv")),
            Triple("Qapı Açıldıqda iDrive & Radionu Söndür", "Mühərrik söndükdən sonra sürücü qapısı açıldıqda multimedianı söndürür.", listOf("Passiv", "Aktiv")),
            Triple("Выключать iDrive при открытии двери", "Отключает мультимедиа при открытии двери водителя после остановки ДВС.", listOf("Выкл", "Вкл")),
            Triple("Kapı Açılınca iDrive & Radyoyu Kapat", "Motor stop edildikten sonra sürücü kapısı açılınca multimedyayı kapatır.", listOf("Pasif", "Aktif"))
        ),
        "easy_entry_seat" to entry(
            Triple("Easy Entry Seat Slide-Back", "Automatically slides driver seat back for easier entry and exit.", listOf("Inactive (Factory)", "Active")),
            Triple("Easy-Entry Komfortsitz-Rückzug", "Fährt den Fahrersitz beim Ein- und Aussteigen automatisch zurück.", listOf("Inaktiv (Werk)", "Aktiv")),
            Triple("Easy Entry Oturacaq Geri Çəkilməsi", "Minib-düşməni asanlaşdırmaq üçün oturacağı avtomatik geri çəkir.", listOf("Passiv (Zavod)", "Aktiv")),
            Triple("Комфортная посадка Easy Entry", "Автоматически отодвигает сиденье водителя для удобного выхода.", listOf("Выкл (Завод)", "Вкл")),
            Triple("Easy Entry Koltuk Geri Çekilme", "İniş ve binişi kolaylaştırmak için koltuğu otomatik geriye alır.", listOf("Pasif (Fabrika)", "Aktif"))
        ),
        "seat_heating_memory" to entry(
            Triple("Seat Heating Level Memory", "Remembers heated seat level after exiting the vehicle.", listOf("15 Min (Factory)", "24 Hours", "Always Remember")),
            Triple("Sitzheizung Memory-Dauer", "Speichert die letzte Sitzheizungsstufe nach dem Aussteigen.", listOf("15 Min (Werk)", "24 Stunden", "Immer merken")),
            Triple("Oturacaq Qızdırma Yaddaşı", "Avtomobildən düşdükdən sonra oturacaq qızdırma səviyyəsini saxlayır.", listOf("15 Dəqiqə (Zavod)", "24 Saat", "Həmişə Yadda Saxla")),
            Triple("Память подогрева сидений", "Запоминает уровень подогрева сидений после выхода из авто.", listOf("15 мин (Завод)", "24 часа", "Всегда помнить")),
            Triple("Koltuk Isıtma Son Seviye Hafızası", "Araçtan inildikten sonra koltuk ısıtma kademesini hatırlar.", listOf("15 Dakika (Fabrika)", "24 Saat", "Sürekli Hatırla"))
        ),
        "seatbelt_chime" to entry(
            Triple("Driver Seatbelt Reminder Chime", "Controls ACSM audible warning for the driver seatbelt.", listOf("Active (Factory)", "Off")),
            Triple("Gurtwarner Fahrer", "Steuert den akustischen Gurtwarner für den Fahrersitz.", listOf("Aktiv (Werk)", "Aus")),
            Triple("Təhlükəsizlik Kəməri Xəbərdarlığı (Sürücü)", "Sürücü təhlükəsizlik kəməri səs siqnalını idarə edir.", listOf("Aktiv (Zavod)", "Söndülü")),
            Triple("Сигнал непристегнутого ремня (Водитель)", "Управляет звуковым напоминанием о ремне безопасности водителя.", listOf("Вкл (Завод)", "Выкл")),
            Triple("Emniyet Kemeri İkaz Sesi (Sürücü)", "ACSM sürücü emniyet kemeri sesli uyarısını yönetir.", listOf("Aktif (Fabrika)", "Kapalı"))
        ),
        "seatbelt_chime_pass" to entry(
            Triple("Passenger Seatbelt Reminder Chime", "Controls ACSM audible warning for the front passenger seatbelt.", listOf("Active (Factory)", "Off")),
            Triple("Gurtwarner Beifahrer", "Steuert den akustischen Gurtwarner für den Beifahrersitz.", listOf("Aktiv (Werk)", "Aus")),
            Triple("Təhlükəsizlik Kəməri Xəbərdarlığı (Sərnişin)", "Ön sərnişin təhlükəsizlik kəməri səs siqnalını idarə edir.", listOf("Aktiv (Zavod)", "Söndülü")),
            Triple("Сигнал непристегнутого ремня (Пассажир)", "Управляет звуковым напоминанием о ремне переднего пассажира.", listOf("Вкл (Завод)", "Выкл")),
            Triple("Emniyet Kemeri İkaz Sesi (Yolcu)", "ACSM ön yolcu emniyet kemeri sesli uyarısını yönetir.", listOf("Aktif (Fabrika)", "Kapalı"))
        ),
        "ihka_ac_memory" to entry(
            Triple("Climate (IHKA) Last State Memory", "Remembers A/C compressor & climate state across ignition cycles.", listOf("Factory", "Remember Last State")),
            Triple("Klimaautomatik (IHKA) Memory", "Merkt sich Klima- und A/C-Zustand nach Zündung-Aus.", listOf("Werk", "Letzten Zustand merken")),
            Triple("Kondisioner (IHKA) Son Vəziyyət Yaddaşı", "Kondisioner və A/C vəziyyətini alışdırmadan sonra yadda saxlayır.", listOf("Zavod", "Son Vəziyyəti Yadda Saxla")),
            Triple("Память климат-контроля (IHKA)", "Запоминает состояние климата и A/C после выключения зажигания.", listOf("Завод", "Запомнить последнее")),
            Triple("Klima (IHKA) Son Durum Hafızası", "Klima ve A/C kompresör durumunu kontak sonrası hatırlar.", listOf("Fabrika", "Son Durumu Hatırla"))
        ),
        "ihka_recirc_memory" to entry(
            Triple("Air Recirculation Memory", "Retains cabin air recirculation setting after restarting.", listOf("Factory (Reset)", "Remember Last State")),
            Triple("Umluft-Automatik Memory", "Speichert die Umluft-Einstellung nach dem Neustart.", listOf("Werk (Reset)", "Letzten Zustand merken")),
            Triple("Daxili Hava Sirkulyasiya Yaddaşı", "Daxili hava sirkulyasiya rejimini alışdırmadan sonra qoruyur.", listOf("Zavod (Sıfırla)", "Son Vəziyyəti Yadda Saxla")),
            Triple("Память рециркуляции воздуха", "Сохраняет режим рециркуляции воздуха после перезапуска.", listOf("Завод (Сброс)", "Запомнить последнее")),
            Triple("İç Hava Sirkülasyon Hafızası", "İç hava sirkülasyon modunun kontak sonrası korunmasını sağlar.", listOf("Fabrika (Sıfırla)", "Son Durumu Hatırla"))
        ),
        "angel_eyes_drl" to entry(
            Triple("Angel Eyes / DRL Brightness", "Sets LED corona ring brightness when low beams are active.", listOf("8% Factory", "12% Crisp", "50% Bright", "100% Maximum")),
            Triple("Angel Eyes / TFL Helligkeit", "Regelt die Helligkeit der LED-Ringe bei eingeschaltetem Abblendlicht.", listOf("8% Werk", "12% Deutlich", "50% Hell", "100% Maximal")),
            Triple("Angel Eyes / Gündüz İşıqları Parlaqlığı", "Yaxın işıqlar yanarkən LED halqaların parlaqlığını tənzimləyir.", listOf("8% Zavod", "12% Aydın", "50% Çox Parlaq", "100% Maksimum")),
            Triple("Яркость Angel Eyes / ДХО", "Настраивает яркость светодиодных колец при включенном ближнем свете.", listOf("8% Завод", "12% Четкий", "50% Яркий", "100% Максимум")),
            Triple("Angel Eyes / DRL Gündüz Parlaklığı", "Kısalar açıkken LED halkaların parlaklık oranını ayarlar.", listOf("%8 Fabrika", "%12 Belirgin", "%50 Çok Parlak", "%100 Maksimum"))
        ),
        "welcome_lights" to entry(
            Triple("Welcome Lights Behavior", "Controls welcome lighting activation when unlocking the vehicle.", listOf("Off", "On in Auto Switch", "Always On")),
            Triple("Begrüßungslicht (Welcome Lights)", "Steuert das Begrüßungslicht beim Entriegeln des Fahrzeugs.", listOf("Aus", "Bei Lichtschalter Auto", "Immer Ein")),
            Triple("Qarşılama İşıqları (Welcome Lights)", "Kilid açıldıqda qarşılama işıqlarının yanmasını idarə edir.", listOf("Söndülü", "Fara Auto Rejimdə Açıq", "Həmişə Açıq")),
            Triple("Приветственный свет (Welcome Lights)", "Управляет включением приветственного света при отпирании.", listOf("Выкл", "В режиме Auto", "Всегда Вкл")),
            Triple("Karşılama Işıkları (Welcome Lights)", "Kilit açıldığında karşılama ışıklarının yanmasını kontrol eder.", listOf("Kapalı", "Far Anahtarı Otomatikte Açık", "Sürekli Açık"))
        ),
        "welcome_lights_time" to entry(
            Triple("Welcome Lights Duration", "Sets how long welcome lights stay illuminated after unlock.", listOf("20s (Factory)", "40s", "60s", "10s")),
            Triple("Begrüßungslicht Leuchtdauer", "Bestimmt die Leuchtdauer der Begrüßungslichter nach Entriegeln.", listOf("20s (Werk)", "40s", "60s", "10s")),
            Triple("Qarşılama İşıqları Müddəti", "Kilid açıldıqda LED halqaların yanma müddətini təyin edir.", listOf("20 san (Zavod)", "40 san", "60 san", "10 san")),
            Triple("Длительность приветственного света", "Задает время свечения колец после снятия с охраны.", listOf("20с (Завод)", "40с", "60с", "10с")),
            Triple("Karşılama Işıkları Süresi", "Kilit açıldığında LED halkaların yanma süresini belirler.", listOf("20 sn (Fabrika)", "40 sn", "60 sn", "10 sn"))
        ),
        "welcome_drl_soft" to entry(
            Triple("DRL Welcome Soft-On Fade", "Fades daytime running lights in smoothly as part of welcome lights.", listOf("Off", "Soft On")),
            Triple("TFL Begrüßungslicht Soft-On", "Lässt das Tagfahrlicht beim Begrüßungslicht sanft aufdimmen.", listOf("Aus", "Sanft Ein (Soft On)")),
            Triple("Gündüz İşıqları Yumşaq Qarşılama", "Gündüz işıqlarının yumşaq animasiya ilə yanmasını təmin edir.", listOf("Söndülü", "Yumşaq Açılış (Soft On)")),
            Triple("Плавный розжиг ДХО при встрече", "Включает плавное нарастание яркости ДХО в режиме встречи.", listOf("Выкл", "Плавный розжиг")),
            Triple("Gündüz Farı Karşılama Yumuşak Açılış", "Gündüz farlarının yumuşak bir parlama animasyonuyla açılmasını sağlar.", listOf("Kapalı", "Yumuşak Açılış (Soft On)"))
        ),
        "welcome_fog_soft" to entry(
            Triple("Fog Lights in Welcome Light", "Includes front fog lamps in the welcome light fade-in sequence.", listOf("Off (Factory)", "Soft On")),
            Triple("Nebelscheinwerfer im Begrüßungslicht", "Schaltet die Nebelscheinwerfer beim Begrüßungslicht sanft zu.", listOf("Aus (Werk)", "Sanft Ein (Soft On)")),
            Triple("Duman Fənəri Qarşılama İşıqlandırması", "Kilid açıldıqda ön duman işıqlarının da qarşılamaya qoşulmasını təmin edir.", listOf("Söndülü (Zavod)", "Yumşaq Açılış (Soft On)")),
            Triple("ПТФ в приветственном свете", "Добавляет передние противотуманные фары к приветственному свету.", listOf("Выкл (Завод)", "Плавный розжиг")),
            Triple("Sis Farı Karşılama Aydınlatması", "Kilit açıldığında ön sis farlarının da karşılama ışığına katılmasını sağlar.", listOf("Kapalı (Fabrika)", "Yumuşak Açılış (Soft On)"))
        ),
        "rear_drl" to entry(
            Triple("Rear Taillight LEDs Active with DRL", "Keeps rear taillight LEDs illuminated together with front DRLs.", listOf("Off (Factory)", "Active")),
            Triple("Heckleuchten als Tagfahrlicht aktiv", "Aktiviert die Rückleuchten zusammen mit dem vorderen Tagfahrlicht.", listOf("Aus (Werk)", "Aktiv")),
            Triple("Arxa Stop LED-ləri Gündüz Aktiv", "Gündüz işıqları ilə birlikdə arxa stopların da yanmasını təmin edir.", listOf("Söndülü (Zavod)", "Aktiv")),
            Triple("Задние габариты с ДХО", "Включает задние светодиодные фонари вместе с передними ДХО.", listOf("Выкл (Завод)", "Вкл")),
            Triple("Arka Stop LED'leri Gündüz Aktif", "Gündüz farlarıyla birlikte arka stopların da yanmasını sağlar.", listOf("Kapalı (Fabrika)", "Aktif"))
        ),
        "ambient_lighting_custom" to entry(
            Triple("Custom Ambient Lighting Colors", "Enables custom interior console & door ambient LED color profiles.", listOf("Orange / White (Factory)", "Turquoise / Cyan", "M Sport Blue", "Violet / Purple", "Pure Red", "Ice White")),
            Triple("Ambiente-Beleuchtung Sonderfarben", "Aktiviert individuelle Farbprofile für die Innenraum-Ambientebeleuchtung.", listOf("Orange / Weiß (Werk)", "Türkis / Cyan", "M Sport Blau", "Violett / Lila", "Reinrot", "Eisweiß")),
            Triple("Ambiyans İşıqlandırma Xüsusi Rənglər", "Salon konsol və qapı LED-ləri üçün xüsusi rəng profillərini açır.", listOf("Narıncı / Ağ (Zavod)", "Firuzəyi / Cyan", "M Sport Mavi", "Bənövşəyi", "Saf Qırmızı", "Buz Ağ")),
            Triple("Свои цвета фоновой подсветки", "Активирует расширенные цветовые профили контурной подсветки салона.", listOf("Оранж / Белый (Завод)", "Бирюзовый", "Синий M Sport", "Фиолетовый", "Чистый красный", "Ледяной белый")),
            Triple("Ambiyans Aydınlatması Özel Renkleri", "İç konsol ve kapı LED'leri için fabrika dışı özel renk profillerini aktif eder.", listOf("Turuncu / Beyaz (Fabrika)", "Turkuaz / Cyan", "M Sport Mavisi", "Lila / Mor", "Saf Kırmızı", "Buz Beyazı"))
        ),
        "brake_force_display" to entry(
            Triple("Emergency Brake Force Display (BFD)", "Flashes rear brake lamps rapidly (5 Hz) during hard emergency braking.", listOf("Steady (Factory)", "Flasher Active (5 Hz)")),
            Triple("Bremskraftanzeige (BFD) Blinken", "Lässt die Bremslichter bei starker Notbremsung schnell blinken (5 Hz).", listOf("Konstant (Werk)", "Blinken Aktiv (5 Hz)")),
            Triple("Təcili Əyləcdə Çaxan Stoplar (BFD)", "Sərt əyləcləmədə arxa stop işıqlarını sürətli çaxma rejiminə keçirir.", listOf("Sabit Yan (Zavod)", "Çaxan Flaşor Aktiv (5 Hz)")),
            Triple("Мигание стоп-сигналов при экстренном торможении", "Включает быстрое мигание стоп-сигналов (5 Гц) при резком торможении.", listOf("Постоянно (Завод)", "Мигание (5 Гц)")),
            Triple("Acil Frende Çakar Stop Lambaları (BFD)", "Ani ve sert frenlemede arka fren lambalarını hızlı çakar moduna geçirir.", listOf("Sabit Yan (Fabrika)", "Çakar Flaşör Aktif (5 Hz)"))
        ),
        "fog_off_with_highbeam" to entry(
            Triple("Turn Off Fog Lights with High Beam", "Automatically turns off front fog lights when high beams are flashed/on.", listOf("Off (Factory)", "Active (Mute Fogs)")),
            Triple("Nebelscheinwerfer bei Fernlicht Aus", "Schaltet die Nebelscheinwerfer bei aktiviertem Fernlicht automatisch ab.", listOf("Aus (Werk)", "Aktiv (NSW Aus)")),
            Triple("Uzaq İşıq Yananda Duman Fənərini Söndür", "Uzaq işıq yandırıldıqda duman fənərlərini avtomatik söndürür.", listOf("Söndülü (Zavod)", "Aktiv (Söndür)")),
            Triple("Отключение ПТФ при дальнем свете", "Автоматически выключает ПТФ при включении дальнего света.", listOf("Выкл (Завод)", "Вкл (Гасить ПТФ)")),
            Triple("Uzunlar Açılınca Sis Farını Kapat", "Uzun far selektöründe sis farlarının otomatik sönmesini sağlar.", listOf("Kapalı (Fabrika)", "Aktif (Sisi Söndür)"))
        ),
        "turn_signal_count" to entry(
            Triple("One-Touch Turn Signal Blinks (3x / 5x / 7x)", "Changes blink count for soft-touch turn signal stalk tap.", listOf("3 Blinks (Factory)", "5 Blinks", "7 Blinks", "1 Blink")),
            Triple("Tippblinken Anzahl (3x / 5x / 7x)", "Ändert die Blinkanzahl beim kurzen Antippen des Blinkerhebels.", listOf("3x (Werk)", "5x", "7x", "1x")),
            Triple("Tək Toxunuşla Dönmə İşığı Sayı (3x / 5x / 7x)", "Dönmə qoluna yüngül toxunuşda yanıb-sönmə sayını dəyişir.", listOf("3 Dəfə (Zavod)", "5 Dəfə", "7 Dəfə", "1 Dəfə")),
            Triple("Число миганий поворотника (3x / 5x / 7x)", "Меняет количество миганий при легком касании рычага.", listOf("3 раза (Завод)", "5 раз", "7 раз", "1 раз")),
            Triple("Tek Dokunuş Sinyal Sayısı (3x / 5x / 7x)", "Sinyal koluna hafif dokunuşta yanıp sönme sayısını değiştirir.", listOf("3 Kez (Fabrika)", "5 Kez", "7 Kez", "1 Kez"))
        ),
        "door_leds_reverse" to entry(
            Triple("Door Handle LEDs in Reverse", "Illuminates exterior door handle LEDs when shifting into reverse.", listOf("Off (Factory)", "Active")),
            Triple("Türgriff-LEDs im Rückwärtsgang", "Schaltet die Türgriffbeleuchtung beim Einlegen des Rückwärtsgangs ein.", listOf("Aus (Werk)", "Aktiv")),
            Triple("Arxa Gedişdə Qapı Dəstəyi LED-ləri", "Arxa ötürməyə keçdikdə xarici qapı dəstəyi işıqlarını yandırır.", listOf("Söndülü (Zavod)", "Aktiv")),
            Triple("Подсветка ручек дверей при заднем ходе", "Включает светодиоды наружных ручек дверей при включении задней передачи.", listOf("Выкл (Завод)", "Вкл")),
            Triple("Geri Viteste Kapı Kolu LED'leri", "Geri vitese takıldığında dış kapı kolu aydınlatmalarını yakar.", listOf("Kapalı (Fabrika)", "Aktif"))
        ),
        "led_conv_fog" to entry(
            Triple("Fog Light LED Conversion (No Error)", "Disables cold/warm bulb checks for aftermarket LED fog lamps.", listOf("Factory Halogen Check", "LED Active (No Error)")),
            Triple("Nebelscheinwerfer LED-Umrüstung", "Deaktiviert Kalt-/Warmüberwachung für Nachrüst-LED-Nebellampen.", listOf("Werk Halogen", "LED Aktiv (Keine Fehlermeldung)")),
            Triple("Duman Fənəri LED Çevrilməsi (Xəta Ləğvi)", "LED lampa quraşdırıldıqda soyuq/isti yoxlamanı söndürür.", listOf("Zavod Halojen", "LED Aktiv (Xəta Yoxdur)")),
            Triple("LED-кодирование ПТФ (без ошибок)", "Отключает опрос ламп для светодиодных противотуманных фар.", listOf("Завод (Галоген)", "LED Вкл (Без ошибок)")),
            Triple("Sis Farı LED Dönüşümü & Arıza Lambası", "Sis farlarına LED ampul takıldığında soğuk/sıcak kontrolü kapatır.", listOf("Fabrika Halojen Kontrolü", "LED Aktif (Arıza İptal)"))
        ),
        "led_conv_lowbeam" to entry(
            Triple("Low Beam LED Conversion (No Error)", "Prevents flicker and bulb-out warnings for LED low-beam bulbs.", listOf("Factory Halogen Check", "LED Active (No Error)")),
            Triple("Abblendlicht LED-Umrüstung", "Verhindert Flackern und Fehlermeldungen bei LED-Abblendlicht.", listOf("Werk Halogen", "LED Aktiv (Keine Fehlermeldung)")),
            Triple("Yaxın İşıq LED Çevrilməsi (Xəta Ləğvi)", "Yaxın işıq LED lampalarının titrəməsini və xəta verməsini önləyir.", listOf("Zavod Halojen", "LED Aktiv (Xəta Yoxdur)")),
            Triple("LED-кодирование ближнего света", "Устраняет мерцание и ошибки при установке LED-ламп ближнего света.", listOf("Завод (Галоген)", "LED Вкл (Без ошибок)")),
            Triple("Kısa Far LED Dönüşümü & Arıza İptali", "Kısa farlara takılan LED ampullerin titremesini ve arızasını önler.", listOf("Fabrika Halojen Kontrolü", "LED Aktif (Arıza İptal)"))
        ),
        "led_conv_highbeam" to entry(
            Triple("High Beam LED Conversion (No Error)", "Disables bulb warning for aftermarket LED high-beam bulbs.", listOf("Factory Halogen Check", "LED Active (No Error)")),
            Triple("Fernlicht LED-Umrüstung", "Deaktiviert Warnmeldungen bei LED-Fernlicht-Nachrüstung.", listOf("Werk Halogen", "LED Aktiv (Keine Fehlermeldung)")),
            Triple("Uzaq İşıq LED Çevrilməsi (Xəta Ləğvi)", "Uzaq işığa LED lampa quraşdırıldıqda xəbərdarlıq işığını söndürür.", listOf("Zavod Halojen", "LED Aktiv (Xəta Yoxdur)")),
            Triple("LED-кодирование дальнего света", "Отключает предупреждение о перегорании для LED-ламп дальнего света.", listOf("Завод (Галоген)", "LED Вкл (Без ошибок)")),
            Triple("Uzun Far LED Dönüşümü & Arıza İptali", "Uzun farlara LED ampul takıldığında uyarı lambasını engeller.", listOf("Fabrika Halojen Kontrolü", "LED Aktif (Arıza İptal)"))
        ),
        "kombi_logo" to entry(
            Triple("Cluster Startup & Theme Logo", "Changes instrument cluster startup logo and gauge typography.", listOf("Standard AG", "M Performance", "Alpina Theme", "M5 / Motorsport")),
            Triple("Kombiinstrument Startlogo & Design", "Ändert Startlogo und Schriftart im Kombiinstrument.", listOf("Standard AG", "M Performance", "Alpina Design", "M5 / Motorsport")),
            Triple("Cihaz Paneli Açılış & Tema Loqosu", "Cihaz panelinin açılış loqosunu və şriftini dəyişir.", listOf("Standart AG", "M Performance", "Alpina Tema", "M5 / Motorsport")),
            Triple("Логотип и тема приборной панели", "Меняет стартовый логотип и шрифт приборной панели.", listOf("Стандарт AG", "M Performance", "Alpina", "M5 / Motorsport")),
            Triple("Gösterge Açılış & Tema Logosu", "Gösterge paneli açılış logosunu ve yazı tipini değiştirir.", listOf("Standart AG", "M Performance", "Alpina Tema", "M5 / Motorsport"))
        ),
        "digital_speed" to entry(
            Triple("Digital Speed in Cluster (km/h)", "Adds large digital speed readout to the trip computer (BC) cycle.", listOf("Inactive", "Active")),
            Triple("Digitale Geschwindigkeit im Tacho (km/h)", "Fügt die digitale Geschwindigkeitsanzeige im Bordcomputer hinzu.", listOf("Inaktiv", "Aktiv")),
            Triple("Paneldə Rəqəmsal Sürət (km/h)", "Yol kompüteri (BC) dövrünə böyük rəqəmsal sürət əlavə edir.", listOf("Passiv", "Aktiv")),
            Triple("Цифровая скорость на приборке (км/ч)", "Добавляет крупный цифровой спидометр в меню БК.", listOf("Выкл", "Вкл")),
            Triple("Kadranda Gerçek Dijital Hız (km/h)", "Yol bilgisayarı (BC) döngüsüne büyük dijital hız ekler.", listOf("Pasif", "Aktif"))
        ),
        "true_speed_corr" to entry(
            Triple("True Speed Correction (GPS Match)", "Removes factory +4 km/h speedometer offset to display true speed.", listOf("Factory (+4 km/h)", "True Speed (0 Offset)")),
            Triple("Echte Geschwindigkeitsanzeige (GPS)", "Korrigiert die Tacho-Voreilung (+4 km/h) auf echte Geschwindigkeit.", listOf("Werk (+4 km/h)", "Echte Geschwindigkeit")),
            Triple("Həqiqi Sürət Düzəlişi (GPS)", "Panel sürətinin GPS sürətinə uyğun dəqiq göstərilməsini təmin edir.", listOf("Zavod (+4 km/h)", "Həqiqi Sürət (0 Sapma)")),
            Triple("Коррекция реальной скорости", "Убирает заводское завышение (+4 км/ч) для отображения точной скорости.", listOf("Завод (+4 км/ч)", "Реальная скорость")),
            Triple("Gerçek Hız Sapma Düzeltmesi", "Kadran hızının GPS hızına yakın gerçek değer göstermesini sağlar.", listOf("Fabrika (+4 km/h)", "Gerçek Hız (0 Sapma)"))
        ),
        "bc_date" to entry(
            Triple("Board Computer Date Display", "Adds current date to the instrument cluster BC cycle.", listOf("Inactive (Factory)", "Active")),
            Triple("Bordcomputer Datumsanzeige", "Fügt das aktuelle Datum zur Bordcomputer-Anzeige hinzu.", listOf("Inaktiv (Werk)", "Aktiv")),
            Triple("Yol Kompüteri Tarix Göstəricisi", "Yol kompüteri menyu dövrünə cari tarixi əlavə edir.", listOf("Passiv (Zavod)", "Aktiv")),
            Triple("Отображение даты в БК", "Добавляет текущую дату в цикл показаний бортового компьютера.", listOf("Выкл (Завод)", "Вкл")),
            Triple("Yol Bilgisayarı Tarih Gösterimi", "Yol bilgisayarı menü döngüsüne güncel tarihi ekler.", listOf("Pasif (Fabrika)", "Aktif"))
        ),
        "hud_turn_signals" to entry(
            Triple("Head-Up Display (HUD) Turn Signals", "Displays turn signal arrows on the windshield Head-Up Display.", listOf("Off", "Active")),
            Triple("HUD Blinkeranzeige", "Zeigt Blinkerpfeile im Head-Up-Display an.", listOf("Aus", "Aktiv")),
            Triple("Head-Up Display (HUD) Dönmə İşarələri", "Dönmə oxlarını ön şüşə HUD proyeksiyasına əlavə edir.", listOf("Söndülü", "Aktiv")),
            Triple("Поворотники на проекции (HUD)", "Отображает стрелки поворотников на проекционном дисплее.", listOf("Выкл", "Вкл")),
            Triple("Head-Up Display (HUD) Sinyal Gösterimi", "Sinyal oklarını ön cam HUD yansıtmasına ekler.", listOf("Kapalı", "Aktif"))
        ),
        "hud_entertainment" to entry(
            Triple("HUD Entertainment & Phone List", "Shows media tracks and phone contacts in the Head-Up Display.", listOf("Off", "Active")),
            Triple("HUD Medien- & Telefonliste", "Zeigt Titel- und Telefonlisten im Head-Up-Display an.", listOf("Aus", "Aktiv")),
            Triple("HUD Media & Telefon Siyahısı", "Sükan çarxından dəyişən mahnı/kontakt siyahısını HUD-da göstərir.", listOf("Söndülü", "Aktiv")),
            Triple("Списки медиа и контактов в HUD", "Выводит треки и список контактов на проекцию лобового стекла.", listOf("Выкл", "Вкл")),
            Triple("HUD Medya & Telefon Listesi", "Direksiyon tekerleğinden değişen şarkı/rehber listesini HUD'a yansıtır.", listOf("Kapalı", "Aktif"))
        ),
        "video_in_motion" to entry(
            Triple("Video in Motion (VIM)", "Unlocks USB video playback on the iDrive screen while driving.", listOf("Factory Lock (3 km/h)", "Unlimited (255 km/h)")),
            Triple("Video in Motion (VIM)", "Schaltet die USB-Videowiedergabe während der Fahrt frei.", listOf("Werkssperre (3 km/h)", "Unbegrenzt (255 km/h)")),
            Triple("Hərəkətdə Video (Video in Motion)", "Sürüş zamanı iDrive ekranında USB video izləmə kilidini açır.", listOf("Zavod Kilidi (3 km/h)", "Limitsiz (255 km/h)")),
            Triple("Видео в движении (VIM)", "Разблокирует воспроизведение видео с USB на экране iDrive в движении.", listOf("Заводской блок (3 км/ч)", "Без лимита (255 км/ч)")),
            Triple("Hareket Halinde Video (Video in Motion)", "iDrive ekranında sürüş esnasında USB video oynatım kilidini açar.", listOf("Fabrika Kilidi (3 km/h)", "Limitsiz (255 km/h)"))
        ),
        "usb_video_playback" to entry(
            Triple("USB Video Playback", "Enables video playback option from USB drives in iDrive media.", listOf("Inactive", "Active")),
            Triple("USB-Videowiedergabe", "Aktiviert die Videowiedergabe von USB-Sticks im iDrive-Menü.", listOf("Inaktiv", "Aktiv")),
            Triple("USB-dən Video Oxutma", "iDrive multimedia menyusunda USB video seçimini aktivləşdirir.", listOf("Passiv", "Aktiv")),
            Triple("Воспроизведение видео с USB", "Активирует опцию воспроизведения видео с флешки в меню iDrive.", listOf("Выкл", "Вкл")),
            Triple("USB Bellekten Video Oynatma", "iDrive multimedya menüsünden USB video seçeneğini aktif eder.", listOf("Pasif", "Aktif"))
        ),
        "usb_video_codecs" to entry(
            Triple("USB Video Codecs (XviD / MP4 / MKV)", "Enables additional video codecs for USB media playback.", listOf("Factory", "All Codecs Active (XviD/MKV/VCD)")),
            Triple("USB-Videocodecs (XviD / MP4 / MKV)", "Schaltet zusätzliche Videocodecs für die USB-Wiedergabe frei.", listOf("Werk", "Alle Codecs Aktiv (XviD/MKV/VCD)")),
            Triple("USB Video Kodekləri (XviD / MP4 / MKV)", "USB yaddaşdan əlavə video kodeklərinin oxunmasını açır.", listOf("Zavod", "Bütün Kodeklər Aktiv")),
            Triple("Видеокодеки USB (XviD / MP4 / MKV)", "Открывает поддержку дополнительных видеокодеков с USB.", listOf("Завод", "Все кодеки (XviD/MKV/VCD)")),
            Triple("USB Video Formatları (XviD / MP4 / MKV)", "USB bellekten ek video kodeklerinin oynatılmasını açar.", listOf("Fabrika", "Tüm Kodekler Aktif (XviD/MKV/VCD)"))
        ),
        "sport_displays" to entry(
            Triple("iDrive Sport Displays (HP & Nm)", "Enables live horsepower and torque gauges on the iDrive screen.", listOf("Inactive", "Active (Orange/Red)")),
            Triple("iDrive Sportanzeigen (PS & Nm)", "Aktiviert Echtzeit-Leistungs- und Drehmomentanzeigen im iDrive.", listOf("Inaktiv", "Aktiv (Orange/Rot)")),
            Triple("iDrive Sport Göstəriciləri (HP & Nm)", "iDrive ekranında anlıq at gücü və fırlanma anı şkalalarını açır.", listOf("Passiv", "Aktiv (Narıncı/Qırmızı)")),
            Triple("Спортивные приборы iDrive (л.с. и Нм)", "Включает отображение мощности и крутящего момента на экране iDrive.", listOf("Выкл", "Вкл (Оранж/Красн)")),
            Triple("iDrive Spor Göstergeler (HP & Nm)", "iDrive ekranında anlık beygir gücü ve tork kadranlarını aktif eder.", listOf("Pasif", "Aktif (Turuncu/Kırmızı)"))
        ),
        "sport_displays_color" to entry(
            Triple("Sport Display Color Theme", "Switches sport gauges between BMW Orange and M Silver/Grey.", listOf("Classic Orange/Red", "M Silver/Grey")),
            Triple("Sportanzeigen Farbdesign", "Wechselt die Farbe der Sportanzeigen zwischen Orange und M-Silber.", listOf("Klassik Orange/Rot", "M Silber/Grau")),
            Triple("Sport Göstərici Rəng Teması", "Sport şkalaların rəngini M Gümüşü və ya BMW Narıncı edir.", listOf("Klassik Narıncı/Qırmızı", "M Gümüşü/Boz")),
            Triple("Цветовая тема спорт-приборов", "Меняет тему шкал между классической оранжевой и серебристой M.", listOf("Классика Оранж/Красн", "M Серебро/Серый")),
            Triple("Spor Gösterge Renk Teması", "Spor kadranların rengini M Gümüş veya BMW Turuncu yapar.", listOf("Klasik Turuncu/Kırmızı", "M Gümüş/Gri Kadran"))
        ),
        "legal_disclaimer" to entry(
            Triple("Disable iDrive Startup Legal Disclaimer", "Removes the safety disclaimer popup on every vehicle startup.", listOf("Active (Factory)", "Off (0s)")),
            Triple("iDrive Rechtshinweis deaktivieren", "Entfernt den Sicherheitshinweis beim Starten des Fahrzeugs.", listOf("Aktiv (Werk)", "Aus (0s)")),
            Triple("iDrive Başlanğıc Hüquqi Xəbərdarlığı Söndür", "Hər işə salmada çıxan təhlükəsizlik xəbərdarlığını ləğv edir.", listOf("Aktiv (Zavod)", "Söndülü (0 san)")),
            Triple("Убрать предупреждение при запуске iDrive", "Отключает экран с юридическим предупреждением при каждом старте.", listOf("Вкл (Завод)", "Выкл (0с)")),
            Triple("iDrive Açılış Yasal Uyarı Ekranını Kapat", "Her çalıştırmada çıkan güvenlik uyarısını kaldırır.", listOf("Aktif (Fabrika)", "Kapalı (0 sn)"))
        ),
        "chime_sound_set" to entry(
            Triple("iDrive Gong & Chime Sound Profile", "Changes PDC and system warning chime tone (BMW / Rolls-Royce).", listOf("BMW Standard", "Rolls-Royce", "BMW i", "Mini")),
            Triple("iDrive Warnton-Profil (BMW / Rolls-Royce)", "Ändert den Klang von PDC- und Systemwarntönen.", listOf("BMW Standard", "Rolls-Royce", "BMW i", "Mini")),
            Triple("iDrive Xəbərdarlıq Səsi Paketi", "Park sensoru və sistem xəbərdarlıq səslərinin tonunu dəyişir.", listOf("BMW Standart", "Rolls-Royce", "BMW i", "Mini")),
            Triple("Звуковой профиль оповещений (BMW / RR)", "Меняет мелодию гонга парктроников и системных уведомлений.", listOf("BMW Стандарт", "Rolls-Royce", "BMW i", "Mini")),
            Triple("iDrive Uyarı Sesi Paketi (BMW / Rolls-Royce)", "Park sensörü ve sistem ikaz seslerinin tonunu değiştirir.", listOf("BMW Standart", "Rolls-Royce", "BMW i", "Mini"))
        ),
        "idrive_boot_logo" to entry(
            Triple("iDrive Startup Boot Animation", "Changes the iDrive boot logo to M Performance, Alpina, or Rolls-Royce.", listOf("ConnectedDrive", "M Performance", "Alpina", "BMW i", "Rolls-Royce")),
            Triple("iDrive Startanimation", "Ändert die iDrive-Startanimation auf M Performance oder Alpina.", listOf("ConnectedDrive", "M Performance", "Alpina", "BMW i", "Rolls-Royce")),
            Triple("iDrive Başlanğıc Animasiyası", "Ekran açılış loqosunu M Performance və ya Alpina edir.", listOf("ConnectedDrive", "M Performance", "Alpina", "BMW i", "Rolls-Royce")),
            Triple("Заставка при запуске iDrive", "Меняет анимацию загрузки экрана на M Performance или Alpina.", listOf("ConnectedDrive", "M Performance", "Alpina", "BMW i", "Rolls-Royce")),
            Triple("iDrive Başlangıç Animasyonu", "Ekran açılış logosunu M Performance veya Alpina yapar.", listOf("ConnectedDrive", "M Performance", "Alpina", "BMW i", "Rolls-Royce"))
        ),
        "rdc_safety_temp" to entry(
            Triple("Tire Pressure & Temperature Display", "Shows live tire temperature (°C) alongside pressure in iDrive.", listOf("Pressure Only (Factory)", "Pressure & Temp (°C)")),
            Triple("Reifendruck & Temperaturanzeige", "Zeigt neben dem Reifendruck auch die Reifentemperatur (°C) an.", listOf("Nur Druck (Werk)", "Druck & Temperatur (°C)")),
            Triple("Təkər Təzyiqi və Temperaturu (°C)", "iDrive təkər statusu menyusunda təzyiqlə yanaşı temperaturu da göstərir.", listOf("Yalnız Təzyiq (Zavod)", "Təzyiq və Temperatur (°C)")),
            Triple("Давление и температура в шинах (°C)", "Показывает температуру шин рядом с давлением в меню iDrive.", listOf("Только давление (Завод)", "Давление и температура (°C)")),
            Triple("Lastik Basıncı ve Sıcaklığı Gösterimi", "iDrive araç durumu menüsünde lastik basıncı yanında sıcaklık değerini (°C) de gösterir.", listOf("Yalnızca Basınç (Fabrika)", "Basınç ve Sıcaklık Aktif (°C)"))
        ),
        "volume_popup" to entry(
            Triple("On-Screen Volume Bar Popup", "Displays a volume progress bar on screen when adjusting audio level.", listOf("Off", "Active")),
            Triple("Lautstärke-Balken im Display", "Zeigt beim Ändern der Lautstärke eine visuelle Anzeige im iDrive.", listOf("Aus", "Aktiv")),
            Triple("Səs Səviyyəsi Çubuğu (Volume Popup)", "Səsi artırıb-azaldanda ekranda səs səviyyəsi çubuğunu göstərir.", listOf("Söndülü", "Aktiv")),
            Triple("Шкала громкости на экране", "Отображает всплывающую полосу громкости при регулировке звука.", listOf("Выкл", "Вкл")),
            Triple("Ses Seviyesi Değişim Çubuğu (Volume Popup)", "Ses açıp kaparken ekranda anlık ses seviyesi çubuğunu gösterir.", listOf("Kapalı", "Aktif"))
        ),
        "asd_disable" to entry(
            Triple("Active Sound Design (ASD) Engine Sound", "Disables synthetic cabin engine sound or switches to M3/M4 profile.", listOf("Factory (Active)", "Completely Off", "M3/M4 S55 Profile")),
            Triple("Active Sound Design (ASD) Motorsound", "Deaktiviert den künstlichen Motorsound oder wählt das M3/M4-Profil.", listOf("Werk (Aktiv)", "Komplett Aus", "M3/M4 S55 Profil")),
            Triple("Aktiv Səs Dizaynı (ASD) Mühərrik Səsi", "Dinamiklərdən gələn süni mühərrik səsini söndürür və ya M-Power edir.", listOf("Zavod (Aktiv)", "Tamamilə Söndülü", "M3/M4 S55 Profili")),
            Triple("Активный звук двигателя (ASD)", "Отключает синтетический звук мотора в салоне или меняет профиль.", listOf("Завод (Вкл)", "Полностью Выкл", "Профиль M3/M4 S55")),
            Triple("Aktif Ses Tasarımı (ASD) Yapay Motor Sesi", "Hoparlörlerden verilen yapay motor sesini kapatır veya M-Power profiline alır.", listOf("Fabrika (Aktif)", "Tamamen Kapalı", "M3/M4 S55 Profili"))
        ),
        "seat_heat_temp_l3" to entry(
            Triple("Heated Seat Stage 3 Max Temperature", "Adjusts the target temperature for maximum (Stage 3) seat heating.", listOf("Standard (39°C)", "Warm (42°C)", "Maximum (45°C)")),
            Triple("Sitzheizung Stufe 3 Maximaltemperatur", "Passt die Zieltemperatur der höchsten Sitzheizungsstufe an.", listOf("Standard (39°C)", "Warm (42°C)", "Maximal (45°C)")),
            Triple("Oturacaq Qızdırma 3-cü Pillə Temperaturu", "Ön oturacaq qızdırmasının ən yüksək hədəf temperaturunu tənzimləyir.", listOf("Standart (39°C)", "İsti (42°C)", "Maksimum (45°C)")),
            Triple("Температура подогрева сидений (3 ур.)", "Настраивает целевую температуру на максимальном 3-м уровне подогрева.", listOf("Стандарт (39°C)", "Теплый (42°C)", "Максимум (45°C)")),
            Triple("Koltuk Isıtma 3. Kademe Sıcaklık Limiti", "Ön koltuk ısıtmasının en yüksek (3. kademe) hedef sıcaklığını ayarlar.", listOf("Standart (39°C)", "Sıcak (42°C)", "Maksimum (45°C)"))
        ),
        "cornering_fog_lights" to entry(
            Triple("Cornering Fog Lights", "Illuminates the inner fog lamp when turning at low speeds.", listOf("Off (Factory)", "Active (Cornering)")),
            Triple("Abbiegelicht über Nebelscheinwerfer", "Schaltet den inneren Nebelscheinwerfer beim Abbiegen zu.", listOf("Aus (Werk)", "Aktiv (Abbiegelicht)")),
            Triple("Döngə İşıqlandırması (Duman Fənərləri)", "Aşağı sürətdə sükan çevrildikdə müvafiq duman fənərini yandırır.", listOf("Söndülü (Zavod)", "Aktiv (Döngə İşığı)")),
            Triple("Подсветка поворотов (ПТФ)", "Включает противотуманную фару со стороны поворота на малой скорости.", listOf("Выкл (Завод)", "Вкл")),
            Triple("Viraj Aydınlatması (Sis Farları)", "Düşük hızda direksiyon çevrildiğinde ilgili taraf sis farını viraj içi yakar.", listOf("Kapalı (Fabrika)", "Aktif (Viraj Aydınlatma)"))
        ),
        "blind_spot_speed" to entry(
            Triple("Blind Spot Warning Activation Speed", "Lowers the minimum speed threshold for Lane Change Warning (SWW).", listOf("50 km/h (Factory)", "30 km/h", "20 km/h")),
            Triple("Spurwechselwarnung Aktivierungstempo", "Senkt die Mindestgeschwindigkeit für den Totwinkel-Assistenten.", listOf("50 km/h (Werk)", "30 km/h", "20 km/h")),
            Triple("Kor Zona Xəbərdarlıq Aktivləşmə Sürəti", "Yan güzgü kor zona xəbərdarlığının (SWW) işə düşmə sürətini azaldır.", listOf("50 km/h (Zavod)", "30 km/h", "20 km/h")),
            Triple("Скорость активации слепых зон (SWW)", "Снижает порог скорости для срабатывания датчиков слепых зон.", listOf("50 км/ч (Завод)", "30 км/ч", "20 км/ч")),
            Triple("Kör Nokta Uyarı Aktivasyon Hızı", "Yan ayna kör nokta uyarısının (SWW) devreye girme hız eşiğini düşürür.", listOf("50 km/h (Fabrika)", "30 km/h", "20 km/h"))
        ),
        "exhaust_flap_sport" to entry(
            Triple("Exhaust Flap Open in Sport Mode", "Keeps the exhaust muffler valve open continuously in Sport mode.", listOf("Factory Map", "Open in Sport Mode")),
            Triple("Auspuffklappe im Sport-Modus offen", "Hält die Abgasklappe im Sport-Fahrmodus dauerhaft geöffnet.", listOf("Werkskennfeld", "Im Sport-Modus offen")),
            Triple("Sport Rejimdə Eqzoz Klapanı Açıq", "Sport sürüş rejimində eqzoz klapanını daim açıq saxlayır.", listOf("Zavod Xəritəsi", "Sport Rejimdə Tam Açıq")),
            Triple("Заслонка выхлопа открыта в Sport", "Удерживает выпускную заслонку постоянно открытой в режиме Sport.", listOf("Заводская карта", "Открыта в Sport")),
            Triple("Egzoz Valfi Sport Modda Tam Açık", "Sport sürüş modunda egzoz susturucu klapesini sürekli açık tutar.", listOf("Fabrika Haritası", "Sport Modda Tam Açık"))
        ),
        "carplay_fullscreen" to entry(
            Triple("Apple CarPlay Fullscreen Mode", "Expands Apple CarPlay from split-screen to full widescreen display (ID5/ID6/MGU).", listOf("Split-Screen (Factory)", "Fullscreen Active")),
            Triple("Apple CarPlay Vollbildmodus", "Erweitert Apple CarPlay von Splitscreen auf Vollbild (ID5/ID6/MGU).", listOf("Splitscreen (Werk)", "Vollbild Aktiv")),
            Triple("Apple CarPlay Tam Ekran Rejimi", "Apple CarPlay-i bölünmüş ekrandan tam geniş ekrana keçirir (ID5/ID6/MGU).", listOf("Bölünmüş Ekran (Zavod)", "Tam Ekran Aktiv")),
            Triple("Apple CarPlay на весь экран", "Расширяет Apple CarPlay на весь широкоформатный экран (ID5/ID6/MGU).", listOf("Раздельный экран (Завод)", "Полный экран")),
            Triple("Apple CarPlay Tam Ekran Modu", "Apple CarPlay'i bölünmüş ekrandan tam geniş ekrana genişletir (ID5/ID6/MGU).", listOf("Bölünmüş Ekran (Fabrika)", "Tam Ekran Aktif"))
        ),
        "android_auto_enable" to entry(
            Triple("Android Auto Wireless Activation", "Enables native wireless Android Auto interface on iDrive 7/8 MGU head units.", listOf("Off (Factory)", "Active (Wireless)")),
            Triple("Android Auto Kabellos aktivieren", "Aktiviert kabelloses Android Auto auf iDrive 7/8 MGU-Systemen.", listOf("Aus (Werk)", "Aktiv (Kabellos)")),
            Triple("Simsiz Android Auto Aktivasiyası", "iDrive 7/8 MGU sistemlərində simsiz Android Auto interfeysini açır.", listOf("Söndülü (Zavod)", "Aktiv (Simsiz)")),
            Triple("Активация беспроводного Android Auto", "Включает встроенный беспроводной Android Auto на ГУ iDrive 7/8 MGU.", listOf("Выкл (Завод)", "Вкл (Беспроводной)")),
            Triple("Kablosuz Android Auto Aktivasyonu", "iDrive 7/8 MGU ünitelerinde kablosuz Android Auto arayüzünü açar.", listOf("Kapalı (Fabrika)", "Aktif (Kablosuz)"))
        ),
        "bw_sound_dsp" to entry(
            Triple("Bowers & Wilkins Studio DSP Sound Profile", "Unlocks Bowers & Wilkins Studio / Concert / Stage equalizer profiles.", listOf("Factory DSP", "Bowers & Wilkins DSP")),
            Triple("Bowers & Wilkins Studio DSP-Profil", "Schaltet Bowers & Wilkins Studio / Concert / Stage Klangprofile frei.", listOf("Werk DSP", "Bowers & Wilkins DSP")),
            Triple("Bowers & Wilkins Studio DSP Səs Profili", "Harman Kardon / HiFi sistemində B&W Studio / Concert ekvalayzerini açır.", listOf("Zavod DSP", "Bowers & Wilkins DSP")),
            Triple("Звуковой профиль Bowers & Wilkins DSP", "Открывает профили эквалайзера B&W Studio / Concert / Stage.", listOf("Заводской DSP", "Bowers & Wilkins DSP")),
            Triple("Bowers & Wilkins Studio DSP Ses Profili", "Harman Kardon / HiFi üzerinde B&W Studio / Concert / Stage profillerini açar.", listOf("Fabrika DSP", "Bowers & Wilkins DSP"))
        ),
        "cam_disclaimer_off" to entry(
            Triple("Disable Rear & 360° Camera Legal Warning", "Removes legal warning banner overlay when reversing or viewing surround cameras.", listOf("Active (Factory)", "Off (No Warning)")),
            Triple("Kamera-Rechtshinweis deaktivieren", "Entfernt den Warnhinweis bei Rückfahr- und 360°-Kamera.", listOf("Aktiv (Werk)", "Aus (Kein Hinweis)")),
            Triple("Arxa və 360° Kamera Xəbərdarlığını Söndür", "Arxa gedişdə və ya 360° kamerada ekrandakı hüquqi xəbərdarlığı silir.", listOf("Aktiv (Zavod)", "Söndülü (Xəbərdarlıqsız)")),
            Triple("Убрать предупреждение камеры заднего вида / 360°", "Удаляет текстовое предупреждение поверх изображения камер.", listOf("Вкл (Завод)", "Выкл (Без надписи)")),
            Triple("Arka & 360° Kamera Yasal Uyarısını Kapat", "Geri viteste veya çevre kameralarda çıkan yasal uyarı yazısını kaldırır.", listOf("Aktif (Fabrika)", "Kapalı (Uyarı Yok)"))
        ),
        "navi_fuel_stop" to entry(
            Triple("Navigation Fuel-Stop Proposal", "Suggests fuel stations automatically along active navigation route when range is low.", listOf("Off", "Active")),
            Triple("Navigation Tankstopp-Vorschlag", "Schlägt bei geringer Reichweite automatisch Tankstellen entlang der Route vor.", listOf("Aus", "Aktiv")),
            Triple("Naviqasiya Yanacaq Dayanacağı Təklifi", "Yanacaq azaldıqda aktiv marşrut üzrə yanacaqdoldurma məntəqələrini təklif edir.", listOf("Söndülü", "Aktiv")),
            Triple("Предложение АЗС в навигации", "Автоматически предлагает заправки по маршруту при низком запасе хода.", listOf("Выкл", "Вкл")),
            Triple("Navigasyon Yakıt Durağı Önerisi", "Menzil azaldığında aktif rota üzerindeki akaryakıt istasyonlarını önerir.", listOf("Kapalı", "Aktif"))
        ),
        "bt_second_phone" to entry(
            Triple("Dual Bluetooth Phone Hands-Free (2nd HFP)", "Allows connecting two smartphones simultaneously for calls & audio streaming.", listOf("1 Phone (Factory)", "2 Phones Active")),
            Triple("Zweites Bluetooth-Telefon (2. HFP)", "Ermöglicht die gleichzeitige Verbindung von zwei Smartphones.", listOf("1 Telefon (Werk)", "2 Telefone Aktiv")),
            Triple("İki Telefon Bluetooth Bağlantısı (2-ci HFP)", "Eyni anda iki smartfonu zəng və musiqi üçün qoşmağa imkan verir.", listOf("1 Telefon (Zavod)", "2 Telefon Aktiv")),
            Triple("Два телефона по Bluetooth (2-й HFP)", "Позволяет одновременно подключить два смартфона для звонков и аудио.", listOf("1 телефон (Завод)", "2 телефона активны")),
            Triple("Çift Bluetooth Telefon Bağlantısı (2. HFP)", "Arama ve müzik için aynı anda iki akıllı telefon bağlanmasını sağlar.", listOf("1 Telefon (Fabrika)", "2 Telefon Aktif"))
        ),
        "clock_gps_auto" to entry(
            Triple("Automatic GPS Time Synchronization", "Synchronizes vehicle clock automatically via GPS/Navigation signal.", listOf("Manual (Factory)", "GPS Auto Sync")),
            Triple("Automatische GPS-Zeitsynchronisation", "Synchronisiert die Fahrzeuguhr automatisch über das GPS-Signal.", listOf("Manuell (Werk)", "GPS Auto-Sync")),
            Triple("Avtomatik GPS Saat Sinxronizasiyası", "Avtomobil saatını GPS/Naviqasiya siqnalı ilə avtomatik yeniləyir.", listOf("Əl ilə (Zavod)", "GPS Avto Sinxron")),
            Triple("Автосинхронизация времени по GPS", "Автоматически синхронизирует часы автомобиля по сигналу GPS.", listOf("Вручную (Завод)", "Авто по GPS")),
            Triple("Otomatik GPS Saat Senkronizasyonu", "Araç saatini GPS/Navigasyon sinyali üzerinden otomatik eşitler.", listOf("Manuel (Fabrika)", "GPS Oto Eşitleme"))
        ),
        "egs_launch_control" to entry(
            Triple("ZF8 Launch Control (LC) Activation", "Enables Sport+ Launch Control flag in EGS transmission control unit.", listOf("Off (Factory)", "Active (Launch Control)")),
            Triple("ZF8 Launch Control (LC) aktivieren", "Aktiviert das Sport+ Launch-Control-Flag im EGS-Getriebesteuergerät.", listOf("Aus (Werk)", "Aktiv (Launch Control)")),
            Triple("ZF8 Launch Control (LC) Aktivasiyası", "EGS sürətlər qutusu blokunda Sport+ Launch Control funksiyasını açır.", listOf("Söndülü (Zavod)", "Aktiv (Launch Control)")),
            Triple("Активация Launch Control (LC) на ZF8", "Включает флаг Launch Control в блоке управления АКПП EGS.", listOf("Выкл (Завод)", "Вкл (Launch Control)")),
            Triple("ZF8 Launch Control (LC) Aktivasyonu", "EGS şanzıman kontrol ünitesinde Sport+ Launch Control özelliğini açar.", listOf("Kapalı (Fabrika)", "Aktif (Launch Control)"))
        ),
        "egs_coasting_sailing" to entry(
            Triple("ZF8 Eco-Pro Coasting / Sailing Mode", "Decouples transmission at highway coasting speeds to reduce fuel consumption.", listOf("Off", "Active (Eco-Pro)")),
            Triple("ZF8 Eco-Pro Segeln-Modus", "Kuppelt das Getriebe im Schubbetrieb aus, um Kraftstoff zu sparen.", listOf("Aus", "Aktiv (Eco-Pro)")),
            Triple("ZF8 Eco-Pro Süzülmə (Coasting) Rejimi", "Trasda qazdan ayaq çəkildikdə yanacağa qənaət üçün ötürməni ayırır.", listOf("Söndülü", "Aktiv (Eco-Pro)")),
            Triple("Режим движения накатом ZF8 (Eco-Pro)", "Размыкает трансмиссию при движении накатом для экономии топлива.", listOf("Выкл", "Вкл (Eco-Pro)")),
            Triple("ZF8 Eco-Pro Süzülme (Coasting) Modu", "Uzun yolda yakıt tasarrufu için gaz kesildiğinde şanzımanı boşa alır.", listOf("Kapalı", "Aktif (Eco-Pro)"))
        ),
        "egs_gear_display" to entry(
            Triple("Show Active Gear Number in D & S Modes", "Displays exact gear (D1-D8 / S1-S8) in instrument cluster instead of plain D.", listOf("Off (Factory)", "Show D1-D8 / S1-S8")),
            Triple("Ganganzeige in D & S (D1-D8 / S1-S8)", "Zeigt den exakten Gang (D1-D8 / S1-S8) im Kombiinstrument an.", listOf("Aus (Werk)", "D1-D8 / S1-S8 anzeigen")),
            Triple("D & S Rejimlərində Ötürmə Nömrəsi", "Paneldə sadə D əvəzinə dəqiq ötürməni (D1-D8 / S1-S8) göstərir.", listOf("Söndülü (Zavod)", "D1-D8 / S1-S8 Göstər")),
            Triple("Отображение номера передачи в D и S", "Показывает точную передачу (D1-D8 / S1-S8) на приборной панели.", listOf("Выкл (Завод)", "Показать D1-D8 / S1-S8")),
            Triple("D & S Modlarında Vites Numarası Gösterimi", "Gösterge panelinde düz D yerine aktif vitesi (D1-D8 / S1-S8) gösterir.", listOf("Kapalı (Fabrika)", "D1-D8 / S1-S8 Göster"))
        ),
        "rem_rear_turn_led" to entry(
            Triple("Rear Turn Signal LED Conversion (No Hyperflash)", "Disables cold/warm bulb monitoring for aftermarket rear LED turn signals.", listOf("Factory Halogen", "LED Active (No Error)")),
            Triple("Blinker hinten LED-Umrüstung", "Deaktiviert Kalt-/Warmprüfung für hintere LED-Blinker (kein Schnellblinken).", listOf("Werk Halogen", "LED Aktiv (Kein Fehler)")),
            Triple("Arxa Dönmə İşıqları LED Çevrilməsi", "Arxa LED dönmə işıqları üçün soyuq/isti yoxlamanı söndürür.", listOf("Zavod Halojen", "LED Aktiv (Xətasız)")),
            Triple("LED-кодирование задних поворотников", "Отключает опрос и быстрое мигание для задних LED-поворотников.", listOf("Завод (Галоген)", "LED Вкл (Без ошибок)")),
            Triple("Arka Sinyal LED Dönüşümü (Hızlı Yanma İptali)", "Sonradan takılan arka LED sinyaller için ampul kontrolünü kapatır.", listOf("Fabrika Halojen", "LED Aktif (Arıza Yok)"))
        ),
        "rem_reverse_led" to entry(
            Triple("Reverse Light LED Conversion", "Disables bulb-out error and flicker for LED reverse bulbs.", listOf("Factory Halogen", "LED Active (No Error)")),
            Triple("Rückfahrlicht LED-Umrüstung", "Verhindert Fehlermeldungen und Flackern bei LED-Rückfahrleuchten.", listOf("Werk Halogen", "LED Aktiv (Kein Fehler)")),
            Triple("Arxa Gediş İşığı LED Çevrilməsi", "LED arxa gediş lampaları üçün xəta və titrəməni aradan qaldırır.", listOf("Zavod Halojen", "LED Aktiv (Xətasız)")),
            Triple("LED-кодирование фонарей заднего хода", "Отключает ошибку и мерцание для LED-ламп заднего хода.", listOf("Завод (Галоген)", "LED Вкл (Без ошибок)")),
            Triple("Geri Vites Lambası LED Dönüşümü", "LED geri vites ampullerinde arıza uyarısını ve titremeyi kapatır.", listOf("Fabrika Halojen", "LED Aktif (Arıza Yok)"))
        ),
        "rem_brake_led" to entry(
            Triple("Brake Light LED Conversion", "Disables cold/warm checks for LED brake lamps.", listOf("Factory Halogen", "LED Active (No Error)")),
            Triple("Bremslicht LED-Umrüstung", "Deaktiviert die Lampenüberwachung für LED-Bremslichter.", listOf("Werk Halogen", "LED Aktiv (Kein Fehler)")),
            Triple("Əyləc İşığı LED Çevrilməsi", "LED stop lampaları üçün soyuq/isti lampa yoxlamasını söndürür.", listOf("Zavod Halojen", "LED Aktiv (Xətasız)")),
            Triple("LED-кодирование стоп-сигналов", "Отключает холодную и горячую проверку для LED стоп-сигналов.", listOf("Завод (Галоген)", "LED Вкл (Без ошибок)")),
            Triple("Fren Lambası LED Dönüşümü", "LED fren lambaları için soğuk/sıcak ampul kontrolünü kapatır.", listOf("Fabrika Halojen", "LED Aktif (Arıza Yok)"))
        ),
        "rem_license_led" to entry(
            Triple("License Plate LED Brightness & Check", "Disables bulb monitoring for OEM/aftermarket LED license plate lamps.", listOf("Factory", "LED Active (No Error)")),
            Triple("Kennzeichenbeleuchtung LED-Prüfung", "Deaktiviert die Überwachung für LED-Kennzeichenleuchten.", listOf("Werk", "LED Aktiv (Kein Fehler)")),
            Triple("Nömrə İşığı LED Yoxlaması", "OEM/sonradan quraşdırılan LED nömrə işıqları üçün xətanı söndürür.", listOf("Zavod", "LED Aktiv (Xətasız)")),
            Triple("LED-подсветка номерного знака", "Отключает контроль ламп для светодиодной подсветки номера.", listOf("Завод", "LED Вкл (Без ошибок)")),
            Triple("Plaka Aydınlatması LED Kontrolü", "OEM veya yan sanayi LED plaka lambaları için arıza kontrolünü kapatır.", listOf("Fabrika", "LED Aktif (Arıza Yok)"))
        ),
        "kombi_m_gauges" to entry(
            Triple("M-Performance / Alpina Cluster Layout", "Switches digital cluster gauge font and color scheme to M-Sport or Alpina.", listOf("Standard BMW", "M-Performance (330 km/h)", "Alpina Blue/Green")),
            Triple("M-Performance / Alpina Tacho-Layout", "Schaltet Schriftart und Farbschema des Digitaltachos auf M-Sport oder Alpina.", listOf("Standard BMW", "M-Performance (330 km/h)", "Alpina Blau/Grün")),
            Triple("M-Performance / Alpina Panel Dizaynı", "Rəqəmsal panel şriftini və rəng sxemini M-Sport və ya Alpina edir.", listOf("Standart BMW", "M-Performance (330 km/h)", "Alpina Mavi/Yaşıl")),
            Triple("Оформление приборки M-Performance / Alpina", "Меняет шрифт и цветовую схему цифровой приборки на M или Alpina.", listOf("Стандарт BMW", "M-Performance (330 км/ч)", "Alpina Синий/Зелёный")),
            Triple("M-Performance / Alpina Gösterge Düzeni", "Dijital kadran yazı tipini ve renk temasını M-Sport veya Alpina yapar.", listOf("Standart BMW", "M-Performance (330 km/h)", "Alpina Mavi/Yeşil"))
        ),
        "kombi_fuel_warn_km" to entry(
            Triple("Low Fuel Reserve Warning Threshold", "Adjusts remaining range threshold for low-fuel chime warning.", listOf("50 km (Factory)", "80 km", "100 km")),
            Triple("Kraftstoffreserve Warnschwelle", "Stellt die Restreichweite für die Kraftstoffreserve-Warnung ein.", listOf("50 km (Werk)", "80 km", "100 km")),
            Triple("Aşağı Yanacaq Ehtiyatı Xəbərdarlığı", "Yanacaq azaldıqda xəbərdarlıq siqnalının veriləcəyi qalıq məsafəni seçir.", listOf("50 km (Zavod)", "80 km", "100 km")),
            Triple("Порог предупреждения о резерве топлива", "Настраивает остаток пробега, при котором звучит сигнал о малом запасе топлива.", listOf("50 км (Завод)", "80 км", "100 км")),
            Triple("Düşük Yakıt Rezerv Uyarı Eşiği", "Yakıt azaldığında uyarı zilinin çalacağı kalan menzil eşiğini ayarlar.", listOf("50 km (Fabrika)", "80 km", "100 km"))
        ),
        "kombi_empty_gong" to entry(
            Triple("Disable Ignition-On Door Open Chime", "Silences continuous gong when driver door is open with ignition on.", listOf("Active (Factory)", "Silent")),
            Triple("Zündungs-Warnton bei offener Tür aus", "Deaktiviert den Dauerton bei geöffneter Fahrertür und eingeschalteter Zündung.", listOf("Aktiv (Werk)", "Stumm")),
            Triple("Alışdırma Açıq İkən Qapı Səsini Söndür", "Alışdırma açıq olduqda sürücü qapısı açılarsa davamlı xəbərdarlığı susdurur.", listOf("Aktiv (Zavod)", "Səssiz")),
            Triple("Отключить гонг открытой двери при зажигании", "Убирает назойливый сигнал при открытой двери водителя и включенном зажигании.", listOf("Вкл (Завод)", "Тихо")),
            Triple("Kontak Açıkken Kapı Uyarı Sesini Kapat", "Kontak açıkken sürücü kapısı açıldığında çalan sürekli ikaz sesini susturur.", listOf("Aktif (Fabrika)", "Sessiz"))
        ),
        "pdc_cam_max_speed" to entry(
            Triple("Rear & 360° Camera Max Speed Cutoff", "Allows keeping rear/surround cameras active at higher speeds.", listOf("15 km/h (Factory)", "50 km/h", "Unlimited (255 km/h)")),
            Triple("Rückfahr- & 360°-Kamera Tempolimit", "Ermöglicht die Nutzung der Rückfahr-/360°-Kamera bei höheren Geschwindigkeiten.", listOf("15 km/h (Werk)", "50 km/h", "Unbegrenzt (255 km/h)")),
            Triple("Arxa & 360° Kamera Maksimum Sürət Limiti", "Arxa və ətraf kameraların daha yüksək sürətlərdə aktiv qalmasını təmin edir.", listOf("15 km/h (Zavod)", "50 km/h", "Limitsiz (255 km/h)")),
            Triple("Лимит скорости для камеры заднего вида / 360°", "Позволяет не отключать камеры при движении на более высокой скорости.", listOf("15 км/ч (Завод)", "50 км/ч", "Без лимита (255 км/ч)")),
            Triple("Arka & 360° Kamera Maksimum Hız Limiti", "Arka ve çevre kameraların daha yüksek hızlarda açık kalmasını sağlar.", listOf("15 km/h (Fabrika)", "50 km/h", "Limitsiz (255 km/h)"))
        ),
        "pdc_cam_max_dist" to entry(
            Triple("Rear Camera Max Distance Cutoff", "Removes 50-meter forward distance cutoff for rear camera view.", listOf("50m (Factory)", "255m (Unlimited)")),
            Triple("Rückfahrkamera Distanzlimit", "Hebt die 50-Meter-Abschaltgrenze der Rückfahrkamera auf.", listOf("50m (Werk)", "255m (Unbegrenzt)")),
            Triple("Arxa Kamera Maksimum Məsafə Limiti", "Arxa kamera görünüşü üçün 50 metrlik məsafə kəsilməsini ləğv edir.", listOf("50m (Zavod)", "255m (Limitsiz)")),
            Triple("Лимит дистанции камеры заднего вида", "Снимает ограничение отключения камеры после 50 метров движения вперед.", listOf("50м (Завод)", "255м (Без лимита)")),
            Triple("Arka Kamera Maksimum Mesafe Limiti", "Arka kamera görüntüsü için 50 metrelik ileri mesafe kesintisini kaldırır.", listOf("50m (Fabrika)", "255m (Limitsiz)"))
        ),
        "pdc_auto_front" to entry(
            Triple("Auto-Activate Front PDC at Low Speed", "Automatically activates front parking sensors when approaching obstacles.", listOf("Off", "Active")),
            Triple("Auto-PDC vorne bei niedrigem Tempo", "Aktiviert die vorderen Parksensoren automatisch beim Heranfahren an Hindernisse.", listOf("Aus", "Aktiv")),
            Triple("Aşağı Sürətdə Ön PDC Avto Aktivasiya", "Maneələrə yaxınlaşdıqda ön park sensorlarını avtomatik aktivləşdirir.", listOf("Söndülü", "Aktiv")),
            Triple("Автоматический передний парктроник (Auto PDC)", "Автоматически включает передние датчики при приближении к препятствию.", listOf("Выкл", "Вкл")),
            Triple("Düşük Hızda Ön PDC Otomatik Aktivasyon", "Engellere yaklaşırken ön park sensörlerini otomatik devreye alır.", listOf("Kapalı", "Aktif"))
        ),
        "kafas_sli_enable" to entry(
            Triple("Speed Limit Info (SLI) Traffic Sign Recognition", "Enables KAFAS front camera speed sign recognition in Cluster & HUD.", listOf("Off", "Active (Cluster + HUD)")),
            Triple("Speed Limit Info (SLI) Verkehrszeichen", "Aktiviert die KAFAS-Schildererkennung im Kombiinstrument & HUD.", listOf("Aus", "Aktiv (Kombi + HUD)")),
            Triple("Sürət Limiti Tanıma (SLI / Yol Nişanları)", "Panel və HUD-da KAFAS ön kamera yol nişanı tanımasını aktivləşdirir.", listOf("Söndülü", "Aktiv (Panel + HUD)")),
            Triple("Распознавание знаков скорости (SLI)", "Включает чтение дорожных знаков камерой KAFAS на приборке и HUD.", listOf("Выкл", "Вкл (Приборка + HUD)")),
            Triple("Hız Limiti Bilgisi (SLI) Trafik İşareti Tanıma", "Gösterge ve HUD'da KAFAS ön kamera tabela tanımayı aktif eder.", listOf("Kapalı", "Aktif (Gösterge + HUD)"))
        ),
        "kafas_hba_speed" to entry(
            Triple("High Beam Assistant (FLA) Activation Speed", "Lowers minimum speed for automatic high-beam activation.", listOf("40 km/h (Factory)", "30 km/h", "20 km/h")),
            Triple("Fernlichtassistent (FLA) Einschalttempo", "Senkt die Mindestgeschwindigkeit für den Fernlichtassistenten.", listOf("40 km/h (Werk)", "30 km/h", "20 km/h")),
            Triple("Uzaq İşıq Köməkçisi (FLA) Aktivləşmə Sürəti", "Avtomatik uzaq işığın qoşulması üçün minimum sürəti azaldır.", listOf("40 km/h (Zavod)", "30 km/h", "20 km/h")),
            Triple("Скорость включения автодальнего (FLA)", "Снижает минимальный порог скорости для ассистента дальнего света.", listOf("40 км/ч (Завод)", "30 км/ч", "20 км/ч")),
            Triple("Uzun Far Asistanı (FLA) Aktivasyon Hızı", "Otomatik uzun farın devreye girmesi için minimum hız eşiğini düşürür.", listOf("40 km/h (Fabrika)", "30 km/h", "20 km/h"))
        ),
        "kafas_ldw_vib" to entry(
            Triple("Lane Departure Steering Vibration Strength", "Adjusts steering wheel haptic vibration intensity for lane departure.", listOf("Medium (Factory)", "Strong", "Soft")),
            Triple("Spurverlassenswarnung Lenkradvibration", "Regelt die Vibrationsstärke am Lenkrad bei Spurverlassen.", listOf("Mittel (Werk)", "Stark", "Sanft")),
            Triple("Zolaqdan Çıxma Sükan Vibrasiya Gücü", "Zolaqdan çıxma xəbərdarlığı üçün sükan vibrasiyasının gücünü tənzimləyir.", listOf("Orta (Zavod)", "Güclü", "Yumşaq")),
            Triple("Сила вибрации руля при сходе с полосы", "Регулирует интенсивность виброотклика руля при пересечении разметки.", listOf("Средняя (Завод)", "Сильная", "Мягкая")),
            Triple("Şerit Takip Direksiyon Titreşim Gücü", "Şeritten çıkma uyarısında direksiyon titreşim şiddetini ayarlar.", listOf("Orta (Fabrika)", "Güçlü", "Yumuşak"))
        ),
        "dsc_brake_drying" to entry(
            Triple("Wet-Road Brake Disc Drying", "Periodically applies imperceptible brake pressure in rain to keep rotors dry.", listOf("Active (Factory)", "Enhanced")),
            Triple("Trockenbremsen bei Nässe", "Legt bei Regen unmerklich die Bremsbeläge an, um die Scheiben trocken zu halten.", listOf("Aktiv (Werk)", "Verstärkt")),
            Triple("Yağışlı Havada Əyləc Diski Qurutma", "Yağışda diskləri quru saxlamaq üçün hiss olunmayan əyləc təzyiqi verir.", listOf("Aktiv (Zavod)", "Gücləndirilmiş")),
            Triple("Сушка тормозных дисков в дождь", "Периодически подсушивает тормозные диски в сырую погоду.", listOf("Вкл (Завод)", "Усиленная")),
            Triple("Islak Zeminde Fren Diski Kurutma", "Yağmurda diskleri kuru tutmak için hissedilmeyen hafif fren basıncı uygular.", listOf("Aktif (Fabrika)", "Güçlendirilmiş"))
        ),
        "dsc_hill_hold" to entry(
            Triple("Hill Start Assist Hold Duration", "Extends brake hold duration when starting on steep inclines.", listOf("Standard (2s)", "Extended (4s)")),
            Triple("Anfahrassistent Haltedauer", "Verlängert die Brems-Haltedauer beim Anfahren am Berg.", listOf("Standard (2s)", "Verlängert (4s)")),
            Triple("Yoxuşda Qalxma Köməkçisi Saxlama Müddəti", "Dik yoxuşlarda qalxarkən əyləc saxlama müddətini uzadır.", listOf("Standart (2 san)", "Uzadılmış (4 san)")),
            Triple("Длительность удержания на подъеме", "Увеличивает время удержания тормоза при трогании в горку.", listOf("Стандарт (2с)", "Увеличенное (4с)")),
            Triple("Yokuş Kalkış Desteği Tutma Süresi", "Dik yokuşlarda kalkış sırasında fren tutma süresini uzatır.", listOf("Standart (2 sn)", "Uzatılmış (4 sn)"))
        ),
        "sm2_easy_entry_dist" to entry(
            Triple("Easy Entry Seat Slide-Back Distance", "Configures how far the driver seat slides back upon exiting.", listOf("Off (Factory)", "Standard (40mm)", "Maximum (80mm)")),
            Triple("Easy-Entry Sitzrückzug-Distanz", "Legt fest, wie weit der Fahrersitz beim Aussteigen zurückfährt.", listOf("Aus (Werk)", "Standard (40mm)", "Maximal (80mm)")),
            Triple("Easy Entry Oturacaq Geri Çəkilmə Məsafəsi", "Çıxış zamanı sürücü oturacağının nə qədər geri çəkiləcəyini təyin edir.", listOf("Söndülü (Zavod)", "Standart (40mm)", "Maksimum (80mm)")),
            Triple("Дистанция отъезда сиденья Easy Entry", "Задает, насколько далеко отъезжает водительское сиденье при выходе.", listOf("Выкл (Завод)", "Стандарт (40мм)", "Максимум (80мм)")),
            Triple("Easy Entry Koltuk Geri Çekilme Mesafesi", "İnerken sürücü koltuğunun ne kadar geriye kayacağını belirler.", listOf("Kapalı (Fabrika)", "Standart (40mm)", "Maksimum (80mm)"))
        ),
        "sm2_vent_memory" to entry(
            Triple("Seat Ventilation Last State Memory", "Remembers front seat cooling/ventilation level after restarting.", listOf("15 Min (Factory)", "Always Remember")),
            Triple("Sitzbelüftung Memory-Dauer", "Merkt sich die letzte Sitzbelüftungsstufe nach dem Neustart.", listOf("15 Min (Werk)", "Immer merken")),
            Triple("Oturacaq Soyutma Son Vəziyyət Yaddaşı", "Yenidən işə saldıqdan sonra ön oturacaq soyutma səviyyəsini yadda saxlayır.", listOf("15 Dəq (Zavod)", "Həmişə Yadda Saxla")),
            Triple("Память вентиляции сидений", "Запоминает уровень обдува передних сидений после перезапуска.", listOf("15 мин (Завод)", "Всегда помнить")),
            Triple("Koltuk Havalandırma Son Durum Hafızası", "Yeniden çalıştırma sonrası ön koltuk soğutma kademesini hatırlar.", listOf("15 Dk (Fabrika)", "Sürekli Hatırla"))
        ),
        "sm2_heat_stage1" to entry(
            Triple("Heated Seat Stage 1 Temperature", "Fine-tunes driver/passenger stage 1 seat cushion target temperature.", listOf("32°C (Factory)", "35°C", "37°C")),
            Triple("Sitzheizung Stufe 1 Temperatur", "Feinjustierung der Zieltemperatur für Sitzheizungsstufe 1.", listOf("32°C (Werk)", "35°C", "37°C")),
            Triple("Oturacaq Qızdırma 1-ci Pillə Temperaturu", "Sürücü/sərnişin 1-ci pillə oturacaq qızdırma temperaturunu tənzimləyir.", listOf("32°C (Zavod)", "35°C", "37°C")),
            Triple("Температура подогрева сидений (1 ур.)", "Точная настройка целевой температуры 1-й ступени подогрева.", listOf("32°C (Завод)", "35°C", "37°C")),
            Triple("Koltuk Isıtma 1. Kademe Sıcaklığı", "Sürücü/yolcu 1. kademe koltuk ısıtma hedef sıcaklığını ayarlar.", listOf("32°C (Fabrika)", "35°C", "37°C"))
        ),
        "hkfm_beep_off" to entry(
            Triple("Disable Power Tailgate Closing Warning Beep", "Mutes exterior warning beep while power tailgate closes.", listOf("Active (Factory)", "Silent")),
            Triple("Warnton beim Schließen der Heckklappe aus", "Deaktiviert den externen Warnton beim Schließen der Heckklappe.", listOf("Aktiv (Werk)", "Stumm")),
            Triple("Elektrikli Baqaj Bağlanma Səsini Söndür", "Elektrikli baqaj bağlanarkən xarici xəbərdarlıq səsini susdurur.", listOf("Aktiv (Zavod)", "Səssiz")),
            Triple("Отключить писк при закрытии багажника", "Убирает внешний предупреждающий сигнал при закрытии крышки багажника.", listOf("Вкл (Завод)", "Тихо")),
            Triple("Elektrikli Bagaj Kapanma Uyarı Sesini Kapat", "Elektrikli bagaj kapanırken dış uyarı bip sesini susturur.", listOf("Aktif (Fabrika)", "Sessiz"))
        ),
        "ihka_ac_auto_off" to entry(
            Triple("Do Not Auto-Enable A/C When Pressing AUTO", "Prevents A/C compressor from turning on automatically when AUTO climate is pressed.", listOf("Factory (A/C On)", "Keep A/C Off")),
            Triple("A/C bei AUTO-Taste nicht automatisch aktivieren", "Verhindert automatisches Einschalten des Klimakompressors bei AUTO.", listOf("Werk (A/C Ein)", "A/C Aus lassen")),
            Triple("AUTO Basıldıqda A/C-ni Avtomatik Qoşma", "AUTO düyməsinə basıldıqda A/C kompressorunun avtomatik qoşulmasını əngəlləyir.", listOf("Zavod (A/C Açıq)", "A/C Söndülü Saxla")),
            Triple("Не включать A/C при нажатии AUTO", "Запрещает автоматический запуск компрессора A/C при нажатии кнопки AUTO.", listOf("Завод (A/C Вкл)", "Оставлять A/C Выкл")),
            Triple("AUTO'ya Basınca Klimayı (A/C) Otomatik Açma", "AUTO klima tuşuna basıldığında A/C kompresörünün otomatik açılmasını önler.", listOf("Fabrika (A/C Açık)", "A/C Kapalı Tut"))
        ),
        "acsm_sbr_duration" to entry(
            Triple("Seatbelt Reminder Chime Duration", "Shortens seatbelt reminder gong duration from 90s to 15s.", listOf("90s (Factory)", "30s", "15s")),
            Triple("Gurtwarner Signaldauer", "Verkürzt die Dauer des Gurtwarntons von 90s auf 15s.", listOf("90s (Werk)", "30s", "15s")),
            Triple("Kəmər Xəbərdarlıq Səsi Müddəti", "Təhlükəsizlik kəməri xəbərdarlıq siqnalının müddətini 90 san-dən 15 san-ə endirir.", listOf("90 san (Zavod)", "30 san", "15 san")),
            Triple("Длительность сигнала ремня безопасности", "Сокращает длительность гонга непристегнутого ремня с 90с до 15с.", listOf("90с (Завод)", "30с", "15с")),
            Triple("Emniyet Kemeri Uyarı Sesi Süresi", "Emniyet kemeri ikaz zilinin süresini 90 saniyeden 15 saniyeye düşürür.", listOf("90 sn (Fabrika)", "30 sn", "15 sn"))
        ),
        "asd_m5_profile" to entry(
            Triple("ASD Engine Sound Profile (M3 / M5 / M6)", "Selects synthetic cabin engine acoustics profile in ASD amplifier.", listOf("Factory Engine", "Off (Silent)", "S55 (M3/M4)", "S63 (M5/M6 V8)", "B58 Competition")),
            Triple("ASD Motorsound-Profil (M3 / M5 / M6)", "Wählt das synthetische Innenraum-Motorklangprofil im ASD-Verstärker.", listOf("Werksmotor", "Aus (Stumm)", "S55 (M3/M4)", "S63 (M5/M6 V8)", "B58 Competition")),
            Triple("ASD Mühərrik Səs Profili (M3 / M5 / M6)", "ASD gücləndiricisində salon mühərrik akustika profilini seçir.", listOf("Zavod Mühərrik", "Söndülü (Səssiz)", "S55 (M3/M4)", "S63 (M5/M6 V8)", "B58 Competition")),
            Triple("Профиль звука двигателя ASD (M3 / M5 / M6)", "Выбирает профиль синтетического звука мотора в усилителе ASD.", listOf("Заводской мотор", "Выкл (Тихо)", "S55 (M3/M4)", "S63 (M5/M6 V8)", "B58 Competition")),
            Triple("ASD Motor Sesi Profili (M3 / M5 / M6)", "ASD amfisinde kabin içi yapay motor akustik profilini seçer.", listOf("Fabrika Motoru", "Kapalı (Sessiz)", "S55 (M3/M4)", "S63 (M5/M6 V8)", "B58 Competition"))
        ),
        "asd_plus_burbling" to entry(
            Triple("ASD Plus — Exhaust Burbling Layer", "Enables synthetic overrun burble acoustic layer in ASD Plus amplifier.", listOf("Off (0x00)", "Sport (0x01)", "Sport+ Competition (0x02)")),
            Triple("ASD Plus — Schubblubbern (Burbling)", "Aktiviert synthetisches Auspuff-Schubblubbern im ASD Plus-Verstärker.", listOf("Aus (0x00)", "Sport (0x01)", "Sport+ Competition (0x02)")),
            Triple("ASD Plus — Eqzoz Patıltı (Burbling) Qatı", "ASD Plus gücləndiricisində süni eqzoz patıltı səsini aktivləşdirir.", listOf("Söndülü (0x00)", "Sport (0x01)", "Sport+ Competition (0x02)")),
            Triple("ASD Plus — Прострелы выхлопа (Burbling)", "Включает синтетический акустический слой отстрелов выхлопа.", listOf("Выкл (0x00)", "Sport (0x01)", "Sport+ Competition (0x02)")),
            Triple("ASD Plus — Egzoz Patırtısı (Burbling)", "ASD Plus amfisinde yapay egzoz patırtı akustik katmanını açar.", listOf("Kapalı (0x00)", "Sport (0x01)", "Sport+ Competition (0x02)"))
        ),
        "asd_plus_downshift" to entry(
            Triple("ASD Plus — Downshift Blip Sound", "Activates rev-match downshift acoustic layer in ASD Plus.", listOf("Off (0x00)", "Active (0x01)")),
            Triple("ASD Plus — Zwischengas-Klang (Downshift)", "Aktiviert den Akustik-Layer beim Herunterschalten in ASD Plus.", listOf("Aus (0x00)", "Aktiv (0x01)")),
            Triple("ASD Plus — Aşağı Ötürmə (Downshift) Səsi", "ASD Plus-da aşağı ötürməyə keçid zamanı qaz səsi qatını açır.", listOf("Söndülü (0x00)", "Aktiv (0x01)")),
            Triple("ASD Plus — Перегазовка при понижении", "Включает акустический эффект перегазовки при переключении вниз.", listOf("Выкл (0x00)", "Вкл (0x01)")),
            Triple("ASD Plus — Vites Düşürme Ara Gaz Sesi", "ASD Plus'ta vites düşürürken devir eşitleme ses katmanını açar.", listOf("Kapalı (0x00)", "Aktif (0x01)"))
        ),
        "asd_plus_upshift" to entry(
            Triple("ASD Plus — Upshift Brap Layer", "Activates Sport+ upshift acoustic impulse in ASD Plus.", listOf("Off (0x00)", "Active (0x01)")),
            Triple("ASD Plus — Hochschalt-Klang (Upshift)", "Aktiviert den Sport+-Schaltimpuls beim Hochschalten in ASD Plus.", listOf("Aus (0x00)", "Aktiv (0x01)")),
            Triple("ASD Plus — Yuxarı Ötürmə (Upshift) Səsi", "ASD Plus-da Sport+ yuxarı ötürmə səs impulsunu aktivləşdirir.", listOf("Söndülü (0x00)", "Aktiv (0x01)")),
            Triple("ASD Plus — Импульс при переключении вверх", "Активирует акустический импульс Sport+ при переключении вверх.", listOf("Выкл (0x00)", "Вкл (0x01)")),
            Triple("ASD Plus — Vites Yükseltme Geçiş Sesi", "ASD Plus'ta Sport+ vites yükseltme akustik darbesini açar.", listOf("Kapalı (0x00)", "Aktif (0x01)"))
        ),
        "asd_plus_startup" to entry(
            Triple("ASD Plus — Cold-Start Roar Layer", "Activates enhanced engine startup acoustic layer in ASD Plus.", listOf("Off (0x00)", "Active (0x01)")),
            Triple("ASD Plus — Kaltstart-Klangbild", "Aktiviert das verstärkte Motorstart-Klangbild in ASD Plus.", listOf("Aus (0x00)", "Aktiv (0x01)")),
            Triple("ASD Plus — Soyuq İşə Salma (Cold-Start) Səsi", "ASD Plus-da gücləndirilmiş mühərrik işə salma səsini açır.", listOf("Söndülü (0x00)", "Aktiv (0x01)")),
            Triple("ASD Plus — Рев холодного запуска", "Активирует усиленный акустический эффект запуска двигателя.", listOf("Выкл (0x00)", "Вкл (0x01)")),
            Triple("ASD Plus — Soğuk Çalıştırma Kükreme Sesi", "ASD Plus'ta güçlendirilmiş motor çalıştırma ses katmanını açar.", listOf("Kapalı (0x00)", "Aktif (0x01)"))
        )
    )
}
