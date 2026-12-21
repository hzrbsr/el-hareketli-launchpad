package com.example.launchpad

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

// Sunucudan gelen basit cevap: başarılı mı, kullanıcıya gösterilecek mesaj ne, ham gövde ne?
data class Cevap(val basarili: Boolean, val mesaj: String, val govde: String = "")

// Bilgisayardaki Python sunucusuna tüm REST isteklerini atan tek sınıf.
// ÖNEMLİ: Buradaki fonksiyonlar ağ bekler; mutlaka arka plan thread'inde çağrılmalıdır.
object SunucuIstegi {

    // Tüm isteklerde kullanılan tek OkHttp istemcisi; 8 saniye bağlantı zaman aşımı var.
    private val istemci = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    private val jsonTuru = "application/json; charset=utf-8".toMediaType()

    // "192.168.1.25" + "8000" + "/api/state" -> "http://192.168.1.25:8000/api/state"
    // Kullanıcı adresin başına http:// yazsa bile doğru adres üretilir.
    fun adresYap(ip: String, port: String, yol: String): String {
        val temizIp = ip.trim().removePrefix("http://").removePrefix("https://").trimEnd('/')
        return "http://$temizIp:${port.trim()}$yol"
    }

    // GET /api/state: bağlantıyı dener ve pad listesini getirir.
    fun durumGetir(ip: String, port: String, token: String): Cevap {
        val cevap = gonder(istekKurucu(ip, port, token, "/api/state").get())
        if (!cevap.basarili) return cevap
        return cevap.copy(mesaj = durumMesaji(cevap.govde))
    }

    // POST /api/pads/{id}/trigger: pad sesini çaldırır.
    fun padTetikle(ip: String, port: String, token: String, padId: Int): Cevap {
        val govde = """{"velocity":1.0}""".toRequestBody(jsonTuru)
        return gonder(istekKurucu(ip, port, token, "/api/pads/$padId/trigger").post(govde))
    }

    // GET /api/library: yüklü seslerin listesini getirir.
    fun kitaplikGetir(ip: String, port: String, token: String): Cevap {
        return gonder(istekKurucu(ip, port, token, "/api/library").get())
    }

    // PUT /api/pads/{id}: padın sesini değiştirir ({"sample_id": "..."}).
    fun padaAta(ip: String, port: String, token: String, padId: Int, sampleId: String): Cevap {
        val govde = JSONObject().put("sample_id", sampleId).toString().toRequestBody(jsonTuru)
        return gonder(istekKurucu(ip, port, token, "/api/pads/$padId").put(govde))
    }

    // POST /api/library/upload: seçilen ses dosyasını multipart ("file" alanı) olarak yükler.
    fun sesYukle(ip: String, port: String, token: String, dosyaAdi: String, baytlar: ByteArray): Cevap {
        val govde = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", dosyaAdi, baytlar.toRequestBody("application/octet-stream".toMediaType()))
            .build()
        return gonder(istekKurucu(ip, port, token, "/api/library/upload").post(govde))
    }

    // Token başlığını ekleyen ortak istek kurucusu.
    private fun istekKurucu(ip: String, port: String, token: String, yol: String): Request.Builder {
        return Request.Builder()
            .url(adresYap(ip, port, yol))
            .header("Authorization", "Bearer ${token.trim()}")
    }

    // İsteği çalıştırır; HTTP hatasını veya ağ hatasını Türkçe mesaja çevirir.
    private fun gonder(kurucu: Request.Builder): Cevap {
        return try {
            istemci.newCall(kurucu.build()).execute().use { yanit ->
                val govde = yanit.body?.string().orEmpty()
                if (yanit.isSuccessful) Cevap(true, "", govde) else Cevap(false, hataMesaji(yanit.code, govde))
            }
        } catch (hata: Exception) {
            Cevap(false, "Sunucuya ulaşılamadı. IP, port ve aynı Wi-Fi ağında olduğunuzu kontrol edin.")
        }
    }

    // Sunucunun hata gövdesindeki "detail" alanını okur; yoksa koda göre Türkçe mesaj verir.
    private fun hataMesaji(kod: Int, govde: String): String {
        val sunucuMesaji = try { JSONObject(govde).optString("detail", "") } catch (hata: Exception) { "" }
        // Pydantic doğrulama hatalarında detail bir dizidir; onu göstermek yerine kendi mesajımızı yazarız.
        if (sunucuMesaji.isNotBlank() && !sunucuMesaji.startsWith("[")) return sunucuMesaji
        return when (kod) {
            401 -> "Token hatalı (401). Bilgisayardaki güncel PIN'i kontrol edin."
            404 -> "Adres bulunamadı (404). Port numarasını kontrol edin."
            413 -> "Dosya çok büyük. En fazla 20 MB yüklenebilir."
            else -> "Sunucu hata verdi (kod $kod)."
        }
    }

    // Başarılı /api/state yanıtından kısa bir özet üretir: mod ve pad sayısı.
    private fun durumMesaji(govde: String): String {
        return try {
            val json = JSONObject(govde)
            "Bağlandı! Mod: ${json.optString("mode", "?")}, pad sayısı: ${json.optJSONArray("pads")?.length() ?: 0}"
        } catch (hata: Exception) {
            "Bağlandı!"
        }
    }
}
