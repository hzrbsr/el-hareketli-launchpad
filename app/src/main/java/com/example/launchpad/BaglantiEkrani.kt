package com.example.launchpad

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Bağlantı ekranı: IP, port ve token alanları + "Bağlan" butonu + sonuç mesajı.
@Composable
fun BaglantiEkrani(viewModel: AnaViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Launchpad Kumanda", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Bilgisayardaki Launchpad uygulamasına bağlan", fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))

        // Bilgisayarın Wi-Fi ağındaki IP adresi (terminalde yazar).
        BaglantiAlani("Bilgisayar IP adresi", viewModel.ip, "192.168.1.25") { viewModel.ip = it }
        Spacer(Modifier.height(12.dp))

        // Sunucunun portu (varsayılan 8000).
        BaglantiAlani("Port", viewModel.port, "8000", sayiMi = true) { viewModel.port = it }
        Spacer(Modifier.height(12.dp))

        // Bilgisayarın terminalinde/QR'ında yazan 6 haneli PIN.
        BaglantiAlani("Token (PIN)", viewModel.token, "Terminaldeki 6 haneli PIN") { viewModel.token = it }
        Spacer(Modifier.height(8.dp))

        Text("Emülatör kullanıyorsanız IP yerine 10.0.2.2 yazın.", fontSize = 12.sp, color = Color.Gray)
        Spacer(Modifier.height(20.dp))

        // Butona basınca ViewModel'deki baglan() fonksiyonu çalışır.
        Button(
            onClick = { viewModel.baglan() },
            enabled = !viewModel.yukleniyor,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(if (viewModel.yukleniyor) "Bağlanıyor..." else "Bağlan")
        }
        Spacer(Modifier.height(8.dp))

        // QR tarama ekranını açar; bilgiler QR'dan okununca otomatik doldurulur.
        OutlinedButton(
            onClick = { viewModel.ekranDegistir("qr") },
            enabled = !viewModel.yukleniyor,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("QR Tara")
        }
        Spacer(Modifier.height(12.dp))

        // Sonuç mesajı: başarılıysa yeşil, hatalıysa kırmızı.
        if (viewModel.mesaj.isNotEmpty()) {
            Text(
                text = viewModel.mesaj,
                color = if (viewModel.baglandi) Color(0xFF2E7D32) else Color(0xFFC62828),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// Tek bir giriş alanını (etiket + kutu) çizer; üç alanda aynı kodu tekrar yazmamak için.
@Composable
private fun BaglantiAlani(
    etiket: String,
    deger: String,
    ornek: String,
    sayiMi: Boolean = false,
    onDegisim: (String) -> Unit
) {
    OutlinedTextField(
        value = deger,
        onValueChange = onDegisim,
        label = { Text(etiket) },
        placeholder = { Text(ornek) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (sayiMi) KeyboardType.Number else KeyboardType.Uri),
        modifier = Modifier.fillMaxWidth()
    )
}
