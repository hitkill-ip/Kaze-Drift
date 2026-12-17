plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.exemplo.carro3d"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.exemplo.carro3d"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        // SOMENTE 64 BITS (sem armeabi-v7a / x86)
        ndk {
            abiFilters += listOf("arm64-v8a", "x86_64")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // assina com a chave debug para o APK release ser instalável
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
