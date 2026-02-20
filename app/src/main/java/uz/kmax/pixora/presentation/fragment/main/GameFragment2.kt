package uz.kmax.pixora.presentation.fragment.main

import android.graphics.Bitmap
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.children
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.extension.ImageLoader
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.databinding.FragmentGameBinding
import uz.kmax.pixora.domain.level.ImageData
import uz.kmax.pixora.domain.level.LevelData
import uz.kmax.pixora.presentation.dialog.CoinMarketDialog
import uz.kmax.pixora.presentation.dialog.HelpDialog
import javax.inject.Inject

@AndroidEntryPoint
class GameFragment2 : BaseFragmentNV<FragmentGameBinding>(FragmentGameBinding::inflate) {

    /**
     * O'yin mexanikasi
     * 1 word = 40 coin
     * keraksiz wordlar = 90
     * kunlik bepul hint = 1
     *
     */

    private var imageList : ArrayList<AppCompatImageView> = ArrayList()
    private var wordList : ArrayList<AppCompatButton> = ArrayList()
    private var letterList : ArrayList<AppCompatButton> = ArrayList()
    private var helpDialog = HelpDialog()
    private lateinit var firebaseManager : FirebaseManager
    private var level = 1
    @Inject lateinit var sharedPref: SharedPref
    private var levelData : ArrayList<LevelData> = ArrayList()
    private var imageLoadedData : ArrayList<Bitmap> = ArrayList()
    // Resume Data Fields
    private var resumeWordStaticList : ArrayList<Int> = ArrayList()
    private val resumeLetterList = ArrayList<Int>()
    private val resumeWordList = ArrayList<String>()
    private var coin = 0
    private var wordCheck: String = ""
    private var check = true
    private var clean = false
    private var currentWord = ""

    override fun onViewCreated() {
        firebaseManager = FirebaseManager()
        level = sharedPref.getLevelStatus()
        coin = sharedPref.getCoinCount()

        onFragmentBackPressed {
            navController.navigate(R.id.action_gameFragment_to_menuFragment)
        }

        if (sharedPref.getResume()) {
            resumeLetterList.addAll(sharedPref.getLetterVisibility())
            resumeWordStaticList.addAll(sharedPref.getWordStaticList(currentWord.length))
            resumeWordList.addAll(sharedPref.getAllLetters(currentWord.length))
            resumeLoadDataToView()
        } else {
            loadDataToView()
        }

        loadDataFromFirebase()
        loadImageFromFirebase(level)

        uiButtons()
        loadViews()
        loadDataToView()
    }

    private fun resumeLoadDataToView(){
        for (i in 0 until letterList.size){
            if (resumeLetterList[i] != 1){
                letterList[i].visibility = View.INVISIBLE
            }else{
                letterList[i].visibility = View.VISIBLE
            }
        }

        for (i in 0 until resumeWordList.size){
            if (resumeWordStaticList[i] != 1){
                wordList[i].isClickable = false
            }
            wordList[i].text = resumeWordList[i]
        }
    }

    private fun loadDataToView() {
        for (i in 0 until letterList.size){
//            letterList[i].text = levelData[level].
        }
    }

    private fun loadDataFromFirebase(){
        for (i in 0 until 5){
            firebaseManager.readData("Levels/Level${level+i}", LevelData::class.java){ data, error->
                if (data != null){
                    levelData.add(data)
                }else{
                    Log.d("LEVEL_LOAD_ERROR", "loadDataFromFirebase: $error")
                    Toast.makeText(requireContext(), "Error ! : $error", Toast.LENGTH_SHORT).show()
                    Toast.makeText(requireContext(), "Error ! load data Level ${level+i}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadDataFromFirebase(level : Int){
        firebaseManager.readData("Levels/Level$level", LevelData::class.java){data, error ->
            if (data != null){
                levelData.add(data)
            }else{
                Log.d("LEVEL_LOAD_ERROR", "loadDataFromFirebase: $error")
                Toast.makeText(requireContext(), "Error ! $error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadImageFromFirebase(level : Int){
        for (i in 1 until 5) {
            ImageLoader.loadImage("Level/Level$level", "img$i.jpg") {data->
                if (data != null) {
                    imageLoadedData.add(data)
                }else{
                    Log.d("LEVEL_LOAD_ERROR", "loadImageFromFirebase: Error load Image")
                }
            }
        }
    }

    private fun loadViews() {
        for (i in 0 until binding.letterLayout.childCount){
            letterList.add(binding.letterLayout.getChildAt(i) as AppCompatButton)
            letterList[i].setOnClickListener {
                letterClicked(it as AppCompatButton)
            }
        }

        for (i in 0 until binding.imagesLayout.childCount){
            imageList.add(binding.imagesLayout.getChildAt(i) as AppCompatImageView)
        }

        for (i in 0 until binding.wordLayout.childCount){
            wordList.add(binding.wordLayout.getChildAt(i) as AppCompatButton)
            wordList[i].setOnClickListener {
                wordClicked(it as AppCompatButton)
            }
        }
    }

    private fun wordClicked(button : AppCompatButton){

    }

    private fun letterClicked(button : AppCompatButton){

    }

    private fun uiButtons(){
        binding.btnBack.setOnClickListener {
            navController.navigate(R.id.action_gameFragment_to_menuFragment)
        }

        binding.skipLevelBtn.setOnClickListener {
            Toast.makeText(requireContext(), "SKIP LEVEL CLICKED !", Toast.LENGTH_SHORT).show()
        }

        binding.btnClearWords.setOnClickListener {
            Toast.makeText(requireContext(), "CLEAR CLICKED !", Toast.LENGTH_SHORT).show()
        }

        binding.btnHelp.setOnClickListener {
            Toast.makeText(requireContext(), "HELP CLICKED !", Toast.LENGTH_SHORT).show()
            helpDialog.show(requireContext())
        }
    }
}