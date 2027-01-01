# Renstek oyunları (yeni proje)

Eski Rust oyunlarından bağımsız, sıfırdan yazılır. Eski kod buraya taşınmaz. Sıra: önce Sudoku; o bitince aynı düzen diğer oyunlara.
Akış: özellikler → tasarım seçimi → sesleri dinletme → oynanabilir sürüm. Kullanıcı onaylamadan sonraki adıma geçilmez.

## Ortak kurallar (tüm oyunlar)
- Yalnızca Android. Saf Java ve Canvas, harici kütüphane yok, küçük APK.
- Tek koddan iki APK, birlikte güncellenir: Legacy (Android 1.1–4.4) ve Modern (Android 5.0–17).
- Android'in sonradan eklenen sınıfları yalnızca `core/Modern.java` içinde kullanılır; `derle.js` her çağrının sürümünü denetler.
- Android 1.1 şimdilik kâğıt üstünde desteklenir; denenmeden "denendi" denmez.
- Yenileme hızı: Android 15+ animasyonda en yüksek hız istenir, öncekilerde telefon seçer; ekran kipi elle değiştirilmez ve manifeste `appCategory="game"` konmaz (ikisi de açılışta donmaya yol açabilir). Hareketler deltaTime ile; ekranda hareket yokken çizim durur.
- Açılış: uygulama açıldığı gibi kullanılır. İlk kareden önce yalnızca o karenin gerektirdiği iş yapılır; sesler sonra yüklenir.
- İnternetsiz çalışır, kendiliğinden kaydeder ve kaldığı yerden sürer. Reklam yok.
- Telefon, tablet, katlanabilir (açık ve kapalı), bölünmüş ve yatay ekranda düzgün çalışır; ekran değişince oyun yeniden başlamaz. Yayından önce hepsinde denenir.
- Arayüz sade. Oyun adı Space Grotesk; bu yazı tipinde olmayan alfabelerde uyumlu başka bir yazı tipi.
- Turuncu her yerde `#F26B1F`.
- 82 dilin hepsi iki APK'da da olur; eski telefonun gösteremediği yazılar pakette hazır durur.
- Diller `<oyun>/assets/<kod>.txt` içinde (`anahtar=metin`); yeni metin 82 dosyaya da eklenir. `diller.js` eksik anahtarı, `{0}` yerlerini ve yabancı harfi denetler, `derle.js` bunu kendisi çağırır. Liste `Text.LANGS` içinde; font işaretleri için `node kaynak/diller.js <oyun> yaz`.
- Manrope'un harfi yetmeyen dilde sistem fontu kullanılır. Telefonun gösteremediği dil listede çıkmaz.
- Arapça, Farsça, İbranice ve Urducada ekran `Ui.mirror` ile aynalanır; tahta, araçlar ve rakam tuşları aynalanmaz.
- Ana ekranda zorluk yazmaz; "Oyna"ya basınca seçilir.
- Ana ekranın sol altında sürüm (`v0.1.0`). Ayarların en altında Renstek imzası ve sürüm.
- Ses ve titreşim için ayrı anahtar. Titreşim donanımı yoksa anahtar kapalı ve kilitli; bunu bildirmeyen eski sürümlerde (3.0 öncesi) açılabilir kalır.
- Puanın adı RensPoint (R yazan para, `Ui.coin`). Yalnızca oynayarak kazanılır, gerçek parayla satılmaz. Mağazada sadece görünüm: 12 vurgu rengi, 6 tahta biçimi, 12 rakam stili; ucuz olmasın (300-1500).
- Tema: Otomatik, Açık, Koyu; koyu modun türü ayrıca Normal ya da AMOLED. Renk körü modunun türleri vardır. Gereksiz ayar eklenmez (notları silme ve aralık ayarı kaldırıldı).
- Fontlar `fontlar.js` ile Google Fonts'tan iner: yazılar Manrope, oyun adı Space Grotesk, Sudoku rakam stilleri `sudoku/assets` içinde `r1`-`r11`. Oyuna özel font o oyunun klasöründe durur.
- Ekranlar arası geçiş, ayarlar, dil ve alt çubuk `core/Shell.java`, kayıt `core/Store.java` içinde; yeni oyun `Shell`'den türer (oyunun düğme kimlikleri 100'den, ekran ve pencereleri 10'dan başlar). Üç oyun da bunu kullanır.
- Mağaza bütün oyunlarda aynıdır (kullanıcı Solitaire'inkini seçti) ve `Shell` çizer: üstte canlı örnek, altında sekmeler, satıra dokununca almadan deneme. Oyun yalnızca `sells` ile ürünleri ve fiyatları verir, `sample` örneği, `swatch` satırın küçük resmini çizer.
- Android teması `isLightTheme=false` olan Material'dir ve `forceDarkAllowed` kapalıdır; yoksa sistemin "bütün uygulamaları karart" ayarı Açık temayı siyaha çevirir. Yayından önce bu ayar açıkken denenir.
- Titreşim: Android 8 öncesinde süreler ayrıdır (`Feel.OLD_MS`, en kısası 20 ms); eski motorlar kısa titreşimi hissettirmez.
- Renk körü modu (yüksek karşıtlık, desen/sembol), klavye ve trackball desteği.
- Başarımlar/rozetler, ayrıntılı istatistik, nasıl oynanır.
- "Kahve ısmarla" şimdilik yok.
- Kimlik `com.renstek.<oyun>`.

## Görünüm
- Seçilen tasarım: B Karo (`tasarim/sudoku.html`, 2026-12-31). Her hücre, düğme ve ayar grubu yuvarlak köşeli karo; açık gri zemin, beyaz karo, turuncu ana düğme. Diğer oyunlar da bu düzeni kullanır.
- Alt çubuk (Sudoku 0.2.3, 2027-01-01): düz, zeminden biraz koyu gri (`strip`); parlak siyah Symbian çubuğu istenmedi. Ana ekranda sürüm ve sayfa simgeleri, oyunda geri, geri al, ileri al, not, ipucu ve menü, sayfalarda geri. Yatık telefonda sağda durur, sistemin alt alanı çubukla aynı renktedir. Solitaire ve sonraki oyunlarda `Shell.toolbar` çizer, oyun kendi düğmelerini `tools()` içinde `slot()` ile ekler; renkli masada çubuk masanın koyusudur.
- Oyun ekranında geri yerine çarpı durur; basınca "Oyundan çıkmak istiyor musun?" diye sorar (`LEAVE`, metni `leave`). Telefonun geri tuşu sormadan kaydedip çıkar.
- Modern Belle ve Symbian denemeleri `saklanan/` klasöründe durur; kullanıcı şimdilik iptal etti, kendisi istemeden geri getirilmez.
- Ses kuralları: aşırı kısa, kuru, yankısız, sakin ve akustik; bip, lazer, oyun konsolu sesi olmaz. ElevenLabs ile üretilir (`sound-effects` becerisi, süre en düşük: 0,5 sn), `ses/aday.js` kırpıp 48 kHz yapar.
- Sesler: altı an, altı dosya (`res/raw`: `dugme`, `rakam`, `not`, `hata`, `tamam`, `bitti`), hepsi `ses/aday.js` içindeki A adayları (kullanıcı seçti, 2027-01-01); `node kaynak/ses/aday.js <oyun>` yazar. `tamam` ve `bitti` rakam kaydının tekrarıdır. Hücre seçerken ses yok; hışırtı ve ince ses eklenmez. Eski ses `ses/eski/tok.wav`. Ses gecikmesin diye dosyalar 48 kHz kalır (hızlı ses yolu), `Feel.wake` her dokunuşta çıkışı uyanık tutar, ses titreşimden önce çalınır.

## Sudoku
- Türler: Klasik 9x9, Killer (kafes toplamlı), Diagonal/X, Mini (4x4, 6x6), Büyük (12x12 veya 16x16), Düzensiz/Jigsaw, Hyper (Windoku).
- Kolay, Orta, Zor, Uzman, Usta; her türde serbest oyun, kilitli bölüm yok.
- Not (kalem) modu, otomatik not doldurma, otomatik not silme.
- Hatalar ve çakışan sayılar gösterilmez, ayarı da yoktur (hile sayılır): renk, ses ya da silinen notlar da belli etmez. Tahta yanlışla dolarsa yalnızca hata sayısı yazılır. Aynı sayılar vurgulanır.
- Killer: kafes toplamı ve kalan toplam küçük yazıyla görünür.
- Seçili hücreye yeniden dokununca seçim kalkar. Hücre seçili değilken rakam tuşu tahtadaki o rakamları vurgular, yeniden basınca kaldırır (`App.mark`).
- Oyun menüsünün son düğmesi "Oyunu sil" (kırmızı): "Emin misin?" diye sorar, onaylanınca kaydı siler, ana ekrana döner. Kaydederek çıkmak için geri tuşu ya da çubuktaki çarpı.
- Geri al, ileri al, yeniden başlat.
- İpucu sayıyı vermekle kalmaz, sonraki mantıksal adımı açıklar.
- Süre. Uzman ve Usta üç hatada biter (`Game.limited`), diğerlerinde sınır yok; ayarı yoktur.
- Tahta biçimi, rakam stili ve renk seçimi (mağazadan).
- Günlük bulmaca: Klasik ve Killer ayrı.

## Solitaire
- Türler: Klondike (1 ya da 3 kart çekme), Spider (1, 2, 4 renk), FreeCell. Kilitli bölüm yok, serbest oyun.
- Her deste çözülebilir; oyuna verilmeden önce çözücüyle doğrulanır.
- Sürükle-bırak, tek dokunuşla taşıma, otomatik toplama.
- Geri al, yeniden başlat, geçerli hamleyi gösteren ipucu.
- Süre, hamle sayısı, skor.
- Mağaza: kart ön yüzü, arka deseni, masa teması (RensPoint ile).
- Solak modu: deste ve toplama yerleri yer değiştirir.
- Günlük bulmaca: her gün iki deste; biri Klondike, öteki sırayla Spider ya da FreeCell.
- Kazanma animasyonu (mağazada 6 tane): Çağlayan, Yelpaze, Girdap, Yağmur, Havai fişek, Dalga.
- Sesler Sudoku ile aynı; ek olarak kart koyma ve dağıtma (`ses/aday.js` içindeki `S`, dinleme: `node kaynak/ses/solitaire.js`). Seçilenler: `kart-b` ve `dagit-b` (`res/raw`: `kart`, `dagit`).
- Çözülebilir desteler `assets/desteler.bin` içinde (tür başına 10.000 deste, deste başına bir bit); `test/` altındaki `Desteler` üretir. Dağıtım ya da kurallar değişirse yeniden üretilir, yoksa çözümsüz deste çıkar.
- Günlük: çift günde Klondike 1 kart + FreeCell, tek günde Klondike 3 kart + Spider 2 takım.
- Seçilen tasarım: A Karo (`tasarim/solitaire.html`, 2027-01-01). Mağaza taslağı: `tasarim/solitaire-magaza.html` (12 kart paketi, 12 kart arkası, 12 renk, 6 masa).

## GitHub sayfası (tüm oyunlarda aynı)
- Sayfa elle yazılmaz: `node kaynak/sayfa.js <oyun> <repo klasörü>` afişi, README'yi ve repo içeriğini tek şablondan üretir. Oyuna özel yalnızca `<oyun>/sayfa/sayfa.json` (ad, iki satır afiş yazısı, "Nedir" cümlesi, beş özellik satırı; İngilizce ve Türkçe) ile `CHANGELOG.md` ve `CHANGELOG.en.md` (Renstek Apps'teki Değişiklikler ekranı ikisini okur, birlikte güncellenir).
- Beş görüntü, hep bu ad ve sırayla: `ana-ekran` (yarım kalan oyunlu ana ekran), `oyun` (açık tema, seçili hücre), `ozellik` (oyunu ayıran özellik), `koyu` (`oyun` ile aynı an, koyu tema), `tablet` (aynı oyun, yatay). Telefon 540x1200, tablet 1280x800.
- Görüntüler İngilizce, varsayılan görünümle, saat 10:00 ve temiz durum çubuğuyla `<oyun>/gorsel.js` ile çekilir; Renstek Apps için `node kaynak/apps-gorsel.js <emulator> <repo klasörü>` (afişi de yazar). Afişte `oyun` ve `koyu` yan yana durur.
- Paketler: `renstek-<oyun>-<sürüm>.apk` (Android 5–17; Game Launcher bu adı arar) ve `renstek-<oyun>-<sürüm>-legacy.apk` (1.1–4.4). Normal sürümde hiçbir yere "modern" yazılmaz, uygulama adı yalnızca `Sudoku`; eskisinin adı `Sudoku Legacy`.

## Sürüm numaraları
- İlk yayın `0.1.0`. Düzeltme üçüncü haneyi artırır (`0.1.9`'dan sonra `0.1.10`), yeni özellik ikinciyi artırıp üçüncüyü sıfırlar (`0.2.0`). Küçük ekleme de üçüncü haneyi artırır; ikinci hane büyük güncellemeye kalır.
- `1.0.0`'a geçilmez, harfli numara kullanılmaz. Numara için ayrıca onay istenmez.

## Komutlar
- Kural testi: `bash kaynak/test.sh [bulmaca sayısı]`
- İki APK: `node kaynak/derle.js sudoku` → `dist/`
