package com.example.launchpad

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

// Sunucunun canlı olay akışını (ws://<ip>:<port>/ws?token=...) dinleyen basit istemci.
object WebSocketDinleyici {

    // WebSocket bağlantısı uzun süre açık kalsın diye okuma zaman aşımı yok.
    private val istemci = OkHttpClient.Builder().readTimeout(0, TimeUnit.MILLISECONDS).build()
    // @Volatile: soket ana thread'de yazılır, OkHttp thread'lerinde okunur; değişiklik hemen görülsün.
    @Volatile
    private var soket: WebSocket? = null

    // Bağlantıyı başlatır. Açılınca acilmaCagrisi, her mesajda olayCagrisi(tur, payload),
    // kopunca kopmaCagrisi() çağrılır. Eski bağlantı varsa önce kapatılır.
    fun baslat(
        ip: String,
        port: String,
        token: String,
        acilmaCagrisi: () -> Unit,
        olayCagrisi: (String, JSONObject) -> Unit,
        kopmaCagrisi: () -> Unit
    ) {
        kapat()
        val adres = "ws://${ip.trim().removePrefix("http://")}:${port.trim()}/ws?token=${token.trim()}"
        val istek = Request.Builder().url(adres).build()
        soket = istemci.newWebSocket(istek, object : WebSocketListener() {
            // Bağlantı kuruldu.
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (webSocket !== soket) return
                acilmaCagrisi()
            }

            // Sunucudan metin mesajı geldi: JSON zarfını açıp iki parçayı geri ver.
            override fun onMessage(webSocket: WebSocket, text: String) {
                if (webSocket !== soket) return
                try {
                    val json = JSONObject(text)
                    olayCagrisi(json.optString("type"), json.optJSONObject("payload") ?: JSONObject())
                } catch (hata: Exception) {
                    // Bozuk mesajı yok say.
                }
            }

            // Bağlantı beklenmedik şekilde koptu (ör. sunucu kapandı, ağ gitti).
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                // Eski (kapatılmış) bir bağlantıdan gelen haber yeni bağlantıyı etkilemesin.
                if (webSocket !== soket) return
                kopmaCagrisi()
            }

            // Sunucu bağlantıyı kapattı (1000 = bizim kapatmamız, 1001 = sunucu kapanıyor).
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (webSocket !== soket || code == 1000) return
                kopmaCagrisi()
            }
        })
    }

    // Açık WebSocket bağlantısını kapatır.
    fun kapat() {
        soket?.close(1000, "kapat")
        soket = null
    }
}
