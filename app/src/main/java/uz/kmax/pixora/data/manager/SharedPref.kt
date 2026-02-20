package uz.kmax.pixora.data.manager

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.os.Build
import java.util.*

class SharedPref(var context: Context) {

    private var preferences: SharedPreferences

    private lateinit var editor: SharedPreferences.Editor

    init {
        preferences = context.getSharedPreferences("PIXORA", MODE_PRIVATE)
    }

    fun getLanguage() = preferences.getString("LANG", "uz")

    fun loadLocale(context: Context) {
        setLanguage(getLanguage()!!, context)
    }

    fun setLanguage(lang: String, context: Context) {
        editor = preferences.edit()
        editor.putString("LANG", lang)
        editor.apply()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            updateResources(context, lang)
        }
        updateResourcesLegacy(context, lang)
    }

    private fun updateResources(context: Context, language: String): Context? {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val configuration = context.resources.configuration
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)//bu joyni uchirib kor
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

    fun setWelcomeStatus(resume: Boolean) {
        editor = preferences.edit()
        editor.putBoolean("WELCOME_APP", resume)
        editor.apply()
    }

    //available

    fun getWelcomeStatus() = preferences.getBoolean("WELCOME_APP", true)

    fun setLangStatus(lang: Boolean) {
        editor = preferences.edit()
        editor.putBoolean("LANG_APP", lang)
        editor.apply()
    }

    fun getLangStatus() = preferences.getBoolean("LANG_APP", true)

    fun setUpdateStatus(update: Boolean) {
        editor = preferences.edit()
        editor.putBoolean("UPDATE_AVAILABLE", update)
        editor.apply()
    }

    fun getUpdateAvailable() = preferences.getBoolean("UPDATE_AVAILABLE", false)

    fun setTestType(type: Int) {
        editor = preferences.edit()
        editor.putInt("TEST_TYPE", type)
        editor.apply()
    }

    fun getTestType() = preferences.getInt("TEST_TYPE", 1)

    fun setChooseTestType(chooseStatus: Boolean) {
        editor = preferences.edit()
        editor.putBoolean("CHOOSE_TEST_TYPE", chooseStatus)
        editor.apply()
    }

    fun getChooseTestType() = preferences.getBoolean("CHOOSE_TEST_TYPE", true)

    fun setSnowAnimationStatus(animStatus: Boolean) {
        editor = preferences.edit()
        editor.putBoolean("ANIMATION_STATUS", animStatus)
        editor.apply()
    }

    fun getAnimationStatus() = preferences.getBoolean("ANIMATION_STATUS", false)

    fun setCoinCount(coin: Int) {
        editor = preferences.edit()
        editor.putInt("COIN_COUNT", coin)
        editor.apply()
    }

    fun getCoinCount() = preferences.getInt("COIN_COUNT", 50)

    fun setLevelStatus(level: Int) {
        editor = preferences.edit()
        editor.putInt("LEVEL_STATUS", level)
        editor.apply()
    }

    fun getLevelStatus() = preferences.getInt("LEVEL_STATUS", 1)

    fun setMusicStatus(status: Boolean) {
        editor = preferences.edit()
        editor.putBoolean("MUSIC_STATUS", status)
        editor.apply()
    }

    fun getMusicStatus() = preferences.getBoolean("MUSIC_STATUS", true)

    fun setSFXStatus(status: Boolean) {
        editor = preferences.edit()
        editor.putBoolean("SFX_STATUS", status)
        editor.apply()
    }

    fun getSFXStatus() = preferences.getBoolean("SFX_STATUS", true)

    fun setMusicVolume(volume: Float) {
        editor = preferences.edit()
        editor.putFloat("MUSIC_VOLUME", volume)
        editor.apply()
    }

    fun getMusicVolume() = preferences.getFloat("MUSIC_VOLUME", 100f)

    fun setSFXVolume(volume: Float) {
        editor = preferences.edit()
        editor.putFloat("SFX_VOLUME", volume)
        editor.apply()
    }

    fun getSFXVolume() = preferences.getFloat("SFX_VOLUME", 100f)

    fun setUserLoginStatus(status : Boolean){
        editor = preferences.edit()
        editor.putBoolean("USER_LOGIN_STATUS",status)
        editor.apply()
    }

    fun getUserLoginStatus() = preferences.getBoolean("USER_LOGIN_STATUS",false)

    fun setUserName(userName : String){
        editor = preferences.edit()
        editor.putString("USER_NAME",userName)
        editor.apply()
    }

    fun getUserName() = preferences.getString("USER_NAME","")

    fun setUserToken(token : String){
        editor = preferences.edit()
        editor.putString("USER_TOKEN",token)
        editor.apply()
    }

    fun getUserToken() = preferences.getString("USER_TOKEN","")

    fun setAllLetters(words: ArrayList<String>) {
        editor = preferences.edit()

        words.forEachIndexed { index, letter ->
            editor.putString("WORD_${index}", letter)
        }
        editor.apply()
    }

    fun getAllLetters(wordSize : Int): ArrayList<String> {
        val numbers = ArrayList<String>()
        for (i in 0 until wordSize) {
            numbers.add(preferences.getString("WORD_${i}", "").toString())
        }
        return numbers
    }

    fun setLetterVisibility(visibility: ArrayList<Int>){
        editor = preferences.edit()

        for (i in 0 until visibility.size){
            editor.putInt("LETTER_${i}",visibility[i])
        }
        editor.apply()
    }

    fun getLetterVisibility():ArrayList<Int>{
        val visibility = ArrayList<Int>()
        for (i in 0 until 12) {
            if (i == 11) {
                visibility.add(preferences.getInt("LETTER_${i}",1).toInt())
            } else {
                visibility.add(preferences.getInt("LETTER_${i}", 1).toInt())
            }
        }
        return visibility
    }

    fun setWordStaticList(list : ArrayList<Int>){
        editor = preferences.edit()

        for (i in 0 until list.size){
            editor.putInt("WORD_STATIC_$i",list[i])
        }

        editor.apply()
    }


    fun getWordStaticList(wordSize : Int): ArrayList<Int>{
        val list = ArrayList<Int>()
        for (i in 0 until wordSize){
            list.add(preferences.getInt("WORD_STATIC_$i",-1).toInt())
        }
        return list
    }

    fun setResume(resume : Boolean) {
        editor = preferences.edit()

        editor.putBoolean("RESUME_GAME",resume)
        editor.apply()
    }

    fun getResume() = preferences.getBoolean("RESUME_GAME",false)
}