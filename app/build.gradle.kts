// Uygulama modülü: Android sürümleri, ekran özellikleri ve kütüphaneler.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.launchpad"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.launchpad"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    // Compose arayüzü (sürümler BOM ile birlikte uyumlu gelir)
    implementation(platform("androidx.compose:compose-bom:2026.02.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.12.4")

    // ViewModel + Compose state (mutableStateOf)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")

    // REST ve WebSocket için tek kütüphane
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // QR tarama: CameraX (kamera önizleme) + ML Kit (barkod okuma)
    implementation("androidx.camera:camera-core:1.5.3")
    implementation("androidx.camera:camera-camera2:1.5.3")
    implementation("androidx.camera:camera-lifecycle:1.5.3")
    implementation("androidx.camera:camera-view:1.5.3")
    implementation("com.google.mlkit:barcode-scanning:17.3.0")

    // Sadece QR çözümleyicinin birim testi için
    testImplementation("junit:junit:4.13.2")
}