package uz.kmax.pixora.data.manager

import android.util.Log
import uz.kmax.pixora.R
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.domain.level.LevelData

class NewGameManager(
    private val firebaseManager: FirebaseManager
) {

    private var level: Int = 1
    private var levelList = ArrayList<LevelData>()
    private var currentLevel = 0

    fun init(levelLoaded: ((status: Boolean) -> Unit)? = null) {
        levelList.clear()
        firebaseManager.getLevels(level, 5) { list ->
            if (list.isNotEmpty()) {
                levelList.addAll(list)
                levelLoaded?.invoke(true)
            } else {
                levelLoaded?.invoke(false)
            }
        }
    }

    fun setLevel(newLevel: Int) {
        level = newLevel
    }

    fun nextLvl() {
        if (levelList.isNotEmpty()) {
            levelList.removeAt(0)
        }
        // level += 1  // <-- BU YERDA OSHIRISHNI TO'XTATAMIZ, ViewModel o'zi boshqaradi
    }

    fun nextLevel(levelLoaded: ((status: Boolean) -> Unit)? = null) {
        // Agar ro'yxatda 3 tadan kam daraja qolsa, yangilarini yuklaymiz
        if (levelList.size < 3) {
            // Ro'yxatdagi eng oxirgi yuklangan darajani aniqlaymiz
            val lastFetchedLevel = levelList.lastOrNull()?.level ?: (level - 1)
            val nextToFetch = lastFetchedLevel + 1

            Log.d("LEVEL_LOAD", "Hozirgi: $level, Oxirgi yuklangan: $lastFetchedLevel, Keyingi so'rov: $nextToFetch")

            firebaseManager.getLevels(nextToFetch, 5) { list ->
                if (list.isNotEmpty()) {
                    // Faqat ro'yxatda yo'qlarini qo'shamiz
                    val newItems = list.filter { newItem -> levelList.none { it.level == newItem.level } }
                    levelList.addAll(newItems)
                    levelLoaded?.invoke(true)
                } else {
                    // Agar Firebase bo'sh qaytarsa, lekin ro'yxatda hali o'ynalmagan daraja bo'lsa - davom etamiz
                    levelLoaded?.invoke(levelList.isNotEmpty())
                }
            }
        } else {
            levelLoaded?.invoke(true)
        }
    }

    fun getAllLevels(): List<LevelData> = levelList
    fun getLevelData() = levelList[currentLevel]
    fun getWordData() = levelList[currentLevel].levelAnswer
    fun getLetterData() = levelList[currentLevel].levelLetter
    fun getImageListData() = levelList[currentLevel].imageList
    fun getLevelVisibility() = levelList[currentLevel].levelVisibility
    fun getLevelAnyWay() = levelList[currentLevel].levelAnyWay
    fun getLevel() = levelList[currentLevel].level
    fun getLevelDataIndex(index: Int) = levelList[index]

    fun getAnswerSize(): Int {
        return if (levelList.isNotEmpty()) levelList[currentLevel].levelAnswer.length else 0
    }

    fun getWordAtIndex(index: Int) = levelList[currentLevel].levelAnswer[index].toString()
    fun getLetterAtIndex(index: Int) = levelList[currentLevel].levelLetter[index].toString()

    fun getLetterInWord(letter: String): Boolean {
        return getWordData().contains(letter)
    }

    fun getLetterPosition(text: String): Int {
        val levelLetter = levelList[currentLevel].levelLetter
        for (i in 0 until levelLetter.length) {
            if (levelLetter[i].toString().equals(text, ignoreCase = true)) {
                return i
            }
        }
        return 0
    }

    fun getDoubleLetterInWord(letter: String): Int {
        val currentLetter = levelList[currentLevel].levelAnswer
        return currentLetter.count { it.toString() == letter }
    }
}
