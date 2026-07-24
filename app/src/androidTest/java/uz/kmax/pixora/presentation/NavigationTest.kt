package uz.kmax.pixora.presentation

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import uz.kmax.pixora.MainActivity
import uz.kmax.pixora.R

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testMainMenuComponentsVisible() {
        // Splash ekran o'tib ketishi uchun biroz kutamiz
        Thread.sleep(3000)

        // Asosiy menyu elementlari borligini tekshiramiz
        onView(withId(R.id.play)).check(matches(isDisplayed()))
        onView(withId(R.id.gameShopBtn)).check(matches(isDisplayed()))
        onView(withId(R.id.gameSettingBtn)).check(matches(isDisplayed()))
        onView(withId(R.id.gameProfileBtn)).check(matches(isDisplayed()))
    }
}
