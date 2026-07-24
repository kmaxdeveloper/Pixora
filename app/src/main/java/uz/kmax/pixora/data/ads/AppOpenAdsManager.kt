package uz.kmax.pixora.data.ads

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.yandex.mobile.ads.appopenad.AppOpenAdEventListener
import com.yandex.mobile.ads.appopenad.AppOpenAdLoadListener
import com.yandex.mobile.ads.appopenad.AppOpenAdLoader
import com.yandex.mobile.ads.common.AdRequestConfiguration
import com.yandex.mobile.ads.common.ImpressionData
import uz.kmax.pixora.BuildConfig
import uz.kmax.pixora.data.manager.SharedPref
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppOpenAdsManager @Inject constructor(
    private val application: Application,
    private val sharedPref: SharedPref
) : Application.ActivityLifecycleCallbacks, DefaultLifecycleObserver {

    private var currentActivity: Activity? = null
    
    // AdMob App Open
    private var admobAppOpenAd: AppOpenAd? = null
    private var isLoadingAdmob = false
    private var loadTimeAdmob: Long = 0

    // Yandex App Open
    private var yandexAppOpenAd: com.yandex.mobile.ads.appopenad.AppOpenAd? = null
    private var isLoadingYandex = false
    private var loadTimeYandex: Long = 0
    private var yandexAdLoader: AppOpenAdLoader? = null

    private var isShowingAd = false

    init {
        application.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        yandexAdLoader = AppOpenAdLoader(application)
    }

    /** Request an ad */
    fun fetchAd() {
        if (sharedPref.getNoAdsStatus()) return
        
        if (isAdAvailable()) return

        fetchAdmob()
        fetchYandex()
    }

    private fun fetchAdmob() {
        if (isLoadingAdmob) return
        isLoadingAdmob = true
        val request = AdRequest.Builder().build()
        AppOpenAd.load(
            application, BuildConfig.ADMOB_APP_OPEN_ID, request,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    admobAppOpenAd = ad
                    isLoadingAdmob = false
                    loadTimeAdmob = Date().time
                    Log.d("AppOpenAds", "AdMob loaded.")
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    isLoadingAdmob = false
                    Log.e("AppOpenAds", "AdMob failed: ${loadAdError.message}")
                }
            })
    }

    private fun fetchYandex() {
        if (isLoadingYandex) return
        isLoadingYandex = true
        val configuration = AdRequestConfiguration.Builder(BuildConfig.YANDEX_APP_OPEN_ID).build()
        yandexAdLoader?.setAdLoadListener(object : AppOpenAdLoadListener {
            override fun onAdLoaded(ad: com.yandex.mobile.ads.appopenad.AppOpenAd) {
                yandexAppOpenAd = ad
                isLoadingYandex = false
                loadTimeYandex = Date().time
                Log.d("AppOpenAds", "Yandex loaded.")
            }

            override fun onAdFailedToLoad(error: com.yandex.mobile.ads.common.AdRequestError) {
                isLoadingYandex = false
                Log.e("AppOpenAds", "Yandex failed: ${error.description}")
            }
        })
        yandexAdLoader?.loadAd(configuration)
    }

    /** Check if ad exists and is not expired (4 hours) */
    private fun isAdAvailable(): Boolean {
        return (admobAppOpenAd != null && wasLoadTimeLessThanNHoursAgo(4)) ||
               (yandexAppOpenAd != null && wasLoadTimeLessThanNHoursAgoYandex(4))
    }

    private fun wasLoadTimeLessThanNHoursAgo(numHours: Long): Boolean {
        val dateDifference = Date().time - loadTimeAdmob
        val numMilliSecondsPerHour: Long = 3600000
        return dateDifference < numMilliSecondsPerHour * numHours
    }

    private fun wasLoadTimeLessThanNHoursAgoYandex(numHours: Long): Boolean {
        val dateDifference = Date().time - loadTimeYandex
        val numMilliSecondsPerHour: Long = 3600000
        return dateDifference < numMilliSecondsPerHour * numHours
    }

    /** Show the ad if available */
    fun showAdIfAvailable() {
        if (sharedPref.getNoAdsStatus()) return
        
        if (isShowingAd) return

        if (!isAdAvailable()) {
            fetchAd()
            return
        }

        currentActivity?.let { activity ->
            // Policy: Don't show app open ads on Splash screen if you want, 
            // but here we check for any full screen activity
            if (admobAppOpenAd != null) {
                showAdmob(activity)
            } else if (yandexAppOpenAd != null) {
                showYandex(activity)
            }
        }
    }

    private fun showAdmob(activity: Activity) {
        admobAppOpenAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                admobAppOpenAd = null
                isShowingAd = false
                fetchAd()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingAd = false
                fetchAd()
            }

            override fun onAdShowedFullScreenContent() {
                isShowingAd = true
            }
        }
        admobAppOpenAd?.show(activity)
    }

    private fun showYandex(activity: Activity) {
        yandexAppOpenAd?.setAdEventListener(object : AppOpenAdEventListener {
            override fun onAdShown() {
                isShowingAd = true
            }

            override fun onAdFailedToShow(error: com.yandex.mobile.ads.common.AdError) {
                isShowingAd = false
                fetchAd()
            }

            override fun onAdDismissed() {
                yandexAppOpenAd = null
                isShowingAd = false
                fetchAd()
            }

            override fun onAdClicked() {}
            override fun onAdImpression(data: ImpressionData?) {}
        })
        yandexAppOpenAd?.show(activity)
    }

    // DefaultLifecycleObserver
    override fun onStart(owner: LifecycleOwner) {
        showAdIfAvailable()
    }

    // ActivityLifecycleCallbacks
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {
        currentActivity = activity
    }
    override fun onActivityResumed(activity: Activity) {
        currentActivity = activity
    }
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {
        currentActivity = null
    }
}
