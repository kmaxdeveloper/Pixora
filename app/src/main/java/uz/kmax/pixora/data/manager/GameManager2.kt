package uz.kmax.pixora.data.manager

import android.graphics.Bitmap
import android.util.Log
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.pixora.data.extension.ImageLoader
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.domain.level.LevelData
import java.util.Locale
import javax.inject.Inject

//@AndroidEntryPoint
class GameManager2 {

    private var level = 1
    private var currentLevelData = 0
    private var levelData = ArrayList<LevelData>()
    private var firebaseManager = FirebaseManager()
    //@Inject
//    lateinit var sharedPref: SharedPref

    fun setCurrentLevel(setLevel: Int) {
        level = setLevel
    }

    fun init() {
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
    }

    fun nextLevel() {
        level += 1
    }

    /**
     *  loadNewLevelData() ,
     *
     *  funksiyasi yangi level ma'lumotlarini olib keladi,
     *
     *  faqat +1 level
     *
     *  Hamda yutilgan eski levelni ma'lumotlarini esa o'chirib yuboradi
     *
     *  @kmaxProgrammers @2026
     */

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

    /**
     *  GetImages()
     *
     *  funksiyasi hozirgi o'ynalayotgan levelni rasmlarini
     *
     *  Firebasedan olib keladi
     *
     *  Funksiya ArrayListda Bitmap qiymatini qaytaradi
     */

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
        for (i in 0 until levelData.size) {
            if (levelData[i].level == level) {
                return levelData[i]
            }
        }
        return null
    }

    fun getWordSize() = levelData[currentLevelData].levelAnswer.length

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
        var sum = 0
        for (i in 0 until currentLetter.length) {
            if (currentLetter[i].toString() == letter) {
                sum += 1
            }
        }
        return sum
    }

    fun getWord() = levelData[currentLevelData].levelAnswer

    fun getLetterInWord(letter: String): Boolean {
        for (i in 0 until getWordSize()) {
            if (getWord()[i].toString() == letter) {
                return true
            }
        }
        return false
    }
}