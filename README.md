# Launchpad Kumanda (Android / Kotlin)

Bilgisayarda çalışan **El Hareketli Launchpad** uygulamasının (Python, FastAPI + WebSocket) telefon kumandası.
Üç işi var:

1. QR kod okutarak veya IP/port/PIN girerek bilgisayara bağlanmak,
2. Telefondan müzik/ses dosyası (mp3, wav, ogg) seçip bilgisayara yüklemek,
3. Yüklü bir müziği bir pada atamak ve padlere dokunarak çaldırmak.

Uygulama tek Activity'den oluşur, arayüz Jetpack Compose ile yazılmıştır.
Ekran geçişleri `when(ekran)` ile yapılır; durum tek bir ViewModel'de `mutableStateOf` değişkenlerinde tutulur.

## Ekranlar

| Ekran | Dosya | Ne yapar? |
|---|---|---|
| Bağlantı | `BaglantiEkrani.kt` | IP, port, token alanları; "Bağlan" (`GET /api/state`) ve "QR Tara" butonları; sonuç mesajı |
| QR Tarama | `QrTarayiciEkrani.kt` | Kamera önizlemesi (CameraX) + ML Kit barkod tarayıcı; QR okununca alanları doldurup bağlanır |
| Pad | `PadEkrani.kt` | 4 sütunlu pad ızgarası; dokununca `POST /api/pads/{id}/trigger`; WebSocket'ten `pad_triggered` gelince pad kısa süre beyaz parlar |
| Müzik | `MuzikEkrani.kt` | "Müzik Ekle" (dosya seçici + multipart yükleme), yüklü müzik listesi, müziğe dokununca "Hangi pad?" penceresi |

Pad ve Müzik ekranlarının üstünde basit bir menü vardır: **Bağlantı / Pad / Müzik** (`UstMenu.kt`).

## Dosya yapısı

```
app/src/main/java/com/example/launchpad/
  MainActivity.kt          Tek Activity; Compose arayüzünü başlatır
  LaunchpadUygulamasi.kt   Kök ekran: üst menü + when(ekran) ile ekran seçimi
  AnaViewModel.kt          Bağlantı, ekran, pad listesi, WebSocket olayları
  MuzikYonetici.kt         Müzik listesi, dosya yükleme, pada atama
  BaglantiEkrani.kt        Bağlantı ekranı
  QrTarayiciEkrani.kt      QR tarama ekranı (CameraX önizleme)
  QrAnaliz.kt              Kamera karelerini ML Kit'e veren analizci
  QrOkuyucu.kt             launchpad:// QR içeriğini IP, port, token olarak çözer
  PadEkrani.kt             Pad ızgarası ve pad kutusu
  MuzikEkrani.kt           Müzik listesi ve "Hangi pad?" penceresi
  UstMenu.kt               Bağlantı / Pad / Müzik menüsü
  SunucuIstegi.kt          Tüm REST istekleri (OkHttp + org.json)
  WebSocketDinleyici.kt    /ws canlı olay dinleyicisi (OkHttp WebSocket)
  JsonCozucu.kt            Sunucu JSON'unu Pad / Ses listesine çevirir
  Veriler.kt               Pad ve Ses veri sınıfları
  AyarlarDeposu.kt         IP, port, token'ı SharedPreferences'a kaydeder
  DosyaOkuyucu.kt          Seçilen dosyanın adını ve içeriğini okur
app/src/test/java/com/example/launchpad/
  QrOkuyucuTest.kt         QR çözümleyicinin birim testi (3 test)
```

Kullanılan kütüphaneler: Compose (BOM 2026.02.01), lifecycle-viewmodel-compose, OkHttp 4.12.0,
CameraX 1.5.3, ML Kit barcode-scanning 17.3.0. JSON için `org.json`, kayıt için `SharedPreferences`.

## Kurulum ve derleme

