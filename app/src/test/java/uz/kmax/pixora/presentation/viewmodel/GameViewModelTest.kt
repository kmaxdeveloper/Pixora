package uz.kmax.pixora.presentation.viewmodel

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import io.mockk.verify
import io.mockk.runs
import io.mockk.just
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.data.manager.AchievementsManager
import uz.kmax.pixora.data.manager.SharedPref

@ExperimentalCoroutinesApi
class GameViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @MockK lateinit var context: Context
    @MockK lateinit var sharedPref: SharedPref
    @MockK lateinit var firebaseManager: FirebaseManager
    @MockK lateinit var achievementsManager: AchievementsManager

    private lateinit var viewModel: GameViewModel

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        Dispatchers.setMain(Dispatchers.Unconfined)

        // Default mocks to prevent crashes during init
        every { sharedPref.getUserToken() } returns "test_token"
        every { sharedPref.getLevelStatus() } returns 1
        every { sharedPref.getCoinCount() } returns 100

        viewModel = GameViewModel(context, sharedPref, firebaseManager, achievementsManager)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should load correctly from SharedPref`() {
        val state = viewModel.uiState.value
        assertEquals(1, state.level)
        assertEquals(100, state.coinCount)
    }

    @Test
    fun `saveWinImmediately should update local state and notify managers`() {
        // Arrange
        every { sharedPref.setLevelStatus(any()) } just runs
        every { firebaseManager.writeData(any(), any(), any()) } just runs
        every { firebaseManager.addCoinsTransaction(any(), any(), any()) } answers {
            val callback = it.invocation.args[2] as (Boolean, Long?) -> Unit
            callback(true, 150L)
        }
        every { sharedPref.setCoinCount(150) } just runs
        every { achievementsManager.checkProgress(any(), any()) } just runs

        // Act
        viewModel.saveWinImmediately(50)

        // Assert
        assertEquals(2, viewModel.uiState.value.level)
        assertEquals(150, viewModel.uiState.value.coinCount)
        verify { sharedPref.setLevelStatus(2) }
        verify { sharedPref.setCoinCount(150) }
    }

    @Test
    fun `applyHintShowWin should return true and set isWin if enough coins`() {
        // Arrange
        every { sharedPref.setCoinCount(any()) } just runs
        every { firebaseManager.addCoinsTransaction(any(), -180, any()) } just runs

        // Act
        val result = viewModel.applyHintShowWin()

        // Assert
        assertTrue(result)
        assertTrue(viewModel.uiState.value.isWin)
    }

    @Test
    fun `applyHintShowWin should return false if not enough coins`() {
        // Arrange
        every { sharedPref.getCoinCount() } returns 30

        // Re-init to apply new coin count
        viewModel = GameViewModel(context, sharedPref, firebaseManager, achievementsManager)

        // Act
        val result = viewModel.applyHintShowWin()

        // Assert
        assertFalse(result)
        assertFalse(viewModel.uiState.value.isWin)
    }
}
