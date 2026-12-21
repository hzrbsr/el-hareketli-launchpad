package com.example.launchpad

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Müzik ekranı: telefondan ses yükleme, yüklü müzik listesi ve müziğe dokununca pad seçme.
@Composable
fun MuzikEkrani(viewModel: AnaViewModel) {
    // "Hangi pad?" penceresinde seçilmeyi bekleyen müzik.
    var secilenSes by remember { mutableStateOf<Ses?>(null) }

    // Telefonun dosya seçicisini açar; mp3, wav ve ogg dosyaları seçilebilir.
    val dosyaSecici = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.muzik.yukle(uri)
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { dosyaSecici.launch(arrayOf("audio/mpeg", "audio/wav", "audio/x-wav", "audio/ogg")) },
                enabled = !viewModel.muzik.yukleniyorSes
            ) { Text("Müzik Ekle") }
            OutlinedButton(onClick = { viewModel.muzik.yenile() }, enabled = !viewModel.muzik.yukleniyorSes) { Text("Yenile") }
        }
        Spacer(Modifier.height(8.dp))

        // Yükleme durumu: "Yükleniyor...", "Yüklendi: ..." veya hata mesajı.
        if (viewModel.muzik.yuklemeMesaji.isNotEmpty()) {
            Text(viewModel.muzik.yuklemeMesaji, color = Color(0xFF1565C0), fontWeight = FontWeight.Medium)
        }
        // Bağlantı kopması veya pad atama hatası burada da görünsün.
        if (viewModel.uyari.isNotEmpty()) {
            Text(viewModel.uyari, color = Color(0xFFC62828), fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(8.dp))

        if (viewModel.muzik.sesler.isEmpty()) {
            Text("Henüz yüklü müzik yok. 'Müzik Ekle' ile telefondan bir ses dosyası seçin.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                items(viewModel.muzik.sesler, key = { it.id }) { ses ->
                    // Bir müziğe dokununca pad seçme penceresi açılır.
                    Card(modifier = Modifier.fillMaxWidth().clickable { secilenSes = ses }) {
                        Column(Modifier.padding(12.dp)) {
                            Text(ses.ad, fontWeight = FontWeight.Bold)
                            Text(
                                "Süre: %.1f sn · %.1f KB · Bir pada atamak için dokunun".format(ses.sure, ses.boyut / 1024.0),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Bir müziğe dokunulduysa "Hangi pad?" penceresini göster.
    val secili = secilenSes
    if (secili != null) {
        PadSecmePenceresi(
            ses = secili,
            padNolar = viewModel.padler.map { it.no },
            onSec = { no -> viewModel.seseAta(no, secili.id); secilenSes = null },
            onKapat = { secilenSes = null }
        )
    }
}

// "Hangi pad?" penceresi: pada atamak için P01..P16 düğmelerini gösterir.
@Composable
private fun PadSecmePenceresi(ses: Ses, padNolar: List<Int>, onSec: (Int) -> Unit, onKapat: () -> Unit) {
    AlertDialog(
        onDismissRequest = onKapat,
        title = { Text("Hangi pad?") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("'${ses.ad}' müziği için bir pad seçin:", fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                // Pad numaralarını 4'lü satırlar halinde göster (düğmeler satırı eşit paylaşır).
                for (satir in padNolar.chunked(4)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        for (no in satir) {
                            OutlinedButton(
                                onClick = { onSec(no) },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("P%02d".format(no + 1), fontSize = 12.sp) }
                        }
                        // Son satır 4'ten az pad içeriyorsa kalan boşlukları doldur.
                        for (i in satir.size until 4) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onKapat) { Text("Vazgeç") } }
    )
}
