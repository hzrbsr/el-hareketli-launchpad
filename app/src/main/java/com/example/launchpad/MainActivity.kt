package com.example.launchpad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

// Uygulamanın tek Activity'si; tüm ekranlar Compose ile burada başlar.
class MainActivity : ComponentActivity() {

    // Activity ilk açıldığında Compose arayüzünü başlatır.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LaunchpadUygulamasi()
        }
    }
}
