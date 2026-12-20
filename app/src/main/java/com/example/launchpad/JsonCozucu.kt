package com.example.launchpad

import org.json.JSONObject

// Sunucudan gelen JSON metinlerini uygulamanın sade veri sınıflarına çevirir.
object JsonCozucu {

    // GET /api/state (veya WebSocket "state") gövdesinden pad listesini üretir.
    fun padler(govde: String): List<Pad> {
        val padler = mutableListOf<Pad>()
        val dizi = JSONObject(govde).optJSONArray("pads") ?: return padler
        for (i in 0 until dizi.length()) {
            val pad = dizi.optJSONObject(i) ?: continue
            padler.add(padCoz(pad))
        }
        return padler
    }

    // Tek bir PadState JSON nesnesini Pad nesnesine çevirir.
    fun padCoz(pad: JSONObject): Pad {
        val sampleId = if (pad.isNull("sample_id")) null else pad.optString("sample_id")
        return Pad(
            no = pad.optInt("id", 0),
            etiket = pad.optString("label", "P"),
            renk = pad.optString("color", "#607D8B"),
            sampleId = sampleId,
            tip = pad.optString("trigger_type", "one-shot")
        )
    }
}
