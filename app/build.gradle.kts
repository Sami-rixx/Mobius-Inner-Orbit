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
        versionCode = 3
        versionName = "0.1.0-m1"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    lint {
        // M0/M1 lint findings remain visible but never prevent APK delivery.
        abortOnError = false
    }
}

// JVM-only checks of geometry/runtime bookkeeping, not Android or device acceptance.
dependencies {
    testImplementation("junit:junit:4.13.2")
}
