import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Alamat & kunci Supabase dibaca dari local.properties (file ini tidak ikut di-push ke GitHub)
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "com.example.najwan_2tif"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.najwan_2tif"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "SUPABASE_URL", "\"${localProperties.getProperty("supabase.url", "")}\"")
        buildConfigField("String", "SUPABASE_KEY", "\"${localProperties.getProperty("supabase.key", "")}\"")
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

    buildFeatures{
        viewBinding = true
        buildConfig = true
    }

}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    // Daftar & grid (RecyclerView) dan layar onboarding geser (ViewPager2)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.viewpager2)
    // Fitur scan nota timbangan (ML Kit)
    implementation(libs.mlkit.document.scanner)
    implementation(libs.mlkit.text.recognition)
    // Koneksi ke database Supabase (REST API) + menjalankan proses di background (coroutine)
    implementation(libs.okhttp)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}