plugins {
    id("com.android.application")
}

android {
    namespace = "com.mobappdev.coffeeshopapp"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.mobappdev.coffeeshopapp"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
}
