plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.soldering_game"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.soldering_game"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// Gra korzysta wyłącznie z Android SDK (Canvas + własny silnik ekranów),
// więc nie potrzebuje żadnych bibliotek zewnętrznych poza JUnit do testów logiki.
dependencies {
    testImplementation(libs.junit)
}
