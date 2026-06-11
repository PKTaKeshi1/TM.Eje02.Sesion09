// ============================================================
//  build.gradle  (módulo :app)  –  Ejercicio 2: Firebase FCM Kotlin
// ============================================================
plugins {
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.ejemplo.eje02sesion09"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.ejemplo.eje02sesion09"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    // Usamos compilerOptions en lugar de kotlinOptions si es posible,
    // pero mantenemos la compatibilidad por ahora.
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)

    // Firebase BoM – gestiona versiones automáticamente
    implementation(platform(libs.firebase.bom))

    // Firebase Cloud Messaging (FCM)
    implementation(libs.firebase.messaging.ktx)

    // Firebase Analytics (requerido por FCM para targeting avanzado)
    implementation(libs.firebase.analytics.ktx)
}
