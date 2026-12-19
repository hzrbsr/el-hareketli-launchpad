// Proje seviyesindeki eklentiler; sürümler burada bir kez yazılır, app modülü kullanır.
// Not: AGP 9 Kotlin desteğini kendi içinde getirir; ayrıca kotlin.android eklentisi eklenmez.
plugins {
    id("com.android.application") version "9.4.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
}
