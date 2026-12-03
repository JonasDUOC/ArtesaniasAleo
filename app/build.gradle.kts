import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp) //se agrego
}

// URL del backend. Cada integrante la define en SU local.properties (no se sube a Git):
//   api.url=http://192.168.1.20:8080/     <- IP del computador donde corre Spring Boot (celular físico)
// Si no está definida se usa 10.0.2.2, que desde el EMULADOR apunta al localhost del computador
val propiedadesLocales = Properties().apply {
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { load(it) }
}
val apiUrl: String = propiedadesLocales.getProperty("api.url") ?: "http://10.0.2.2:8080/"

android {
    namespace = "com.example.artesaniasaleo"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.artesaniasaleo"
        minSdk = 36
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Genera BuildConfig.API_URL para usarla desde Kotlin (RetrofitInstance)
        buildConfigField("String", "API_URL", "\"$apiUrl\"")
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
    buildFeatures {
        compose = true
        buildConfig = true // se agrego: habilita la clase BuildConfig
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
    implementation(libs.androidx.room.runtime) //Se agrego
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences) //Se agrego
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.navigation.compose) //Se agrego
    implementation(libs.androidx.lifecycle.viewmodel.compose) //Se agrego
    implementation(libs.androidx.compose.material3.window.size) //Se agrego
    // Lectura QR: CameraX muestra y entrega las imágenes de la cámara, ML Kit encuentra el código
    implementation(libs.androidx.camera.camera2) //Se agrego
    implementation(libs.androidx.camera.lifecycle) //Se agrego
    implementation(libs.androidx.camera.view) //Se agrego
    implementation(libs.mlkit.barcode.scanning) //Se agrego
    // Unidad 3 - API REST (Guía 14): Retrofit hace las peticiones HTTP y Gson convierte el JSON a data class
    implementation(libs.retrofit) //Se agrego
    implementation(libs.retrofit.converter.gson) //Se agrego
    implementation(libs.okhttp) //Se agrego
    implementation(libs.kotlinx.coroutines.android) //Se agrego
    // Unidad 3 - Pruebas unitarias (Guía 15): Kotest + MockK + corrutinas de prueba, sobre JUnit 5
    testImplementation(libs.kotest.runner.junit5) //Se agrego
    testImplementation(libs.kotest.assertions.core) //Se agrego
    testImplementation(libs.mockk) //Se agrego
    testImplementation(libs.junit.jupiter) //Se agrego
    testImplementation(libs.kotlinx.coroutines.test) //Se agrego
    testRuntimeOnly(libs.junit.platform.launcher) //Se agrego
}

// Obligatorio para JUnit 5 (Guía 15): las pruebas de src/test usan la plataforma JUnit, que es la que entiende Kotest
tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
