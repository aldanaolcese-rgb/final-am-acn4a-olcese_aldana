plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "ar.edu.davinci.demo2026"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ar.edu.davinci.demo2026"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)

    // Firebase: administra versiones compatibles
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))

    // Firebase Firestore: base de datos
    implementation("com.google.firebase:firebase-firestore")

    // Autenticación de usuarios
    implementation("com.google.firebase:firebase-auth")

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation("com.github.bumptech.glide:glide:4.16.0")

    // Retrofit: consumo de API REST
    implementation("com.squareup.retrofit2:retrofit:2.11.0")

    // Conversión de respuestas JSON a objetos Java
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
}