package uz.kmax.pixora.data.manager

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPrefTest {

    private lateinit var sharedPref: SharedPref
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext<Context>()
        sharedPref = SharedPref(context)
        
        // Har bir testdan oldin tozalab tashlash (ixtiyoriy, lekin yaxshi amaliyot)
        val prefs = context.getSharedPreferences("PIXORA", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
    }

    @Test
    fun testCoinCountSaveAndLoad() {
        val expectedCoins = 500
        sharedPref.setCoinCount(expectedCoins)
        val actualCoins = sharedPref.getCoinCount()
        assertEquals(expectedCoins, actualCoins)
    }

    @Test
    fun testLevelStatusSaveAndLoad() {
        val expectedLevel = 10
        sharedPref.setLevelStatus(expectedLevel)
        val actualLevel = sharedPref.getLevelStatus()
        assertEquals(expectedLevel, actualLevel)
    }

    @Test
    fun testLanguageSelection() {
        val lang = "en"
        sharedPref.setLanguage(lang, context)
        assertEquals(lang, sharedPref.getLanguage())
    }

    @Test
    fun testPremiumStatus() {
        sharedPref.setPremiumStatus(true)
        assertEquals(true, sharedPref.getPremiumStatus())
    }
}
