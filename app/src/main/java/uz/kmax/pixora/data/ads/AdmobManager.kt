package uz.kmax.pixora.data.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import uz.kmax.pixora.BuildConfig

class AdmobManager(private var context: Context) {
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var adRequest: AdRequest = AdRequest.Builder().build()
    private var isAdLoading: Boolean = false
    private var isRewardedAdLoading = false
    private var lastAdShowTime: Long = 0
    private val adShowInterval: Long = 30000
    private val AD_UNIT_ID = BuildConfig.ADMOB_INTERSTITIAL_ID
    private val AD_UNIT_ID_REWARDED = BuildConfig.ADMOB_REWARDED_ID

    private var onAdDismissListener: (() -> Unit)? = null
    private var onAdClickListener: (() -> Unit)? = null
    private var onAdLoadListener: ((Boolean) -> Unit)? = null
    private var onRewardedListener: ((type : Int)->Unit)? = null

    fun initialize() {
        MobileAds.initialize(context) {}
        loadInterstitialAd()
    }

    fun initRewarded(){
        loadRewardedAds()
    }

    fun setOnAdDismissListener(listener: () -> Unit) {
        onAdDismissListener = listener
    }

    fun setOnAdClickListener(listener: () -> Unit) {
        onAdClickListener = listener
    }

    fun setOnAdLoadListener(listener: (Boolean) -> Unit) {
        onAdLoadListener = listener
    }

    fun setOnRewardedAdsListener(listener: (reward: Int)-> Unit){
        onRewardedListener = listener
    }

    private fun loadRewardedAds(){
        if (isRewardedAdLoading) return
        isRewardedAdLoading = true
        
        RewardedAd.load(
            context,
            AD_UNIT_ID_REWARDED,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    isRewardedAdLoading = false
                    rewardedAd = ad
                    setupCallbacksRewardedAds()
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    isRewardedAdLoading = false
                    rewardedAd = null
                }
            },
        )
    }

    private fun loadInterstitialAd() {
        if (isAdLoading) { return }
        isAdLoading = true
        InterstitialAd.load(context, AD_UNIT_ID, adRequest, object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isAdLoading = false
                    setupAdCallbacks()
                    onAdLoadListener?.invoke(true)
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    interstitialAd = null
                    isAdLoading = false
                    onAdLoadListener?.invoke(false)
                }
            }
        )
    }

    private var onResultShowAdsCallback: ((Boolean) -> Unit)? = null

    private fun setupAdCallbacks() {
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdClicked() {
                onAdClickListener?.invoke()
            }

            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                lastAdShowTime = System.currentTimeMillis()
                loadInterstitialAd()
                onAdDismissListener?.invoke()
                onResultShowAdsCallback?.invoke(true)
                onResultShowAdsCallback = null
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                loadInterstitialAd()
                onResultShowAdsCallback?.invoke(false)
                onResultShowAdsCallback = null
            }

            override fun onAdShowedFullScreenContent() {
                interstitialAd = null
                loadInterstitialAd()
            }
        }
    }

    private var onRewardedCallback: ((Int, Boolean) -> Unit)? = null
    private var earnedReward: Int = 0

    private fun setupCallbacksRewardedAds(){
        rewardedAd?.fullScreenContentCallback =
            object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    rewardedAd = null
                    loadRewardedAds()
                    onRewardedListener?.invoke(1)
                    
                    // Callbackni faqat yopilganda chaqiramiz
                    onRewardedCallback?.invoke(earnedReward, earnedReward > 0)
                    onRewardedCallback = null
                    earnedReward = 0
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    rewardedAd = null
                    loadRewardedAds()
                    onRewardedListener?.invoke(0)
                    onRewardedCallback?.invoke(0, false)
                    onRewardedCallback = null
                }

                override fun onAdShowedFullScreenContent() {
                    rewardedAd = null
                    onRewardedListener?.invoke(2)
                }

                override fun onAdImpression() {
                    onRewardedListener?.invoke(3)
                }

                override fun onAdClicked() {
                    onRewardedListener?.invoke(4)
                }
            }
    }

    fun showInterstitialAd(activity: Activity, onResultShowAds: ((boolean:Boolean) -> Unit)? = null) {
        if (interstitialAd != null) {
            onResultShowAdsCallback = onResultShowAds
            interstitialAd?.show(activity)
        } else {
            onResultShowAds?.invoke(false)
        }
    }

    fun loadBannerAd(adView: AdView, onResultShowAds: ((adsClicked:Boolean) -> Unit)? = null) {
        adView.loadAd(adRequest)
        adView.adListener = object : AdListener() {
            override fun onAdClicked() {
                onResultShowAds?.invoke(true)
            }
            override fun onAdClosed() {}
            override fun onAdFailedToLoad(adError: LoadAdError) {
                Log.d("Ads", "Banner is not loaded ! : Error $adError")
            }
            override fun onAdLoaded() {
                Log.d("Ads","Banner is loaded !")
            }
            override fun onAdOpened() {}
        }
    }

    fun showRewardedAds(activity: Activity, onResultShowAds: ((reward:Int, adsStatus : Boolean) -> Unit)? = null){
        if (rewardedAd != null) {
            onRewardedCallback = onResultShowAds
            earnedReward = 0
            rewardedAd?.show(
                activity,
                OnUserEarnedRewardListener { rewardItem ->
                    earnedReward = rewardItem.amount
                }
            )
        }else{
            onResultShowAds?.invoke(0,false)
        }
    }

    fun admobIsReady() : Boolean {
        val currentTime = System.currentTimeMillis()
        return interstitialAd != null && (currentTime - lastAdShowTime) >= adShowInterval
    }

    fun admobRewardedAdsIsReady() : Boolean {
        return rewardedAd != null
    }
}