Gerekenler: Android Studio (2026.1 veya üstü), JDK 17+ (Android Studio içindeki JDK yeterli), Android SDK (API 37).
Proje AGP 9.4.1, Gradle 9.6.0 ve Kotlin 2.2.10 ile derlenir.

1. Android Studio → **Open** → `LaunchpadKumanda` klasörünü seç.
2. Gradle senkronunun bitmesini bekle (ilk açılışta kütüphaneler indirilir).
3. **Run** (yeşil üçgen) ile emülatörde veya USB ile bağlı telefonda çalıştır.

Komut satırından:

```bash
./gradlew assembleDebug          # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest      # QR çözümleyici birim testleri
```

`local.properties` dosyasındaki `sdk.dir` Android SDK'nın bu bilgisayardaki yolunu gösterir (git'e eklenmez).

## Bilgisayara bağlanma adımları

1. Bilgisayarda Launchpad uygulamasını başlat (`LaunchpadAR.exe` veya `python main.py`).
   Terminalde şunlar yazar: `Adres: http://<ip>:<port>`, `PIN/Token: <6 hane>`, `Eşleşme QR: launchpad://...`.
2. Telefon ve bilgisayar **aynı Wi-Fi ağında** olmalı.
3. Telefonda uygulamayı aç. IP, port (varsayılan 8000) ve token alanlarını doldur → **Bağlan**.
   - Bilgiler doğruysa ekranda yeşil "Bağlandı! Mod: play, pad sayısı: 16" yazar ve Pad ekranı açılır.
   - Bilgiler daha önce doğru girilmişse uygulama açılınca alanlara kendiliğinden gelir.
4. Ya da **QR Tara** → kamera iznini ver → bilgisayardaki QR kodu kameraya tut. Alanlar dolar ve otomatik bağlanır.
   - Sunucunun ürettiği biçim: `launchpad://pair?url=http%3A%2F%2F<ip>%3A<port>&token=<PIN>`
   - Uygulama ayrıca şu kısa biçimi de tanır: `launchpad://<ip>:<port>?token=<PIN>`

### Emülatörde bağlanma (önemli)

Android emülatöründe bilgisayarın kendisi **10.0.2.2** adresidir. Emülatörde çalıştırıyorsan IP alanına
bilgisayarın Wi-Fi IP'si yerine `10.0.2.2` yaz. Port ve token aynı kalır.

### Token ve adresler

- Tüm isteklerde token `Authorization: Bearer <token>` başlığıyla gönderilir.
- WebSocket adresi: `ws://<ip>:<port>/ws?token=<token>`.
- Sunucu adresi HTTP'dir; `AndroidManifest.xml` içindeki `network_security_config.xml` şifresiz http'ye izin verir.

## Sunucu API eşleşmesi

| İşlem | İstek | Nerede kullanılıyor? |
|---|---|---|
| Bağlantı testi + pad listesi | `GET /api/state` | `SunucuIstegi.durumGetir` |
| Pad çaldır | `POST /api/pads/{id}/trigger` (`{"velocity":1.0}`) | `SunucuIstegi.padTetikle` |
| Müzik listesi | `GET /api/library` | `SunucuIstegi.kitaplikGetir` |
| Müzik yükle | `POST /api/library/upload` (multipart, alan adı `file`) | `SunucuIstegi.sesYukle` |
| Pada müzik ata | `PUT /api/pads/{id}` (`{"sample_id":"..."}`) | `SunucuIstegi.padaAta` |
| Canlı olaylar | `WS /ws?token=...` | `WebSocketDinleyici` |

JSON alan adları sunucudaki gibi kalır (`pad_id`, `sample_id`, `type`, `payload`); Kotlin tarafında
Türkçe değişkenlere eşlenir (ör. `json.optInt("pad_id")` → `pad.no`).
Pad numaraları sunucuda 0'dan başlar; ekranda `P01` = `pad_id 0` diye gösterilir.

## Hata yönetimi

