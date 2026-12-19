package com.example.launchpad

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Uygulamanın tek ViewModel'i: bağlantı bilgilerini ve açık ekranı tutar.
class AnaViewModel(uygulama: Application) : AndroidViewModel(uygulama) {

    // Açık olan ekran: "baglanti" veya "qr".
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

    // Kayıtlı ayarları okumak ve yazmak için depo.
    private val depo = AyarlarDeposu(uygulama)

    // ViewModel oluşunca daha önce kaydedilmiş bilgileri alanlara yazar.
    init {
        ip = depo.ipOku()
        port = depo.portOku()
        token = depo.tokenOku()
    }

    // Üst menüden veya butonlardan ekran değiştirir.
    fun ekranDegistir(yeni: String) {
        ekran = yeni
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
            if (cevap.basarili) depo.kaydet(ip, port, token)
        }
    }
}
