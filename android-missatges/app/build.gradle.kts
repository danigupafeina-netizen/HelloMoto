plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.hellomoto.missatges"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.hellomoto.missatges"
        minSdk = 26
        targetSdk = 34
        versionCode = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
        versionName = "1.0." + (System.getenv("GITHUB_RUN_NUMBER") ?: "0")
    }

    // La mateixa clau que l'app de trucades
    signingConfigs {
        create("hellomoto") {
            storeFile = file("../../android/llamada.keystore")
            storePassword = "hellomoto"
            keyAlias = "llamada"
            keyPassword = "hellomoto"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("hellomoto")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    androidResources {
        noCompress += listOf("mp3", "mp4", "m4a", "jpg", "jpeg", "png", "webp", "ogg", "wav")
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

dependencies {
    implementation("org.eclipse.paho:org.eclipse.paho.client.mqttv3:1.2.5")
}
