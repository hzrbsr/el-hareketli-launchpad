package com.example.launchpad

import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.common.InputImage

// Kamera karelerini ML Kit'e verip QR kod içeriğini arayan analizci.
class QrAnaliz(
    private val tarayici: BarcodeScanner,
    private val bulundu: (String) -> Boolean // true dönerse tarama durur
) : ImageAnalysis.Analyzer {

    // Aynı QR birden çok kez işlenmesin diye işlendi bilgisini tutar.
    @Volatile
    private var bitti = false

    // Her kamera karesinde çağrılır; kareyi ML Kit'e verir ve bulunca haberdar eder.
    // @ExperimentalGetImage: CameraX'in deneysel "resim" özelliğini kullandığımızı belirtir.
    @ExperimentalGetImage
    override fun analyze(resim: ImageProxy) {
        if (bitti) {
            resim.close()
            return
        }
        val girdi = InputImage.fromMediaImage(resim.image!!, resim.imageInfo.rotationDegrees)
        tarayici.process(girdi)
            .addOnSuccessListener { barkodlar ->
                val icerik = barkodlar.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                if (icerik != null && !bitti && bulundu(icerik)) bitti = true
            }
            .addOnCompleteListener { resim.close() }
    }
}
