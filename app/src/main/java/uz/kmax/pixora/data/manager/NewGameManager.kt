package uz.kmax.pixora.data.manager

import android.util.Log
import androidx.appcompat.widget.AppCompatImageView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import uz.kmax.pixora.R
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.domain.level.LevelData

class NewGameManager(private var fragment: Fragment) {

    private var level: Int = 1
    private var firebaseManager = FirebaseManager()
    private var levelList = ArrayList<LevelData>()
    private var currentLevel = 0

    fun init(levelLoaded: ((status: Boolean) -> Unit)? = null) {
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
        level += 1
        levelList.removeAt(0)
    }

    fun nextLevel(levelLoaded: ((status: Boolean) -> Unit)? = null) {
        if (levelList.size < 4) {
            val newLevel = level + 4
            firebaseManager.getLevels(newLevel, 3) { list ->
                if (list.isNotEmpty()) {
                    levelList.addAll(list)
                    levelLoaded?.invoke(true)
                } else {
                    Log.d("FIREBASE_MANAGER", "nextLevel: load is failed !")
                    levelLoaded?.invoke(false)
                }
            }
        }
    }

    fun loadImagesToView(
        imageList: ArrayList<AppCompatImageView>,
        listUrl: ArrayList<String>
    ) {
        imageList.forEachIndexed { index, view ->
            Glide.with(fragment)
                .load(listUrl[index])
                .centerCrop()
                .placeholder(R.drawable.pixora_corner_25)
                .error(R.drawable.pixora_corner_25)
                .into(view)
        }
    }

    fun getLevelData() = levelList[currentLevel]
    fun getWordData() = levelList[currentLevel].levelAnswer
    fun getLetterData() = levelList[currentLevel].levelLetter
    fun getImageListData() = levelList[currentLevel].imageList
    fun getLevelVisibility() = levelList[currentLevel].levelVisibility
    fun getLevelAnyWay() = levelList[currentLevel].levelAnyWay
    fun getLevel() = levelList[currentLevel].level
    fun getLevelDataIndex(index: Int) = levelList[index]

    fun getAnswerSize() = levelList[currentLevel].levelAnswer.length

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