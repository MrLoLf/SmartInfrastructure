#!/usr/bin/env python3
"""Generate lang files for the 20 most spoken languages (by native speakers).

Translates every key in en_us.json. Output: assets/smartinfrastructure/lang/<code>.json
in the root tree; propagation to all version trees is done by the caller.
"""
import json, pathlib, sys

EN = json.loads(pathlib.Path("src/main/resources/assets/smartinfrastructure/lang/en_us.json").read_text())

# key suffix (after the last dot) -> translations per language code.
T = {
"wireless_transmitter": {
 "zh_cn":"无线发射器","hi":"वायरलेस ट्रांसमीटर","es":"Emisor inalámbrico","ar":"مرسل لاسلكي","fr":"Émetteur sans fil","bn":"ওয়্যারলেস ট্রান্সমিটার","pt":"Transmissor sem fio","ru":"Беспроводной передатчик","ur":"وائرلیس ٹرانسمٹر","id":"Pemancar Nirkabel","ja":"無線送信機","ko":"무선 송신기","fa":"فرستنده بی‌سیم","it":"Trasmettitore wireless","tr":"Kablosuz Verici","vi":"Thiết bị phát không dây","pl":"Nadajnik bezprzewodowy","uk":"Бездротовий передавач"},
"wireless_receiver": {
 "zh_cn":"无线接收器","hi":"वायरलेस रिसीवर","es":"Receptor inalámbrico","ar":"مستقبل لاسلكي","fr":"Récepteur sans fil","bn":"ওয়্যারলেস রিসিভার","pt":"Receptor sem fio","ru":"Беспроводной приемник","ur":"وائرلیس ریسیور","id":"Penerima Nirkabel","ja":"無線受信機","ko":"무선 수신기","fa":"گیرنده بی‌سیم","it":"Ricevitore wireless","tr":"Kablosuz Alıcı","vi":"Thiết bị thu không dây","pl":"Odbiornik bezprzewodowy","uk":"Бездротовий приймач"},
"plc_controller": {
 "zh_cn":"PLC控制器","hi":"PLC नियंत्रक","es":"Controlador PLC","ar":"وحدة تحكم PLC","fr":"Contrôleur PLC","bn":"PLC নিয়ন্ত্রক","pt":"Controlador PLC","ru":"Контроллер PLC","ur":"PLC کنٹرولر","id":"Pengontrol PLC","ja":"PLCコントローラー","ko":"PLC 컨트롤러","fa":"کنترل‌کننده PLC","it":"Controller PLC","tr":"PLC Denetleyici","vi":"Bộ điều khiển PLC","pl":"Kontroler PLC","uk":"Контролер PLC"},
"proximity_sensor": {
 "zh_cn":"接近传感器","hi":"प्रॉक्सिमिटी सेंसर","es":"Sensor de proximidad","ar":"حساس قرب","fr":"Capteur de proximité","bn":"প্রক্সিমিটি সেন্সর","pt":"Sensor de proximidade","ru":"Датчик приближения","ur":"قرب سینسر","id":"Sensor Proksimiti","ja":"近接センサー","ko":"근접 센서","fa":"سنسور مجاورت","it":"Sensore di prossimità","tr":"Yakınlık Sensörü","vi":"Cảm biến khoảng cách","pl":"Czujnik zbliżeniowy","uk":"Датчик близькості"},
"light_sensor": {
 "zh_cn":"光线传感器","hi":"लाइट सेंसर","es":"Sensor de luz","ar":"حساس ضوء","fr":"Capteur de lumière","bn":"লাইট সেন্সর","pt":"Sensor de luz","ru":"Датчик света","ur":"لائٹ سینسر","id":"Sensor Cahaya","ja":"光センサー","ko":"광 센서","fa":"سنسور نور","it":"Sensore di luce","tr":"Işık Sensörü","vi":"Cảm biến ánh sáng","pl":"Czujnik światła","uk":"Датчик світла"},
"smart_light": {
 "zh_cn":"智能灯","hi":"स्मार्ट लाइट","es":"Luz inteligente","ar":"إضاءة ذكية","fr":"Lumière intelligente","bn":"স্মার্ট লাইট","pt":"Luz inteligente","ru":"Умный свет","ur":"اسمارٹ لائٹ","id":"Lampu Pintar","ja":"スマートライト","ko":"스마트 조명","fa":"نور هوشمند","it":"Luce smart","tr":"Akıllı Işık","vi":"Đèn thông minh","pl":"Inteligentne oświetlenie","uk":"Розумне світло"},
"smart_door": {
 "zh_cn":"智能门","hi":"स्मार्ट दरवाज़ा","es":"Puerta inteligente","ar":"باب ذكي","fr":"Porte intelligente","bn":"স্মার্ট দরজা","pt":"Porta inteligente","ru":"Умная дверь","ur":"اسمارٹ دروازہ","id":"Pintu Pintar","ja":"スマートドア","ko":"스마트 도어","fa":"در هوشمند","it":"Porta smart","tr":"Akıllı Kapı","vi":"Cửa thông minh","pl":"Inteligentne drzwi","uk":"Розумний двері"},
"alarm": {
 "zh_cn":"警报器","hi":"अलार्म","es":"Alarma","ar":"إنذار","fr":"Alarme","bn":"এলার্ম","pt":"Alarme","ru":"Тревога","ur":"الرام","id":"Alarm","ja":"アラーム","ko":"경보","fa":"آلارم","it":"Allarme","tr":"Alarm","vi":"Báo động","pl":"Alarm","uk":"Тривога"},
"solar_panel": {
 "zh_cn":"太阳能板","hi":"सौर पैनल","es":"Panel solar","ar":"لوح شمسي","fr":"Panneau solaire","bn":"সোলার প্যানেল","pt":"Painel solar","ru":"Солнечная панель","ur":"سولر پینل","id":"Panel Surya","ja":"ソーラーパネル","ko":"태양광 패널","fa":"پنل خورشیدی","it":"Pannello solare","tr":"Güneş Paneli","vi":"Tấm pin mặt trời","pl":"Panel słoneczny","uk":"Сонячна панель"},
"energy_storage": {
 "zh_cn":"能量储存装置","hi":"ऊर्जा भंडारण","es":"Almacenamiento de energía","ar":"تخزين طاقة","fr":"Stockage d'énergie","bn":"এনার্জি স্টোরেজ","pt":"Armazenamento de energia","ru":"Накопление энергии","ur":"توانائی ذخیرہ","id":"Penyimpanan Energi","ja":"エネルギー貯蔵","ko":"에너지 저장","fa":"ذخیره انرژی","it":"Accumulo di energia","tr":"Enerji Depolama","vi":"Lưu trữ năng lượng","pl":"Magazynowanie energii","uk":"Зберігання енергії"},
"energy_display": {
 "zh_cn":"能量显示器","hi":"ऊर्जा डिस्प्ले","es":"Pantalla de energía","ar":"عرض الطاقة","fr":"Affichage d'énergie","bn":"এনার্জি ডিসপ্লে","pt":"Exibição de energia","ru":"Отображение энергии","ur":"توانائی ڈسپلے","id":"Tampilan Energi","ja":"エネルギーディスプレイ","ko":"에너지 디스플레이","fa":"نمایش انرژی","it":"Display energia","tr":"Enerji Göstergesi","vi":"Màn hình năng lượng","pl":"Wyświetlacz energii","uk":"Відображення енергії"},
"drone_station": {
 "zh_cn":"无人机站","hi":"ड्रोन स्टेशन","es":"Estación de drones","ar":"محطة درون","fr":"Station de drones","bn":"ড্রোন স্টেশন","pt":"Estação de drones","ru":"Станция дронов","ur":"ڈرون اسٹیشن","id":"Stasiun Drone","ja":"ドローン基地","ko":"드론 스테이션","fa":"ایستگاه پهپاد","it":"Stazione drone","tr":"Drone İstasyonu","vi":"Trạm drone","pl":"Stacja dronów","uk":"Станція дронів"},
"remote_tablet": {
 "zh_cn":"遥控平板","hi":"रिमोट टैबलेट","es":"Tableta remota","ar":"جهاز لوحي عن بُعد","fr":"Tablette à distance","bn":"রিমোট ট্যাবলেট","pt":"Tablet remoto","ru":"Удалённый планшет","ur":"ریموت ٹیبلیٹ","id":"Tablet Jarak Jauh","ja":"リモートタブレット","ko":"원격 태블릿","fa":"تبلت از راه دور","it":"Tablet remoto","tr":"Uzaktan Tablet","vi":"Máy tính bảng điều khiển từ xa","pl":"Tablet zdalny","uk":"Дистанційний планшет"},
"weather_sensor": {
 "zh_cn":"天气传感器","hi":"मौसम सेंसर","es":"Sensor meteorológico","ar":"حساس طقس","fr":"Capteur météo","bn":"আবহাওয়া সেন্সর","pt":"Sensor meteorológico","ru":"Метеосенсор","ur":"موسم سینسر","id":"Sensor Cuaca","ja":"天気センサー","ko":"날씨 센서","fa":"سنسور آب‌وهوا","it":"Sensore meteo","tr":"Hava Durumu Sensörü","vi":"Cảm biến thời tiết","pl":"Czujnik pogody","uk":"Датчик погоди"},
"wireless_energy_transmitter": {
 "zh_cn":"无线能量发射器","hi":"वायरलेस एनर्जी ट्रांसमीटर","es":"Transmisor inalámbrico de energía","ar":"مرسل طاقة لاسلكي","fr":"Émetteur d'énergie sans fil","bn":"ওয়্যারলেস এনার্জি ট্রান্সমিটার","pt":"Transmissor sem fio de energia","ru":"Беспроводной передатчик энергии","ur":"وائرلیس توانائی ٹرانسمٹر","id":"Pemancar Energi Nirkabel","ja":"無線エネルギー送信機","ko":"무선 에너지 송신기","fa":"فرستنده انرژی بی‌سیم","it":"Trasmettitore wireless di energia","tr":"Kablosuz Enerji Verici","vi":"Thiết bị phát năng lượng không dây","pl":"Prześnik energii bezprzewodowy","uk":"Бездротовий передавач енергії"},
"wireless_energy_receiver": {
 "zh_cn":"无线能量接收器","hi":"वायरलेस एनर्जी रिसीवर","es":"Receptor inalámbrico de energía","ar":"مستقبل طاقة لاسلكي","fr":"Récepteur d'énergie sans fil","bn":"ওয়্যারলেস এনার্জি রিসিভার","pt":"Receptor sem fio de energia","ru":"Беспроводной приёмник энергии","ur":"وائرلیس توانائی ریسیور","id":"Penerima Energi Nirkabel","ja":"無線エネルギー受信機","ko":"무선 에너지 수신기","fa":"گیرنده انرژی بی‌سیم","it":"Ricevitore wireless di energia","tr":"Kablosuz Enerji Alıcı","vi":"Thiết bị thu năng lượng không dây","pl":"Prześnik energii bezprzewodowy","uk":"Бездротовий приймач енергії"},
"auto_farm": {
 "zh_cn":"自动农场","hi":"ऑटो फार्म","es":"Granja automática","ar":"مزرعة تلقائية","fr":"Ferme automatique","bn":"অটো ফার্ম","pt":"Fazenda automática","ru":"Автоферма","ur":"آٹو فارم","id":"Peternakan Otomatis","ja":"自動農場","ko":"자동 농장","fa":"مزرعه خودکار","it":"Fattoria automatica","tr":"Otomatik Tarım","vi":"Nông trại tự động","pl":"Automatyczna farma","uk":"Автоферма"},
"energy_cell": {
 "zh_cn":"能量电池","hi":"ऊर्जा सेल","es":"Célula de energía","ar":"خلية طاقة","fr":"Cellule d'énergie","bn":"এনার্জি সেল","pt":"Célula de energia","ru":"Энергетическая ячейка","ur":"توانائی سیل","id":"Sel Energi","ja":"エネルギーセル","ko":"에너지 셀","fa":"سلول انرژی","it":"Cella energetica","tr":"Enerji Hücresi","vi":"Pin năng lượng","pl":"Komórka energetyczna","uk":"Енергетична комірка"},
"item_sensor": {
 "zh_cn":"物品传感器","hi":"आइटम सेंसर","es":"Sensor de objetos","ar":"حساس عنصر","fr":"Capteur d'objet","bn":"আইটেম সেন্সর","pt":"Sensor de itens","ru":"Датчик предметов","ur":"آئٹم سینسر","id":"Sensor Item","ja":"アイテムセンサー","ko":"아이템 센서","fa":"سنسور آیتم","it":"Sensore oggetti","tr":"Öğe Sensörü","vi":"Cảm biến vật phẩm","pl":"Czujnik przedmiotów","uk":"Датчик предметів"},
"signal_amplifier": {
 "zh_cn":"信号放大器","hi":"सिग्नल एम्पलीफायर","es":"Amplificador de señal","ar":"مضخم إشارة","fr":"Amplificateur de signal","bn":"সিগন্যাল এমপ্লিফায়ার","pt":"Amplificador de sinal","ru":"Усилитель сигнала","ur":"سگنل ایمپلیفائر","id":"Penguat Sinyal","ja":"信号増幅器","ko":"신호 증폭기","fa":"تقویت‌کننده سیگنال","it":"Amplificatore di segnale","tr":"Sinyal Güçlendirici","vi":"Bộ khuếch đại tín hiệu","pl":"Wzmacniacz sygnału","uk":"Підсилювач сигналу"},
"fusion_reactor": {
 "zh_cn":"聚变反应堆","hi":"फ़्यूज़न रिएक्टर","es":"Reactor de fusión","ar":"مفاعل اندماج","fr":"Réacteur à fusion","bn":"ফিউশন রिएक्टर","pt":"Reator de fusão","ru":"Термоядерный реактор","ur":"فیوژن ری ایکٹر","id":"Reaktor Fusi","ja":"核融合炉","ko":"핵융합로","fa":"راکتور گداخت","it":"Reattore a fusione","tr":"Füzyon Reaktörü","vi":"Lò phản ứng hạt nhân","pl":"Reaktor termojądrowy","uk":"Термоядерний реактор"},
"remote_trigger": {
 "zh_cn":"遥控触发器","hi":"रिमोट ट्रिगर","es":"Disparador remoto","ar":"مُشغّل عن بُعد","fr":"Déclencheur à distance","bn":"রিমোট ট্রিগার","pt":"Gatilho remoto","ru":"Дистанционный спусковой механизм","ur":"ریموت ٹرِگر","id":"Pemicu Jarak Jauh","ja":"リモートトリガー","ko":"원격 트리거","fa":"محرک از راه دور","it":"Grilletto remoto","tr":"Uzaktan Tetikleyici","vi":"Kích hoạt từ xa","pl":"Wyzwalacz zdalny","uk":"Дистанційний спуск"},
"combat_drone_station": {
 "zh_cn":"战斗无人机站","hi":"कॉम्बैट ड्रोन स्टेशन","es":"Estación de drones de combate","ar":"محطة درون قتالية","fr":"Station de drones de combat","bn":"কম্ব্যাট ড্রোন স্টেশন","pt":"Estação de drones de combate","ru":"Станция боевых дронов","ur":"کمبیٹ ڈرون اسٹیشن","id":"Stasiun Drone Tempur","ja":"戦闘ドローン基地","ko":"전투 드론 스테이션","fa":"ایستگاه پهپاد رزمی","it":"Stazione drone da combattimento","tr":"Savaş Drone İstasyonu","vi":"Trạm drone chiến đấu","pl":"Stacja dronów bojowych","uk":"Станція бойових дронів"},
"wireless_remote": {
 "zh_cn":"无线遥控器","hi":"वायरलेस रिमोट","es":"Control remoto inalámbrico","ar":"جهاز تحكم لاسلكي","fr":"Télécommande sans fil","bn":"ওয়্যারলেস রিমোট","pt":"Controle remoto sem fio","ru":"Беспроводной пульт","ur":"وائرلیس ریموٹ","id":"Remote Nirkabel","ja":"無線リモコン","ko":"무선 리모컨","fa":"ریموت بی‌سیم","it":"Telecomando wireless","tr":"Kablosuz Kumanda","vi":"Điều khiển từ xa không dây","pl":"Pilot bezprzewodowy","uk":"Бездротовий пульт"},
"plc_programmer": {
 "zh_cn":"PLC编程器","hi":"PLC प्रोग्रामर","es":"Programador PLC","ar":"مبرمج PLC","fr":"Programmeur PLC","bn":"PLC প্রোগ্রামার","pt":"Programador PLC","ru":"Программист PLC","ur":"PLC پروگرامر","id":"Pemrogram PLC","ja":"PLCプログラマー","ko":"PLC 프로그래머","fa":"برنامه‌نویس PLC","it":"Programmatore PLC","tr":"PLC Programlayıcı","vi":"Máy lập trình PLC","pl":"Programator PLC","uk":"Програміст PLC"},
"energy_capacitor": {
 "zh_cn":"能量电容器","hi":"ऊर्जा कैपेसिटर","es":"Condensador de energía","ar":"مكثّف طاقة","fr":"Condensateur d'énergie","bn":"এনার্জি ক্যাপাসিটর","pt":"Capacitor de energia","ru":"Энергетический конденсатор","ur":"توانائی کیپیسٹر","id":"Kapasitor Energi","ja":"エネルギーベーパー","ko":"에너지 커패시터","fa":"خازن انرژی","it":"Condensatore energetico","tr":"Enerji Kondansatörü","vi":"Tụ điện năng lượng","pl":"Kondensator energetyczny","uk":"Енергетичний конденсатор"},
"energy_barrier": {
 "zh_cn":"能量屏障","hi":"ऊर्जा बाधा","es":"Barrera de energía","ar":"حاجز طاقة","fr":"Barrière d'énergie","bn":"এনার্জি বাধা","pt":"Barreira de energia","ru":"Энергетический барьер","ur":"توانائی رکاوٹ","id":"Penghalang Energi","ja":"エネルギーバリア","ko":"에너지 장벽","fa":"سد انرژی","it":"Barriera energetica","tr":"Enerji Bariyeri","vi":"Hàng rào năng lượng","pl":"Bariera energetyczna","uk":"Енергетичний бар'єр"},
"mob_grinder": {
 "zh_cn":"生物研磨机","hi":"मॉब ग्राइंडर","es":"Molinadora de monstruos","ar":"مطحنة المخلوقات","fr":"Broyeur de monstres","bn":"মব গ্রাইন্ডার","pt":"Moedor de monstros","ru":"Измельчитель мобов","ur":"ماب گرائنڈر","id":"Penggiling Mob","ja":"モブグラインダー","ko":"몹 그라인더","fa":"آسیاب موجودات","it":"Macinatore di mob","tr":"Mob Öğütücü","vi":"Máy nghiền mob","pl":"Maszyna do mielenia mobów","uk":"Моб-гриндер"},
"day_night_switch": {
 "zh_cn":"昼夜切换器","hi":"दिन/रात स्विच","es":"Interruptor día/noche","ar":"مبدّل نهار/ليل","fr":"Interrupteur jour/nuit","bn":"দিন/রাত সুইচ","pt":"Interruptor dia/noite","ru":"Переключатель день/ночь","ur":"دن/رات سوئچ","id":"saklar siang/malam","ja":"昼夜スイッチ","ko":"낮/밤 스위치","fa":"کلید روز/شب","it":"Interruttore giorno/notte","tr":"Gün/Gece Anahtarı","vi":"Công tắc ngày/đêm","pl":"Przełącznik dzień/noc","uk":"Перемикач день/ніч"},
"tnt_remote": {
 "zh_cn":"TNT遥控器","hi":"TNT रिमोट","es":"Control remoto de TNT","ar":"جهاز تحكم TNT عن بُعد","fr":"Télécommande TNT","bn":"TNT রিমোট","pt":"Controle remoto de TNT","ru":"Дистанционный пульт TNT","ur":"TNT ریموٹ","id":"Remote TNT","ja":"TNTリモコン","ko":"TNT 원격 조종","fa":"ریموت TNT","it":"Telecomando TNT","tr":"TNT Kumandası","vi":"Điều khiển từ xa TNT","pl":"Pilot TNT","uk":"Дистанційний пульт TNT"},
"coal_reactor": {
 "zh_cn":"煤炭反应堆","hi":"कोयला रिएक्टर","es":"Reactor de carbón","ar":"مفاعل فحم","fr":"Réacteur à charbon","bn":"কয়লা রिएक्टर","pt":"Reator de carvão","ru":"Углеводородный реактор","ur":"کوئلہ ری ایکٹر","id":"Reaktor Batu Bara","ja":"石炭炉","ko":"석탄 반응로","fa":"راکتور زغال‌سنگ","it":"Reattore a carbone","tr":"Kömür Reaktörü","vi":"Lò phản ứng than","pl":"Reaktor węglowy","uk":"Вугільний реактор"},
"lava_reactor": {
 "zh_cn":"熔岩反应堆","hi":"लावा रिएक्टर","es":"Reactor de lava","ar":"مفاعل حمم","fr":"Réacteur à lave","bn":"লাভা রिएक्टर","pt":"Reator de lava","ru":"Лавочный реактор","ur":"لاوا ری ایکٹر","id":"Reaktor Lava","ja":"溶岩炉","ko":"용암 반응로","fa":"راکتور گدازه","it":"Reattore a lava","tr":"Lav Reaktörü","vi":"Lò phản ứng dung nham","pl":"Reaktor lawowy","uk":"Лавочний реактор"},
"wind_turbine": {
 "zh_cn":"风力涡轮机","hi":"विंड टर्बाइन","es":"Turbina eólica","ar":"توربين رياح","fr":"Turbine éolienne","bn":"বায়ু টারবাইন","pt":"Turbina eólica","ru":"Ветровая турбина","ur":"ونڈ ٹربائن","id":"Turbin Angin","ja":"風力タービン","ko":"풍력 터빈","fa":"توربین بادی","it":"Turbina eolica","tr":"Rüzgar Türbini","vi":"Tua-bin gió","pl":"Turbina wiatrowa","uk":"Вітрова турбіна"},
"water_turbine": {
 "zh_cn":"水力涡轮机","hi":"वॉटर टर्बाइन","es":"Turbina hidráulica","ar":"توربين مائي","fr":"Turbine hydraulique","bn":"পানি টারবাইন","pt":"Turbina hidráulica","ru":"Водяная турбина","ur":"واٹر ٹربائن","id":"Turbin Air","ja":"水力タービン","ko":"수력 터빈","fa":"توربین آبی","it":"Turbina idraulica","tr":"Su Türbini","vi":"Tua-bin nước","pl":"Turbina wodna","uk":"Водяна турбіна"},
"kinetic_wheel": {
 "zh_cn":"动能轮","hi":"काइनेटिक व्हील","es":"Rueda cinética","ar":"عجلة حركية","fr":"Roue cinétique","bn":"কাইনেটিক হুইল","pt":"Roda cinética","ru":"Кинетическое колесо","ur":"کائنیٹک وہیل","id":"Roda Kinetik","ja":"運動エネルギー車輪","ko":"운동 에너지 휠","fa":"چرخ جنبشی","it":"Ruota cinetica","tr":"Kinetic Tekerlek","vi":"Bánh xe động năng","pl":"Koło kinetyczne","uk":"Кінетичне колесо"},
"mining_laser": {
 "zh_cn":"采矿激光器","hi":"खनन लेज़र","es":"Láser minero","ar":"ليزر تعدين","fr":"Laser minier","bn":"মাইনিং লেজার","pt":"Laser de mineração","ru":"Горный лазер","ur":"مائننگ لیزر","id":"Laser Penambangan","ja":"採掘レーザー","ko":"채굴 레이저","fa":"لیزر استخراج","it":"Laser per estrazione","tr":"Madencilik Lazeri","vi":"Laser khai thác mỏ","pl":"Laser górniczy","uk":"Гірський лазер"},
"ore_detector": {
 "zh_cn":"矿石探测器","hi":"ओर डिटेक्टर","es":"Detector de minerales","ar":"كاشف خامات","fr":"Détecteur de minerai","bn":"ওর ডিটেক্টর","pt":"Detector de minérios","ru":"Детектор руды","ur":"اوار ڈیٹیکٹر","id":"Detektor Bijih","ja":"鉱石検出器","ko":"광석 탐지기","fa":"ردیاب سنگ معدن","it":"Rilevatore di minerali","tr":"Cevher Dedektörü","vi":"Thiết bị dò khoáng sản","pl":"Wykrywacz rud","uk":"Детектор руди"},
"mining_drill": {
 "zh_cn":"采矿钻头","hi":"खनन ड्रिल","es":"Taladro minero","ar":"مثقاب تعدين","fr":"Perceuse minière","bn":"মাইনিং ড্রিল","pt":"Broca de mineração","ru":"Горный бур","ur":"مائننگ ڈرل","id":"Bor Penambangan","ja":"採掘ドリル","ko":"채굴 드릴","fa":"دریل استخراج","it":"Trapano minerario","tr":"Madencilik Matkabı","vi":"Máy khoan khai thác mỏ","pl":"Wiertło górnicze","uk":"Гірський бур"},
"mining_drone_upgrade": {
 "zh_cn":"采矿无人机升级","hi":"माइनिंग ड्रोन अपग्रेड","es":"Mejora de dron minero","ar":"ترقية درون تعدين","fr":"Amélioration de drone minier","bn":"মাইনিং ড্রোন আপগ্রেড","pt":"Atualização de drone de mineração","ru":"Улучшение горнодобывающего дрона","ur":"مائننگ ڈرون اپ گریڈ","id":"Peningkatan Drone Penambangan","ja":"採掘ドローンのアップグレード","ko":"채굴 드론 업그레이드","fa":"ارتقای پهپاد استخراج","it":"Miglioria drone minerario","tr":"Madencilik Dronu Yükseltmesi","vi":"Nâng cấp drone khai thác mỏ","pl":"Ulepszenie drona górniczego","uk":"Покращення гірського дрона"},
"explosive_mining_charge": {
 "zh_cn":"爆炸采矿装药","hi":"विस्फोटक खनन चार्ज","es":"Carga minera explosiva","ar":"عبوة تعدين متفجرة","fr":"Charge minière explosive","bn":"বিস্ফোরক মাইনিং চার্জ","pt":"Carga de mineração explosiva","ru":"Взрывной горнодобывающий заряд","ur":"دھماکہ خیز مائننگ چارج","id":"Muatan Peledak Penambangan","ja":"爆発採掘用爆薬","ko":"폭발 채굴 충전물","fa":"بار انفجاری استخراج","it":"Carica mineraria esplosiva","tr":"Patlayıcı Madencilik Yükü","vi":"Thuốc nổ khai thác mỏ","pl":"Wybuchowa ładowność górnicza","uk":"Вибуховий гірський заряд"},
"reinforced_alloy": {
 "zh_cn":"强化合金","hi":"सुदृढ़ मिश्र धातु","es":"Aleación reforzada","ar":"سبيكة مقواة","fr":"Alliage renforcé","bn":"রিইনফোর্সড অ্যালয়","pt":"Liga reforçada","ru":"Укреплённый сплав","ur":"تقویتی مرکب","id":"Paduan Penguat","ja":"強化合金","ko":"강화 합금","fa":"آلیاژ تقویت‌شده","it":"Legatura rinforzata","tr":"Takviye Edilmiş Alaşım","vi":"Hợp kim tăng cường","pl":"Wzmocniony stop","uk":"Підсилений сплав"},
"advanced_alloy": {
 "zh_cn":"先进合金","hi":"उन्नत मिश्र धातु","es":"Aleación avanzada","ar":"سبيكة متقدمة","fr":"Alliage avancé","bn":"অ্যাডভান্সড অ্যালয়","pt":"Liga avançada","ru":"Продвинутый сплав","ur":"جدید مرکب","id":"Paduan Canggih","ja":"先端合金","ko":"고급 합금","fa":"آلیاژ پیشرفته","it":"Legatura avanzata","tr":"Gelişmiş Alaşım","vi":"Hợp kim tiên tiến","pl":"Zaawansowany stop","uk":"Просунутий сплав"},
"nano_alloy": {
 "zh_cn":"纳米合金","hi":"नैनो मिश्र धातु","es":"Aleación nano","ar":"سبيكة نانوية","fr":"Alliage nano","bn":"ন্যানো অ্যালয়","pt":"Liga nano","ru":"Наносплав","ur":"نانو مرکب","id":"Paduan Nano","ja":"ナノ合金","ko":"나노 합금","fa":"آلیاژ نانو","it":"Legatura nano","tr":"Nano Alaşım","vi":"Hợp kim nano","pl":"Stop nano","uk":"Наносплав"},
"quantum_alloy": {
 "zh_cn":"量子合金","hi":"क्वांटम मिश्र धातु","es":"Aleación cuántica","ar":"سبيكة كمومية","fr":"Alliage quantique","bn":"কোয়ান্টাম অ্যালয়","pt":"Liga quântica","ru":"Квантовый сплав","ur":"کوانٹم مرکب","id":"Paduan Kuantum","ja":"量子合金","ko":"양자 합금","fa":"آلیاژ کوانتوم","it":"Legatura quantica","tr":"Kuantum Alaşım","vi":"Hợp kim lượng tử","pl":"Stop kwantowy","uk":"Квантовий сплав"},
"singularity_alloy": {
 "zh_cn":"奇点合金","hi":"सिंगुलैरिटी मिश्र धातु","es":"Aleación de singularidad","ar":"سبيكة مفردة","fr":"Alliage de singularité","bn":"সিঙ্গুলারিটি অ্যালয়","pt":"Liga de singularidade","ru":"Сингularityсплав","ur":"سنگولیریٹی مرکب","id":"Paduan Singularitas","ja":"特異点合金","ko":"특이점 합금","fa":"آلیاژ تکینگی","it":"Legatura di singolarità","tr":"Tekillik Alaşımı","vi":"Hợp kim điểm kỳ dị","pl":"Stop osobliwości","uk":"Сингularityсплав"},
"upgrade_card_1": {
 "zh_cn":"升级卡 I","hi":"अपग्रेड कार्ड १","es":"Tarjeta de mejora I","ar":"بطاقة ترقية ١","fr":"Carte d'amélioration I","bn":"আপগ্রেড কার্ড ১","pt":"Cartão de atualização I","ru":"Карта улучшения I","ur":"اپ گریڈ کارڈ ١","id":"Kart Peningkatan I","ja":"アップグレードカード I","ko":"업그레이드 카드 I","fa":"کارت ارتقا ۱","it":"Scheda di miglioramento I","tr":"Yükseltme Kartı I","vi":"Thẻ nâng cấp I","pl":"Karta ulepszenia I","uk":"Карта покращення I"},
"upgrade_card_2": {
 "zh_cn":"升级卡 II","hi":"अपग्रेड कार्ड २","es":"Tarjeta de mejora II","ar":"بطاقة ترقية ٢","fr":"Carte d'amélioration II","bn":"আপগ্রেড কার্ড ২","pt":"Cartão de atualização II","ru":"Карта улучшения II","ur":"اپ گریڈ کارڈ ٢","id":"Kart Peningkatan II","ja":"アップグレードカード II","ko":"업그레이드 카드 II","fa":"کارت ارتقا ۲","it":"Scheda di miglioramento II","tr":"Yükseltme Kartı II","vi":"Thẻ nâng cấp II","pl":"Karta ulepszenia II","uk":"Карта покращення II"},
"upgrade_card_3": {
 "zh_cn":"升级卡 III","hi":"अपग्रेड कार्ड ३","es":"Tarjeta de mejora III","ar":"بطاقة ترقية ٣","fr":"Carte d'amélioration III","bn":"আপগ্রেড কার্ড ৩","pt":"Cartão de atualização III","ru":"Карта улучшения III","ur":"اپ گریڈ کارڈ ٣","id":"Kart Peningkatan III","ja":"アップグレードカード III","ko":"업그레이드 카드 III","fa":"کارت ارتقا ۳","it":"Scheda di miglioramento III","tr":"Yükseltme Kartı III","vi":"Thẻ nâng cấp III","pl":"Karta ulepszenia III","uk":"Карта покращення III"},
"upgrade_card_4": {
 "zh_cn":"升级卡 IV","hi":"अपग्रेड कार्ड ४","es":"Tarjeta de mejora IV","ar":"بطاقة ترقية ٤","fr":"Carte d'amélioration IV","bn":"আপগ্রেড কার্ড ৪","pt":"Cartão de atualização IV","ru":"Карта улучшения IV","ur":"اپ گریڈ کارڈ ৪","id":"Kart Peningkatan IV","ja":"アップグレードカード IV","ko":"업그레이드 카드 IV","fa":"کارت ارتقا ۴","it":"Scheda di miglioramento IV","tr":"Yükseltme Kartı IV","vi":"Thẻ nâng cấp IV","pl":"Karta ulepszenia IV","uk":"Карта покращення IV"},
"upgrade_card_5": {
 "zh_cn":"升级卡 V","hi":"अपग्रेड कार्ड ५","es":"Tarjeta de mejora V","ar":"بطاقة ترقية ٥","fr":"Carte d'amélioration V","bn":"আপগ্রেড কার্ড ৫","pt":"Cartão de atualização V","ru":"Карта улучшения V","ur":"اپ گریڈ کارڈ ٥","id":"Kart Peningkatan V","ja":"アップグレードカード V","ko":"업그레이드 카드 V","fa":"کارت ارتقا ۵","it":"Scheda di miglioramento V","tr":"Yükseltme Kartı V","vi":"Thẻ nâng cấp V","pl":"Karta ulepszenia V","uk":"Карта покращення V"},
}

