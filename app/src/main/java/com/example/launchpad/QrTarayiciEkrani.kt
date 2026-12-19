package com.example.launchpad

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.BarcodeScanner

// QR tarama ekranı: kamera önizlemesini gösterir, QR okununca bağlantı bilgilerini doldurur.
@Composable
fun QrTarayiciEkrani(viewModel: AnaViewModel) {
    val context = LocalContext.current
    val yasamDongusu = LocalLifecycleOwner.current
    var izinVar by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var hata by remember { mutableStateOf("") }
    var kameraSaglayici by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var tarayici by remember { mutableStateOf<BarcodeScanner?>(null) }

    // Kamera izni yoksa kullanıcıdan iste.
    val izinIste = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { verildi -> izinVar = verildi }
    LaunchedEffect(Unit) {
        if (!izinVar) izinIste.launch(Manifest.permission.CAMERA)
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text("QR Tara", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Bilgisayardaki Launchpad penceresindeki QR kodu kameraya tutun.", fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        if (hata.isNotEmpty()) {
            Text(hata, color = Color(0xFFC62828), fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
        }
        if (izinVar) {
            // AndroidView: Compose içinde normal bir Android görünümü (kamera önizlemesi) gösterir.
            AndroidView(
                modifier = Modifier.fillMaxWidth().weight(1f),
                factory = { ctx ->
                    val onizlemeGorunumu = PreviewView(ctx)
                    val saglayiciGelecek = ProcessCameraProvider.getInstance(ctx)
                    saglayiciGelecek.addListener({
                        val saglayici = saglayiciGelecek.get()
                        kameraSaglayici = saglayici
                        val onizleme = Preview.Builder().build().apply { surfaceProvider = onizlemeGorunumu.surfaceProvider }
                        val analiz = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                        val qrTarayici = BarcodeScanning.getClient()
                        tarayici = qrTarayici
                        analiz.setAnalyzer(ContextCompat.getMainExecutor(ctx), QrAnaliz(qrTarayici) { icerik ->
                            val sonuc = QrOkuyucu.coz(icerik)
                            if (sonuc != null) {
                                viewModel.qrIleBaglan(sonuc)
                                true
                            } else {
                                hata = "Bu QR kod Launchpad kodu değil. Bilgisayardaki QR'ı okutun."
                                false
                            }
                        })
                        try {
                            saglayici.unbindAll()
                            saglayici.bindToLifecycle(yasamDongusu, CameraSelector.DEFAULT_BACK_CAMERA, onizleme, analiz)
                        } catch (e: Exception) {
                            hata = "Kamera açılamadı: ${e.message}"
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    onizlemeGorunumu
                },
                // Ekrandan çıkınca kamerayı bırak (kamera başka uygulamalara kapalı kalmasın).
                onRelease = {
                    kameraSaglayici?.unbindAll()
                    tarayici?.close()
                }
            )
        } else {
            Text("QR taramak için kamera izni gerekli. İzin penceresinde 'İzin ver' seçin.", modifier = Modifier.padding(16.dp))
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { viewModel.ekranDegistir("baglanti") }, modifier = Modifier.fillMaxWidth()) {
            Text("Vazgeç ve geri dön")
        }
    }
}