| Durum | Ekranda görünen mesaj |
|---|---|
| Sunucu kapalı / yanlış IP / farklı ağ | "Sunucuya ulaşılamadı. IP, port ve aynı Wi-Fi ağında olduğunuzu kontrol edin." |
| Yanlış token (401) | Sunucunun mesajı: "Yetkisiz: geçerli PIN/token gerekli." |
| Dosya çok büyük (413) | "Dosya çok büyük. En fazla 20 MB yüklenebilir." |
| Yanlış dosya türü (422) | Sunucunun mesajı: "Desteklenmeyen dosya uzantısı: ..." |
| WebSocket bağlantısı kopar | "Bağlantı koptu. Bilgisayardaki uygulamayı ve Wi-Fi'yi kontrol edip tekrar bağlanın." |
| Alanlardan biri boş | "Lütfen IP, port ve token alanlarını doldurun." |
| Dosya okunamazsa | "Dosya okunamadı. Başka bir dosya seçin." |

Tüm ağ istekleri arka plan thread'inde (`Dispatchers.IO` veya OkHttp'nin kendi thread'i) çalışır; ana thread bloklanmaz.
WebSocket ekrandan çıkınca değil, yeni bağlantı kurulunca veya uygulama kapanınca serbest kalır; uygulama açıkken
bağlantı koparsa ekranda uyarı çıkar.

## GitHub commit planı

Proje 3 commit halinde, 3 güne yayılarak yüklenir; her commit tek başına derlenir:

| Gün | İçerik | Commit mesajı |
|---|---|---|
| 1 | İlk aşama: proje kurulumu, bağlantı ekranı, QR ile bağlantı | `Commit 1: İlk aşama – proje kurulumu, bağlantı ekranı ve QR` |
| 2 | Projenin devamı: pad ekranı + WebSocket | `Commit 2: Projenin devamı – pad ekranı ve canlı pad olayları` |
| 3 | Projenin devamı: müzik yükleme, pada atama, üst menü, README | `Commit 3: Projenin devamı – müzik yükleme, pada atama, üst menü ve README` |

Commit ederken `local.properties` ve `build/` klasörleri eklenmez (`.gitignore` bunları dışlar).

## 🎤 Sunumda nasıl anlatırım (yaklaşık 1 dakika)

> Bu uygulama, bilgisayarda çalışan El Hareketli Launchpad'in telefon kumandası. Üç temel işi var:
> bağlanmak, müzik yüklemek ve padleri çalmak. Uygulama tek Activity'den oluşuyor ve ekranlar
> Jetpack Compose ile çiziliyor; ekran geçişleri basit bir `when(ekran)` ifadesiyle yapılıyor.
> Tüm durum tek bir ViewModel'de, `mutableStateOf` değişkenlerinde tutuluyor. Bilgisayardaki Python
> sunucusuyla iletişim OkHttp ile kuruluyor: REST isteklerinde token'ı `Authorization: Bearer`
> başlığına koyuyoruz, canlı olaylar için `/ws` adresine WebSocket bağlantısı açıyoruz.
> Bağlantı ekranında IP, port ve PIN girilebiliyor ya da QR okutuluyor; QR'ı CameraX ile açılan
> kamera önizlemesinden ML Kit barkod tarayıcı okuyor ve `launchpad://` adresinden IP, port ve
> token bilgilerini ayıklıyoruz. Pad ekranında 4'e 4'lük bir ızgara var; bir pada dokununca
> `POST /api/pads/{id}/trigger` gönderiliyor. WebSocket'ten `pad_triggered` olayı gelince o pad
> kısa süre beyaz parlıyor; böylece bilgisayarda el ile çalınan padler telefonda da görünüyor.
> Müzik ekranında telefondan seçilen dosya `multipart/form-data` olarak `/api/library/upload`
> adresine yükleniyor. Bir müziğe dokunup pad seçince `PUT /api/pads/{id}` ile `sample_id`
> atanıyor ve padın üzerinde müziğin adı görünüyor. Bağlantı koparsa ekranda kırmızı uyarı çıkıyor.

