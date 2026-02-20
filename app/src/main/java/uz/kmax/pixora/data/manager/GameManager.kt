package uz.kmax.pixora.data.manager

import android.graphics.Bitmap
import android.util.Log
import uz.kmax.pixora.data.extension.ImageLoader
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.domain.level.LevelData
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

// 1. @AndroidEntryPoint o'rniga @Inject constructor ishlatamiz
// 2. @Singleton bu klass hamma joyda bitta instance bo'lishini ta'minlaydi
class GameManager() {
    private var level = 1
    private var currentLevelData = 0
    private var levelData = ArrayList<LevelData>()

    private var firebaseManager = FirebaseManager()

    fun setCurrentLevel(setLevel: Int) {
        level = setLevel
    }

    fun init(onLoaded: ((status: Boolean) -> Unit)? = null) {
        for (i in 0 until 5) {
            firebaseManager.readData(
                "Levels/Level${level + i}",
                LevelData::class.java
            ) { data, error ->
                if (data != null) {
                    levelData.add(data)
                } else {
                    Log.d("LEVEL_LOAD_ERROR", "loadDataFromFirebase: $error")
                }
            }
        }

        if (levelData.isNotEmpty()){
            onLoaded?.invoke(true)
        }
    }

    fun nextLevel() {
        level += 1
    }

    fun loadNewLevelData() {
        firebaseManager.readData("Levels/Level${level + 4}", LevelData::class.java) { data, error ->
            if (data != null) {
                levelData.removeAt(0)
                levelData.add(data)
            } else {
                Log.d("LEVEL_LOAD_ERROR", "loadDataFromFirebase: $error")
            }
        }
    }

    fun getImages(): ArrayList<Bitmap> {
        val imageList: ArrayList<Bitmap> = ArrayList()
        for (i in 1 until 5) {
            ImageLoader.loadImage("Level/Level$level", "img$i.jpg") { data ->
                if (data != null) {
                    imageList.add(data)
                } else {
                    Log.d("LEVEL_LOAD_ERROR", "loadImageFromFirebase: Error load Image")
                }
            }
        }
        return imageList
    }

    fun getLevelData(): LevelData? {
        return levelData.find { it.level == level } // Soddalashtirilgan qidiruv
    }

    fun getWordSize() = levelData.getOrNull(currentLevelData)?.levelAnswer?.length ?: 0

    fun getLetterAtIndex(index: Int): String {
        return levelData[currentLevelData].levelLetter[index].toString()
    }

    fun getWordAtIndex(index: Int): String {
        return levelData[currentLevelData].levelAnswer[index].toString()
    }

    fun getLetterPosition(text: String): Int {
        val levelLetter = levelData[currentLevelData].levelLetter
        for (i in 0 until levelLetter.length) {
            if (levelLetter[i].toString().equals(text, ignoreCase = true)) {
                return i
            }
        }
        return 0
    }

    fun getDoubleLetterInWord(letter: String): Int {
        val currentLetter = levelData[currentLevelData].levelAnswer
        return currentLetter.count { it.toString() == letter }
    }

    fun getWord() = levelData[currentLevelData].levelAnswer

    fun getLetterInWord(letter: String): Boolean {
        return getWord().contains(letter)
    }
}