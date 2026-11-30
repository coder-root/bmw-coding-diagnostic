package com.punhanaghayev.bimmerpro.core.bmw

/**
 * Comprehensive BimmerCode / E-Sys style BMW FDL & CAFD coding catalog for F-Series (F10/F30) and G-Series (G30/G20).
 * Extracted and calibrated directly against authentic BMW CAFD & FDL definition files.
 */
object BmwCodingCatalog {

    fun buildPresets(isGSeries: Boolean): List<CodingPreset> {
        val bodyEcu = if (isGSeries) "BDC_BODY" else "CAS4 / FEM"
        val bodyAddr = if (isGSeries) EcuAddress.ZGW_BDC else EcuAddress.FEM_CAS
        val kombiEcu = if (isGSeries) "DKOMBI" else "KOMBI"
        val huEcu = if (isGSeries) "HU_MGU" else "HU_NBT"

        return listOf(
            // ==================== DRIVETRAIN & START-STOP ====================
            CodingPreset("start_stop_mem", "Auto Start-Stop Son Durum Hafızası", "Motor kapatıldığında Start-Stop tercihini hatırlar.", CodingCategory.DRIVETRAIN, bodyEcu, bodyAddr, "TCM_MSA_MEMORY", listOf("Kapalı (Fabrika)", "Son Durumu Hatırla"), 0),
            CodingPreset("start_stop_off", "Auto Start-Stop Varsayılan Kapalı", "Her çalıştırmada Start-Stop otomatik kapalı başlar.", CodingCategory.DRIVETRAIN, bodyEcu, bodyAddr, "TCM_MSA_DEFAULT_OFF", listOf("Fabrika (Açık)", "Varsayılan Kapalı"), 0),
            CodingPreset("icm_drive_mode", "Başlangıç Sürüş Modu (Eco/Comfort/Sport)", "Kontak açıldığında aracın başlayacağı sürüş modunu seçer.", CodingCategory.DRIVETRAIN, "ICM", EcuAddress.DSC, "ICM_SPORT_INDIVIDUAL", listOf("Comfort (Fabrika)", "Eco Pro", "Sport"), 0),
            CodingPreset("paddles_retrofit", "Direksiyon Vites Kulakçıkları (Paddle Shift)", "Direksiyondaki F1 vites kulakçığı fonksiyonunu aktif eder.", CodingCategory.DRIVETRAIN, bodyEcu, bodyAddr, "PADDLES_VERBAUT", listOf("Pasif", "Aktif"), 0),
            CodingPreset("sport_transmission_2tb", "2TB Sport Otomatik Şanzıman & Launch Control", "Daha hızlı vites geçişleri, sport vites algoritması ve kalkış kontrolü (LC) açar.", CodingCategory.DRIVETRAIN, "EGS", EcuAddress.EGS, "SPORTSCHALTER", listOf("Standart Otomatik (205)", "2TB Sport Otomatik & Launch Control"), 0),
            CodingPreset("battery_class", "Akü Tipi & Kapasitesi Tanıtımı", "Araç enerji yönetimine yeni akü sınıfını kaydeder.", CodingCategory.DRIVETRAIN, bodyEcu, bodyAddr, "VCM_AEP_BATTERY_CLASS", listOf("80Ah AGM (Fabrika)", "90Ah AGM", "105Ah AGM", "70Ah AGM", "90Ah Kurşun-Asit"), 0),

            // ==================== COMFORT & BODY ====================
            CodingPreset("mirror_fold", "Kumandadan Tek Basışta Ayna Katlama", "Konfor kapatma gecikmesini sıfıra indirir.", CodingCategory.COMFORT, bodyEcu, bodyAddr, "KOMFORT_SCHLIESSEN", listOf("1.5 sn Gecikme (Fabrika)", "0.5 sn Hızlı", "Anında (0.0 sn)"), 0),
            CodingPreset("mirror_fold_lock", "Kilitlemede Otomatik Ayna Katlama", "Kumandadan kilitleyince yan aynaları otomatik katlar.", CodingCategory.COMFORT, bodyEcu, bodyAddr, "ASP_BEIKLAPPEN_BEI_KOMFORTSCHLIESSEN", listOf("Pasif", "Aktif"), 1),
            CodingPreset("mirror_unfold_unlock", "Kilit Açmada Otomatik Ayna Açma", "Araç kilidi açıldığında yan aynaları otomatik açar.", CodingCategory.COMFORT, bodyEcu, bodyAddr, "ASP_AUSKLAPPEN_NACH_KOMFORTSCHLIESSEN", listOf("Pasif", "Aktif"), 1),
            CodingPreset("acoustic_lock_chirp", "Akustik Kilitleme / Kilit Açma Bip Sesi", "DWA sireninden kilitlemede 1 bip, açmada 2 bip onayı verir.", CodingCategory.COMFORT, bodyEcu, bodyAddr, "QUIT_AKUST_SCHAERF", listOf("Sessiz (Fabrika)", "Akustik Onay Aktif"), 0),
            CodingPreset("reverse_mirror_tilt", "Geri Viteste Sağ Ayna Eğilme Açısı", "Kaldırım parkında sağ aynanın aşağı eğilme oranını ayarlar.", CodingCategory.COMFORT, bodyEcu, bodyAddr, "ASP_BORDSTEINAUTOMATIK_DELTA", listOf("Fabrika (%70)", "Hafif (%40)", "Tam Eğilme (%90)"), 0),
            CodingPreset("window_door_interrupt", "Kapı Açılınca Cam Kapanmasını Durdurma", "Kapı açıldığında tek dokunuş cam kalkışını kesmez.", CodingCategory.COMFORT, bodyEcu, bodyAddr, "FH_TUERAUF_STOP_MAUT", listOf("Durdur (Fabrika)", "Kesintisiz Kapat"), 0),
            CodingPreset("headlight_washer_disable", "Far Yıkama Fıskiyesini Kapat", "Ön far yıkama motorunu devre dışı bırakıp cam suyu tasarrufu sağlar.", CodingCategory.COMFORT, bodyEcu, bodyAddr, "SCHEINWERFERREINIGUNG", listOf("Aktif (Fabrika)", "Devre Dışı (Tasarruf)"), 0),
            CodingPreset("trunk_keyfob_close", "Kumandadan Bagaj Kapatma", "Elektrikli bagajı kumandadan basılı tutmadan tek basışla kapatır.", CodingCategory.COMFORT, "HKFM", bodyAddr, "HKFM_SCHALTEINSATZ_FBD", listOf("Basılı Tut (Fabrika)", "Tek Dokunuş Kapat"), 0),
            CodingPreset("trunk_button_close", "Ayak Bölmesi Düğmesinden Bagaj Kapatma", "İç konsol düğmesinden elektrikli bagajı kapatır.", CodingCategory.COMFORT, "HKFM", bodyAddr, "HKL_ROCKERSWITCHPOS1_LONGPRESS_CLOSE", listOf("Pasif", "Aktif"), 0),
            CodingPreset("unlock_engine_off", "Motor Stop Edince Kapıları Otomatik Aç", "Start-Stop düğmesiyle motor kapatılınca tüm kilitleri açar.", CodingCategory.COMFORT, bodyEcu, bodyAddr, "CLM_UNLOCK_AT_ENGINE_OFF", listOf("Pasif", "Aktif"), 0),
            CodingPreset("radio_off_door", "Kapı Açılınca iDrive & Radyoyu Kapat", "Motor stop edildikten sonra sürücü kapısı açılınca multimedyayı kapatır.", CodingCategory.COMFORT, bodyEcu, bodyAddr, "TC_LOGIC_R_OFF_DOOR", listOf("Pasif", "Aktif"), 0),
            CodingPreset("easy_entry_seat", "Easy Entry Koltuk Geri Çekilme", "İniş ve binişi kolaylaştırmak için koltuğu otomatik geriye alır.", CodingCategory.COMFORT, bodyEcu, bodyAddr, "EASY_ENTRY_SEAT", listOf("Pasif (Fabrika)", "Aktif"), 0),
            CodingPreset("seat_heating_memory", "Koltuk Isıtma Son Seviye Hafızası", "Araçtan inildikten sonra koltuk ısıtma kademesini hatırlar.", CodingCategory.COMFORT, bodyEcu, bodyAddr, "SA_MEMORY_ZEIT", listOf("15 Dakika (Fabrika)", "24 Saat", "Sürekli Hatırla"), 0),
            CodingPreset("seatbelt_chime", "Emniyet Kemeri İkaz Sesi (Sürücü)", "ACSM sürücü emniyet kemeri sesli uyarısını yönetir.", CodingCategory.COMFORT, "ACSM", EcuAddress.ACSM, "SBR_PREWARNING_FAHRER", listOf("Aktif (Fabrika)", "Kapalı"), 0),
            CodingPreset("seatbelt_chime_pass", "Emniyet Kemeri İkaz Sesi (Yolcu)", "ACSM ön yolcu emniyet kemeri sesli uyarısını yönetir.", CodingCategory.COMFORT, "ACSM", EcuAddress.ACSM, "SBR_PREWARNING_BEIFAHRER", listOf("Aktif (Fabrika)", "Kapalı"), 0),
            CodingPreset("ihka_ac_memory", "Klima (IHKA) Son Durum Hafızası", "Klima ve A/C kompresör durumunu kontak sonrası hatırlar.", CodingCategory.COMFORT, "IHKA", EcuAddress.IHKA, "MEMORY_OFF", listOf("Fabrika", "Son Durumu Hatırla"), 1),
            CodingPreset("ihka_recirc_memory", "İç Hava Sirkülasyon Hafızası", "İç hava sirkülasyon modunun kontak sonrası korunmasını sağlar.", CodingCategory.COMFORT, "IHKA", EcuAddress.IHKA, "MEMORY_UMLUFT", listOf("Fabrika (Sıfırla)", "Son Durumu Hatırla"), 0),

            // ==================== LIGHTING & WELCOME LIGHT ====================
            CodingPreset("angel_eyes_drl", "Angel Eyes / DRL Gündüz Parlaklığı", "Kısalar açıkken LED halkaların parlaklık oranını ayarlar.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "MAPPING_STANDL_V_R_PWM_LEVEL_1", listOf("%8 Fabrika", "%12 Belirgin", "%50 Çok Parlak", "%100 Maksimum"), 0),
            CodingPreset("welcome_lights", "Karşılama Işıkları (Welcome Lights)", "Kilit açıldığında karşılama ışıklarının yanmasını kontrol eder.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "WL_AKTIVIERUNG", listOf("Kapalı", "Far Anahtarı Otomatikte Açık", "Sürekli Açık"), 1),
            CodingPreset("welcome_lights_time", "Karşılama Işıkları Süresi", "Kilit açıldığında LED halkaların yanma süresini belirler.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "WL_TIMEOUT", listOf("20 sn (Fabrika)", "40 sn", "60 sn", "10 sn"), 0),
            CodingPreset("welcome_drl_soft", "Gündüz Farı Karşılama Yumuşak Açılış", "Gündüz farlarının yumuşak bir parlama animasyonuyla açılmasını sağlar.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "MAPPING_TAGFAHRL_V_L_PART_OF_WL", listOf("Kapalı", "Yumuşak Açılış (Soft On)"), 1),
            CodingPreset("welcome_fog_soft", "Sis Farı Karşılama Aydınlatması", "Kilit açıldığında ön sis farlarının da karşılama ışığına katılmasını sağlar.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "MAPPING_NEBELSCHW_L_PART_OF_WL", listOf("Kapalı (Fabrika)", "Yumuşak Açılış (Soft On)"), 0),
            CodingPreset("rear_drl", "Arka Stop LED'leri Gündüz Aktif", "Gündüz farlarıyla birlikte arka stopların da yanmasını sağlar.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "TAGFAHRLICHT_ECE_HINTEN", listOf("Kapalı (Fabrika)", "Aktif"), 0),
            CodingPreset("ambient_lighting_custom", "Ambiyans Aydınlatması Özel Renkleri", "İç konsol ve kapı LED'leri için fabrika dışı özel renk profillerini aktif eder.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "AMBIENTE_FARBE_ENSEMBLE", listOf("Turuncu / Beyaz (Fabrika)", "Turkuaz / Cyan", "M Sport Mavisi", "Lila / Mor", "Saf Kırmızı", "Buz Beyazı"), 0),
            CodingPreset("brake_force_display", "Acil Frende Çakar Stop Lambaları (BFD)", "Ani ve sert frenlemede arka fren lambalarını hızlı çakar moduna geçirir.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "ESS_AKTIVIERUNG_GESCHW", listOf("Sabit Yan (Fabrika)", "Çakar Flaşör Aktif (5 Hz)"), 0),
            CodingPreset("fog_off_with_highbeam", "Uzunlar Açılınca Sis Farını Kapat", "Uzun far selektöründe sis farlarının otomatik sönmesini sağlar.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "NSW_AUS_BEI_FL", listOf("Kapalı (Fabrika)", "Aktif (Sisi Söndür)"), 0),
            CodingPreset("turn_signal_count", "Tek Dokunuş Sinyal Sayısı (3x / 5x / 7x)", "Sinyal koluna hafif dokunuşta yanıp sönme sayısını değiştirir.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "BLINKZYKLEN_ANZAHL_TIPP", listOf("3 Kez (Fabrika)", "5 Kez", "7 Kez", "1 Kez"), 0),
            CodingPreset("door_leds_reverse", "Geri Viteste Kapı Kolu LED'leri", "Geri vitese takıldığında dış kapı kolu aydınlatmalarını yakar.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "OVT_BEI_RUECKFAHRT", listOf("Kapalı (Fabrika)", "Aktif"), 0),

            // ==================== LED CONVERSION (AMPUL ARIZA SÖNDÜRME) ====================
            CodingPreset("led_conv_fog", "Sis Farı LED Dönüşümü & Arıza Lambası", "Sis farlarına LED ampul takıldığında soğuk/sıcak kontrolü kapatır.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "LED_CONVERSION_NSW", listOf("Fabrika Halojen Kontrolü", "LED Aktif (Arıza İptal)"), 0),
            CodingPreset("led_conv_lowbeam", "Kısa Far LED Dönüşümü & Arıza İptali", "Kısa farlara takılan LED ampullerin titremesini ve arızasını önler.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "LED_CONVERSION_AL", listOf("Fabrika Halojen Kontrolü", "LED Aktif (Arıza İptal)"), 0),
            CodingPreset("led_conv_highbeam", "Uzun Far LED Dönüşümü & Arıza İptali", "Uzun farlara LED ampul takıldığında uyarı lambasını engeller.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "LED_CONVERSION_FL", listOf("Fabrika Halojen Kontrolü", "LED Aktif (Arıza İptal)"), 0),

            // ==================== INSTRUMENT CLUSTER & HUD ====================
            CodingPreset("kombi_logo", "Gösterge Açılış & Tema Logosu", "Gösterge paneli açılış logosunu ve yazı tipini değiştirir.", CodingCategory.INSTRUMENT, kombiEcu, EcuAddress.KOMBI, "BMW_LOGO", listOf("Standart AG", "M Performance", "Alpina Tema", "M5 / Motorsport"), 0),
            CodingPreset("digital_speed", "Kadranda Gerçek Dijital Hız (km/h)", "Yol bilgisayarı (BC) döngüsüne büyük dijital hız ekler.", CodingCategory.INSTRUMENT, kombiEcu, EcuAddress.KOMBI, "BC_DIGITAL_V", listOf("Pasif", "Aktif"), 1),
            CodingPreset("true_speed_corr", "Gerçek Hız Sapma Düzeltmesi", "Kadran hızının GPS hızına yakın gerçek değer göstermesini sağlar.", CodingCategory.INSTRUMENT, kombiEcu, EcuAddress.KOMBI, "BC_DIGITAL_V_KORREKTUR", listOf("Fabrika (+4 km/h)", "Gerçek Hız (0 Sapma)"), 0),
            CodingPreset("bc_date", "Yol Bilgisayarı Tarih Gösterimi", "Yol bilgisayarı menü döngüsüne güncel tarihi ekler.", CodingCategory.INSTRUMENT, kombiEcu, EcuAddress.KOMBI, "BC_DATUM", listOf("Pasif (Fabrika)", "Aktif"), 0),
            CodingPreset("hud_turn_signals", "Head-Up Display (HUD) Sinyal Gösterimi", "Sinyal oklarını ön cam HUD yansıtmasına ekler.", CodingCategory.INSTRUMENT, kombiEcu, EcuAddress.KOMBI, "HMI_HUD_TURN_INDICATOR", listOf("Kapalı", "Aktif"), 0),
            CodingPreset("hud_entertainment", "HUD Medya & Telefon Listesi", "Direksiyon tekerleğinden değişen şarkı/rehber listesini HUD'a yansıtır.", CodingCategory.INSTRUMENT, kombiEcu, EcuAddress.KOMBI, "HUD_ENTERTAINMENT_ENABLE", listOf("Kapalı", "Aktif"), 1),

            // ==================== MULTIMEDIA & IDRIVE ====================
            CodingPreset("video_in_motion", "Hareket Halinde Video (Video in Motion)", "iDrive ekranında sürüş esnasında USB video oynatım kilidini açar.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "SPEEDLOCK_X_KMH_MAX", listOf("Fabrika Kilidi (3 km/h)", "Limitsiz (255 km/h)"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("usb_video_playback", "USB Bellekten Video Oynatma", "iDrive multimedya menüsünden USB video seçeneğini aktif eder.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "API_USB_VIDEO", listOf("Pasif", "Aktif"), 1, isLockedBySecureCoding = isGSeries),
            CodingPreset("usb_video_codecs", "USB Video Formatları (XviD / MP4 / MKV)", "USB bellekten ek video kodeklerinin oynatılmasını açar.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "VIDEO_CODECS_ACTIVE", listOf("Fabrika", "Tüm Kodekler Aktif (XviD/MKV/VCD)"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("sport_displays", "iDrive Spor Göstergeler (HP & Nm)", "iDrive ekranında anlık beygir gücü ve tork kadranlarını aktif eder.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "SPORT_DISPLAY", listOf("Pasif", "Aktif (Turuncu/Kırmızı)"), 1, isLockedBySecureCoding = isGSeries),
            CodingPreset("sport_displays_color", "Spor Gösterge Renk Teması", "Spor kadranların rengini M Gümüş veya BMW Turuncu yapar.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "SPORT_DISPLAY_COLOR", listOf("Klasik Turuncu/Kırmızı", "M Gümüş/Gri Kadran"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("legal_disclaimer", "iDrive Açılış Yasal Uyarı Ekranını Kapat", "Her çalıştırmada çıkan güvenlik uyarısını kaldırır.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "LEGAL_DISCLAIMER_TIME", listOf("Aktif (Fabrika)", "Kapalı (0 sn)"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("chime_sound_set", "iDrive Uyarı Sesi Paketi (BMW / Rolls-Royce)", "Park sensörü ve sistem ikaz seslerinin tonunu değiştirir.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "SOUND_SIGNAL_SET", listOf("BMW Standart", "Rolls-Royce", "BMW i", "Mini"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("idrive_boot_logo", "iDrive Başlangıç Animasyonu", "Ekran açılış logosunu M Performance veya Alpina yapar.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "STARTUP_EMBLEM", listOf("ConnectedDrive", "M Performance", "Alpina", "BMW i", "Rolls-Royce"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("rdc_safety_temp", "Lastik Basıncı ve Sıcaklığı Gösterimi", "iDrive araç durumu menüsünde lastik basıncı yanında sıcaklık değerini (°C) de gösterir.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "RDC_SAFETY", listOf("Yalnızca Basınç (Fabrika)", "Basınç ve Sıcaklık Aktif (°C)"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("volume_popup", "Ses Seviyesi Değişim Çubuğu (Volume Popup)", "Ses açıp kaparken ekranda anlık ses seviyesi çubuğunu gösterir.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "VOLUME_POPUP", listOf("Kapalı", "Aktif"), 1, isLockedBySecureCoding = isGSeries),
            CodingPreset("asd_disable", "Aktif Ses Tasarımı (ASD) Yapay Motor Sesi", "Hoparlörlerden verilen yapay motor sesini kapatır veya M-Power profiline alır.", CodingCategory.MULTIMEDIA, "ASD", EcuAddress.HU_MEDIA, "ASD_MODEL_RANGE", listOf("Fabrika (Aktif)", "Tamamen Kapalı", "M3/M4 S55 Profili"), 0),
            CodingPreset("seat_heat_temp_l3", "Koltuk Isıtma 3. Kademe Sıcaklık Limiti", "Ön koltuk ısıtmasının en yüksek (3. kademe) hedef sıcaklığını ayarlar.", CodingCategory.COMFORT, bodyEcu, bodyAddr, "TEMP_LEHNE_STUFE_3", listOf("Standart (39°C)", "Sıcak (42°C)", "Maksimum (45°C)"), 0),
            CodingPreset("cornering_fog_lights", "Viraj Aydınlatması (Sis Farları)", "Düşük hızda direksiyon çevrildiğinde ilgili taraf sis farını viraj içi yakar.", CodingCategory.LIGHTING, bodyEcu, bodyAddr, "C_CLC_ENA", listOf("Kapalı (Fabrika)", "Aktif (Viraj Aydınlatma)"), 0),
            CodingPreset("blind_spot_speed", "Kör Nokta Uyarı Aktivasyon Hızı", "Yan ayna kör nokta uyarısının (SWW) devreye girme hız eşiğini düşürür.", CodingCategory.DRIVETRAIN, "ICM", EcuAddress.DSC, "C_ZSW_AKTIVIERUNG_GESCHW", listOf("50 km/h (Fabrika)", "30 km/h", "20 km/h"), 0),
            CodingPreset("exhaust_flap_sport", "Egzoz Valfi Sport Modda Tam Açık", "Sport sürüş modunda egzoz susturucu klapesini sürekli açık tutar.", CodingCategory.DRIVETRAIN, "DME", EcuAddress.DME_DDE, "AUSPUFFKLAPPE_SPORT_OPEN", listOf("Fabrika Haritası", "Sport Modda Tam Açık"), 0),

            // ==================== FULL 13-ECU BIMMERCODE+ EXPANSION ====================
            // HU_NBT / HU_MGU — CarPlay, Android Auto, B&W DSP, Camera & Navigation
            CodingPreset("carplay_fullscreen", "Apple CarPlay Fullscreen Mode", "Expands Apple CarPlay from split-screen to full widescreen display (ID5/ID6/MGU).", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "CARPLAY_FULLSCREEN", listOf("Split-Screen (Factory)", "Fullscreen Active"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("android_auto_enable", "Android Auto Wireless Activation", "Enables native wireless Android Auto interface on iDrive 7/8 MGU head units.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "ANDROID_AUTO_ENABLE", listOf("Off (Factory)", "Active (Wireless)"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("bw_sound_dsp", "Bowers & Wilkins Studio DSP Sound Profile", "Unlocks Bowers & Wilkins Studio / Concert / Stage equalizer profiles on Harman Kardon / HiFi.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "AUDIO_SYSTEM_VAR", listOf("Factory DSP", "Bowers & Wilkins DSP"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("cam_disclaimer_off", "Disable Rear & 360° Camera Legal Warning", "Removes legal warning banner overlay when reversing or viewing surround cameras.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "MACRO_CAM_LEGALDISCLAIMER", listOf("Active (Factory)", "Off (No Warning)"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("navi_fuel_stop", "Navigation Fuel-Stop Proposal", "Suggests fuel stations automatically along active navigation route when range is low.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "NAVI_FUELSTOP_PROPOSAL", listOf("Off", "Active"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("bt_second_phone", "Dual Bluetooth Phone Hands-Free (2nd HFP)", "Allows connecting two smartphones simultaneously for calls & audio streaming.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "BLUETOOTH_2ND_HFP", listOf("1 Phone (Factory)", "2 Phones Active"), 0, isLockedBySecureCoding = isGSeries),
            CodingPreset("clock_gps_auto", "Automatic GPS Time Synchronization", "Synchronizes vehicle clock automatically via GPS/Navigation signal.", CodingCategory.MULTIMEDIA, huEcu, EcuAddress.HU_MEDIA, "SETTINGS_TIME_AUTOMATIC", listOf("Manual (Factory)", "GPS Auto Sync"), 0, isLockedBySecureCoding = isGSeries),

            // EGS — ZF8 Transmission Coding
            CodingPreset("egs_launch_control", "ZF8 Launch Control (LC) Activation", "Enables Sport+ Launch Control flag in EGS transmission control unit.", CodingCategory.DRIVETRAIN, "EGS", EcuAddress.EGS, "LC_ENABLE", listOf("Off (Factory)", "Active (Launch Control)"), 0),
            CodingPreset("egs_coasting_sailing", "ZF8 Eco-Pro Coasting / Sailing Mode", "Decouples transmission at highway coasting speeds to reduce fuel consumption.", CodingCategory.DRIVETRAIN, "EGS", EcuAddress.EGS, "SEGELN_ENABLE", listOf("Off", "Active (Eco-Pro)"), 1),
            CodingPreset("egs_gear_display", "Show Active Gear Number in D & S Modes", "Displays exact gear (D1-D8 / S1-S8) in instrument cluster instead of plain D.", CodingCategory.DRIVETRAIN, "EGS", EcuAddress.EGS, "GANG_ANZEIGE_D_S", listOf("Off (Factory)", "Show D1-D8 / S1-S8"), 0),

            // FRM / REM — Rear Electronic & Footwell Lighting
            CodingPreset("rem_rear_turn_led", "Rear Turn Signal LED Conversion (No Hyperflash)", "Disables cold/warm bulb monitoring for aftermarket rear LED turn signals.", CodingCategory.LIGHTING, "FRM / REM", 0x72, "FRA_H_L_IS_LED", listOf("Factory Halogen", "LED Active (No Error)"), 0),
            CodingPreset("rem_reverse_led", "Reverse Light LED Conversion", "Disables bulb-out error and flicker for LED reverse bulbs.", CodingCategory.LIGHTING, "FRM / REM", 0x72, "RFS_L_IS_LED", listOf("Factory Halogen", "LED Active (No Error)"), 0),
            CodingPreset("rem_brake_led", "Brake Light LED Conversion", "Disables cold/warm checks for LED brake lamps.", CodingCategory.LIGHTING, "FRM / REM", 0x72, "BL_L_IS_LED", listOf("Factory Halogen", "LED Active (No Error)"), 0),
            CodingPreset("rem_license_led", "License Plate LED Brightness & Check", "Disables bulb monitoring for OEM/aftermarket LED license plate lamps.", CodingCategory.LIGHTING, "FRM / REM", 0x72, "KZL_IS_LED", listOf("Factory", "LED Active (No Error)"), 1),

            // KOMBI / DKOMBI — Instrument Cluster Pro Coding
            CodingPreset("kombi_m_gauges", "M-Performance / Alpina Cluster Layout", "Switches digital cluster gauge font and color scheme to M-Sport or Alpina.", CodingCategory.INSTRUMENT, kombiEcu, EcuAddress.KOMBI, "MPM_ENABLE", listOf("Standard BMW", "M-Performance (330 km/h)", "Alpina Blue/Green"), 0),
            CodingPreset("kombi_fuel_warn_km", "Low Fuel Reserve Warning Threshold", "Adjusts remaining range threshold for low-fuel chime warning.", CodingCategory.INSTRUMENT, kombiEcu, EcuAddress.KOMBI, "CC_RW_WARNUNG", listOf("50 km (Factory)", "80 km", "100 km"), 0),
            CodingPreset("kombi_empty_gong", "Disable Ignition-On Door Open Chime", "Silences continuous gong when driver door is open with ignition on.", CodingCategory.INSTRUMENT, kombiEcu, EcuAddress.KOMBI, "CC_ZUENDSCHLUESSEL", listOf("Active (Factory)", "Silent"), 0),

            // PMA / PDC / TRSVC — Park Assist & Cameras
            CodingPreset("pdc_cam_max_speed", "Rear & 360° Camera Max Speed Cutoff", "Allows keeping rear/surround cameras active at higher speeds.", CodingCategory.COMFORT, "PMA / PDC", 0x64, "V_SCHWELLE_2", listOf("15 km/h (Factory)", "50 km/h", "Unlimited (255 km/h)"), 0),
            CodingPreset("pdc_cam_max_dist", "Rear Camera Max Distance Cutoff", "Removes 50-meter forward distance cutoff for rear camera view.", CodingCategory.COMFORT, "PMA / PDC", 0x64, "D_SCHWELLE_2", listOf("50m (Factory)", "255m (Unlimited)"), 0),
            CodingPreset("pdc_auto_front", "Auto-Activate Front PDC at Low Speed", "Automatically activates front parking sensors when approaching obstacles.", CodingCategory.COMFORT, "PMA / PDC", 0x64, "AUTO_PDC", listOf("Off", "Active"), 1),

            // KAFAS — Camera Driver Assistance
            CodingPreset("kafas_sli_enable", "Speed Limit Info (SLI) Traffic Sign Recognition", "Enables KAFAS front camera speed sign recognition in Cluster & HUD.", CodingCategory.DRIVETRAIN, "KAFAS", 0x5D, "SLI_AKTIV", listOf("Off", "Active (Cluster + HUD)"), 0),
            CodingPreset("kafas_hba_speed", "High Beam Assistant (FLA) Activation Speed", "Lowers minimum speed for automatic high-beam activation.", CodingCategory.LIGHTING, "KAFAS", 0x5D, "C_HBA_ENA_V_HI", listOf("40 km/h (Factory)", "30 km/h", "20 km/h"), 0),
            CodingPreset("kafas_ldw_vib", "Lane Departure Steering Vibration Strength", "Adjusts steering wheel haptic vibration intensity for lane departure.", CodingCategory.DRIVETRAIN, "KAFAS", 0x5D, "TLC_VIB_STRENGTH", listOf("Medium (Factory)", "Strong", "Soft"), 0),

            // DSC — Stability & Braking
            CodingPreset("dsc_brake_drying", "Wet-Road Brake Disc Drying", "Periodically applies imperceptible brake pressure in rain to keep rotors dry.", CodingCategory.DRIVETRAIN, "DSC", EcuAddress.DSC, "C_TROCKENBREMSEN", listOf("Active (Factory)", "Enhanced"), 0),
            CodingPreset("dsc_hill_hold", "Hill Start Assist Hold Duration", "Extends brake hold duration when starting on steep inclines.", CodingCategory.DRIVETRAIN, "DSC", EcuAddress.DSC, "C_ANFAHRASSISTENT", listOf("Standard (2s)", "Extended (4s)"), 0),

            // SM2 — Seat Module
            CodingPreset("sm2_easy_entry_dist", "Easy Entry Seat Slide-Back Distance", "Configures how far the driver seat slides back upon exiting.", CodingCategory.COMFORT, "SM2", 0x6D, "EINAUSSTIEGSHILFE_MODUS", listOf("Off (Factory)", "Standard (40mm)", "Maximum (80mm)"), 0),
            CodingPreset("sm2_vent_memory", "Seat Ventilation Last State Memory", "Remembers front seat cooling/ventilation level after restarting.", CodingCategory.COMFORT, "SM2", 0x6D, "SKL_MEMORY_ZEIT", listOf("15 Min (Factory)", "Always Remember"), 0),
            CodingPreset("sm2_heat_stage1", "Heated Seat Stage 1 Temperature", "Fine-tunes driver/passenger stage 1 seat cushion target temperature.", CodingCategory.COMFORT, "SM2", 0x6D, "TEMP_SITZ_STUFE_1", listOf("32°C (Factory)", "35°C", "37°C"), 0),

            // HKFM — Tailgate Extra
            CodingPreset("hkfm_beep_off", "Disable Power Tailgate Closing Warning Beep", "Mutes exterior warning beep while power tailgate closes.", CodingCategory.COMFORT, "HKFM", 0x6E, "HKL_WARNTON_CLOSE", listOf("Active (Factory)", "Silent"), 0),

            // IHKA — Climate Extra
            CodingPreset("ihka_ac_auto_off", "Do Not Auto-Enable A/C When Pressing AUTO", "Prevents A/C compressor from turning on automatically when AUTO climate is pressed.", CodingCategory.COMFORT, "IHKA", EcuAddress.IHKA, "AC_NICHT_EIN_BEI_AUTO", listOf("Factory (A/C On)", "Keep A/C Off"), 0),

            // ACSM — Safety Extra
            CodingPreset("acsm_sbr_duration", "Seatbelt Reminder Chime Duration", "Shortens seatbelt reminder gong duration from 90s to 15s.", CodingCategory.COMFORT, "ACSM", EcuAddress.ACSM, "GURTWARNUNG_DAUER", listOf("90s (Factory)", "30s", "15s"), 0),

            // ASD — Active Sound Design Extra & ASD Plus Layers
            CodingPreset("asd_m5_profile", "ASD Engine Sound Profile (M3 / M5 / M6)", "Selects synthetic cabin engine acoustics profile in ASD amplifier.", CodingCategory.MULTIMEDIA, "ASD", 0x3F, "ASD_ENGINE_PROFILE", listOf("Factory Engine", "Off (Silent)", "S55 (M3/M4)", "S63 (M5/M6 V8)", "B58 Competition"), 0),
            CodingPreset("asd_plus_burbling", "ASD Plus — Exhaust Burbling Layer", "Enables synthetic overrun burble acoustic layer in ASD Plus amplifier.", CodingCategory.MULTIMEDIA, "ASD", 0x3F, "ASD_PLUS_BURBLING", listOf("Off (0x00)", "Sport (0x01)", "Sport+ Competition (0x02)"), 0),
            CodingPreset("asd_plus_downshift", "ASD Plus — Downshift Blip Sound", "Activates rev-match downshift acoustic layer in ASD Plus.", CodingCategory.MULTIMEDIA, "ASD", 0x3F, "ASD_PLUS_DOWNSHIFT", listOf("Off (0x00)", "Active (0x01)"), 0),
            CodingPreset("asd_plus_upshift", "ASD Plus — Upshift Brap Layer", "Activates Sport+ upshift acoustic impulse in ASD Plus.", CodingCategory.MULTIMEDIA, "ASD", 0x3F, "ASD_PLUS_EZA_UPSHIFT", listOf("Off (0x00)", "Active (0x01)"), 0),
            CodingPreset("asd_plus_startup", "ASD Plus — Cold-Start Roar Layer", "Activates enhanced engine startup acoustic layer in ASD Plus.", CodingCategory.MULTIMEDIA, "ASD", 0x3F, "ASD_PLUS_STARTUP", listOf("Off (0x00)", "Active (0x01)"), 0)
        )
    }

    fun buildCafdParameters(isGSeries: Boolean): List<CafdParameter> {
        val bodyEcu = if (isGSeries) "BDC_BODY" else "CAS4"
        val bodyAddr = if (isGSeries) EcuAddress.ZGW_BDC else EcuAddress.FEM_CAS
        val bodyCafd = if (isGSeries) "CAFD_00007083_031_020" else "CAFD_0000000F_005_025"
        val kombiEcu = if (isGSeries) "DKOMBI" else "KOMBI"
        val kombiCafd = if (isGSeries) "CAFD_00004508_009_012" else "CAFD_00000069_009_002"
        val huEcu = if (isGSeries) "HU_MGU" else "HU_NBT"
        val huCafd = if (isGSeries) "CAFD_00003E52_007_018" else "CAFD_00000DED_003_015"

        return listOf(
            // CAS4 / BDC_BODY
            CafdParameter("cafd_msa_mem", bodyEcu, bodyAddr, bodyCafd, "3023 TcMaster2", "TCM_MSA_MEMORY", 0x00, 0x20, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x20)" to "0x20"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_msa_off", bodyEcu, bodyAddr, bodyCafd, "3023 TcMaster2", "TCM_MSA_DEFAULT_OFF", 0x00, 0x10, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x10)" to "0x10"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_comfort_close_fb", bodyEcu, bodyAddr, bodyCafd, "3053 PwMaster", "KOMFORTSCHLIESSUNG_FB", 0x00, 0x80, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x80)" to "0x80"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_comfort_open_fb", bodyEcu, bodyAddr, bodyCafd, "3053 PwMaster", "KOMFORTOEFFNUNG_FB", 0x00, 0x40, "0x40", mapOf("aktiv (0x40)" to "0x40", "nicht_aktiv (0x00)" to "0x00"), "aktiv (0x40)"),
            CafdParameter("cafd_comfort_delay", bodyEcu, bodyAddr, bodyCafd, "3053 PwMaster", "KOMFORT_SCHLIESSEN", 0x09, 0xFF, "0x0F", mapOf("1.5s (0x0F)" to "0x0F", "0.5s (0x05)" to "0x05", "0.0s (0x00)" to "0x00"), "1.5s (0x0F)"),
            CafdParameter("cafd_sa_mem_time", bodyEcu, bodyAddr, bodyCafd, "3030 SeatMemory", "SA_MEMORY_ZEIT", 0x04, 0x03, "0x00", mapOf("15_min (0x00)" to "0x00", "dauerhaft (0x01)" to "0x01"), "15_min (0x00)"),
            CafdParameter("cafd_door_win", bodyEcu, bodyAddr, bodyCafd, "3050 PwClient", "FH_TUERAUF_STOP_MAUT", 0x12, 0x01, "0x01", mapOf("aktiv (0x01)" to "0x01", "nicht_aktiv (0x00)" to "0x00"), "aktiv (0x01)"),

            // FEM_01 Lighting & Convenience
            CafdParameter("cafd_wl_active", "FEM_01", EcuAddress.FEM_CAS, "CAFD_00000794_014_040", "3060 LceMaster", "WL_AKTIVIERUNG", 0x0E, 0xC0, "0x80", mapOf("nicht_aktiv (0x00)" to "0x00", "LDS_in_A (0x80)" to "0x80", "LDS_in_A_oder_2 (0xC0)" to "0xC0"), "LDS_in_A (0x80)"),
            CafdParameter("cafd_wl_time", "FEM_01", EcuAddress.FEM_CAS, "CAFD_00000794_014_040", "3060 LceMaster", "WL_TIMEOUT", 0x0F, 0xFF, "0x14", mapOf("20s (0x14)" to "0x14", "40s (0x28)" to "0x28", "60s (0x3C)" to "0x3C", "10s (0x0A)" to "0x0A"), "20s (0x14)"),
            CafdParameter("cafd_nsw_fl", "FEM_01", EcuAddress.FEM_CAS, "CAFD_00000794_014_040", "3060 LceMaster", "NSW_AUS_BEI_FL", 0x14, 0x20, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x20)" to "0x20"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_asp_fold", "FEM_01", EcuAddress.FEM_CAS, "CAFD_00000794_014_040", "3110 PfExteriorMirrorParam", "ASP_BEIKLAPPEN", 0x12, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_paddles", "FEM_01", EcuAddress.FEM_CAS, "CAFD_00000794_014_040", "3160 PfLinSteeringWheel", "PADDLES_VERBAUT", 0x18, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_led_nsw_warm", "FEM_01", EcuAddress.FEM_CAS, "CAFD_00000794_014_040", "3061 LceLampMapping", "NSW_L_WARMUEBERWACHUNG", 0x30, 0x01, "0x01", mapOf("aktiv (0x01)" to "0x01", "nicht_aktiv (0x00)" to "0x00"), "aktiv (0x01)"),
            CafdParameter("cafd_led_nsw_is_led", "FEM_01", EcuAddress.FEM_CAS, "CAFD_00000794_014_040", "3061 LceLampMapping", "NSW_L_IS_LED", 0x30, 0x04, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x04)" to "0x04"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_battery_class", "FEM_01", EcuAddress.FEM_CAS, "CAFD_00000794_014_040", "3040 PfcAep", "VCM_AEP_BATTERY_CLASS", 0x22, 0xFF, "0x5A", mapOf("80ah_agm (0x50)" to "0x50", "90ah_agm (0x5A)" to "0x5A", "105ah_agm (0x69)" to "0x69", "70ah_agm (0x46)" to "0x46"), "90ah_agm (0x5A)"),

            // KOMBI Instrument Cluster
            CafdParameter("cafd_kombi_logo", kombiEcu, EcuAddress.KOMBI, kombiCafd, "3000 Anzeige_Konfiguration", "BMW_LOGO", 0x08, 0x07, "0x00", mapOf("ag (0x00)" to "0x00", "m_performance (0x01)" to "0x01", "alpina (0x03)" to "0x03"), "ag (0x00)"),
            CafdParameter("cafd_dig_speed", kombiEcu, EcuAddress.KOMBI, kombiCafd, "3000 Anzeige_Konfiguration", "BC_DIGITAL_V", 0x0C, 0x01, "0x01", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "aktiv (0x01)"),
            CafdParameter("cafd_speed_corr", kombiEcu, EcuAddress.KOMBI, kombiCafd, "3000 Anzeige_Konfiguration", "BC_DIGITAL_V_KORREKTUR", 0x0C, 0x02, "0x00", mapOf("tacho (0x00)" to "0x00", "gps_echt (0x02)" to "0x02"), "tacho (0x00)"),
            CafdParameter("cafd_bc_datum", kombiEcu, EcuAddress.KOMBI, kombiCafd, "3000 Anzeige_Konfiguration", "BC_DATUM", 0x0D, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_hud_turn", kombiEcu, EcuAddress.KOMBI, kombiCafd, "3008 HUD_Konfiguration", "HMI_HUD_TURN_INDICATOR", 0x19, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),

            // HU_NBT / HU_MGU Multimedia & iDrive (Full 3000..3005 BMW CAFD Section Tree)
            // 3000 HMI
            CafdParameter("cafd_vim_lock", huEcu, EcuAddress.HU_MEDIA, huCafd, "3000 HMI", "SPEEDLOCK_X_KMH_MAX", 0x61, 0xFF, "0x03", mapOf("3_kmh (0x03)" to "0x03", "werte_FF (0xFF)" to "0xFF"), "3_kmh (0x03)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_usb_video", huEcu, EcuAddress.HU_MEDIA, huCafd, "3000 HMI", "API_USB_VIDEO", 0x38, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "both (0x01)" to "0x01"), "nicht_aktiv (0x00)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_codecs", huEcu, EcuAddress.HU_MEDIA, huCafd, "3000 HMI", "VIDEO_CODECS_ACTIVE", 0x38, 0x02, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x02)" to "0x02"), "nicht_aktiv (0x00)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_sport_cid", huEcu, EcuAddress.HU_MEDIA, huCafd, "3000 HMI", "EFF_DYN_SPORT_CID", 0x44, 0x01, "0x01", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "aktiv (0x01)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_rdc_safety", huEcu, EcuAddress.HU_MEDIA, huCafd, "3000 HMI", "RDC_SAFETY", 0x45, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_navi_fuel", huEcu, EcuAddress.HU_MEDIA, huCafd, "3000 HMI", "NAVI_FUELSTOP_PROPOSAL", 0x46, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)", isLockedBySecureCoding = isGSeries),
            // 3001 EXBOX
            CafdParameter("cafd_legal_disc", huEcu, EcuAddress.HU_MEDIA, huCafd, "3001 EXBOX", "LEGAL_DISCLAIMER_TIME", 0x20, 0xFF, "0x0A", mapOf("ld_mit_timeout (0x0A)" to "0x0A", "kein_ld (0x00)" to "0x00"), "ld_mit_timeout (0x0A)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_cam_legal", huEcu, EcuAddress.HU_MEDIA, huCafd, "3001 EXBOX", "MACRO_CAM_LEGALDISCLAIMER", 0x21, 0xFF, "0x0A", mapOf("ld_mit_timeout (0x0A)" to "0x0A", "kein_ld (0x00)" to "0x00"), "ld_mit_timeout (0x0A)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_startup_emblem", huEcu, EcuAddress.HU_MEDIA, huCafd, "3001 EXBOX", "STARTUP_EMBLEM", 0x22, 0x0F, "0x00", mapOf("variant_00_bmw (0x00)" to "0x00", "variant_01_m (0x01)" to "0x01", "variant_06_alpina (0x06)" to "0x06"), "variant_00_bmw (0x00)", isLockedBySecureCoding = isGSeries),
            // 3002 AUDIO_TUNER_TRAFFIC
            CafdParameter("cafd_sound_set", huEcu, EcuAddress.HU_MEDIA, huCafd, "3002 AUDIO_TUNER_TRAFFIC", "SOUND_SIGNAL_SET", 0x48, 0x07, "0x00", mapOf("bmw (0x00)" to "0x00", "rolls_royce (0x01)" to "0x01", "bmw_i (0x02)" to "0x02", "mini (0x03)" to "0x03"), "bmw (0x00)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_vol_popup", huEcu, EcuAddress.HU_MEDIA, huCafd, "3002 AUDIO_TUNER_TRAFFIC", "VOLUME_POPUP_DISPLAY", 0x49, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_am_band", huEcu, EcuAddress.HU_MEDIA, huCafd, "3002 AUDIO_TUNER_TRAFFIC", "RADIO_BAND_AM", 0x4A, 0x01, "0x01", mapOf("aktiv (0x01)" to "0x01", "nicht_aktiv (0x00)" to "0x00"), "aktiv (0x01)", isLockedBySecureCoding = isGSeries),
            // 3003 TELEFON_TELEMATIK_ONLINE
            CafdParameter("cafd_bt_2nd_hfp", huEcu, EcuAddress.HU_MEDIA, huCafd, "3003 TELEFON_TELEMATIK_ONLINE", "BLUETOOTH_2ND_HFP", 0x50, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_bt_coverart", huEcu, EcuAddress.HU_MEDIA, huCafd, "3003 TELEFON_TELEMATIK_ONLINE", "ENT_BTAS_IAP_COVERART", 0x51, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_carplay_full", huEcu, EcuAddress.HU_MEDIA, huCafd, "3003 TELEFON_TELEMATIK_ONLINE", "CARPLAY_FULLSCREEN", 0x52, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)", isLockedBySecureCoding = isGSeries),
            // 3004 SYSTEM_EINSTELLUNGEN
            CafdParameter("cafd_clock_auto", huEcu, EcuAddress.HU_MEDIA, huCafd, "3004 SYSTEM_EINSTELLUNGEN", "SETTINGS_TIME_AUTOMATIC", 0x54, 0x03, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "navigation (0x01)" to "0x01", "online (0x02)" to "0x02"), "nicht_aktiv (0x00)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_acoustic_lock_ui", huEcu, EcuAddress.HU_MEDIA, huCafd, "3004 SYSTEM_EINSTELLUNGEN", "ACOUSTICAL_LOCK_CONFIRM", 0x55, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)", isLockedBySecureCoding = isGSeries),
            // 3005 APIX_CID
            CafdParameter("cafd_cid_res", huEcu, EcuAddress.HU_MEDIA, huCafd, "3005 APIX_CID", "DISPLAY_SIZE_RESOLUTION", 0x58, 0x07, "0x02", mapOf("6.5_800x480 (0x01)" to "0x01", "8.8_1280x480 (0x02)" to "0x02", "10.25_1440x540 (0x03)" to "0x03"), "8.8_1280x480 (0x02)", isLockedBySecureCoding = isGSeries),
            CafdParameter("cafd_cid_var", huEcu, EcuAddress.HU_MEDIA, huCafd, "3005 APIX_CID", "DISPLAY_VARIANTE", 0x59, 0x03, "0x01", mapOf("schmales_display (0x00)" to "0x00", "breites_display (0x01)" to "0x01"), "breites_display (0x01)", isLockedBySecureCoding = isGSeries),

            // HKFM Tailgate
            CafdParameter("cafd_hkfm_remote_close", "HKFM", EcuAddress.FEM_CAS, "CAFD_00005710_001_000", "3010 HklGeneral", "HKL_REMOTECONTROLLIFTGATEBUTTON_LONGPRESS_CLOSE", 0x00, 0x08, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x08)" to "0x08"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_hkfm_rocker_close", "HKFM", EcuAddress.FEM_CAS, "CAFD_00005710_001_000", "3010 HklGeneral", "HKL_ROCKERSWITCHPOS1_LONGPRESS_CLOSE", 0x00, 0x08, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x08)" to "0x08"), "nicht_aktiv (0x00)"),

            // IHKA Climate Control
            CafdParameter("cafd_ihka_mem_off", "IHKA", EcuAddress.IHKA, "CAFD_000016EE_113_112", "3000 General", "MEMORY_OFF", 0x05, 0x01, "0x01", mapOf("aktiv (0x01)" to "0x01", "nicht_aktiv (0x00)" to "0x00"), "aktiv (0x01)"),
            CafdParameter("cafd_ihka_mem_recirc", "IHKA", EcuAddress.IHKA, "CAFD_000016EE_113_112", "3000 General", "MEMORY_UMLUFT", 0x05, 0x02, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x02)" to "0x02"), "nicht_aktiv (0x00)"),

            // ACSM Crash Safety Module
            CafdParameter("cafd_sbr_driver", "ACSM", EcuAddress.ACSM, "CAFD_00000911_004_000", "3000 Ausstattungsflags", "SBR_PREWARNING_FAHRER", 0x05, 0x01, "0x01", mapOf("aktiv (0x01)" to "0x01", "nicht_aktiv (0x00)" to "0x00"), "aktiv (0x01)"),
            CafdParameter("cafd_sbr_pass", "ACSM", EcuAddress.ACSM, "CAFD_00000911_004_000", "3000 Ausstattungsflags", "SBR_PREWARNING_BEIFAHRER", 0x05, 0x02, "0x02", mapOf("aktiv (0x02)" to "0x02", "nicht_aktiv (0x00)" to "0x00"), "aktiv (0x02)"),
            CafdParameter("cafd_sbr_dur", "ACSM", EcuAddress.ACSM, "CAFD_00000911_004_000", "3001 Gurtwarnung", "GURTWARNUNG_DAUER", 0x08, 0xFF, "0x5A", mapOf("90s (0x5A)" to "0x5A", "30s (0x1E)" to "0x1E", "15s (0x0F)" to "0x0F"), "90s (0x5A)"),

            // EGS ZF8 Transmission Control
            CafdParameter("cafd_egs_2tb", "EGS", EcuAddress.EGS, "CAFD_0000023F_016_016", "3000 Applikation", "SPORTSCHALTER", 0x04, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv_2TB (0x01)" to "0x01"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_egs_lc", "EGS", EcuAddress.EGS, "CAFD_0000023F_016_016", "3000 Applikation", "LC_ENABLE", 0x06, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_egs_sail", "EGS", EcuAddress.EGS, "CAFD_0000023F_016_016", "3000 Applikation", "SEGELN_ENABLE", 0x07, 0x01, "0x01", mapOf("aktiv (0x01)" to "0x01", "nicht_aktiv (0x00)" to "0x00"), "aktiv (0x01)"),
            CafdParameter("cafd_egs_gear", "EGS", EcuAddress.EGS, "CAFD_0000023F_016_016", "3001 Anzeige", "GANG_ANZEIGE_D_S", 0x0A, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),

            // FRM / REM Rear Electronic & Lighting
            CafdParameter("cafd_rem_turn_led", "FRM / REM", 0x72, "CAFD_000007A1_005_034", "3061 LceLampMapping", "FRA_H_L_IS_LED", 0x10, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_rem_rfs_led", "FRM / REM", 0x72, "CAFD_000007A1_005_034", "3061 LceLampMapping", "RFS_L_IS_LED", 0x12, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_rem_bl_led", "FRM / REM", 0x72, "CAFD_000007A1_005_034", "3061 LceLampMapping", "BL_L_IS_LED", 0x14, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_rem_pdc_rear", "FRM / REM", 0x72, "CAFD_000007A1_005_034", "3203 PdcMaster", "V_SCHWELLE_2", 0x20, 0xFF, "0x0F", mapOf("15_kmh (0x0F)" to "0x0F", "50_kmh (0x32)" to "0x32", "255_kmh (0xFF)" to "0xFF"), "15_kmh (0x0F)"),

            // DSC / ICM Stability & Driver Assist
            CafdParameter("cafd_dsc_dry", "DSC", EcuAddress.DSC, "CAFD_000002A3_004_001", "3000 Allgemein", "C_TROCKENBREMSEN", 0x08, 0x01, "0x01", mapOf("aktiv (0x01)" to "0x01", "nicht_aktiv (0x00)" to "0x00"), "aktiv (0x01)"),
            CafdParameter("cafd_dsc_hill", "DSC", EcuAddress.DSC, "CAFD_000002A3_004_001", "3000 Allgemein", "C_ANFAHRASSISTENT", 0x09, 0x03, "0x01", mapOf("standard_2s (0x01)" to "0x01", "extended_4s (0x02)" to "0x02"), "standard_2s (0x01)"),
            CafdParameter("cafd_icm_blindspot", "ICM", EcuAddress.DSC, "CAFD_0000067B_002_003", "3000 Daten", "C_ZSW_AKTIVIERUNG_GESCHW", 0x12, 0xFF, "0x32", mapOf("50_kmh (0x32)" to "0x32", "30_kmh (0x1E)" to "0x1E", "20_kmh (0x14)" to "0x14"), "50_kmh (0x32)"),

            // PMA / PDC Park Distance & Cameras
            CafdParameter("cafd_pdc_vmax", "PMA / PDC", 0x64, "CAFD_00000909_004_002", "3009 D_SCHWELLE", "V_SCHWELLE_2", 0x04, 0xFF, "0x0F", mapOf("15_kmh (0x0F)" to "0x0F", "50_kmh (0x32)" to "0x32", "unlimited (0xFF)" to "0xFF"), "15_kmh (0x0F)"),
            CafdParameter("cafd_pdc_dmax", "PMA / PDC", 0x64, "CAFD_00000909_004_002", "3009 D_SCHWELLE", "D_SCHWELLE_2", 0x05, 0xFF, "0x32", mapOf("50m (0x32)" to "0x32", "255m (0xFF)" to "0xFF"), "50m (0x32)"),
            CafdParameter("cafd_pdc_auto", "PMA / PDC", 0x64, "CAFD_00000909_004_002", "3000 Parken", "AUTO_PDC", 0x08, 0x01, "0x01", mapOf("aktiv (0x01)" to "0x01", "nicht_aktiv (0x00)" to "0x00"), "aktiv (0x01)"),

            // KAFAS Camera Assistance
            CafdParameter("cafd_kafas_sli", "KAFAS", 0x5D, "CAFD_00001148_000_029", "3010 SLI_CODING", "SLI_AKTIV", 0x02, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_kafas_hba", "KAFAS", 0x5D, "CAFD_00001148_000_029", "3050 FLA_CODING", "C_HBA_ENA_V_HI", 0x06, 0xFF, "0x28", mapOf("40_kmh (0x28)" to "0x28", "30_kmh (0x1E)" to "0x1E", "20_kmh (0x14)" to "0x14"), "40_kmh (0x28)"),
            CafdParameter("cafd_kafas_ldw", "KAFAS", 0x5D, "CAFD_00001148_000_029", "3020 TLC_CODING", "TLC_VIB_STRENGTH", 0x0B, 0x03, "0x01", mapOf("soft (0x00)" to "0x00", "medium (0x01)" to "0x01", "strong (0x02)" to "0x02"), "medium (0x01)"),

            // ASD Active Sound Design & ASD Plus Layers
            CafdParameter("cafd_asd_model", "ASD", 0x3F, "CAFD_00000F9B_001_016", "3000 ASD_Configuration", "ASD_MODEL_RANGE", 0x00, 0xFF, "0x02", mapOf("factory (0x02)" to "0x02", "off_silent (0x00)" to "0x00", "m3_m4_s55 (0x06)" to "0x06", "m5_m6_s63 (0x08)" to "0x08"), "factory (0x02)"),
            CafdParameter("cafd_asd_burbling", "ASD", 0x3F, "CAFD_00000F9B_001_016", "3001 ASD_Plus", "ASD_PLUS_BURBLING", 0x04, 0x03, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "sport (0x01)" to "0x01", "competition (0x02)" to "0x02"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_asd_downshift", "ASD", 0x3F, "CAFD_00000F9B_001_016", "3001 ASD_Plus", "ASD_PLUS_DOWNSHIFT", 0x05, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_asd_upshift", "ASD", 0x3F, "CAFD_00000F9B_001_016", "3001 ASD_Plus", "ASD_PLUS_EZA_UPSHIFT", 0x06, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_asd_startup", "ASD", 0x3F, "CAFD_00000F9B_001_016", "3001 ASD_Plus", "ASD_PLUS_STARTUP", 0x07, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_vim_menu", huEcu, EcuAddress.HU_MEDIA, huCafd, "3000 HMI", "SPEEDLOCK_FREISCHALTMENU", 0x62, 0x01, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "aktiv (0x01)" to "0x01"), "nicht_aktiv (0x00)", isLockedBySecureCoding = isGSeries),

            // SM2 Seat Module
            CafdParameter("cafd_sm2_easy", "SM2", 0x6D, "CAFD_000000B5_012_004", "3000 SM_GLOBAL", "EINAUSSTIEGSHILFE_MODUS", 0x04, 0x03, "0x00", mapOf("nicht_aktiv (0x00)" to "0x00", "standard_40mm (0x01)" to "0x01", "max_80mm (0x02)" to "0x02"), "nicht_aktiv (0x00)"),
            CafdParameter("cafd_sm2_vent", "SM2", 0x6D, "CAFD_000000B5_012_004", "3000 SM_GLOBAL", "SKL_MEMORY_ZEIT", 0x06, 0x03, "0x00", mapOf("15_min (0x00)" to "0x00", "dauerhaft (0x01)" to "0x01"), "15_min (0x00)"),
            CafdParameter("cafd_sm2_heat1", "SM2", 0x6D, "CAFD_000000B5_012_004", "3007 SITZHEIZUNG", "TEMP_SITZ_STUFE_1", 0x0C, 0xFF, "0x20", mapOf("32C (0x20)" to "0x20", "35C (0x23)" to "0x23", "37C (0x25)" to "0x25"), "32C (0x20)")
        )
    }
}
