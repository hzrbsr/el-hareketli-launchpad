package com.example.launchpad

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

// Uygulamanın tek ViewModel'i: bağlantıyı, açık ekranı ve padleri tutar.
// Müzik işleri MuzikYonetici'ye, ağ istekleri SunucuIstegi'ne devredilir.
class AnaViewModel(uygulama: Application) : AndroidViewModel(uygulama) {

    // Açık olan ekran: "baglanti", "qr", "pad" veya "muzik".
    var ekran by mutableStateOf("baglanti")
        private set

    // Bağlantı ekranındaki giriş alanları.
    var ip by mutableStateOf("")
    var port by mutableStateOf("8000")
    var token by mutableStateOf("")

    // Bağlantı ekranındaki durum: mesaj, başarı durumu, istek sürüyor mu?
    var mesaj by mutableStateOf("")
        private set
    var baglandi by mutableStateOf(false)
        private set
    var yukleniyor by mutableStateOf(false)
        private set

    // Pad ekranının verileri: pad listesi ve az önce çalınan pad (kısa süre parlar).
    var padler by mutableStateOf(listOf<Pad>())
        private set
    var parlayanPad by mutableStateOf(-1)
        private set

    // Bağlantı kopunca veya bir istek hata verince ekranda gösterilen kırmızı uyarı.
    var uyari by mutableStateOf("")
        private set

    // Kayıtlı ayarları okumak ve yazmak için depo.
    private val depo = AyarlarDeposu(uygulama)

    // Müzik ekranının işlerini yapan yardımcı: liste, yükleme ve pad atama burada tutulur.
    val muzik = MuzikYonetici(
        uygulama, viewModelScope,
        baglanti = { Triple(ip, port, token) },
        hataBildir = { uyari = it },
        degisti = { padAdlariniGuncelle() }
    )

    // ViewModel oluşunca daha önce kaydedilmiş bilgileri alanlara yazar.
    init {
        ip = depo.ipOku()
        port = depo.portOku()
        token = depo.tokenOku()
    }

    // Üst menüden veya butonlardan ekran değiştirir; müzik ekranına geçince listeyi yeniler.
    fun ekranDegistir(yeni: String) {
        ekran = yeni
        if (yeni == "muzik") muzik.yenile()
    }

    // QR koddan okunan bilgileri alanlara yazar ve hemen bağlanmayı dener.
    fun qrIleBaglan(sonuc: QrSonuc) {
        ip = sonuc.ip
        port = sonuc.port
        token = sonuc.token
        ekran = "baglanti"
        baglan()
    }

    // Alanlardaki bilgilerle bilgisayara bağlanır (GET /api/state).
    fun baglan() {
        if (yukleniyor) return
        if (ip.isBlank() || port.isBlank() || token.isBlank()) {
            baglandi = false
            mesaj = "Lütfen IP, port ve token alanlarını doldurun."
            return
        }
        yukleniyor = true
        mesaj = "Bağlanıyor..."
        // Ağ isteği ana thread'de yapılmaz; IO thread'de çalışır, sonuç ana thread'de yazılır.
        viewModelScope.launch {
            val cevap = withContext(Dispatchers.IO) { SunucuIstegi.durumGetir(ip, port, token) }
            yukleniyor = false
            baglandi = cevap.basarili
            mesaj = cevap.mesaj
            if (cevap.basarili) {
                depo.kaydet(ip, port, token)
                padler = JsonCozucu.padler(cevap.govde, muzik.sesler)
                uyari = ""
                canliDinle()
                ekran = "pad"
                muzik.yenile()
            }
        }
    }

    // WebSocket'i başlatır: açılınca bağlı say, koparsa kırmızı uyarı göster.
    private fun canliDinle() {
        WebSocketDinleyici.baslat(
            ip, port, token,
            acilmaCagrisi = { viewModelScope.launch { uyari = "" } },
            olayCagrisi = { tur, payload -> olayGeldi(tur, payload) },
            kopmaCagrisi = {
                viewModelScope.launch {
                    uyari = "Bağlantı koptu. Bilgisayardaki uygulamayı ve Wi-Fi'yi kontrol edip tekrar bağlanın."
                }
            }
        )
    }

    // Sunucudan gelen canlı olayı işler (pad çalındı, pad güncellendi, tam durum).
    private fun olayGeldi(tur: String, payload: JSONObject) {
        viewModelScope.launch {
            when (tur) {
                "pad_triggered" -> padParlat(payload.optInt("pad_id", -1))
                "pad_updated" -> payload.optJSONObject("pad")?.let { padDegistir(JsonCozucu.padCoz(it, muzik.sesler)) }
                "state" -> padler = JsonCozucu.padler(payload.toString(), muzik.sesler)
            }
        }
    }

    // Listedeki bir padi yenisiyle değiştirir (numara aynı olanı bulur).
    private fun padDegistir(yeni: Pad) {
        padler = padler.map { if (it.no == yeni.no) yeni else it }
    }

    // Müzik listesi değişince padlerin altındaki müzik adlarını günceller.
    private fun padAdlariniGuncelle() {
        padler = padler.map { pad ->
            pad.copy(sesAdi = muzik.sesler.firstOrNull { it.id == pad.sampleId }?.ad ?: "")
        }
    }

    // Bir padi kısa süre (350 ms) parlatır; süre bitince eski rengine döner.
    private fun padParlat(no: Int) {
        if (no < 0) return
        parlayanPad = no
        viewModelScope.launch {
            delay(350)
            if (parlayanPad == no) parlayanPad = -1
        }
    }

    // Telefondan bir pada dokunulunca sunucuya tetikleme isteği gönderir.
    fun padaDokun(no: Int) {
        viewModelScope.launch {
            val cevap = withContext(Dispatchers.IO) { SunucuIstegi.padTetikle(ip, port, token, no) }
            if (cevap.basarili) padParlat(no) else uyari = cevap.mesaj
        }
    }

    // Seçilen müziği verilen pada atar; pad ekranındaki etiket ve müzik adı güncellenir.
    fun seseAta(padNo: Int, sesId: String) {
        muzik.ata(padNo, sesId) { padJson -> padDegistir(JsonCozucu.padCoz(padJson, muzik.sesler)) }
    }
}
