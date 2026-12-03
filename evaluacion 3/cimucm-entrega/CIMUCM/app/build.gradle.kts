plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Llave de firma del APK release (ver README: "Cómo generar el APK firmado")
val archivoKeystore = rootProject.file("keystore/cimucm-release.jks")

android {
    namespace = "com.example.cimucm"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.cimucm"
        minSdk = 34
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            if (archivoKeystore.exists()) {
                storeFile = archivoKeystore
                storePassword = "cimucm2026"
                keyAlias = "cimucm"
                keyPassword = "cimucm2026"
            }
        }
    }

    buildTypes {
        release {
            // Si existe el .jks, el APK release sale firmado (app-release.apk).
            // Si no existe, Gradle genera app-release-unsigned.apk: revisa el nombre del archivo.
            if (archivoKeystore.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.navigation:navigation-compose:2.8.0")
    implementation("androidx.compose.material:material-icons-extended")

    // ViewModel + corrutinas
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Retrofit: consumo de microservicios propios y API externa (Crossref)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    // OkHttp 4 explícito: Retrofit 2.11 trae OkHttp 3, que no tiene MediaType/toResponseBody usados en las pruebas
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Pruebas unitarias
    testImplementation(libs.junit)
    testImplementation("io.mockk:mockk:1.13.13")
    // Byte Buddy más nuevo para que MockK funcione sin avisos con Java 25
    testImplementation("net.bytebuddy:byte-buddy:1.18.4")
    testImplementation("net.bytebuddy:byte-buddy-agent:1.18.4")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    // Intents: permite simular (sin abrir apps externas) el correo y el compartir durante las pruebas de interfaz
    androidTestImplementation("androidx.test.espresso:espresso-intents:3.6.1")
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
