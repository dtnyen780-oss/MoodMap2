// Áp dụng các plugin cho module app
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    // Kích hoạt KSP để Room tự sinh code DAO
    alias(libs.plugins.ksp)
}

android {
    // Namespace khớp với package của project
    namespace = "com.example.moodmap"
    // Phiên bản Android SDK compile
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.moodmap"
        // API tối thiểu hỗ trợ
        minSdk = 26
        // SDK target mới nhất
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Thiết lập JVM toolchain thống nhất cho Kotlin và Java
    kotlin {
        jvmToolchain(17)
    }

    buildFeatures {
        // Kích hoạt Jetpack Compose
        compose = true
    }
}

dependencies {
    // Core KTX
    implementation(libs.androidx.core.ktx)
    // Lifecycle Runtime
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // ViewModel tích hợp Compose
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // Activity Compose
    implementation(libs.androidx.activity.compose)

    // Compose BOM (quản lý version đồng bộ)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    // Material Design 3
    implementation(libs.androidx.material3)
    // Bộ icon mở rộng Material
    implementation(libs.androidx.material.icons.extended)

    // Navigation Compose
    implementation(libs.androidx.navigation.compose)

    // Room Database Runtime
    implementation(libs.androidx.room.runtime)
    // Room KTX (Coroutine support)
    implementation(libs.androidx.room.ktx)
    // Room Compiler (KSP sinh code tự động)
    ksp(libs.androidx.room.compiler)

    // DataStore Preferences (lưu session đăng nhập)
    implementation(libs.androidx.datastore.preferences)

    // Retrofit HTTP Client
    implementation(libs.retrofit)
    // Gson Converter (parse JSON từ API)
    implementation(libs.retrofit.gson.converter)

    // Coil load ảnh trong Compose
    implementation(libs.coil.compose)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
