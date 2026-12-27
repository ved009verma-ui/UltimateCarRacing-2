plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.ultimate.carracing"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.ultimate.carracing"
        minSdk = 23
        targetSdk = 29
        versionCode = 1
        versionName = "1.0"
    }
}
