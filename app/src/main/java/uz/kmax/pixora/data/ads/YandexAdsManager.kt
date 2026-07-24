package uz.kmax.pixora.data.ads

import android.app.Activity
import android.content.Context
import com.yandex.mobile.ads.banner.BannerAdEventListener
import com.yandex.mobile.ads.banner.BannerAdSize
import com.yandex.mobile.ads.banner.BannerAdView
import com.yandex.mobile.ads.common.AdError
import com.yandex.mobile.ads.common.AdRequest
import com.yandex.mobile.ads.common.AdRequestConfiguration
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import com.yandex.mobile.ads.common.MobileAds
import com.yandex.mobile.ads.interstitial.InterstitialAd
import com.yandex.mobile.ads.interstitial.InterstitialAdEventListener
import com.yandex.mobile.ads.interstitial.InterstitialAdLoadListener
import com.yandex.mobile.ads.interstitial.InterstitialAdLoader
import com.yandex.mobile.ads.rewarded.Reward
import com.yandex.mobile.ads.rewarded.RewardedAd
import com.yandex.mobile.ads.rewarded.RewardedAdEventListener
import com.yandex.mobile.ads.rewarded.RewardedAdLoadListener
import com.yandex.mobile.ads.rewarded.RewardedAdLoader
import uz.kmax.pixora.BuildConfig

class YandexAdsManager(private var context: Context) {
    private var interstitialAd: InterstitialAd? = null
    private var interstitialAdsLoader : InterstitialAdLoader? = null
    private var rewardedAd: RewardedAd? = null
    private var rewardedAdLoader: RewardedAdLoader? = null

    private var adUnit = BuildConfig.YANDEX_AD_UNIT
    private var rewardedAdUnit = BuildConfig.YANDEX_REWARDED_ID
    private var nativeAdUnit = BuildConfig.YANDEX_AD_UNIT // Banner sifatida ishlatamiz

    private var lastAdShowTime: Long = 0
    private val adShowInterval: Long = 20000
    private var onYandexAdLoadListener: ((Boolean) -> Unit)? = null
    private var onYandexAdDismissListener: (() -> Unit)? = null
    private var onYandexAdClickListener: (() -> Unit)? = null

    private var onYandexRewardedAdLoadListener: ((Boolean) -> Unit)? = null
    private var onYandexRewardedAdDismissListener: ((reward: Int) -> Unit)? = null

    fun setOnYandexAdLoadListener(listener: (Boolean) -> Unit) {
        onYandexAdLoadListener = listener
    }

    fun setOnYandexAdDismissListener(listener: () -> Unit) {
        onYandexAdDismissListener = listener
    }

    fun setOnYandexAdClickListener(listener: () -> Unit) {
        onYandexAdClickListener = listener
    }

    fun setOnYandexRewardedAdLoadListener(listener: (Boolean) -> Unit) {
        onYandexRewardedAdLoadListener = listener
    }

    fun setOnYandexRewardedAdDismissListener(listener: (reward: Int) -> Unit) {
        onYandexRewardedAdDismissListener = listener
    }

    fun initYandexAds(){
        MobileAds.initialize(context){
            interstitialAdsLoader = InterstitialAdLoader(context).apply {
                setAdLoadListener(object : InterstitialAdLoadListener{
                    override fun onAdFailedToLoad(error: AdRequestError) {
                        onYandexAdLoadListener?.invoke(false)
                    }

                    override fun onAdLoaded(ads: InterstitialAd) {
                        interstitialAd = ads
                        onYandexAdLoadListener?.invoke(true)
                        adsCallsBack()
                    }

                })
            }

            rewardedAdLoader = RewardedAdLoader(context).apply {
                setAdLoadListener(object : RewardedAdLoadListener {
                    override fun onAdLoaded(rewarded: RewardedAd) {
                        rewardedAd = rewarded
                        onYandexRewardedAdLoadListener?.invoke(true)
                        rewardedAdsCallsBack()
                    }

                    override fun onAdFailedToLoad(error: AdRequestError) {
                        onYandexRewardedAdLoadListener?.invoke(false)
                    }
                })
            }

            loadInterstitialAds()
            loadRewardedAds()
        }
    }

    private fun loadInterstitialAds() {
        val adRequestConfiguration = AdRequestConfiguration.Builder(adUnit).build()
        interstitialAdsLoader?.loadAd(adRequestConfiguration)
    }

    fun loadRewardedAds() {
        val adRequestConfiguration = AdRequestConfiguration.Builder(rewardedAdUnit).build()
        rewardedAdLoader?.loadAd(adRequestConfiguration)
    }

