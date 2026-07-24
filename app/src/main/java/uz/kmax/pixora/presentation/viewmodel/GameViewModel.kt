package uz.kmax.pixora.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.content.Context
import com.bumptech.glide.Glide
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.data.manager.AchievementsManager
import uz.kmax.pixora.data.manager.NewGameManager
import uz.kmax.pixora.data.manager.SharedPref
import javax.inject.Inject

data class LetterItem(
    val id: Int,
    val char: Char,
    val isVisible: Boolean = true
)

data class WordSlot(
    val index: Int,
    val char: Char? = null,
    val originLetterId: Int? = null,
    val isError: Boolean = false,
    val isSuccess: Boolean = false
)

data class GameUiState(
    val isLoading: Boolean = true,
    val isWin: Boolean = false,
    val isGameFinished: Boolean = false,
    val isShakeError: Boolean = false,
    val level: Int = 1,
    val coinCount: Int = 0,
    val imageUrls: List<String> = emptyList(),
    val availableLetters: List<LetterItem> = emptyList(),
    val wordSlots: List<WordSlot> = emptyList(),
    val answerSize: Int = 0
)

@HiltViewModel
class GameViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sharedPref: SharedPref,
    private val firebaseManager: FirebaseManager,
    private val achievementsManager: AchievementsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val newGameManager = NewGameManager(firebaseManager)
    private var userId: String = ""

    init {
        userId = sharedPref.getUserToken() ?: ""
        val initialLevel = sharedPref.getLevelStatus()
        val initialCoin = sharedPref.getCoinCount()
        
        _uiState.value = _uiState.value.copy(
            level = initialLevel,
            coinCount = initialCoin
        )
        
        newGameManager.setLevel(initialLevel)
    }

    fun loadGame() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        newGameManager.init { status ->
            if (status) {
                preloadUpcomingImages()
                setupLevel()
            } else {
                // Xatolik holati (tarmoq yo'q yoki barcha levellar tugadi)
                _uiState.value = _uiState.value.copy(isLoading = false, isGameFinished = true)
            }
        }
    }

    private fun setupLevel() {
        val answerSize = newGameManager.getAnswerSize()
        val letterData = newGameManager.getLetterData()
        
        val letters = List(letterData.length) { i ->
            LetterItem(id = i, char = letterData[i])
        }
        
        val slots = List(answerSize) { i ->
            WordSlot(index = i)
        }

        _uiState.value = _uiState.value.copy(
            isLoading = false,
            isWin = false,
            isShakeError = false,
            imageUrls = newGameManager.getImageListData(),
            availableLetters = letters,
            wordSlots = slots,
            answerSize = answerSize
        )
    }

    fun onLetterClicked(letterId: Int) {
        val currentState = _uiState.value
        val letter = currentState.availableLetters.find { it.id == letterId }
        if (letter == null || !letter.isVisible) return

        val emptySlotIndex = currentState.wordSlots.indexOfFirst { it.char == null }
        if (emptySlotIndex != -1) {
            val updatedLetters = currentState.availableLetters.map {
                if (it.id == letterId) it.copy(isVisible = false) else it
            }
            
            val updatedSlots = currentState.wordSlots.mapIndexed { index, slot ->
                if (index == emptySlotIndex) slot.copy(char = letter.char, originLetterId = letter.id, isError = false)
                else slot.copy(isError = false) // oldingi xatolarni tozalash
            }

            _uiState.value = currentState.copy(
                availableLetters = updatedLetters,
                wordSlots = updatedSlots,
                isShakeError = false
            )

            checkWinCondition()
        }
    }

    fun onWordSlotClicked(slotIndex: Int) {
        val currentState = _uiState.value
        val slot = currentState.wordSlots.getOrNull(slotIndex)
        
        // Agar yashil rangga (isSuccess) aylangan bo'lsa, qaytarib bo'lmaydi
        if (slot == null || slot.char == null || slot.isSuccess) return

        val originId = slot.originLetterId
        
        val updatedSlots = currentState.wordSlots.mapIndexed { index, s ->
            if (index == slotIndex) s.copy(char = null, originLetterId = null, isError = false)
            else s.copy(isError = false)
        }
        
        val updatedLetters = currentState.availableLetters.map {
            if (it.id == originId) it.copy(isVisible = true) else it
        }

        _uiState.value = currentState.copy(
            availableLetters = updatedLetters,
            wordSlots = updatedSlots,
            isShakeError = false
        )
    }

    fun clearAllWords() {
        val currentState = _uiState.value
        var tempState = currentState

        currentState.wordSlots.forEach { slot ->
            if (slot.char != null && !slot.isSuccess) {
                // Xuddi word qismini bosgandek ishlaymiz
                val originId = slot.originLetterId
                val updatedSlots = tempState.wordSlots.mapIndexed { index, s ->
                    if (index == slot.index) s.copy(char = null, originLetterId = null, isError = false)
                    else s
                }
                val updatedLetters = tempState.availableLetters.map {
                    if (it.id == originId) it.copy(isVisible = true) else it
                }
                tempState = tempState.copy(availableLetters = updatedLetters, wordSlots = updatedSlots)
            }
        }
        tempState = tempState.copy(isShakeError = false)
        _uiState.value = tempState
    }

    private fun checkWinCondition() {
        val currentState = _uiState.value
        val isAllFilled = currentState.wordSlots.all { it.char != null }
        if (!isAllFilled) return

        val typedWord = currentState.wordSlots.joinToString("") { it.char.toString() }
        val correctWord = newGameManager.getWordData()

        if (typedWord.equals(correctWord, ignoreCase = true)) {
            _uiState.value = currentState.copy(isWin = true)
        } else {
            val errorSlots = currentState.wordSlots.map { it.copy(isError = true) }
            _uiState.value = currentState.copy(wordSlots = errorSlots, isShakeError = true)
        }
    }
    
    fun errorAnimationFinished() {
        _uiState.value = _uiState.value.copy(isShakeError = false)
    }

    fun saveWinImmediately(baseReward: Int) {
        val currentState = _uiState.value
        val newLevel = currentState.level + 1
        val newCoinLocal = currentState.coinCount + baseReward
        
        // 1. Optimistic Update (Local first)
        sharedPref.setLevelStatus(newLevel)
        sharedPref.setCoinCount(newCoinLocal)
        _uiState.value = currentState.copy(level = newLevel, coinCount = newCoinLocal)
        
        // 2. Background Sync
        if (userId.isNotEmpty()) {
            firebaseManager.writeData("Users/$userId/userLevel", newLevel) { _, _ -> }
            firebaseManager.addCoinsTransaction(userId, baseReward) { success, serverCoinCount ->
                if (success && serverCoinCount != null) {
                    val coin = serverCoinCount.toInt()
                    sharedPref.setCoinCount(coin)
                    achievementsManager.checkProgress(newLevel, coin)
                    _uiState.value = _uiState.value.copy(coinCount = coin)
                }
            }
        } else {
            achievementsManager.checkProgress(newLevel, newCoinLocal)
        }
    }

    fun giveExtraReward(extraReward: Int) {
        val currentState = _uiState.value
        val newCoinLocal = currentState.coinCount + extraReward

        // 1. Optimistic Update
        sharedPref.setCoinCount(newCoinLocal)
        _uiState.value = _uiState.value.copy(coinCount = newCoinLocal)

        // 2. Background Sync
        if (userId.isNotEmpty()) {
            firebaseManager.addCoinsTransaction(userId, extraReward) { success, serverCoinCount ->
                if (success && serverCoinCount != null) {
                    val coin = serverCoinCount.toInt()
                    sharedPref.setCoinCount(coin)
                    achievementsManager.checkProgress(currentState.level, coin)
                    _uiState.value = _uiState.value.copy(coinCount = coin)
                }
            }
        } else {
            achievementsManager.checkProgress(currentState.level, newCoinLocal)
        }
    }

    fun clearWinState() {
        _uiState.value = _uiState.value.copy(isWin = false)
    }

    fun loadNextLevel(onResult: (Boolean) -> Unit) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        newGameManager.nextLvl()
        newGameManager.nextLevel { success ->
            if (success) {
                preloadUpcomingImages()
                setupLevel()
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, isGameFinished = true)
            }
            onResult(success)
        }
    }
    
    fun skipLevel() {
        val currentState = _uiState.value
        val newLevel = currentState.level + 1
        sharedPref.setLevelStatus(newLevel)
        _uiState.value = currentState.copy(level = newLevel)
    }

    fun getCorrectWord(): String = newGameManager.getWordData()

    private fun preloadUpcomingImages() {
        // Fonda keyingi 3 ta levelning rasmlarini keshga olamiz (internetsiz sezish uchun)
        viewModelScope.launch(Dispatchers.IO) {
            val list = newGameManager.getAllLevels()
            list.take(3).forEach { level ->
                level.imageList.forEach { url ->
                    if (url.isNotEmpty()) {
                        Glide.with(context).load(url).preload()
                    }
                }
            }
        }
    }

    // --- HINTS ---

    fun applyHintOneLetter(): Boolean { // returns false if insufficient coins
        val currentState = _uiState.value
        if (currentState.coinCount < 40) return false

        deductCoins(40)

        val answer = newGameManager.getWordData().uppercase()
        var targetIndex = -1
        
        for (i in currentState.wordSlots.indices) {
            val slot = currentState.wordSlots[i]
            if (slot.isSuccess) continue
            
            if (slot.char?.uppercase() == answer[i].toString()) {
                // To'g'ri topilgan joyi bor bo'lsa uni muvaffaqiyatli qilib belgilaymiz
                _uiState.value = _uiState.value.copy(
                    wordSlots = _uiState.value.wordSlots.mapIndexed { index, s ->
                        if (index == i) s.copy(isSuccess = true, isError = false) else s
                    }
                )
                continue
            }
            targetIndex = i
            break
        }

        if (targetIndex == -1) return true

        val targetChar = answer[targetIndex].toString()
        var tempState = _uiState.value

        // Harflar ro'yxatidan qidiramiz
        var sourceLetter = tempState.availableLetters.find { it.isVisible && it.char.uppercase() == targetChar }
        
        if (sourceLetter == null) {
            // Demak yozib yuborilganlar ichida qolib ketgan
            val wrongSlot = tempState.wordSlots.find { !it.isSuccess && it.char?.uppercase() == targetChar }
            if (wrongSlot != null) {
                // Uni joyiga qaytaramiz (xuddi wordClicked kabi)
                val originId = wrongSlot.originLetterId
                val updatedSlots = tempState.wordSlots.mapIndexed { index, s ->
                    if (index == wrongSlot.index) s.copy(char = null, originLetterId = null, isError = false) else s
                }
                val updatedLetters = tempState.availableLetters.map {
                    if (it.id == originId) it.copy(isVisible = true) else it
                }
                tempState = tempState.copy(wordSlots = updatedSlots, availableLetters = updatedLetters)
                sourceLetter = tempState.availableLetters.find { it.id == originId }
            }
        }

        if (sourceLetter != null) {
            // Agar targetIndex da oldindan boshqa harf bo'lsa, uni ham qaytarib yuboramiz
            val existingSlot = tempState.wordSlots[targetIndex]
            if (existingSlot.char != null) {
                val oldOriginId = existingSlot.originLetterId
                val updatedLetters = tempState.availableLetters.map {
                    if (it.id == oldOriginId) it.copy(isVisible = true) else it
                }
                tempState = tempState.copy(availableLetters = updatedLetters)
            }

            // Endi to'g'ri harfni qo'yamiz
            val finalSlots = tempState.wordSlots.mapIndexed { index, slot ->
                if (index == targetIndex) {
                    slot.copy(char = sourceLetter.char, originLetterId = sourceLetter.id, isSuccess = true, isError = false)
                } else slot.copy(isError = false)
            }
            val finalLetters = tempState.availableLetters.map {
                if (it.id == sourceLetter.id) it.copy(isVisible = false) else it
            }

            _uiState.value = tempState.copy(wordSlots = finalSlots, availableLetters = finalLetters, isShakeError = false)
            checkWinCondition()
        }
        return true
    }

    fun applyHintRemoveWrong(): Boolean {
        val currentState = _uiState.value
        if (currentState.coinCount < 90) return false

        deductCoins(90)

        val answer = newGameManager.getWordData().uppercase().toList()
        
        val updatedLetters = currentState.availableLetters.map { btn ->
            if (btn.isVisible && !answer.contains(btn.char.uppercaseChar())) {
                btn.copy(isVisible = false)
            } else {
                btn
            }
        }

        _uiState.value = currentState.copy(availableLetters = updatedLetters)
        return true
    }

    fun applyHintShowWin(): Boolean {
        val currentState = _uiState.value
        if (currentState.coinCount < 180) return false

        deductCoins(180)
        _uiState.value = currentState.copy(isWin = true)
        return true
    }

    private fun deductCoins(amount: Int) {
        val currentState = _uiState.value
        val newCoin = currentState.coinCount - amount
        sharedPref.setCoinCount(newCoin)
        
        if (userId.isNotEmpty()) {
            firebaseManager.addCoinsTransaction(userId, -amount) { success, newCoinCount ->
                if(success && newCoinCount != null) {
                    val coin = newCoinCount.toInt()
                    sharedPref.setCoinCount(coin)
                    _uiState.value = _uiState.value.copy(coinCount = coin)
                }
            }
        }
        _uiState.value = _uiState.value.copy(coinCount = newCoin)
    }
}
