package com.example.launchpad

import java.net.URLDecoder

// QR koddan çıkarılan bağlantı bilgileri.
data class QrSonuc(val ip: String, val port: String, val token: String)

// launchpad://... biçimindeki QR içeriğini IP, port ve token olarak çözer.
object QrOkuyucu {

    // Sunucunun ürettiği iki QR biçimini de destekler:
    //  1) launchpad://pair?url=http%3A%2F%2F192.168.1.25%3A8000&token=482913
    //  2) launchpad://192.168.1.25:8000?token=482913
    // Tanınmayan içerikte null döner.
    fun coz(icerik: String): QrSonuc? {
        val metin = icerik.trim()
        if (!metin.startsWith("launchpad://", ignoreCase = true)) return null
        val govde = metin.substring("launchpad://".length)
        val soru = govde.indexOf('?')
        val yol = if (soru >= 0) govde.substring(0, soru) else govde
        val sorgu = if (soru >= 0) govde.substring(soru + 1) else ""

        // "url=...&token=..." parçalarını oku (değerler URL-encoded olabilir).
        var url = ""
        var token = ""
        for (parca in sorgu.split('&')) {
            val esit = parca.indexOf('=')
            if (esit <= 0) continue
            val anahtar = parca.substring(0, esit)
            val deger = URLDecoder.decode(parca.substring(esit + 1), "UTF-8")
            if (anahtar == "url") url = deger
            if (anahtar == "token") token = deger
        }
        if (token.isBlank()) return null

        // Biçim 1: url içindeki "http://ip:port" adresini kullan. Biçim 2: yolun kendisi "ip:port"tur.
        val ipPort = if (url.isNotBlank()) {
            url.trim().removePrefix("http://").removePrefix("https://").trimEnd('/')
        } else {
            yol
        }
        val ikiNokta = ipPort.lastIndexOf(':')
        if (ikiNokta <= 0 || ikiNokta == ipPort.length - 1) return null
        val ip = ipPort.substring(0, ikiNokta)
        val port = ipPort.substring(ikiNokta + 1)
        if (port.any { !it.isDigit() }) return null
        return QrSonuc(ip, port, token)
    }
}