LANGS = ["zh_cn","hi","es","ar","fr","bn","pt","ru","ur","id","ja","ko","fa","it","tr","vi","pl","uk"]

# GUI / chat strings: full key -> per-language translation.
GUI = {
"gui.smartinfrastructure.plc.title": {
 "zh_cn":"PLC 控制器 — 节点编辑器","hi":"PLC नियंत्रक — नोड एडिटर","es":"Controlador PLC — Editor de nodos","ar":"وحدة تحكم PLC — محرر العقد","fr":"Contrôleur PLC — Éditeur de nœuds","bn":"PLC নিয়ন্ত্রক — নোড এডিটর","pt":"Controlador PLC — Editor de nós","ru":"Контроллер PLC — редактор узлов","ur":"PLC کنٹرولر — نوڈ ایڈیٹر","id":"Pengontrol PLC — Editor Node","ja":"PLCコントローラー — ノードエディター","ko":"PLC 컨트롤러 — 노드 편집기","fa":"کنترل‌کننده PLC — ویرایشگر گره","it":"Controller PLC — Editor nodi","tr":"PLC Denetleyici — Düğüm Düzenleyici","vi":"Bộ điều khiển PLC — Trình chỉnh sửa nút","pl":"Kontroler PLC — Edytor węzłów","uk":"Контролер PLC — редактор вузлів"},
"gui.smartinfrastructure.plc.add": {
 "zh_cn":"添加 %s","hi":"जोड़ें %s","es":"Añadir %s","ar":"إضافة %s","fr":"Ajouter %s","bn":"যোগ %s","pt":"Adicionar %s","ru":"Добавить %s","ur":"شامل کریں %s","id":"Tambah %s","ja":"追加 %s","ko":"추가 %s","fa":"افزودن %s","it":"Aggiungi %s","tr":"Ekle %s","vi":"Thêm %s","pl":"Dodaj %s","uk":"Додати %s"},
"gui.smartinfrastructure.plc.param_decrease": {
 "zh_cn":"参数 -","hi":"पैरामीटर -","es":"Parámetro -","ar":"معلمة -","fr":"Paramètre -","bn":"প্যারামিটার -","pt":"Parâmetro -","ru":"Параметр -","ur":"پیرامیٹر -","id":"Param -","ja":"パラメータ -","ko":"파라미터 -","fa":"پارامتر -","it":"Parametro -","tr":"Parametre -","vi":"Tham số -","pl":"Parametr -","uk":"Параметр -"},
"gui.smartinfrastructure.plc.param_increase": {
 "zh_cn":"参数 +","hi":"पैरामीटर +","es":"Parámetro +","ar":"معلمة +","fr":"Paramètre +","bn":"প্যারামিটার +","pt":"Parâmetro +","ru":"Параметр +","ur":"پیرامیٹر +","id":"Param +","ja":"パラメータ +","ko":"파라미터 +","fa":"پارامتر +","it":"Parametro +","tr":"Parametre +","vi":"Tham số +","pl":"Parametr +","uk":"Параметр +"},
"gui.smartinfrastructure.plc.input_next": {
 "zh_cn":"输入 %d：下一来源","hi":"इनपुट %d: अगला स्रोत","es":"Entrada %d: siguiente fuente","ar":"مدخل %d: المصدر التالي","fr":"Entrée %d : source suivante","bn":"ইনপুট %d: পরবর্তী উৎস","pt":"Entrada %d: próxima fonte","ru":"Ввод %d: следующий источник","ur":"ان پٹ %d: اگلا ذریعہ","id":"Input %d: sumber berikutnya","ja":"入力 %d：次のソース","ko":"입력 %d: 다음 소스","fa":"ورودی %d: منبع بعدی","it":"Ingresso %d: prossima fonte","tr":"Girdi %d: sonraki kaynak","vi":"Đầu vào %d: nguồn tiếp theo","pl":"Wejście %d: następne źródło","uk":"Ввід %d: наступне джерело"},
"gui.smartinfrastructure.plc.remove_selected": {
 "zh_cn":"删除所选","hi":"चयनित हटाएं","es":"Eliminar seleccionado","ar":"إزالة المحدد","fr":"Supprimer la sélection","bn":"নির্বাচিত মুছে ফেলুন","pt":"Remover selecionado","ru":"Удалить выбранное","ur":"منتخب حذف کریں","id":"Hapus yang dipilih","ja":"選択を削除","ko":"선택 항목 삭제","fa":"حذف انتخاب‌شده","it":"Rimuovi selezionato","tr":"Seçileni kaldır","vi":"Xóa mục đã chọn","pl":"Usuń zaznaczone","uk":"Видалити вибране"},
"gui.smartinfrastructure.plc.send_program": {
 "zh_cn":"发送程序","hi":"प्रोग्राम भेजें","es":"Enviar programa","ar":"إرسال البرنامج","fr":"Envoyer le programme","bn":"প্রোগ্রাম পাঠান","pt":"Enviar programa","ru":"Отправить программу","ur":"پروگرام بھیجیں","id":"Kirim program","ja":"プログラムを送信","ko":"프로그램 전송","fa":"ارسال برنامه","it":"Invia programma","tr":"Programı gönder","vi":"Gửi chương trình","pl":"Wyślij program","uk":"Надіслати програму"},
"gui.smartinfrastructure.plc.node_button": {
 "zh_cn":"#%d %s","hi":"#%d %s","es":"#%d %s","ar":"#%d %s","fr":"#%d %s","bn":"#%d %s","pt":"#%d %s","ru":"#%d %s","ur":"#%d %s","id":"#%d %s","ja":"#%d %s","ko":"#%d %s","fa":"#%d %s","it":"#%d %s","tr":"#%d %s","vi":"#%d %s","pl":"#%d %s","uk":"#%d %s"},
"gui.smartinfrastructure.plc.selected": {
 "zh_cn":"已选择 #%d %s param=%d inputs=%s","hi":"चयनित #%d %s param=%d inputs=%s","es":"Seleccionado #%d %s param=%d inputs=%s","ar":"المحدد #%d %s param=%d inputs=%s","fr":"Sélectionné #%d %s param=%d inputs=%s","bn":"নির্বাচিত #%d %s param=%d inputs=%s","pt":"Selecionado #%d %s param=%d inputs=%s","ru":"Выбрано #%d %s param=%d inputs=%s","ur":"منتخب #%d %s param=%d inputs=%s","id":"Dipilih #%d %s param=%d inputs=%s","ja":"選択中 #%d %s param=%d inputs=%s","ko":"선택됨 #%d %s param=%d inputs=%s","fa":"انتخاب‌شده #%d %s param=%d inputs=%s","it":"Selezionato #%d %s param=%d inputs=%s","tr":"Seçili #%d %s param=%d inputs=%s","vi":"Đã chọn #%d %s param=%d inputs=%s","pl":"Wybrano #%d %s param=%d inputs=%s","uk":"Вибрано #%d %s param=%d inputs=%s"},
"gui.smartinfrastructure.plc.footer": {
 "zh_cn":"PLC 位于 %s — 节点：%d","hi":"PLC %s पर — नोड्स: %d","es":"PLC en %s — nodos: %d","ar":"PLC عند %s — عقد: %d","fr":"PLC à %s — nœuds : %d","bn":"PLC %s এ — নোড: %d","pt":"PLC em %s — nós: %d","ru":"PLC в %s — узлов: %d","ur":"PLC %s پر — نوڈز: %d","id":"PLC di %s — node: %d","ja":"PLC %s — ノード: %d","ko":"PLC %s — 노드: %d","fa":"PLC در %s — گره‌ها: %d","it":"PLC in %s — nodi: %d","tr":"PLC %s — düğüm: %d","vi":"PLC tại %s — nút: %d","pl":"PLC w %s — węzły: %d","uk":"PLC у %s — вузлів: %d"},
"gui.smartinfrastructure.tablet.title": {
 "zh_cn":"遥控平板","hi":"रिमोट टैबलेट","es":"Tableta remota","ar":"جهاز لوحي عن بُعد","fr":"Tablette à distance","bn":"রিমোট ট্যাবলেট","pt":"Tablet remoto","ru":"Удалённый планшет","ur":"ریموت ٹیبلیٹ","id":"Tablet Jarak Jauh","ja":"リモートタブレット","ko":"원격 태블릿","fa":"تبلت از راه دور","it":"Telecomando tablet","tr":"Uzaktan Tablet","vi":"Máy tính bảng điều khiển từ xa","pl":"Tablet zdalny","uk":"Дистанційний планшет"},
"gui.smartinfrastructure.tablet.toggle_device": {
 "zh_cn":"切换设备 %s","hi":"डिवाइस बदलें %s","es":"Alternar dispositivo en %s","ar":"تبديل الجهاز عند %s","fr":"Basculer l'appareil à %s","bn":"ডিভাইস টগল %s","pt":"Alternar dispositivo em %s","ru":"Переключить устройство в %s","ur":"ڈیوائس تبدیل کریں %s","id":"Alih perangkat di %s","ja":"デバイス切替 %s","ko":"장치 토글 %s","fa":"تغییر دستگاه در %s","it":"Attiva/disattiva dispositivo in %s","tr":"Cihazı aç/kapat %s","vi":"Bật/tắt thiết bị tại %s","pl":"Przełącz urządzenie w %s","uk":"Перемкнути пристрій у %s"},
"gui.smartinfrastructure.tablet.no_devices": {
 "zh_cn":"附近没有智能设备","hi":"आस-पास कोई स्मार्ट डिवाइस नहीं","es":"No hay dispositivos inteligentes cercanos","ar":"لا توجد أجهزة ذكية قريبة","fr":"Aucun appareil intelligent à proximité","bn":"কাছে কোনো স্মার্ট ডিভাইস নেই","pt":"Nenhum dispositivo inteligente por perto","ru":"Нет умных устройств поблизости","ur":"قریب میں کوئی سمارٹ ڈیوائس نہیں","id":"Tidak ada perangkat pintar di sekitar","ja":"近くにスマートデバイスがありません","ko":"근처에 스마트 기기가 없습니다","fa":"هیچ دستگاه هوشمندی در نزدیکی نیست","it":"Nessun dispositivo smart nelle vicinanze","tr":"Yakında akıllı cihaz yok","vi":"Không có thiết bị thông minh ở gần","pl":"Brak inteligentnych urządzeń w pobliżu","uk":"Немає розумних пристроїв поблизу"},
"gui.smartinfrastructure.tablet.footer": {
 "zh_cn":"智能基础设施 — 遥控平板","hi":"स्मार्ट इन्फ्रास्ट्रक्चर — रिमोट टैबलेट","es":"Infraestructura inteligente — Tableta remota","ar":"بنية ذكية — جهاز لوحي عن بُعد","fr":"Infrastructure intelligente — Tablette à distance","bn":"স্মার্ট ইনফ্রাস্ট্রাকচার — রিমোট ট্যাবলেট","pt":"Infraestrutura inteligente — Tablet remoto","ru":"Умная инфраструктура — удалённый планшет","ur":"اسمارٹ انفراسٹرکچر — ریموٹ ٹیبلیٹ","id":"Infrastruktur Pintar — Tablet Jarak Jauh","ja":"スマートインフラ — リモートタブレット","ko":"스마트 인프라 — 원격 태블릿","fa":"زیرساخت هوشمند — تبلت از راه دور","it":"Infrastruttura smart — Tablet remoto","tr":"Akıllı Altyapı — Uzaktan Tablet","vi":"Hạ tầng thông minh — Máy tính bảng điều khiển từ xa","pl":"Inteligentna infrastruktura — Tablet zdalny","uk":"Розумна інфраструктура — дистанційний планшет"},
"gui.smartinfrastructure.energy.title": {
 "zh_cn":"能量电网 — SCADA","hi":"ऊर्जा ग्रिड — SCADA","es":"Red de energía — SCADA","ar":"شبكة طاقة — SCADA","fr":"Réseau d'énergie — SCADA","bn":"এনার্জি গ্রিড — SCADA","pt":"Rede de energia — SCADA","ru":"Энергосистема — SCADA","ur":"توانائی گرڈ — SCADA","id":"Grid Energi — SCADA","ja":"エネルギーグリッド — SCADA","ko":"에너지 그리드 — SCADA","fa":"شبکه انرژی — SCADA","it":"Rete energetica — SCADA","tr":"Enerji Şebekesi — SCADA","vi":"Lưới năng lượng — SCADA","pl":"Sieć energetyczna — SCADA","uk":"Енергосистема — SCADA"},
"gui.smartinfrastructure.energy.stored": {
 "zh_cn":"已储存能量：%d / %d FE","hi":"संचित ऊर्जा: %d / %d FE","es":"Energía almacenada: %d / %d FE","ar":"الطاقة المخزنة: %d / %d FE","fr":"Énergie stockée : %d / %d FE","bn":"সংরক্ষিত এনার্জি: %d / %d FE","pt":"Energia armazenada: %d / %d FE","ru":"Хранимая энергия: %d / %d FE","ur":"محفوظ شدہ توانائی: %d / %d FE","id":"Energi tersimpan: %d / %d FE","ja":"蓄積エネルギー：%d / %d FE","ko":"저장된 에너지: %d / %d FE","fa":"انرژی ذخیره‌شده: %d / %d FE","it":"Energia accumulata: %d / %d FE","tr":"Depolanan enerji: %d / %d FE","vi":"Năng lượng đã lưu trữ: %d / %d FE","pl":"Magazynowana energia: %d / %d FE","uk":"Зберігання енергії: %d / %d FE"},
"gui.smartinfrastructure.energy.hint": {
 "zh_cn":"太阳能板会自动为相邻的能量储存装置供电。","hi":"सौर पैनल आस-पास की ऊर्जा भंडारण को स्वचालित रूप से ऊर्जा देते हैं।","es":"Los paneles solares alimentan automáticamente el almacenamiento de energía adyacente.","ar":"الألواح الشمسية تزود تخزين الطاقة المجاور تلقائيًا.","fr":"Les panneaux solaires alimentent automatiquement le stockage d'énergie adjacent.","bn":"সোলার প্যানেল কাছের এনার্জি স্টোরেজকে স্বয়ংক্রিয়ভাবে শক্তি দেয়।","pt":"Painéis solares alimentam automaticamente o armazenamento de energia adjacente.","ru":"Солнечные панели автоматически питают соседнее хранилище энергии.","ur":"سولر پینل قریبی توانائی ذخیرے کو خودکار طور پر توانائی دیتے ہیں۔","id":"Panel surya memberi energi penyimpanan energi di dekatnya secara otomatis.","ja":"ソーラーパネルは隣接するエネルギー貯蔵に自動的に供給します。","ko":"태양광 패널은 인접한 에너지 저장소에 자동으로 전력을 공급합니다.","fa":"پنل‌های خورشیدی به‌صورت خودکار به ذخیره انرژی مجاور انرژی می‌رسانند.","it":"I pannelli solari alimentano automaticamente l'accumulo di energia adiacente.","tr":"Güneş panelleri, bitişik enerji depolamasını otomatik olarak güçlendirir.","vi":"Tấm pin mặt trời tự động cấp năng lượng cho thiết bị lưu trữ năng lượng liền kề.","pl":"Panele słoneczne automatycznie zasilają sąsiednie magazynowanie energii.","uk":"Сонячні панелі автоматично живлять сусіднє зберігання енергії."},
"message.smartinfrastructure.waypoint_added": {
 "zh_cn":"已添加航点（共 %d 个）","hi":"वेपॉइंट जोड़ा गया (%d कुल)","es":"Punto de ruta añadido (%d en total)","ar":"تمت إضافة نقطة مسار (%d إجمالًا)","fr":"Point de passage ajouté (%d au total)","bn":"ওয়েপয়েন্ট যোগ করা হয়েছে (%d মোট)","pt":"Ponto de rota adicionado (%d no total)","ru":"Добавлена точка маршрута (%d всего)","ur":"وی پوائنٹ شامل کر دیا گیا (%d کل)","id":"Waypoint ditambahkan (%d total)","ja":"ウェイポイントを追加しました（合計 %d 件）","ko":"웨이포인트 추가됨 (%d개) 총합","fa":"نقطه مسیر اضافه شد (%d در مجموع)","it":"Waypoint aggiunto (%d in totale)","tr":"Yol noktası eklendi (%d toplam)","vi":"Đã thêm điểm đến (%d tổng số)","pl":"Dodano punkt trasy (%d łącznie)","uk":"Додано точку маршруту (%d загалом)"},
}

def main():
    outdir = pathlib.Path("src/main/resources/assets/smartinfrastructure/lang")
    for lang in LANGS:
        data = {}
        for key, en_value in EN.items():
            if key.startswith("gui.") or key.startswith("message."):
                continue
            suffix = key.rsplit(".", 1)[-1]
            data[key] = T[suffix][lang]
        for key, per_lang in GUI.items():
            data[key] = per_lang[lang]
        path = outdir / f"{lang}.json"
        path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n")
        print("wrote", path, len(data), "keys")
    print("total languages:", len(LANGS) + 2, "(+ en_us, de_de)")

if __name__ == "__main__":
    main()
