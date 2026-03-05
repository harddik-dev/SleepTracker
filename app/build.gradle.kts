// app/build.gradle.kts
plugins {
    alias(libs.plugins.android.application)   // 1. Android first
    alias(libs.plugins.kotlin.android)        // 2. Kotlin second  <-- THIS WAS MISSING
    alias(libs.plugins.kotlin.compose)        // 3. Compose compiler
    alias(libs.plugins.ksp)                   // 4. KSP (for Room)
    alias(libs.plugins.hilt)                  // 5. Hilt LAST — requires Android + Kotlin above
}

android {
    namespace  = "com.sleeptracker"
    compileSdk = 35   // plain integer — NOT the release{} block you had before

    defaultConfig {
        applicationId         = "com.sleeptracker"
        minSdk                = 26
        targetSdk             = 35
        versionCode           = 1
        versionName           = "1.0"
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    // ── From version catalog ───────────────────────────────────────────────────
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // ── Compose extras ────────────────────────────────────────────────────────
    implementation("androidx.compose.material:material")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.4")

    // ── Navigation ────────────────────────────────────────────────────────────
    implementation("androidx.navigation:navigation-compose:2.8.0")

    // ── Room ──────────────────────────────────────────────────────────────────
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // ── Hilt ──────────────────────────────────────────────────────────────────
    implementation("com.google.dagger:hilt-android:2.52")
    ksp("com.google.dagger:hilt-android-compiler:2.52")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // ── Google Fonts ──────────────────────────────────────────────────────────
    implementation("androidx.compose.ui:ui-text-google-fonts:1.7.1")

    // ── System UI ─────────────────────────────────────────────────────────────
    implementation("com.google.accompanist:accompanist-systemuicontroller:0.36.0")

    implementation(libs.androidx.compose.material.icons.extended)
}