package uz.kmax.pixora.data.manager

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.os.Build
import java.text.SimpleDateFormat
import java.util.*

class SharedPref(var context: Context) {

    private var preferences: SharedPreferences = context.getSharedPreferences("PIXORA", MODE_PRIVATE)

    private inline fun edit(block: SharedPreferences.Editor.() -> Unit) {
        val editor = preferences.edit()
        editor.block()
        editor.apply()
    }

    fun getLanguage() = preferences.getString("LANG", "uz")

    fun loadLocale(context: Context) {
        setLanguage(getLanguage()!!, context)
    }

    fun setLanguage(lang: String, context: Context) {
        edit { putString("LANG", lang) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            updateResources(context, lang)
        } else {
            updateResourcesLegacy(context, lang)
        }
    }

    private fun updateResources(context: Context, language: String): Context? {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val configuration = context.resources.configuration
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return context.createConfigurationContext(configuration)
    }

    private fun updateResourcesLegacy(context: Context, language: String): Context? {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val resources = context.resources
        val configuration = resources.configuration
        configuration.locale = locale
        configuration.setLayoutDirection(locale)
        resources.updateConfiguration(configuration, resources.displayMetrics)
        return context
    }

    fun setUpdateStatus(update: Boolean) {
        edit { putBoolean("UPDATE_AVAILABLE", update) }
    }

    fun getUpdateAvailable() = preferences.getBoolean("UPDATE_AVAILABLE", false)

    fun setCoinCount(coin: Int) {
        edit { putInt("COIN_COUNT", coin) }
    }

    fun getCoinCount() = preferences.getInt("COIN_COUNT", 50)

    fun setLevelStatus(level: Int) {
        edit { putInt("LEVEL_STATUS", level) }
    }

    fun getLevelStatus() = preferences.getInt("LEVEL_STATUS", 1)

    // --- DAILY REWARD ---
    fun setLastRewardDay(dayOfYear: Int) {
        edit { putInt("last_reward_day", dayOfYear) }
    }

    fun getLastRewardDay() = preferences.getInt("last_reward_day", -1)

    fun setDailyRewardStreak(streak: Int) {
        edit { putInt("daily_reward_streak", streak) }
    }

    fun getDailyRewardStreak() = preferences.getInt("daily_reward_streak", 1)

    fun setMusicStatus(status: Boolean) {
        edit { putBoolean("MUSIC_STATUS", status) }
    }

    fun getMusicStatus() = preferences.getBoolean("MUSIC_STATUS", true)

    fun setSFXStatus(status: Boolean) {
        edit { putBoolean("SFX_STATUS", status) }
    }

    fun getSFXStatus() = preferences.getBoolean("SFX_STATUS", true)

    fun setMusicVolume(volume: Float) {
        edit { putFloat("MUSIC_VOLUME", volume) }
    }

    fun getMusicVolume() = preferences.getFloat("MUSIC_VOLUME", 100f)

    fun setSFXVolume(volume: Float) {
        edit { putFloat("SFX_VOLUME", volume) }
    }

    fun getSFXVolume() = preferences.getFloat("SFX_VOLUME", 100f)

    fun setUserLoginStatus(status: Boolean) {
        edit { putBoolean("USER_LOGIN_STATUS", status) }
    }

    fun getUserLoginStatus() = preferences.getBoolean("USER_LOGIN_STATUS", false)

    fun setUserName(userName: String) {
        edit { putString("USER_NAME", userName) }
    }

    fun getUserName() = preferences.getString("USER_NAME", "")

    fun setUserToken(token: String) {
        edit { putString("USER_TOKEN", token) }
    }

    fun getUserToken() = preferences.getString("USER_TOKEN", "")

    fun setPremiumStatus(status: Boolean) {
        edit { putBoolean("PREMIUM_STATUS", status) }
    }

    fun getPremiumStatus() = preferences.getBoolean("PREMIUM_STATUS", false)

    fun setNoAdsStatus(status: Boolean) {
        edit { putBoolean("NO_ADS_STATUS", status) }
    }

    fun getNoAdsStatus() = preferences.getBoolean("NO_ADS_STATUS", false)

    fun setUnlockedAchievements(list: List<String>) {
        edit { putStringSet("UNLOCKED_ACHIEVEMENTS", list.toSet()) }
    }

    fun getUnlockedAchievements(): List<String> {
        return preferences.getStringSet("UNLOCKED_ACHIEVEMENTS", emptySet())?.toList() ?: emptyList()
    }

    // --- ADS LIMIT & TIMING ---
    fun setLastAppOpenAdShowTime(time: Long) {
        edit { putLong("last_app_open_ad_show_time", time) }
    }

    fun getLastAppOpenAdShowTime() = preferences.getLong("last_app_open_ad_show_time", 0L)

    fun getAdCountToday(): Int {
        val lastDate = preferences.getString("last_ad_date", "")
        val currentDate = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        if (lastDate != currentDate) {
            edit { 
                putString("last_ad_date", currentDate)
                putInt("ad_count_today", 0)
            }
            return 0
        }
        return preferences.getInt("ad_count_today", 0)
    }

    fun incrementAdCountToday() {
        val currentCount = getAdCountToday()
        edit { putInt("ad_count_today", currentCount + 1) }
    }

    fun clearUserData() {
        edit {
            remove("USER_TOKEN")
            remove("USER_NAME")
            remove("USER_LOGIN_STATUS")
            remove("COIN_COUNT")
            remove("LEVEL_STATUS")
            remove("PREMIUM_STATUS")
            remove("NO_ADS_STATUS")
            remove("UNLOCKED_ACHIEVEMENTS")
            remove("last_reward_day")
            remove("daily_reward_streak")
        }
    }
}