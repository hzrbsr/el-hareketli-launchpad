package com.example.launchpad

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

// Müzik ekranının işlerini yapan yardımcı sınıf: listeyi yeniler, dosya yükler, pada atar.
// Durumu Compose'un okuyabileceği mutableStateOf değişkenlerinde tutar.
class MuzikYonetici(
    private val uygulama: Application,
    private val kapsam: CoroutineScope,
    private val baglanti: () -> Triple<String, String, String>,
    private val hataBildir: (String) -> Unit,
    private val degisti: () -> Unit // liste değişince ViewModel'e haber ver (pad adlarını güncellemek için)
) {
    // Yüklü müzikler, son yükleme mesajı ve yükleme sürüyor mu?
    var sesler by mutableStateOf(listOf<Ses>())
        private set
    var yuklemeMesaji by mutableStateOf("")
        private set
    var yukleniyorSes by mutableStateOf(false)
        private set

    // Yüklü müzik listesini sunucudan yeniden alır (GET /api/library).
    fun yenile() {
        kapsam.launch {
            val (ip, port, token) = baglanti()
            val cevap = withContext(Dispatchers.IO) { SunucuIstegi.kitaplikGetir(ip, port, token) }
            if (!cevap.basarili) return@launch
            sesler = JsonCozucu.sesler(cevap.govde)
            degisti()
        }
    }

    // Telefondan seçilen ses dosyasını okuyup sunucuya yükler; sonra listeyi yeniler.
    fun yukle(uri: Uri) {
        if (yukleniyorSes) return
        yukleniyorSes = true
        yuklemeMesaji = "Dosya okunuyor..."
        kapsam.launch {
            val (ip, port, token) = baglanti()
            val (ad, baytlar) = withContext(Dispatchers.IO) { DosyaOkuyucu.oku(uygulama, uri) }
            if (baytlar == null) {
                yukleniyorSes = false
                yuklemeMesaji = "Dosya okunamadı. Başka bir dosya seçin."
                return@launch
            }
            yuklemeMesaji = "Yükleniyor: $ad"
            val cevap = withContext(Dispatchers.IO) { SunucuIstegi.sesYukle(ip, port, token, ad, baytlar) }
            yukleniyorSes = false
            if (cevap.basarili) {
                yuklemeMesaji = "Yüklendi: " + JSONObject(cevap.govde).optString("name", ad)
                yenile()
            } else {
                yuklemeMesaji = cevap.mesaj
            }
        }
    }

    // Seçilen müziği verilen pada atar; başarılı olursa sunucunun döndürdüğü pad JSON'unu verir.
    fun ata(padNo: Int, sesId: String, basarili: (JSONObject) -> Unit) {
        kapsam.launch {
            val (ip, port, token) = baglanti()
            val cevap = withContext(Dispatchers.IO) { SunucuIstegi.padaAta(ip, port, token, padNo, sesId) }
            if (!cevap.basarili) {
                hataBildir(cevap.mesaj)
                return@launch
            }
            val padJson = JSONObject(cevap.govde).optJSONObject("pad")
            if (padJson != null) basarili(padJson)
        }
    }
}
