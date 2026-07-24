package uz.kmax.pixora.data.di.app

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.yandex.mobile.ads.common.MobileAds as YandexMobileAds
import dagger.hilt.android.HiltAndroidApp

import uz.kmax.pixora.data.ads.AppOpenAdsManager
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {

    @Inject lateinit var appOpenAdsManager: AppOpenAdsManager

    override fun onCreate() {
        super.onCreate()
        
        // Initialize Ads early for App Open Ads
        MobileAds.initialize(this) {}
        YandexMobileAds.initialize(this) {}

        appOpenAdsManager.fetchAd()
    }
}