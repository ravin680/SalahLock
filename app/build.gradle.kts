plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.salahlock"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.salahlock"
        minSdk = 27
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Prayer time calculation (offline)
    implementation("com.batoulapps.adhan:adhan:1.2.1")
}
