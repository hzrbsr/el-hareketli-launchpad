package com.example.launchpad

import org.json.JSONObject

// Sunucudan gelen JSON metinlerini uygulamanın sade veri sınıflarına çevirir.
object JsonCozucu {

    // GET /api/state (veya WebSocket "state") gövdesinden pad listesini üretir.
    fun padler(govde: String, sesler: List<Ses>): List<Pad> {
        val padler = mutableListOf<Pad>()
        val dizi = JSONObject(govde).optJSONArray("pads") ?: return padler
        for (i in 0 until dizi.length()) {
            val pad = dizi.optJSONObject(i) ?: continue
            padler.add(padCoz(pad, sesler))
        }
        return padler
    }

    // Tek bir PadState JSON nesnesini Pad nesnesine çevirir; atanmış sesin adını da bulur.
    fun padCoz(pad: JSONObject, sesler: List<Ses>): Pad {
        val sampleId = if (pad.isNull("sample_id")) null else pad.optString("sample_id")
        return Pad(
            no = pad.optInt("id", 0),
            etiket = pad.optString("label", "P"),
            renk = pad.optString("color", "#607D8B"),
            sampleId = sampleId,
            tip = pad.optString("trigger_type", "one-shot"),
            sesAdi = sesler.firstOrNull { it.id == sampleId }?.ad ?: ""
        )
    }

    // GET /api/library gövdesinden ses listesini üretir.
    fun sesler(govde: String): List<Ses> {
        val liste = mutableListOf<Ses>()
        val dizi = JSONObject(govde).optJSONArray("samples") ?: return liste
        for (i in 0 until dizi.length()) {
            val ses = dizi.optJSONObject(i) ?: continue
            liste.add(Ses(
                id = ses.optString("id", ""),
                ad = ses.optString("name", "Ses"),
                sure = ses.optDouble("duration", 0.0),
                boyut = ses.optLong("size_bytes", 0)
            ))
        }
        return liste
    }
}
