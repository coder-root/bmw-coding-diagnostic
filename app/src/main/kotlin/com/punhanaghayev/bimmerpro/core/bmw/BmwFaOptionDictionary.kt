package com.punhanaghayev.bimmerpro.core.bmw

import com.punhanaghayev.bimmerpro.core.i18n.AppLanguage

/**
 * Comprehensive offline BMW Factory Order (FA/VO / SALAPA) option dictionary
 * covering S1CA–S9AA codes across E/F/G/I/U series with native 4-language support (EN/TR/AZ/RU).
 */
object BmwFaOptionDictionary {

    data class OptionDesc(
        val en: String,
        val tr: String,
        val az: String,
        val ru: String
    ) {
        fun forLanguage(language: AppLanguage): String = when (language) {
            AppLanguage.EN, AppLanguage.DE -> en
            AppLanguage.TR -> tr
            AppLanguage.AZ -> az
            AppLanguage.RU -> ru
        }
    }

    private val entries: Map<String, OptionDesc> = mapOf(
        // 1xx — Efficiency, Emissions & Drivetrain
        "1CA" to OptionDesc("Selection of COP Relevant Vehicles", "COP Uyumlu Araç Seçimi", "COP Uyğun Avtomobil Seçimi", "Выбор авто, релевантных COP"),
        "1CB" to OptionDesc("CO2 Package / EfficientDynamics", "CO2 Paketi / EfficientDynamics", "CO2 Paketi / EfficientDynamics", "Объем CO2 / EfficientDynamics"),
        "1CC" to OptionDesc("Auto Start/Stop Function", "Otomatik Start/Stop Fonksiyonu", "Avtomatik Start/Stop Funksiyası", "Функция Auto Start/Stop"),
        "1CD" to OptionDesc("Brake Energy Regeneration", "Fren Enerjisi Geri Kazanımı", "Əyləc Enerjisi Bərpası", "Рекуперация энергии торможения"),
        "1CE" to OptionDesc("48V Mild Hybrid Recuperation System", "48V Hafif Hibrit Geri Kazanım Sistemi", "48V Yüngül Hibrid Bərpa Sistemi", "Система рекуперации 48V Mild Hybrid"),
        "1MA" to OptionDesc("M Sport Exhaust System", "M Sport Egzoz Sistemi", "M Sport Səsboğucu Sistemi", "Спортивная выхлопная система M"),
        "1XN" to OptionDesc("21\" M Light Alloy Wheels Y-Spoke", "21\" M Hafif Alaşım Jantlar", "21\" M Yüngül Lehimli Disklər", "21\" легкосплавные диски M"),

        // 2xx — Transmission, Steering, Suspension & Brakes
        "205" to OptionDesc("Automatic Transmission (Steptronic 8-Speed)", "Otomatik Şanzıman (Steptronic 8 İleri)", "Avtomatik Sürətlər Qutusu (Steptronic 8)", "Автоматическая КП (Steptronic 8-ст.)"),
        "216" to OptionDesc("Hydro Steering-Servotronic", "Servotronic Hidrolik Direksiyon", "Servotronic Sükan Sistemi", "Гидроусилитель руля Servotronic"),
        "223" to OptionDesc("Adaptive Suspension (EDC)", "Adaptif Süspansiyon (EDC)", "Adaptiv Asqı (EDC)", "Адаптивная подвеска (EDC)"),
        "225" to OptionDesc("Standard Suspension", "Standart Süspansiyon", "Standart Asqı", "Серийная подвеска"),
        "226" to OptionDesc("Sports Suspension Settings", "Spor Süspansiyon Ayarları", "İdman Asqı Tənzimləməsi", "Спортивная настройка ходовой части"),
        "229" to OptionDesc("Dynamic Drive Active Roll Stabilization", "Dynamic Drive Aktif Viraj Dengeleyici", "Dynamic Drive Aktiv Stabilizator", "Система Dynamic Drive"),
        "230" to OptionDesc("EU-Specific Additional Equipment", "AB Pazarına Özel Ek Donanım", "Aİ Bazarı Xüsusi Əlavə Avadanlıq", "Дополнительное оборудование для ЕС"),
        "248" to OptionDesc("Steering Wheel Heating", "Direksiyon Simidi Isıtma", "Sükan Qızdırıcısı", "Обогрев рулевого колеса"),
        "249" to OptionDesc("Multifunction Steering Wheel", "Çok Fonksiyonlu Direksiyon", "Çoxfunksiyalı Sükan", "Многофункциональное рулевое колесо"),
        "255" to OptionDesc("Sports Leather Steering Wheel", "Spor Deri Direksiyon", "İdman Dəri Sükan", "Спортивное кожаное рулевое колесо"),
        "258" to OptionDesc("Runflat Tyres", "Patlamayan (Runflat) Lastikler", "Runflat Təkərlər", "Шины с возможностью аварийного хода (Runflat)"),
        "2NH" to OptionDesc("M Sport Brake System", "M Sport Fren Sistemi", "M Sport Əyləc Sistemi", "Спортивные тормоза M"),
        "2PA" to OptionDesc("Locking Wheel Bolts", "Jant Kilit Bijonları", "Təkər Kilid Boltları", "Секретные колесные болты"),
        "2T4" to OptionDesc("M Sport Differential", "M Sport Diferansiyel", "M Sport Diferensial", "Спортивный дифференциал M"),
        "2TB" to OptionDesc("Sport Automatic Transmission (Paddle Shifters)", "Sport Otomatik Şanzıman (F1 Kulakçık)", "İdman Avtomatik Sürətlər Qutusu (F1)", "Спортивная АКПП (подрулевые лепестки)"),
        "2TE" to OptionDesc("Automatic Transmission w/ Shift Paddles", "Kulakçıklı Otomatik Şanzıman", "Sükanaltı Dəyişdiricili Avtomatik Qutu", "АКПП с подрулевыми переключателями"),
        "2VA" to OptionDesc("Adaptive Drive Chassis & Suspension", "Adaptive Drive Şasi ve Süspansiyon", "Adaptive Drive Şassi və Asqı", "Настройка ходовой части Adaptive Drive"),
        "2VB" to OptionDesc("Tyre Pressure Display (TPMS)", "Lastik Basınç Göstergesi (TPMS)", "Təkər Təzyiqi Göstəricisi (TPMS)", "Индикация давления в шинах (TPMS)"),
        "2VF" to OptionDesc("Adaptive M Suspension", "Adaptif M Süspansiyon", "Adaptiv M Asqı", "Адаптивная подвеска M"),
        "2VH" to OptionDesc("Integral Active Steering (4-Wheel Steering)", "İntegral Aktif Direksiyon (Arka Aks Yönlendirme)", "İnteqral Aktiv Sükan (Arxa Ox Dönmə)", "Интегральное активное рулевое управление"),
        "2VL" to OptionDesc("Variable Sport Steering", "Değişken Spor Direksiyon", "Dəyişkən İdman Sükanı", "Адаптивное спортивное рулевое управление"),

        // 3xx — Exterior, Access, Roof, Cameras & M Sport
        "302" to OptionDesc("Alarm System (DWA)", "Alarm Sistemi (DWA)", "Siqnalizasiya Sistemi (DWA)", "Система сигнализации (DWA)"),
        "316" to OptionDesc("Automatic Trunk Lid Mechanism", "Elektrikli Otomatik Bagaj Kapağı", "Elektrikli Avtomatik Baqaj Qapağı", "Автоматический привод багажной двери"),
        "319" to OptionDesc("Integrated Universal Remote Control", "Entegre Garaj Kapısı Kumandası", "İnteqrasiya Edilmiş Qaraj Pultu", "Встроенный универсальный пульт ДУ"),
        "320" to OptionDesc("Deleted Model Lettering", "Model Yazısı İptali", "Model Yazısının Ləğvi", "Отсутствие обозначения модели"),
        "322" to OptionDesc("Comfort Access System (Keyless Entry)", "Konfor Erişim Sistemi (Anahtarsız Giriş)", "Komfort Giriş Sistemi (Açarsız Giriş)", "Система комфортного доступа (Keyless)"),
        "323" to OptionDesc("Soft-Close Automatic Doors", "Vakumlu (Soft-Close) Kapılar", "Vakumlu (Soft-Close) Qapılar", "Автодоводчик дверей (Soft-Close)"),
        "337" to OptionDesc("M Sport Package", "M Sport Paket", "M Sport Paketi", "Спортивный пакет M"),
        "33B" to OptionDesc("M Sport Package Pro", "M Sport Pro Paketi", "M Sport Pro Paketi", "Спортивный пакет M Pro"),
        "3AC" to OptionDesc("Trailer Coupling (Electric Towbar)", "Elektrikli Çeki Demiri", "Elektrikli Qoşqu Qarmağı", "Тягово-сцепное устройство с электроприводом"),
        "3AG" to OptionDesc("Reversing Camera", "Geri Görüş Kamerası", "Arxa Görüş Kamerası", "Камера заднего вида"),
        "3DS" to OptionDesc("BMW Display Key", "BMW Ekranlı Akıllı Anahtar", "BMW Ekranlı Ağıllı Açar", "Интерактивный ключ BMW Display Key"),
        "3KA" to OptionDesc("Acoustic Comfort Glazing", "Akustik Konfor Camları", "Akustik Komfort Şüşələr", "Акустическое комфортное остекление"),
        "3MF" to OptionDesc("BMW Individual Lights Shadow Line", "BMW Individual Shadow Line Farlar", "BMW Individual Shadow Line Faralar", "Фары BMW Individual Shadow Line"),

        // 4xx — Interior, Sunroof, Mirrors, Seats & Ambient Lighting
        "402" to OptionDesc("Panoramic Glass Roof", "Panoramik Cam Tavan", "Panoramik Şüşə Dam", "Панорамная стеклянная крыша"),
        "403" to OptionDesc("Electric Glass Sunroof", "Elektrikli Cam Sunroof", "Elektrikli Şüşə Lyuk", "Стеклянная крыша с электроприводом"),
        "415" to OptionDesc("Electric Rear Window Sunblind", "Elektrikli Arka Cam Perdesi", "Elektrikli Arxa Şüşə Pərdəsi", "Солнцезащитная шторка Зд с электроприводом"),
        "416" to OptionDesc("Roller Sun Visor Rear / Lateral", "Arka ve Yan Makam Perdeleri", "Arxa və Yan Günəş Pərdələri", "Солнцезащитные шторки задние и боковые"),
        "420" to OptionDesc("Sun Protection Glazing (Tinted Glass)", "Güneş Korumalı Karartılmış Camlar", "Günəşdən Qoruyan Tünd Şüşələr", "Солнцезащитное остекление (тонировка)"),
        "423" to OptionDesc("Velour Floor Mats", "Velur Paspaslar", "Velür Ayaqaltılar", "Ножные коврики Velours"),
        "428" to OptionDesc("Warning Triangle and First Aid Kit", "Uyarı Üçgeni ve İlk Yardım Çantası", "Xəbərdarlıq Üçbucağı və İlk Yardım Dəsti", "Знак аварийной остановки и аптечка"),
        "430" to OptionDesc("Interior & Exterior Auto-Dimming Mirrors", "İç ve Dış Otomatik Kararan Aynalar", "Avtomatik Qaralan Daxili və Xarici Güzgülər", "Внутр. и наружн. зеркала с автозатемнением"),
        "431" to OptionDesc("Interior Rear-View Mirror Auto-Dip", "Otomatik Kararan İç Dikiz Aynası", "Avtomatik Qaralan Daxili Güzgü", "Внутреннее зеркало с автозатемнением"),
        "453" to OptionDesc("Climate-Controlled Front Seats (Ventilated)", "Ön Koltuk Havalandırma / Soğutma", "Ön Oturacaqların Ventilyasiyası", "Сиденья Пд с вентиляцией"),
        "456" to OptionDesc("Comfort Seats with Electric Memory", "Elektrikli Hafızalı Konfor Koltuklar", "Elektrikli Yaddaşlı Komfort Oturacaqlar", "Комфортные сиденья с памятью"),
        "459" to OptionDesc("Electric Seat Adjustment with Memory", "Hafızalı Elektrikli Koltuk Ayarı", "Yaddaşlı Elektrikli Oturacaq Tənzimləməsi", "Эл. регулировка сидений с памятью"),
        "465" to OptionDesc("Through-Loading System (Split Rear Seat)", "Katlanabilir Arka Koltuklar", "Qatlanan Arxa Oturacaqlar", "Система люка для перевозки длинномеров"),
        "481" to OptionDesc("Sports Seats for Driver & Front Passenger", "Ön Spor Koltuklar", "Ön İdman Oturacaqları", "Спортивные сиденья Пд"),
        "488" to OptionDesc("Lumbar Support Driver & Passenger", "Bel Desteği (Sürücü & Yolcu)", "Bel Dəstəyi (Sürücü və Sərnişin)", "Поясничная опора водителя и пер. пасс."),
        "493" to OptionDesc("Storage Compartment Package", "Eşya Saklama Alanı Paketi", "Əşya Saxlama Paketi", "Пакет мест хранения"),
        "494" to OptionDesc("Seat Heating Driver & Front Passenger", "Ön Koltuk Isıtma", "Ön Oturacaqların Qızdırılması", "Обогрев передних сидений"),
        "496" to OptionDesc("Seat Heating Rear", "Arka Koltuk Isıtma", "Arxa Oturacaqların Qızdırılması", "Обогрев задних сидений"),
        "4HA" to OptionDesc("Seat Heating Front & Rear", "Ön ve Arka Koltuk Isıtma", "Ön və Arxa Oturacaq Qızdırıcısı", "Обогрев передних и задних сидений"),
        "4NB" to OptionDesc("4-Zone Automatic Climate Control", "4 Bölgeli Otomatik Klima", "4 Zonalı Avtomatik İqlim Nəzarəti", "4-зонный автоматический климат-контроль"),
        "4T7" to OptionDesc("Massage Function for Driver & Passenger", "Ön Koltuk Masaj Fonksiyonu", "Ön Oturacaqlar üçün Masaj Funksiyası", "Функция массажа для водителя и пер. пасс."),
        "4U9" to OptionDesc("Acoustic Pedestrian Protection (IconicSounds / ASD)", "Akustik Yaya Koruma (IconicSounds / ASD)", "Akustik Piyada Qorunması (IconicSounds / ASD)", "Акустическая защита пешеходов (IconicSounds / ASD)"),
        "4UR" to OptionDesc("Ambient Interior Light", "İç Ambiyans Aydınlatması", "Salon Ambiyans İşıqlandırması", "Сопроводительное освещение салона"),

        // 5xx — Lighting, Climate, ADAS & Driver Assistance
        "502" to OptionDesc("Headlight Cleaning System", "Far Yıkama Sistemi", "Fara Yuma Sistemi", "Система омывателей фар"),
        "508" to OptionDesc("Park Distance Control (PDC Front/Rear)", "Park Mesafe Kontrolü (PDC Ön/Arka)", "Park Məsafə Nəzarəti (PDC Ön/Arxa)", "Сигнализация аварийного сближения (PDC)"),
        "521" to OptionDesc("Rain Sensor & Auto Headlights", "Yağmur Sensörü ve Otomatik Farlar", "Yağış Sensoru və Avtomatik Faralar", "Датчик дождя и автосвет"),
        "522" to OptionDesc("Bi-Xenon Headlights", "Bi-Xenon Farlar", "Bi-Xenon Faralar", "Биксеноновые фары"),
        "524" to OptionDesc("Adaptive Headlights", "Adaptif Viraj Farları", "Adaptiv Dönən Faralar", "Адаптивное освещение поворотов"),
        "534" to OptionDesc("Dual-Zone Automatic Air Conditioning", "Gelişmiş 2 Bölgeli Otomatik Klima", "2 Zonalı Avtomatik İqlim Nəzarəti", "2-зонный автоматический климат-контроль"),
        "544" to OptionDesc("Cruise Control with Brake Function", "Fren Fonksiyonlu Hız Sabitleyici", "Əyləc Funksiyalı Kruiz-Kontrol", "Круиз-контроль с функцией подтормаживания"),
        "548" to OptionDesc("Kilometre Speedometer", "Kilometre Göstergesi", "Kilometr Spidometri", "Спидометр в километрах"),
        "552" to OptionDesc("Adaptive LED Headlights", "Adaptif LED Farlar", "Adaptiv LED Faralar", "Адаптивные светодиодные фары"),
        "5A1" to OptionDesc("LED Fog Lights", "LED Sis Farları", "LED Duman Faraları", "Светодиодные противотуманные фары"),
        "5AC" to OptionDesc("High-Beam Assistant (FLA)", "Uzun Far Asistanı (FLA)", "Uzaq İşıq Asistenti (FLA)", "Автоматическое управление дальним светом"),
        "5AG" to OptionDesc("Lane Change Warning (Blind Spot)", "Şerit Değiştirme & Kör Nokta Uyarısı", "Zolaq Dəyişmə və Kor Nöqtə Xəbərdarlığı", "Предупреждение о смене полосы (слепые зоны)"),
        "5AL" to OptionDesc("Active Protection Safety System", "Aktif Güvenlik Koruma Sistemi", "Aktiv Təhlükəsizlik Qoruması", "Система активной защиты (Active Protection)"),
        "5AS" to OptionDesc("Driving Assistant", "Sürüş Asistanı", "Sürüş Asistenti", "Ассистент вождения (Driving Assistant)"),
        "5AT" to OptionDesc("Driving Assistant Plus (ACC Stop&Go)", "Driving Assistant Plus (Adaptif Hız & Şerit)", "Driving Assistant Plus (Adaptiv Kruiz)", "Ассистент вождения Plus (ACC Stop&Go)"),
        "5AU" to OptionDesc("Driving Assistant Professional", "Driving Assistant Professional (Yarı Otonom)", "Driving Assistant Professional", "Ассистент вождения Professional"),
        "5AZ" to OptionDesc("BMW Laserlight Headlights", "BMW Laserlight Lazer Farlar", "BMW Laserlight Lazer Faralar", "Лазерные фары BMW Laserlight"),
        "5DF" to OptionDesc("Active Cruise Control + Stop&Go", "Aktif Hız Sabitleyici (ACC Stop&Go)", "Aktiv Kruiz-Kontrol (ACC Stop&Go)", "Активный круиз-контроль с функцией Stop&Go"),
        "5DL" to OptionDesc("Surround View 360° Camera", "360° Çevre Görüş Kamerası", "360° Ətraf Görüş Kamerası", "Система кругового обзора Surround View 360°"),
        "5DM" to OptionDesc("Parking Assistant", "Otomatik Park Asistanı", "Avtomatik Park Asistenti", "Ассистент парковки"),
        "5DN" to OptionDesc("Parking Assistant Plus (360° 3D View)", "Park Asistanı Plus (360° 3D Görüş)", "Park Asistenti Plus (360° 3D Görüş)", "Ассистент парковки Plus (360° 3D)"),
        "5DP" to OptionDesc("Park Assist (Automated Parallel Parking)", "Otomatik Park Asistanı", "Avtomatik Park Etmə Asistenti", "Автоматический ассистент парковки"),

        // 6xx — iDrive, Navigation, Audio, HUD & Telematics
        "606" to OptionDesc("Navigation System Business", "Navigasyon Sistemi Business", "Naviqasiya Sistemi Business", "Навигационная система Business"),
        "609" to OptionDesc("Navigation System Professional (NBT / CIC)", "Navigasyon Sistemi Professional (NBT / CIC)", "Naviqasiya Sistemi Professional (NBT / CIC)", "Навигационная система Professional (NBT / CIC)"),
        "610" to OptionDesc("Head-Up Display (HUD)", "Head-Up Display (Ön Cam Yansıtma)", "Head-Up Display (Ön Şüşə Proyeksiyası)", "Проекционный дисплей (HUD)"),
        "654" to OptionDesc("DAB Digital Radio Tuner", "DAB Dijital Radyo Alıcısı", "DAB Rəqəmsal Radio", "Цифровой радиоприемник DAB"),
        "676" to OptionDesc("HiFi Loudspeaker Sound System", "HiFi Hoparlör Ses Sistemi", "HiFi Dinamik Səs Sistemi", "Аудиосистема HiFi"),
        "677" to OptionDesc("HiFi System Professional DSP", "HiFi Professional DSP Ses Sistemi", "HiFi Professional DSP Səs Sistemi", "Аудиосистема HiFi Professional DSP"),
        "688" to OptionDesc("Harman/Kardon Surround Sound System", "Harman/Kardon Surround Ses Sistemi", "Harman/Kardon Surround Səs Sistemi", "Аудиосистема Harman/Kardon Surround"),
        "6AC" to OptionDesc("Intelligent Emergency Call (eCall)", "Akıllı Acil Çağrı Sistemi (eCall)", "Ağıllı Təcili Zəng Sistemi (eCall)", "Интеллектуальный экстренный вызов (eCall)"),
        "6AE" to OptionDesc("Teleservices", "BMW Teleservices", "BMW Teleservices", "Сервисы BMW Teleservices"),
        "6AK" to OptionDesc("ConnectedDrive Services", "ConnectedDrive Bağlantı Servisleri", "ConnectedDrive Xidmətləri", "Сервисы ConnectedDrive"),
        "6AM" to OptionDesc("Real-Time Traffic Information (RTTI)", "Gerçek Zamanlı Trafik Bilgisi (RTTI)", "Canlı Trafik Məlumatı (RTTI)", "Информация о трафике в реальном времени (RTTI)"),
        "6CP" to OptionDesc("Apple CarPlay Preparation", "Apple CarPlay Hazırlığı", "Apple CarPlay Dəstəyi", "Подготовка под Apple CarPlay"),
        "6F1" to OptionDesc("Bowers & Wilkins Diamond Surround Sound", "Bowers & Wilkins Diamond Ses Sistemi", "Bowers & Wilkins Diamond Səs Sistemi", "Аудиосистема Bowers & Wilkins Diamond"),
        "6NS" to OptionDesc("Enhanced Bluetooth & Smartphone Integration", "Gelişmiş Bluetooth & Akıllı Telefon Bağlantısı", "Təkmil Bluetooth və Smartfon İnteqrasiyası", "Расширенная телефония Bluetooth"),
        "6NW" to OptionDesc("Telephony with Wireless Charging", "Kablosuz Şarjlı Telefon Sistemi", "Simsiz Şarjlı Telefon Sistemi", "Телефония с беспроводной зарядкой"),
        "6U3" to OptionDesc("BMW Live Cockpit Professional (MGU / OS 7-9)", "BMW Live Cockpit Professional (MGU)", "BMW Live Cockpit Professional (MGU)", "BMW Live Cockpit Professional (MGU)"),
        "6U8" to OptionDesc("BMW Gesture Control", "BMW El Hareketi ile Kontrol (Gesture)", "BMW Jestlə İdarəetmə (Gesture)", "Система управления жестами BMW"),
        "6UK" to OptionDesc("BMW Night Vision with Person Recognition", "BMW Gece Görüş Kamerası (Yaya Algılama)", "BMW Gecə Görüş Sistemi", "Система ночного видения BMW Night Vision"),
        "6WA" to OptionDesc("Instrument Cluster with Extended Scope", "Genişletilmiş Gösterge Paneli (6WA)", "Genişləndirilmiş Cihaz Paneli (6WA)", "Приборная панель с расширенными функциями (6WA)"),
        "6WB" to OptionDesc("Multifunctional Instrument Display (Digital Cluster)", "Tam Dijital Hayalet Gösterge (6WB)", "Tam Rəqəmsal Cihaz Paneli (6WB)", "Многофункциональная цифровая приборная панель (6WB)"),
        "6WD" to OptionDesc("Wi-Fi Hotspot", "Araç İçi Wi-Fi Hotspot", "Avtomobil Daxili Wi-Fi Hotspot", "Точка доступа Wi-Fi"),

        // 7xx — M Performance, Aerodynamics & Trim Lines
        "704" to OptionDesc("M Sports Suspension", "M Sport Süspansiyon", "M Sport Asqı", "Спортивная ходовая часть M"),
        "710" to OptionDesc("M Leather Steering Wheel", "M Deri Direksiyon", "M Dəri Sükan", "Кожаное рулевое колесо в M-стиле"),
        "715" to OptionDesc("M Aerodynamics Package", "M Aerodinamik Gövde Paketi", "M Aerodinamik Paket", "Аэродинамический комплект M Technic"),
        "760" to OptionDesc("High Gloss Shadow Line", "Parlak Siyah Shadow Line Dış Kaplama", "Parlaq Qara Shadow Line", "Shadow-Line с зеркальным блеском"),
        "775" to OptionDesc("Anthracite Headlining", "Antrasit Tavan Döşemesi", "Antrasit Tavan Üzlüyü", "Потолок антрацит"),
        "7M9" to OptionDesc("Individual High-Gloss Shadow Line Extended", "Genişletilmiş Parlak Siyah Shadow Line", "Genişləndirilmiş Parlaq Shadow Line", "Расширенный Shadow-Line"),

        // 8xx — Regional, Speed Limit & Security
        "8KL" to OptionDesc("Oil Service Interval 15,000 km / 12 Months", "Yağ Bakım Aralığı 15.000 km / 12 Ay", "Yağ Dəyişmə İntervalı 15.000 km / 12 Ay", "Интервал замены масла 15 000 км / 12 мес."),
        "8S3" to OptionDesc("Automatic Locking During Driving", "Sürüşte Otomatik Kapı Kilitleme", "Sürüş Zamanı Avtomatik Kilidləmə", "Автоматическая блокировка дверей при движении"),
        "8TF" to OptionDesc("Active Pedestrian Protection", "Aktif Yaya Koruma Sistemi", "Aktiv Piyada Qoruma Sistemi", "Активная защита пешеходов"),
        "8TH" to OptionDesc("Speed Limit Info (Traffic Sign Recognition)", "Hız Limiti Bilgisi (Trafik İşareti Okuma)", "Sürət Həddi Məlumatı (Yol Nişanı Oxuma)", "Распознавание дорожных знаков (SLI)"),
        "8TR" to OptionDesc("Decoding Additional Functions", "Ek Fonksiyon Dekodlaması", "Əlavə Funksiyaların Dekodlaşdırılması", "Декодирование дополнительных функций")
    )

    val totalEntries: Int get() = entries.size

    fun normalizeCode(rawCode: String): String {
        val clean = rawCode.trim().uppercase()
        return if (clean.startsWith("S") && clean.length == 4) clean.substring(1) else clean
    }

    fun lookup(rawCode: String, language: AppLanguage): String? {
        val key = normalizeCode(rawCode)
        return entries[key]?.forLanguage(language)
    }

    fun lookupOrFallback(rawCode: String, language: AppLanguage): String {
        val key = normalizeCode(rawCode)
        entries[key]?.let { return it.forLanguage(language) }
        return when (language) {
            AppLanguage.EN, AppLanguage.DE -> "BMW Factory Option (S$key)"
            AppLanguage.AZ -> "BMW Zavod Opsiyası (S$key)"
            AppLanguage.RU -> "Заводская опция BMW (S$key)"
            AppLanguage.TR -> "BMW Fabrika Opsiyonu (S$key)"
        }
    }
}
