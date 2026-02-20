package uz.kmax.pixora.presentation.fragment.main

import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.ads.AdmobNativeAdsManager
import uz.kmax.pixora.data.ads.AdsManager
import uz.kmax.pixora.data.manager.NewGameManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.databinding.FragmentGameBinding
import uz.kmax.pixora.presentation.dialog.HelpDialog
import uz.kmax.pixora.presentation.dialog.SkipLevelDialog
import uz.kmax.pixora.presentation.dialog.WinDialog
import javax.inject.Inject

@AndroidEntryPoint
class GameFragment : BaseFragmentNV<FragmentGameBinding>(FragmentGameBinding::inflate) {
    private var imageList: ArrayList<AppCompatImageView> = ArrayList()
    private var wordList: ArrayList<AppCompatButton> = ArrayList()
    private var letterList: ArrayList<AppCompatButton> = ArrayList()
    private var helpDialog = HelpDialog()
    private lateinit var newGameManager: NewGameManager
    private var level = 1
    @Inject
    lateinit var sharedPref: SharedPref

    // Resume Data Fields-------
    private var resumeWordStaticList: ArrayList<Int> = ArrayList()
    private val resumeLetterList = ArrayList<Int>()
    private val resumeWordList = ArrayList<String>()
    private var coin = 0
    private var currentWord = ""
    @Inject
    lateinit var adsManager: AdsManager
    private var nativeAdsManager = AdmobNativeAdsManager()
    private var skipLevelDialog = SkipLevelDialog()
    private lateinit var winDialog: WinDialog

    override fun onViewCreated() {
        ///////////////////////////////////////
        level = sharedPref.getLevelStatus()
        coin = sharedPref.getCoinCount()
        ///////////////////////////////////////
        //
        //
        // /
        newGameManager = NewGameManager(this)
        newGameManager.setLevel(level)
        lifecycleScope.launch(Dispatchers.IO){
            newGameManager.init {status ->
                if (status) {
                    val isResume = sharedPref.getResume()
                    if (isResume) {
                        val letters = sharedPref.getLetterVisibility()
                        val wordStatic = sharedPref.getWordStaticList(currentWord.length)
                        val allLetters = sharedPref.getAllLetters(currentWord.length)

                        lifecycleScope.launch(Dispatchers.Main) {
                            resumeLetterList.addAll(letters)
                            resumeWordStaticList.addAll(wordStatic)
                            resumeWordList.addAll(allLetters)

                            resumeLoadDataToView()
                            newGameManager.loadImagesToView(imageList,newGameManager.getImageListData())
                        }
                    } else {
                        lifecycleScope.launch(Dispatchers.Main) {
                            loadDataToView()
                            newGameManager.loadImagesToView(imageList,newGameManager.getImageListData())
                        }
                    }
                }
            }
        }

        adsManager.init()
        adsManager.initRewardedAds()
        nativeAdsManager.init(binding.nativeAdCard,binding.nativeAdView)
        nativeAdsManager.loadNativeAd(requireContext())
        winDialog = WinDialog(requireContext())

        onFragmentBackPressed {
            navController.navigate(R.id.action_gameFragment_to_menuFragment)
        }
        loadViews()

        uiButtons()
    }

    private fun resumeLoadDataToView() {
        for (i in 0 until letterList.size) {
            if (resumeLetterList[i] != 1) {
                letterList[i].visibility = View.INVISIBLE
                letterList[i].text = newGameManager.getLetterAtIndex(i)
            } else {
                letterList[i].visibility = View.VISIBLE
                letterList[i].text = newGameManager.getLetterAtIndex(i)
            }
        }

        for (i in 0 until resumeWordList.size) {
            if (resumeWordStaticList[i] != 1) {
                wordList[i].isClickable = false
            }
            wordList[i].text = resumeWordList[i]
        }

        newGameManager.loadImagesToView(imageList,newGameManager.getImageListData())
    }

    private fun loadDataToView() {
        for (i in 0 until letterList.size) {
            letterList[i].text = newGameManager.getLetterAtIndex(i)
            letterList[i].isClickable = true
            letterList[i].visibility = View.VISIBLE
        }

        binding.level.text = "Level $level"
        binding.coins.text = coin.toString()

        for (i in 0 until wordList.size) {
            wordList[i].text = ""
            if (i < newGameManager.getAnswerSize()) {
                wordList[i].visibility = View.VISIBLE
                wordList[i].isClickable = true
            } else {
                wordList[i].visibility = View.GONE
                wordList[i].isClickable = true
            }
        }

        if (newGameManager.getAnswerSize() < 5){
            binding.con2.visibility = View.GONE
        }else{
            binding.con2.visibility = View.VISIBLE
        }

        newGameManager.loadImagesToView(imageList,newGameManager.getImageListData())
    }

