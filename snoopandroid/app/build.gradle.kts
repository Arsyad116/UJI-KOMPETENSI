import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.isFile) {
        localPropertiesFile.inputStream().use { load(it) }
    }
}
val apiBaseUrl = providers.gradleProperty("SNOOPKICK_BASE_URL").orNull
    ?: providers.environmentVariable("SNOOPKICK_BASE_URL").orNull
    ?: localProperties.getProperty("SNOOPKICK_BASE_URL", "")
val escapedApiBaseUrl = apiBaseUrl
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")
val recaptchaSiteKey = providers.gradleProperty("SNOOPKICK_RECAPTCHA_SITE_KEY").orNull
    ?: providers.environmentVariable("SNOOPKICK_RECAPTCHA_SITE_KEY").orNull
    ?: localProperties.getProperty("SNOOPKICK_RECAPTCHA_SITE_KEY", "")
val escapedRecaptchaSiteKey = recaptchaSiteKey
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")

android {
    namespace = "com.example.snoopkick"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.snoopkick"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "API_BASE_URL", "\"$escapedApiBaseUrl\"")
        buildConfigField("String", "RECAPTCHA_SITE_KEY", "\"$escapedRecaptchaSiteKey\"")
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
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        buildConfig = true
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    
    // Navigation
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.7")
    
    // Glide for image loading
    implementation("com.github.bumptech.glide:glide:4.16.0")
    
    // CardView & RecyclerView
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    
    // GridLayout
    implementation("androidx.gridlayout:gridlayout:1.0.0")
    
    // Splash Screen API
    implementation("androidx.core:core-splashscreen:1.0.1")
    
    // ViewPager2
    implementation("androidx.viewpager2:viewpager2:1.0.0")
    
    // Retrofit for API calls
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    
    // ViewModel & LiveData
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    
    // DataStore (SharedPreferences replacement)
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    
    // Midtrans Payment SDK
    implementation("com.midtrans:uikit:2.0.0-SANDBOX") {
        exclude(group = "com.android.tools", module = "desugar_jdk_libs")
    }
    
    // Google Sign-In with Credential Manager (modern approach)
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    // Google reCAPTCHA Enterprise
    implementation("com.google.android.recaptcha:recaptcha:18.8.0")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}