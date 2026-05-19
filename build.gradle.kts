// Khai báo các plugin dùng chung cho toàn project
plugins {
    // Plugin Android Application (apply = false vì chỉ áp dụng ở module app)
    alias(libs.plugins.android.application) apply false
    // Plugin Kotlin Android
    alias(libs.plugins.kotlin.android) apply false
    // Plugin Kotlin Compose Compiler
    alias(libs.plugins.kotlin.compose) apply false
    // Plugin KSP cho Room annotation processor
    alias(libs.plugins.ksp) apply false
}
