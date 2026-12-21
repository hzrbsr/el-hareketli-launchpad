package com.example.launchpad

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Üst menü: Bağlantı / Pad / Müzik ekranları arasında geçiş yapmayı sağlar.
@Composable
fun UstMenu(viewModel: AnaViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MenuSekmesi("Bağlantı", viewModel.ekran == "baglanti") { viewModel.ekranDegistir("baglanti") }
        MenuSekmesi("Pad", viewModel.ekran == "pad") { viewModel.ekranDegistir("pad") }
        MenuSekmesi("Müzik", viewModel.ekran == "muzik") { viewModel.ekranDegistir("muzik") }
    }
}

// Tek bir menü düğmesini çizer; seçili ekranın düğmesi dolu, diğerleri çerçeveli görünür.
@Composable
private fun RowScope.MenuSekmesi(baslik: String, secili: Boolean, tikla: () -> Unit) {
    if (secili) {
        Button(onClick = tikla, modifier = Modifier.weight(1f)) { Text(baslik) }
    } else {
        OutlinedButton(onClick = tikla, modifier = Modifier.weight(1f)) { Text(baslik) }
    }
}
