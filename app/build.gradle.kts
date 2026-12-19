plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.widgethub.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.widgethub.app"
        minSdk = 26
        targetSdk = 34
        val bn = (project.findProperty("buildNumber") as String?)?.toIntOrNull() ?: 1
        versionCode = bn
        versionName = "build-$bn"
    }

    // fixed key so every build can be installed over the previous one (needed for updates)
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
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
