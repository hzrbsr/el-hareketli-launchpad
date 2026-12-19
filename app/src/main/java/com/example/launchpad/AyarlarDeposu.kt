package com.example.launchpad

import android.content.Context

// IP, port ve token bilgilerini telefonun hafızasına (SharedPreferences) kaydeder ve okur.
class AyarlarDeposu(context: Context) {

    // Uygulamanın özel ayar dosyası; sadece bu uygulama okuyabilir.
    private val ayarlar = context.getSharedPreferences("launchpad_ayarlar", Context.MODE_PRIVATE)

    // Bağlantı bilgilerini kaydeder.
    fun kaydet(ip: String, port: String, token: String) {
        ayarlar.edit()
            .putString("ip", ip.trim())
            .putString("port", port.trim())
            .putString("token", token.trim())
            .apply()
    }

    // Kayıtlı IP'yi döndürür; hiç kayıt yoksa boş metin döner.
    fun ipOku(): String = ayarlar.getString("ip", "") ?: ""

    // Kayıtlı portu döndürür; hiç kayıt yoksa 8000 döner.
    fun portOku(): String = ayarlar.getString("port", "8000") ?: "8000"

    // Kayıtlı token'ı döndürür; hiç kayıt yoksa boş metin döner.
    fun tokenOku(): String = ayarlar.getString("token", "") ?: ""
}
