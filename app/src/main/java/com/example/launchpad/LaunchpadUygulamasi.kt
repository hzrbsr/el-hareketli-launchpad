package com.example.launchpad

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

// Uygulamanın kök ekranı: ViewModel'i alır, üst menüyü ve açık olan ekranı gösterir.
@Composable
fun LaunchpadUygulamasi(viewModel: AnaViewModel = viewModel()) {
    MaterialTheme {
        // Durum çubuğunun altına içerik girmesin diye systemBarsPadding kullanılır.
        Surface(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            Column(Modifier.fillMaxSize()) {
                // Üst menü Pad ve Müzik ekranlarında görünür; Bağlantı ve QR ekranlarında gizlenir.
                if (viewModel.ekran == "pad" || viewModel.ekran == "muzik") {
                    UstMenu(viewModel)
                }
                Box(Modifier.fillMaxSize()) {
                    // Ekran geçişleri basit bir when ile yapılır.
                    when (viewModel.ekran) {
                        "qr" -> QrTarayiciEkrani(viewModel)
                        "pad" -> PadEkrani(viewModel)
                        "muzik" -> MuzikEkrani(viewModel)
                        else -> BaglantiEkrani(viewModel)
                    }
                }
            }
        }
    }
}
