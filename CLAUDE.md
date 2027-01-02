# Renstek oyunları (yeni proje)

Eski Rust oyunlarından bağımsız, sıfırdan yazılır. Eski kod buraya taşınmaz. Sıra: önce Sudoku; o bitince aynı düzen diğer oyunlara.
Akış: özellikler → tasarım seçimi → sesleri dinletme → oynanabilir sürüm. Kullanıcı onaylamadan sonraki adıma geçilmez.

## Ortak kurallar (tüm oyunlar)
- Yalnızca Android. Saf Java ve Canvas, harici kütüphane yok, küçük APK.
- Tek koddan iki APK, birlikte güncellenir: Legacy (Android 1.1–4.4) ve Modern (Android 5.0–17).
- Android'in sonradan eklenen sınıfları yalnızca `core/Modern.java` içinde kullanılır; `derle.js` her çağrının sürümünü denetler.
- Gerçek telefonda kullanıcı denedi: Legacy Android 2.3.3, normal paket Android 17 (sayfalarda yazar). Android 1.1 kâğıt üstünde desteklenir; denenmeden "denendi" denmez.
- Yenileme hızı: Android 15+ animasyonda en yüksek hız istenir, öncekilerde telefon seçer; ekran kipi elle değiştirilmez ve manifeste `appCategory="game"` konmaz (ikisi de açılışta donmaya yol açabilir). Hareketler deltaTime ile; ekranda hareket yokken çizim durur.
- Açılış: uygulama açıldığı gibi kullanılır. İlk kareden önce yalnızca o karenin gerektirdiği iş yapılır; sesler sonra yüklenir.
- İnternetsiz çalışır, kendiliğinden kaydeder ve kaldığı yerden sürer. Reklam yok.
- Telefon, tablet, katlanabilir (açık ve kapalı), bölünmüş ve yatay ekranda düzgün çalışır; ekran değişince oyun yeniden başlamaz. Yayından önce hepsinde denenir.
- Arayüz sade. Oyun adı Space Grotesk; bu yazı tipinde olmayan alfabelerde uyumlu başka bir yazı tipi.
- Oyunun adı dile göre değişir: `assets/<kod>.txt` içindeki `name` ana ekranda yazar, `derle.js` aynı adı simgenin altı için her dilin kaynağına koyar (orada telefonun dili geçerlidir). Ana ekranda `text(t("name"), …, named(t("name")), …)`. Latin harfleri `ad.ttf` içinde olmalı, `diller.js` denetler.
- Turuncu her yerde `#F26B1F`.
- 82 dilin hepsi iki APK'da da olur; eski telefonun gösteremediği yazılar pakette hazır durur.
- Diller `<oyun>/assets/<kod>.txt` içinde (`anahtar=metin`); yeni metin 82 dosyaya da eklenir. `diller.js` eksik anahtarı, `{0}` yerlerini ve yabancı harfi denetler, `derle.js` bunu kendisi çağırır. Liste `Text.LANGS` içinde; font işaretleri için `node kaynak/diller.js <oyun> yaz`.
- Manrope'un harfi yetmeyen dilde sistem fontu kullanılır. Telefonun gösteremediği dil listede çıkmaz.
- Uygulama kapanınca `MainActivity.onDestroy` → `Shell.close` sesleri ve iş parçacıklarını bırakır; yeni oyunun `MainActivity` dosyasında `onResume` ve `onDestroy` da olur.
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