## 🧪 Test listesi

1. Bilgisayarda `LaunchpadAR.exe` (veya `python main.py`) çalıştır; terminaldeki IP, port ve PIN'i not al.
2. Telefon aynı Wi-Fi'de: uygulamada bilgileri gir → **Bağlan** → yeşil "Bağlandı! Mod: ..., pad sayısı: 16" mesajı ve Pad ekranı gelir.
3. Emülatörde IP alanına `10.0.2.2` yaz → bağlanır.
4. Yanlış token gir → kırmızı "Yetkisiz: geçerli PIN/token gerekli." mesajı çıkar.
5. Bilgisayarı kapat, **Bağlan**'a bas → "Sunucuya ulaşılamadı..." mesajı çıkar.
6. Bağlıyken bilgisayardaki uygulamayı kapat → Pad ekranında "Bağlantı koptu..." uyarısı çıkar.
7. Pad ekranında bir pada dokun → bilgisayarda ses çalar, telefonda pad kısa süre beyaz parlar.
8. Bilgisayarda el hareketiyle (veya masaüstü arayüzünden) bir pad çal → telefonda aynı pad beyaz parlar.
9. **Müzik** → **Müzik Ekle** → mp3/wav/ogg dosyası seç → "Yüklendi: <ad>" yazar ve müzik listede görünür.
10. Listede müziğe dokun → "Hangi pad?" → ör. P03 seç → Pad ekranında P03'ün üzerinde müziğin adı görünür.
11. 20 MB'tan büyük bir dosya seç → "Dosya çok büyük. En fazla 20 MB yüklenebilir." mesajı çıkar.
12. **Bağlantı** → **QR Tara** → kamera izni → bilgisayardaki QR'ı okut → alanlar dolar ve otomatik bağlanır.
13. Uygulamayı kapatıp aç → son başarılı IP, port ve token alanlara geri gelir.

Birim testi: `./gradlew testDebugUnitTest` (QR çözümleyici: sunucu biçimi, kısa biçim, geçersiz içerikler).

## Sorun giderme

| Sorun | Çözüm |
|---|---|
| "Sunucuya ulaşılamadı" | Telefon ve bilgisayar aynı Wi-Fi'de mi? Bilgisayarın güvenlik duvarı 8000 portuna izin veriyor mu? IP doğru mu? Emülatörde `10.0.2.2` yaz. |
| 401 / "Yetkisiz" | PIN her açılışta değişir. Bilgisayarın terminalindeki güncel PIN'i gir veya yeni QR'ı okut. |
| QR okunmuyor | Kamerayı sabit tut, QR'ın tamamı kare içinde olsun; ışık yeterli olsun. "Bu QR kod Launchpad kodu değil" yazarsa yanlış QR okutulmuş demektir. |
| MP3 yüklenmiyor | Sunucuda MP3 için ffmpeg kurulu olmalı (WAV ve OGG her zaman çalışır). |
| Müzik listede görünmüyor | **Yenile** butonuna bas veya Müzik ekranına tekrar geç. |
| "Bağlantı koptu" uyarısı | Bilgisayardaki uygulama kapanmış veya Wi-Fi kopmuş olabilir. Sorunu giderip Bağlantı ekranından tekrar bağlan. |

## Notlar

- QR kamera taraması bu makinede emülatörle uçtan uca denenemedi (emülatör kamerası test deseni gösteriyor).
  QR çözümleyici birim testlerle, kamera açılışı ise emülatörde önizleme açılarak doğrulandı.
- `AppState` 4x8 ızgara döndürürse pad ekranı 4 sütunlu ızgarada 32 padi kaydırarak gösterir.
- `hold` ve `loop` tipli padlerde de dokunma aynı tetikleme isteğini (`trigger`) gönderir.
