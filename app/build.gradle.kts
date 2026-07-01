plugins {
    alias(libs.plugins.android.application)

    // Plugin Firebase
    id("com.google.gms.google-services")
}

android {
    namespace = "com.MrGhittu.fittrack"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.MrGhittu.fittrack"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Firebase BOM (gestisce versioni automaticamente)
    implementation(platform("com.google.firebase:firebase-bom:34.12.0"))

    // Firebase Authentication
    implementation("com.google.firebase:firebase-auth")

    // Firebase Firestore
    implementation("com.google.firebase:firebase-firestore")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Navigation Fragment
    implementation("androidx.navigation:navigation-fragment:2.9.7")

    // Navigation UI
    implementation("androidx.navigation:navigation-ui:2.9.7")

    // Background task con WorkManager
    implementation("androidx.work:work-runtime:2.9.1")

    // Login con account Google
    implementation("com.google.android.gms:play-services-auth:21.2.0")
}