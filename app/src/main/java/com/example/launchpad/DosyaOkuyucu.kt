package com.example.launchpad

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

// Telefondan seçilen dosyanın adını ve içeriğini (bayt dizisi) okur.
object DosyaOkuyucu {

    // İçerik adresini (content://...) okur; dosya adını ve baytlarını döndürür.
    // Okuma başarısız olursa baytlar null olur (uygulama çökmez).
    fun oku(context: Context, uri: Uri): Pair<String, ByteArray?> {
        var ad = "ses"
        return try {
            val resolver = context.contentResolver
            // Dosyanın gerçek adını içerik sağlayıcıdan öğren (ör. "kick.wav").
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { imlec ->
                if (imlec.moveToFirst()) ad = imlec.getString(0) ?: ad
            }
            val baytlar = resolver.openInputStream(uri)?.use { it.readBytes() }
            ad to baytlar
        } catch (hata: Exception) {
            ad to null
        }
    }
}
