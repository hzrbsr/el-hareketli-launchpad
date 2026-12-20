package com.example.launchpad

// Pad ekranındaki bir kutunun bilgileri (sunucudaki PadState'in sadeleştirilmiş hali).
data class Pad(
    val no: Int,            // sunucudaki pad_id (0'dan başlar)
    val etiket: String,     // padın üstündeki kısa yazı
    val renk: String,       // "#RRGGBB"
    val sampleId: String?,  // atanmış müzik; null ise sentez nota
    val tip: String         // "one-shot", "loop" veya "hold"
)