## Mahjong
- Taş eşleştirme (solitaire). Sekiz diziliş (`Board`): Kaplumbağa 144, Piramit 120, Kale 104, Kelebek 114, Baklava 140, Halka 136, Yıldız 112, Köprü 72 taş. Kilitli bölüm yok, seçim penceresinde diziliş ve seviye birlikte seçilir; zar tuşu başka bir dizilişi rastgele seçer.
- Her tahta çözülebilir: taşlar sırayla kaldırılabilecek çiftler halinde dizilir. Karıştırma da aynı yolla yapılır; kalan taşlar üst üsteyse ve çözülmüyorsa taşlar tabana iner. `deal` değişirse eski kayıtlar ve günlük bulmacalar başka tahta verir.
- Seviye taş çeşidiyle ayarlanır (`COPIES`: çeşit başına taş), Kolay ve Uzman ayrıca birkaç dağıtım arasından rastgele oynayınca en çok ve en az çözüleni alır.
- Çiçekler kendi aralarında, mevsimler kendi aralarında eşleşir.
- İpucu, sona giden bir yolun ilk çiftini gösterir. Çift kalmayınca karıştır, geri al, yeniden başlat sorulur.
- Yakınlaştırma: iki parmak, boşluğa çift dokunma ya da büyüteç düğmesi; sürükleyince kayar.
- Alınamayan taşlar karartılır, ayarı vardır ("Serbest taşları belirt").
- Mağaza: 12 taş seti (`Tiles`), 12 arka plan, 12 renk. Günlük: Kaplumbağa orta ve her gün değişen diziliş zor.
- Taşlardaki Çince harfler `tas.ttf` (Noto Serif SC'den yalnızca gereken harfler).

## Word Board
- Ad İngilizcede `Word Board`, Türkçede `Kelime Tahtası`, öbür dillerde kendi karşılığı. Ad ve görünüm özgün kalır: başka kelime oyunlarının adı oyunda, sayfada ve notlarda geçmez. Klasör ve kimlik `wordboard`.
- 4x4 harf tablosunda parmak komşu harflerin üzerinde kayar. Altı mod (`Board`, `Game`): Süreli (2 dk), Rahat (10, 20, 35 kelime), Kelime uzunluğu (4, 5, 6), Özel taşlar (iki harfli, A/B, AB-, -AB), Altı tahmin (4, 5, 6 harf, ekran klavyesi) ve Günlük. Kilitli bölüm yok.
- Kelime yazmanın dört yolu vardır: kaydırma, tek tek dokunma (son taşa yeniden dokununca denenir), fiziksel klavye, yön tuşları.
- Tabloyu `Board.make` tohumdan üretir; üretim değişirse günlük tablolar da değişir. Hedef yalnızca yaygın kelimelerle belirlenir, listedeki her kelime kabul edilir.
- Kelimeler 35 dilde `assets/<dil>.kel` içinde, `kelime.js` üretir (FrequencyWords, hunspell sözlükleri, küfür süzgeci); öbür diller İngilizce kelimeyle oynar. `Words` listeyi ağaca çevirir, açılıştan sonra arka planda yüklenir.
- İpucu: harf aç ya da yanlış harfleri ele. Süreli modda ipucu yoktur.
- Mağaza: 12 harf kutusu, 12 klavye (bulunan kelimeler de bu görünümdedir), 12 renk.
- `Shell` ayarlarında seçenek sayısı `-2` olan satır oyunun kendi sayfasını açar (kelime dili).

## Backgammon
- Ad İngilizcede `Backgammon`, Türkçede `Tavla`, öbür dillerde kendi karşılığı (uygulama, sayfanın ve profilin Türkçe bölümü, liste). Repo, kimlik ve dosya adları `backgammon`.
- Altı tür (`Board`): Klasik, Kız Tavlası, Gülbahar, Hapis (Tapa), Uzun Tavla (Narde), Plakoto. Kilitli bölüm yok; bilgisayara karşı dört seviye ve aynı cihazda iki kişi. 1, 3, 5 ya da 7 puanlık karşılaşma; katlama küpü yalnızca Klasik'te ve 1 puandan uzun karşılaşmada.
- Kararlar: Klasik'te kendi evinde kıran pul o el kaçamaz, üçlük 3 puandır. Gülbahar'da üçüncü elden sonra çift 6-6'ya kadar büyür. Kız tavlasında seçim yoktur, kendiliğinden oynanır. Hapis ve Plakoto'da başlangıçtaki son pullar karşılıklı hapsolursa berabere.
- Rakip küçük bir sinir ağıdır (`Brain`, `assets/beyin.bin`); `test/Egit` kendisiyle oynatarak eğitir, `test/Mac` seviyeleri karşılaştırır. `Board` kuralı değişirse yeniden eğitilir.
- Zar (`Dice`): oyun öncesi seçilen gizli anahtardan SHA-256 ile çıkar; özeti baştan, anahtar oyun bitince "Adil zar" sayfasında görünür. Rakip zarları bilmez. Hesap değişirse eski kayıtların zar raporu bozulur.
- El, onaylanana kadar geri alınır. Oynanabilen pulda nokta, gidilecek hanede renk; noktanın ayarı vardır. Otomatik toplama yarışta kendiliğinden yürür.
- Günlük: Klasik ve sırayla öteki dört tür; `assets/bulmaca.bin` içinde, `test/Bulmaca` üretir (en iyi el ötekilerden belirgin iyi olmalı). Yıl sonunda başa döner.
- Mağaza: 12 tahta, 12 pul, 12 zar (`Look`), 12 renk. Sesler: pul `rakam` kaydı, zar `ses/aday.js` içindeki `zar`.
- Tür adları `var1`-`var5` çevrilmez; yalnızca tr, az, el, ru, uk, bg kendi adını kullanır.

## Chess
- Ad İngilizcede `Chess`, Türkçede `Satranç`, öbür dillerde kendi karşılığı. Repo, kimlik ve dosya adları `chess`. Başka satranç sitelerinin adı oyunda ve sayfada geçmez, sesleri alınmaz.
- Sekiz seviye bilgisayar (`Brain`, alfa-beta) ve aynı cihazda iki kişi. Her seviyenin yanında yaklaşık Elo yazar (`Brain.ELO`, 500-2200); `test/Elo` ölçer (bulmaca puanı ve komşu seviye maçları), `test/Mac` seviyeleri oynatır. Derinlik, süre ya da hata payı değişirse yeniden ölçülür.
- Süre: süresiz, 1, 3+2, 5, 10, 15+10, 30 dakika. 20 saniyenin altında saat kırmızıdır ve onda bir saniyeyi gösterir (`Shell.beat`).
- Bulmacalar sınırsız: karışık, matı bul, en iyi hamle, 1-2-3 hamlede mat, oyun sonu. Oyuncunun puanına yakın olan rastgele seçilir, puan sonuca göre değişir. `assets/bulmaca.bin` (14.986 bulmaca, Lichess, CC0) `test/Bulmaca` ile paketlenir.
- Günlük: bir bulmaca ve bir oyun (`gunluk.bin`, üstün konumdan 5. seviyeye karşı kazan). Bulmaca paketi değişirse günlükler de değişir.
- Geçmiş (`Past`, `gecmis.txt`, son 200 maç) ve değerlendirme (`Review`): `Brain.judge` oynanan hamleyi en iyisiyle karşılaştırır, sonuç maçla saklanır, izleme ilk hamleden başlar. On iki kalite, kuralları `Review.step` içinde; açılışlar `test/Acilis` ile üretilen `acilis.bin`. İşaretler kendi çizimimizdir (kare rozet), başka sitenin simgesi konmaz. Kazanma ihtimali ve isabet Lichess'in yayınladığı eğrilerle hesaplanır.
- Oyuncunun Elo'su ve bulmaca puanı 0'dan başlar (`Past.elo`, ilk on maçta hızlı değişir). Günün oyunu ve ipucu ya da geri alma kullanılan maç Elo'yu değiştirmez.
- Mağaza: 12 tahta, 12 taş seti (`Look`), 12 renk. Sesler `ses/satranc.js`: hamle, alma, rok, şah, mat (`Feel.LAST`; mat hamlesiyle birlikte çalar, ardından başka ses gelmez). Mat olan şah karesinin ortasında 90 derece yatar.

## Gems
- Ad İngilizcede `Gem Match`, Türkçede `Taş Eşleştirme` (0.1.1, önceden Gems); klasör, kimlik ve dosya adları `gems`, repo `renstek-gems` kalır, yoksa telefondaki oyun güncellenmez. Başka eşleştirme oyunlarının adı geçmez.
- 8x8 tahta, komşu iki taş yer değiştirir. Üç mod: Klasik (sınırsız, seviye atlar), Süreli (1, 2, 3 dk), Hamle (20, 30, 50). Zorluk renk sayısıdır: 5, 6, 7. Kilitli bölüm yok.
- `Board` hamleyi `swap`, sonra sırayla `clear` ve `drop` ile adım adım çözer, `App` yalnızca bu adımları canlandırır. Canlandırma sürerken kaydedilen oyun, hamlesi bitmiş halidir (`ahead`). Hızlı oyuncunun bir sonraki hamlesi sıraya girer.
- Özel taşlar: dörtlü satır ya da sütun, L/T bomba, beşli renk taşı; ikisi birleşince daha büyük patlama. Kombo her zincirde çarpanı bir artırır.
- Hamle kalmayınca taşlar kendiliğinden karışır, hep en az bir hamle çıkar. İpucu düğmesi; Klasik'te 9 saniye durunca ipucu kendiliğinden gelir.
- Günlük: 20 hamlede iki renk topla ve 20 hamlede skora ulaş. Hedef, aynı tahtayı açgözlü oynayan bilgisayarın sonucunun altındadır; `Board` kuralı ya da tohum değişirse günlükler de değişir.
- Mağaza: 12 taş şekli, 12 efekt, 12 arka plan, 12 renk (`Look`). Her rengin biçimi de ayrıdır; renk körü modunda palet değişir.
- Sesler `ses/gems.js`: değiştirme, eşleşme (kombo uzadıkça incelir, `Feel.play(kind, rate)`), patlama.

## Color Connect
- Ad İngilizcede `Color Connect`, Türkçede `Renk Bağlama`, öbür dillerde kendi karşılığı. Klasör ve kimlik `colorconnect`. Başka nokta birleştirme oyunlarının adı geçmez.
- Tahtalar 5, 6, 7, 8, 9, 10, 12; üç zorluk renk sayısıdır (az renk zordur). Kilitli bölüm yok; boyut ve zorluk seçilince rastgele bulmaca gelir.
- Her bulmacanın tek çözümü vardır ve çözümde bütün kareler doludur. `Maker` yolları tohumdan üretir, `test/Tohum` (tek çözümü `Sayac` sayar) uygun tohumları `assets/tohumlar.bin` içine yazar: 21 grup, grup başına 500, her biri 8 yönde. `Maker`, `COLORS` ya da `PACK` değişirse dosya yeniden üretilir (birkaç dakika), yoksa çözümsüz bulmaca çıkar.
- Çizgi başka çizginin üstünden geçince onu keser; parmak geri çekilirse kesilen yer geri gelir. Hızlı kaydırmada atlanan kareler doldurulur.
- Hamle sayısı renk sayısına eşitse çözüm "Kusursuz". İpucu bir çiftin doğru yolunu çizer ve noktalarına tik koyar.
- Günlük: orta 7x7 ya da 8x8 ve zor 9x9 ya da 10x10.
- Mağaza: 12 çizgi, 12 nokta, 12 tahta, 12 renk (`Look`). Renk körü modunda noktalarda harf vardır; koyu zeminde koyu renkler açılır (`dim`).
- Sesler `ses/colorconnect.js`: `cizgi` (yeni kare), `bagla` (çift birleşince).

## GitHub sayfası (tüm oyunlarda aynı)
- Sayfa İngilizce ağırlıklıdır: repo adı, afiş ve büyük başlık İngilizce addır. İngilizce bölümde ad ve başlıklar İngilizce, Türkçe bölümde Türkçe karşılığı varsa Türkçe yazılır; özel adlar (Narde, Plakoto gibi) çevrilmez.
- Renstek Apps listesindeki (`oyunlar.json`) simge yalnızca `rect`, `circle` ve `text` çizer, `path` boş kalır; yeni oyunda simgeyi uygulamanın içinde gör.
- Sayfa elle yazılmaz: `node kaynak/sayfa.js <oyun> <repo klasörü>` afişi, README'yi ve repo içeriğini tek şablondan üretir. Oyuna özel yalnızca `<oyun>/sayfa/sayfa.json` (ad, iki satır afiş yazısı, "Nedir" cümlesi, beş özellik satırı; İngilizce ve Türkçe) ile `CHANGELOG.md` ve `CHANGELOG.en.md` (Renstek Apps'teki Değişiklikler ekranı ikisini okur, birlikte güncellenir).
- Beş görüntü, hep bu ad ve sırayla: `ana-ekran` (yarım kalan oyunlu ana ekran), `oyun` (açık tema, seçili hücre), `ozellik` (oyunu ayıran özellik), `koyu` (`oyun` ile aynı an, koyu tema), `tablet` (aynı oyun, yatay). Telefon 540x1200, tablet 1280x800.
- Görüntüler İngilizce, varsayılan görünümle, saat 10:00 ve temiz durum çubuğuyla `<oyun>/gorsel.js` ile çekilir; Renstek Apps için `node kaynak/apps-gorsel.js <emulator> <repo klasörü>` (afişi de yazar). Afişte `oyun` ve `koyu` yan yana durur.
- Paketler: `renstek-<oyun>-<sürüm>.apk` (Android 5–17; Game Launcher bu adı arar) ve `renstek-<oyun>-<sürüm>-legacy.apk` (1.1–4.4). Normal sürümde hiçbir yere "modern" yazılmaz, uygulama adı iki pakette de yalnızca `Sudoku`; telefonda "Legacy" görünmez, yalnızca paket dosyasının adında ve sayfada yazar.

## Sürüm numaraları
- İlk yayın `0.1.0`. Düzeltme üçüncü haneyi artırır (`0.1.9`'dan sonra `0.1.10`), yeni özellik ikinciyi artırıp üçüncüyü sıfırlar (`0.2.0`). Küçük ekleme de üçüncü haneyi artırır; ikinci hane büyük güncellemeye kalır.
- `1.0.0`'a geçilmez, harfli numara kullanılmaz. Numara için ayrıca onay istenmez.

## Komutlar
- Kural testi: `bash kaynak/test.sh [bulmaca sayısı]`
- İki APK: `node kaynak/derle.js sudoku` → `dist/`
