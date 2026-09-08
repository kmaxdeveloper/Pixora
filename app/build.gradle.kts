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

    val admobAppId = project.findProperty("pixora.admob.app_id") as? String ?: "ca-app-pub-4664801446868642~2685323418"
    val admobInterstitialId = project.findProperty("pixora.admob.interstitial_id") as? String ?: "ca-app-pub-4664801446868642/6505605653"
    val admobRewardedId = project.findProperty("pixora.admob.rewarded_id") as? String ?: "ca-app-pub-4664801446868642/2726142745"
    val admobBannerId = project.findProperty("pixora.admob.banner_id") as? String ?: "ca-app-pub-4664801446868642/6949775434"
    val admobAppOpenId = project.findProperty("pixora.admob.app_open_id") as? String ?: "ca-app-pub-4664801446868642/4935970745"
    val yandexAdUnit = project.findProperty("pixora.yandex.ad_unit") as? String ?: "R-M-19500279-2"
    val yandexRewardedId = project.findProperty("pixora.yandex.rewarded_id") as? String ?: "R-M-19500279-3"
    val yandexAppOpenId = project.findProperty("pixora.yandex.app_open_id") as? String ?: "R-M-19500279-4"
    val googleWebClientId = project.findProperty("pixora.google.web_client_id") as? String ?: "566663210842-lt32p4r1mf5615v1v77gqboueukp48l0.apps.googleusercontent.com"

    defaultConfig {
        applicationId = "uz.kmax.pixora"
        minSdk = 24
        targetSdk = 36
        versionCode = 5
        versionName = "1.3.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        manifestPlaceholders["admobAppId"] = admobAppId
        buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"$admobInterstitialId\"")
        buildConfigField("String", "ADMOB_REWARDED_ID", "\"$admobRewardedId\"")
        buildConfigField("String", "ADMOB_BANNER_ID", "\"$admobBannerId\"")
        buildConfigField("String", "ADMOB_APP_OPEN_ID", "\"$admobAppOpenId\"")
        buildConfigField("String", "YANDEX_AD_UNIT", "\"$yandexAdUnit\"")
        buildConfigField("String", "YANDEX_REWARDED_ID", "\"$yandexRewardedId\"")
        buildConfigField("String", "YANDEX_APP_OPEN_ID", "\"$yandexAppOpenId\"")
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$googleWebClientId\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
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
        buildConfig = true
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
    testImplementation("io.mockk:mockk:1.13.10")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation("io.mockk:mockk-android:1.13.10")
    // Base Librarys
    implementation("com.github.kmaxdeveloper:baselibrary:1.7.1")
    // Konfetti layout
    implementation("nl.dionsegijn:konfetti-xml:2.0.5")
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

    implementation("com.android.billingclient:billing:9.1.0")
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    implementation("com.google.android.play:app-update-ktx:2.1.0")
    implementation("androidx.lifecycle:lifecycle-process:2.8.7")
    implementation("com.facebook.shimmer:shimmer:0.5.0")

    // Ads mediation
    implementation("com.google.ads.mediation:facebook:6.21.0.0") // Meta Ads SDK
    implementation("com.unity3d.ads:unity-ads:4.16.2") // Unity Ads
    implementation("com.google.ads.mediation:unity:4.16.4.0")
    implementation("com.ironsource.sdk:mediationsdk:8.1.0") // ironSource
    implementation("com.google.ads.mediation:ironsource:8.1.0.0") // Adapter IronSource

    implementation ("com.airbnb.android:lottie:3.4.0")
}