    private fun loadViews() {
        for (i in 0 until binding.letterLayout.childCount) {
            letterList.add(binding.letterLayout.getChildAt(i) as AppCompatButton)
            letterList[i].setOnClickListener {
                letterClicked(it as AppCompatButton)
            }
        }

        for (i in 0 until binding.imagesLayout.childCount) {
            imageList.add(binding.imagesLayout.getChildAt(i) as AppCompatImageView)
        }

        for (i in 0 until binding.con1.childCount) {
            wordList.add(binding.con1.getChildAt(i) as AppCompatButton)
        }

        for (i in 0 until binding.con2.childCount) {
            wordList.add(binding.con2.getChildAt(i) as AppCompatButton)
        }

        for (i in 0 until wordList.size){
            wordList[i].setOnClickListener {
                wordClicked(it as AppCompatButton)
            }
        }
    }

    private fun wordClicked(button: AppCompatButton) {
        if (button.isClickable) {
            for (i in 0 until letterList.size){
                if (letterList[i].text == button.text && !letterList[i].isVisible) {
                    letterList[i].visibility =
                        View.VISIBLE
                    button.text = ""
                    break
                }
            }
        }
    }

    private fun letterClicked(button: AppCompatButton) {
        if (button.isVisible) {
            for (i in 0 until wordList.size) {
                if (wordList[i].text == "" && wordList[i].isVisible) {
                    wordList[i].text = button.text
                    button.visibility = View.INVISIBLE
                    break
                }
            }
            if (check()) {
                next()
            }
        }
    }

    private fun next() {
        winDialog.show(20, adsManager)
        var rewardD = 20

        winDialog.setOnRewardAdLoad { onWin ->
            adsManager.showRewardedAds(requireActivity()) { reward, adsStatus ->
                if (adsStatus) {
                    rewardD = reward
                    onWin()
                }
            }
        }

        winDialog.setOnNextListener {
            coin += rewardD
            level += 1
            sharedPref.setCoinCount(coin)
            sharedPref.setLevelStatus(level)
            newGameManager.nextLvl()
            newGameManager.nextLevel()
            loadDataToView()
        }

        winDialog.setOnBackListener {
            coin += rewardD
            level += 1
            sharedPref.setCoinCount(coin)
            sharedPref.setLevelStatus(level)
            navController.navigate(R.id.action_gameFragment_to_menuFragment)
        }
    }

    private fun uiButtons() {
        binding.btnBack.setOnClickListener {
            navController.navigate(R.id.action_gameFragment_to_menuFragment)
        }

        binding.skipLevelBtn.setOnClickListener {
            skipLevelDialog.show(requireContext())
            skipLevelDialog.setOnBackYesListener {
                adsManager.showRewardedAds(requireActivity()) { _, adsStatus ->
                    Log.d("PIXORA_ADS", "ADS Status : $adsStatus")
                    if (adsStatus) {
                        newGameManager.nextLevel()
                        loadDataToView()
                    } else {
                        Log.d("PIXORA_ADS", " ADS Error : ${false}")
                        Toast.makeText(
                            requireContext(),
                            "Ads notShowed ! Error",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        binding.btnClearWords.setOnClickListener {
            for (i in 0 until wordList.size) {
                if (wordList[i].isClickable) {
                    wordList[i].text = ""
                }
            }

            for (i in 0 until letterList.size) {
                if (!letterList[i].isVisible) {
                    letterList[i].visibility = View.VISIBLE
                }
            }
        }

        binding.btnHelp.setOnClickListener {
            Toast.makeText(requireContext(), "HELP CLICKED !", Toast.LENGTH_SHORT).show()
            helpDialog.show(requireContext())

            helpDialog.setOnHelpTypeListener { type ->
                when (type) {
                    1 -> {
                        for (i in 0 until wordList.size) {
                            if (wordList[i].isClickable && wordList[i].isVisible) {
                                wordList[i].text = newGameManager.getWordAtIndex(i)
                                wordList[i].isClickable = false
                            }
                        }
                    }

                    2 -> {
                        for (i in 0 until letterList.size) {
                            if (!newGameManager.getLetterInWord(letterList[i].text.toString())) {
                                letterList[i].visibility = View.INVISIBLE
                            } else {
                                if (newGameManager.getDoubleLetterInWord(letterList[i].text.toString()) > 1) {
                                    var doubleLetterCount =
                                        newGameManager.getDoubleLetterInWord(letterList[i].text.toString())
                                    for (j in 0 until letterList.size) {
                                        if (letterList[i].text == letterList[j].text && doubleLetterCount == 0) {
                                            letterList[j].visibility = View.INVISIBLE
                                        } else {
                                            doubleLetterCount -= 1
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        next()
                    }
                }
            }
        }
    }

    private fun check(): Boolean {
        var word = ""
        for (i in 0 until wordList.size) {
            if (wordList[i].isVisible) {
                word += wordList[i].text
            }
        }
        Log.d("WORD_CHECK", "check: $word answer: ${newGameManager.getWordData()}")
        return word == newGameManager.getWordData().lowercase()
    }
}