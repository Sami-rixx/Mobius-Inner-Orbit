plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.mobiusmuse.innerorbit"
    compileSdk = 35
    buildToolsVersion = "35.0.0"

    defaultConfig {
        applicationId = "com.mobiusmuse.innerorbit"
        minSdk = 26
        targetSdk = 33
        versionCode = 7
        versionName = "0.3.0-m3-layout"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    lint {
        // Prototype lint findings remain visible but never prevent APK delivery.
        abortOnError = false
    }
}

// JVM-only gesture, geometry, runtime and DataStore checks, not device acceptance.
dependencies {
    // M2 position persistence, per approved architecture; no content storage yet.
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    testImplementation("junit:junit:4.13.2")
}
