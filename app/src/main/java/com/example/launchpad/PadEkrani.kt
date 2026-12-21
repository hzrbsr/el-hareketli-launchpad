package com.example.launchpad

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Pad ekranı: 4 sütunlu pad ızgarası. Dokununca pad çalar, çalan pad kısa süre parlar.
@Composable
fun PadEkrani(viewModel: AnaViewModel) {
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        // Bağlantı koptuysa veya bir istek hata verdiyse kırmızı uyarı göster.
        if (viewModel.uyari.isNotEmpty()) {
            Text(viewModel.uyari, color = Color(0xFFC62828), fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
        }
        Text("Padler — dokununca çalar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(Modifier.height(8.dp))
        if (viewModel.padler.isEmpty()) {
            Text("Henüz pad bilgisi yok. Bağlantı ekranından tekrar bağlanın.")
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(viewModel.padler, key = { it.no }) { pad ->
                    PadKutusu(pad, pad.no == viewModel.parlayanPad) { viewModel.padaDokun(pad.no) }
                }
            }
        }
    }
}

// Tek bir pad kutusunu çizer: numara, etiket ve atanmış müzik adı.
@Composable
private fun PadKutusu(pad: Pad, parlak: Boolean, tikla: () -> Unit) {
    val renk = renkCoz(pad.renk)
    val arkaPlan = if (parlak) Color.White else renk
    val yaziRengi = if (parlak) renk else Color.White
    // Surface(onClick = ...): dokunulabilen renkli kutu (Material bileşeni, tıklamayı kendisi yönetir).
    Surface(
        onClick = tikla,
        shape = RoundedCornerShape(12.dp),
        color = arkaPlan,
        modifier = Modifier.aspectRatio(1f)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("P%02d".format(pad.no + 1), fontSize = 10.sp, color = yaziRengi.copy(alpha = 0.85f))
            Text(pad.etiket, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = yaziRengi, maxLines = 1)
            // Pada müzik atanmışsa etiketin altında müziğin adı görünür.
            if (pad.sesAdi.isNotEmpty()) {
                Text(pad.sesAdi, fontSize = 10.sp, color = yaziRengi.copy(alpha = 0.9f), maxLines = 1)
            }
        }
    }
}

// "#RRGGBB" biçimindeki metni Compose rengine çevirir; hatalıysa gri döner.
fun renkCoz(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (hata: Exception) {
        Color(0xFF607D8B)
    }
}
