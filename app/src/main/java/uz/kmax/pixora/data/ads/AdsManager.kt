package uz.kmax.pixora.data.ads

import android.app.Activity
import com.google.android.gms.ads.AdView
import uz.kmax.pixora.data.manager.SharedPref
import javax.inject.Inject

class AdsManager @Inject constructor(
    private val admobManager: AdmobManager,
    val yandexManager: YandexAdsManager,
    private val sharedPref: SharedPref
) {
    private var statusYandexAds : Boolean = false
    private var statusAdmobAds : Boolean = false
    private var onAdDismissListener: (() -> Unit)? = null
    private var onAdClickListener: (() -> Unit)? = null
    private var onRewardedAdsDismissListener: ((reward: Int) -> Unit)? = null

    /** Interface */
    fun setOnAdDismissListener(listener: () -> Unit) {
        onAdDismissListener = listener
    }

    fun setOnAdClickListener(listener: () -> Unit) {
        onAdClickListener = listener
    }

    fun setOnRewardedAdsDismissListener(listener: (reward: Int) -> Unit){
        onRewardedAdsDismissListener = listener
    }

    fun init(onAdLoadListener: ((type : String) -> Unit)? = null){
        admobManager.initialize()
        yandexManager.initYandexAds()
        admobManager.setOnAdLoadListener {
            statusAdmobAds = it
            if (it){
                onAdLoadListener?.invoke("Admob Ads is loaded !")
            }
        }

        yandexManager.setOnYandexAdLoadListener {
            statusYandexAds = it
            if (it){
                onAdLoadListener?.invoke("Yandex Ads is loaded !")
            }
        }

        optionalFunc()
    }

    private fun optionalFunc(){
        yandexManager.setOnYandexAdDismissListener {
            onAdDismissListener?.invoke()
        }

        yandexManager.setOnYandexAdClickListener {
            onAdClickListener?.invoke()
        }

        admobManager.setOnAdClickListener {
            onAdClickListener?.invoke()
        }

        admobManager.setOnAdDismissListener {
            onAdDismissListener?.invoke()
        }
    }

    private var lastAdShowTime: Long = 0L
    private val DAILY_AD_LIMIT = 25

    fun showAds(activity: Activity, onResultShowAds: ((boolean: Boolean) -> Unit)? = null) {
        if (sharedPref.getNoAdsStatus()) {
            onResultShowAds?.invoke(false)
            return
        }

        // Kunlik limitni tekshirish
        if (sharedPref.getAdCountToday() >= DAILY_AD_LIMIT) {
            onResultShowAds?.invoke(false)
            return
        }

        val currentTime = System.currentTimeMillis()
        
        // 1. Interstitial cooldown (60 soniya)
        if (currentTime - lastAdShowTime < 60_000L) {
            onResultShowAds?.invoke(false)
            return
        }

        // 2. App Open reklamasidan keyingi cooldown (2 daqiqa)
        // Bu foydalanuvchi ilovaga kirishi bilan App Open ko'rib, 
        // darrov keyin yana Interstitial ko'rmasligi uchun.
        val lastAppOpenTime = sharedPref.getLastAppOpenAdShowTime()
        if (currentTime - lastAppOpenTime < 120_000L) {
            onResultShowAds?.invoke(false)
            return
        }

        if (admobManager.admobIsReady()) {
            admobManager.showInterstitialAd(activity) { success ->
                if (success) {
                    lastAdShowTime = System.currentTimeMillis()
                    sharedPref.incrementAdCountToday()
                }
                onResultShowAds?.invoke(success)
            }
        } else if (yandexManager.yandexIsReady()) {
            yandexManager.showYandexAds(activity) { success ->
                if (success) {
                    lastAdShowTime = System.currentTimeMillis()
                    sharedPref.incrementAdCountToday()
                }
                onResultShowAds?.invoke(success)
            }
        } else {
            onResultShowAds?.invoke(false)
        }
    }

    fun loadBanners(adView: AdView){
        if (sharedPref.getNoAdsStatus()) {
            adView.visibility = android.view.View.GONE
            return
        }
        admobManager.loadBannerAd(adView)
    }

    fun initRewardedAds(){
        admobManager.initRewarded()
        yandexManager.loadRewardedAds()

        admobManager.setOnRewardedAdsListener {
            when(it) {
                1->{
                    onRewardedAdsDismissListener?.invoke(3)
                }
                else -> {}
            }
        }

        yandexManager.setOnYandexRewardedAdDismissListener { rewardAmount ->
            onRewardedAdsDismissListener?.invoke(rewardAmount)
        }
    }

    fun showRewardedAds(activity: Activity, onResultShowAds: ((reward: Int, adsStatus: Boolean) -> Unit)? = null){
        if (admobManager.admobRewardedAdsIsReady()) {
            admobManager.showRewardedAds(activity) { reward, status ->
                onResultShowAds?.invoke(reward, status)
            }
        } else if (yandexManager.yandexRewardedIsReady()) {
            yandexManager.showYandexRewardedAds(activity) { reward, status ->
                onResultShowAds?.invoke(reward, status)
            }
        } else {
            onResultShowAds?.invoke(0, false)
        }
    }

    fun admobRewardedAdsReady(): Boolean{
        return admobManager.admobRewardedAdsIsReady() || yandexManager.yandexRewardedIsReady()
    }
}