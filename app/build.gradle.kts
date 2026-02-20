plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.gms.google.services)
    //id("kotlin-kapt")
    id("com.google.devtools.ksp")
    id("dagger.hilt.android.plugin")
}

android {
    namespace = "uz.kmax.pixora"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "uz.kmax.pixora"
        minSdk = 24
        targetSdk = 36
        versionCode = 3
        versionName = "1.1.0"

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
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.firebase.database)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.messaging)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.firebase.auth)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    // Base Librarys
    implementation("com.github.kmaxdeveloper:baselibrary:1.7.1")
    // Konfetti layout
    implementation("nl.dionsegijn:konfetti-xml:2.0.5")
    implementation("nl.dionsegijn:konfetti-xml:2.0.3")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    // Dagger Hilt
    implementation("com.google.dagger:hilt-android:2.51.1")
    ksp("com.google.dagger:hilt-compiler:2.51.1")
    // Yandex Ads
    implementation("com.yandex.android:mobileads:7.12.3")
    // Google Ads
    implementation("com.google.android.gms:play-services-ads:23.6.0")
    implementation("com.google.android.play:review-ktx:2.0.2")
    implementation (libs.play.services.auth)

    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("com.android.billingclient:billing:6.1.0")

    // Ads mediation
    implementation("com.google.ads.mediation:facebook:6.21.0.0") // Meta Ads SDK
    implementation("com.unity3d.ads:unity-ads:4.16.2") // Unity Ads
    implementation("com.google.ads.mediation:unity:4.16.4.0")
    implementation("com.ironsource.sdk:mediationsdk:8.1.0") // ironSource
    implementation("com.google.ads.mediation:ironsource:8.1.0.0") // Adapter IronSource

    implementation ("com.airbnb.android:lottie:3.4.0")
}