    fun loadBanner(bannerAdView: BannerAdView) {
        bannerAdView.setAdUnitId(nativeAdUnit)
        // Sticky o'rniga aniq o'lcham beramiz (balandligi 50dp standart banner uchun)
        bannerAdView.setAdSize(BannerAdSize.fixedSize(context, 320, 50))
        val adRequest = com.yandex.mobile.ads.common.AdRequest.Builder().build()
        bannerAdView.setBannerAdEventListener(object : BannerAdEventListener {
            override fun onAdLoaded() {
                bannerAdView.visibility = android.view.View.VISIBLE
            }
            override fun onAdFailedToLoad(error: AdRequestError) {
                bannerAdView.visibility = android.view.View.GONE
            }
            override fun onAdClicked() {}
            override fun onLeftApplication() {}
            override fun onReturnedToApplication() {}
            override fun onImpression(data: ImpressionData?) {}
        })
        bannerAdView.loadAd(adRequest)
    }

    fun adsCallsBack(onResultShowAds: ((boolean: Boolean) -> Unit)? = null){
        interstitialAd?.apply {
            setAdEventListener(object : InterstitialAdEventListener{
                override fun onAdClicked() {
                    onYandexAdClickListener?.invoke()
                }
                override fun onAdDismissed() {
                    destroyInterstitialAd()
                    onYandexAdDismissListener?.invoke()
                    lastAdShowTime = System.currentTimeMillis()
                    loadInterstitialAds()
                    onResultShowAds?.invoke(true)
                }

                override fun onAdFailedToShow(adError: AdError) {
                    destroyInterstitialAd()
                    loadInterstitialAds()
                    onResultShowAds?.invoke(false)
                }
                override fun onAdImpression(impressionData: ImpressionData?) {}
                override fun onAdShown() {}

            })
        }
    }

    private var onRewardedResultCallback: ((Int, Boolean) -> Unit)? = null
    private var earnedRewardYandex = 0

    private fun rewardedAdsCallsBack() {
        rewardedAd?.apply {
            setAdEventListener(object : RewardedAdEventListener {
                override fun onAdShown() {}
                override fun onAdFailedToShow(error: AdError) {
                    destroyRewardedAd()
                    loadRewardedAds()
                    onRewardedResultCallback?.invoke(0, false)
                    onRewardedResultCallback = null
                }
                override fun onAdDismissed() {
                    destroyRewardedAd()
                    loadRewardedAds()
                    onRewardedResultCallback?.invoke(earnedRewardYandex, earnedRewardYandex > 0)
                    onRewardedResultCallback = null
                    earnedRewardYandex = 0
                }
                override fun onAdClicked() {}
                override fun onAdImpression(data: ImpressionData?) {}
                override fun onRewarded(reward: Reward) {
                    earnedRewardYandex = reward.amount
                    onYandexRewardedAdDismissListener?.invoke(reward.amount)
                }
            })
        }
    }

    fun showYandexAds(activity: Activity, onResultShowAds: ((boolean:Boolean) -> Unit)? = null){
        if (interstitialAd != null){
            adsCallsBack(onResultShowAds)
            interstitialAd?.show(activity)
        } else {
            onResultShowAds?.invoke(false)
        }
    }

    fun showYandexRewardedAds(activity: Activity, onResultShowAds: ((reward: Int, status: Boolean) -> Unit)? = null) {
        if (rewardedAd != null) {
            onRewardedResultCallback = onResultShowAds
            earnedRewardYandex = 0
            rewardedAd?.show(activity)
        } else {
            onResultShowAds?.invoke(0, false)
        }
    }

    fun yandexIsReady() : Boolean{
        val currentTime = System.currentTimeMillis()
        return interstitialAd != null && (currentTime - lastAdShowTime) >= adShowInterval
    }

    fun yandexRewardedIsReady(): Boolean {
        return rewardedAd != null
    }

    fun destroy(){
        interstitialAdsLoader?.setAdLoadListener(null)
        interstitialAdsLoader = null
        rewardedAdLoader?.setAdLoadListener(null)
        rewardedAdLoader = null

        destroyInterstitialAd()
        destroyRewardedAd()
    }

    private fun destroyInterstitialAd() {
        interstitialAd?.setAdEventListener(null)
        interstitialAd = null
    }

    private fun destroyRewardedAd() {
        rewardedAd?.setAdEventListener(null)
        rewardedAd = null
    }

}