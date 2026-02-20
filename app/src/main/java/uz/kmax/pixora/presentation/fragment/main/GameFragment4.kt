package uz.kmax.pixora.presentation.fragment.main

import android.graphics.Color
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.view.ContextThemeWrapper
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.ads.AdmobNativeAdsManager
import uz.kmax.pixora.data.ads.AdsManager
import uz.kmax.pixora.data.manager.NewGameManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.databinding.FragmentGame2Binding
import uz.kmax.pixora.presentation.dialog.HelpDialog
import uz.kmax.pixora.presentation.dialog.SkipLevelDialog
import uz.kmax.pixora.presentation.dialog.WinDialog
import javax.inject.Inject

@AndroidEntryPoint
class GameFragment4 : BaseFragmentNV<FragmentGame2Binding>(FragmentGame2Binding::inflate) {

    @Inject lateinit var sharedPref: SharedPref
    @Inject lateinit var adsManager: AdsManager

    // Views lists
    private val imageList = ArrayList<AppCompatImageView>()
    private val wordList = ArrayList<AppCompatButton>() // Javob kataklari
    private val letterList = ArrayList<AppCompatButton>() // Harflar banki

    // Managers & Dialogs
    private lateinit var newGameManager: NewGameManager
    private val nativeAdsManager = AdmobNativeAdsManager()
    private val helpDialog = HelpDialog()
    private val skipLevelDialog = SkipLevelDialog()
    private lateinit var winDialog: WinDialog

    // Game State
    private var level = 1
    private var coin = 0

    override fun onViewCreated() {
        // 1. Loading holati
        binding.loadingOverlay.isVisible = true

        level = sharedPref.getLevelStatus()
        coin = sharedPref.getCoinCount()
        winDialog = WinDialog(requireContext())

        setupManagers()
        setupActions()
    }

    private fun setupManagers() {
        newGameManager = NewGameManager(this)
        newGameManager.setLevel(level)

        newGameManager.init { status ->
            if (status) {
                initGameUI()
                // Loadingni silliq o'chiramiz
                binding.loadingOverlay.postDelayed({ binding.loadingOverlay.isVisible = false }, 500)
            } else {
                Toast.makeText(context, "Internet error!", Toast.LENGTH_SHORT).show()
            }
        }

        adsManager.init()
        adsManager.initRewardedAds()
        //nativeAdsManager.init(binding.nativeAdCard, binding.nativeAdView) // Native reklamani yoqish
        nativeAdsManager.loadNativeAd(requireContext())
    }

    private fun initGameUI() {
        imageList.clear()
        imageList.addAll(listOf(binding.img1, binding.img2, binding.img3, binding.img4))
        renderLevel()
    }

    private fun renderLevel() {
        binding.level.text = "Level $level"
        binding.coins.text = coin.toString()

        // 1. Javob kataklarini chizish
        createWordSlots(newGameManager.getAnswerSize())

        // 2. Harflar bankini chizish
        createLetterButtons()

        // 3. Rasmlarni yuklash
        newGameManager.loadImagesToView(imageList, newGameManager.getImageListData())

        // 4. Agar resume bo'lsa (logika shu yerda bo'ladi)
        // restoreGameState()
    }

    private fun createWordSlots(length: Int) {
        binding.wordLayout.removeAllViews()
        wordList.clear()

        // Kataklar sig'ishiga qarab 1 yoki 2 qator qilamiz
        val row1 = createResponsiveRow()
        val row2 = createResponsiveRow()

        for (i in 0 until length) {
            val btn = AppCompatButton(ContextThemeWrapper(requireContext(), R.style.wordBtn), null, 0)

            // MOSLASHUVCHAN PARAMETRLAR
            val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            params.setMargins(4, 4, 4, 4) // Tugmalar orasida masofa
            btn.layoutParams = params

            btn.setOnClickListener { wordClicked(it as AppCompatButton) }
            wordList.add(btn)

            if (i < 6) row1.addView(btn) else row2.addView(btn)
        }

        binding.wordLayout.addView(row1)
        if (length > 6) binding.wordLayout.addView(row2)
    }

    private fun createLetterButtons() {
        binding.letterLayout.removeAllViews()
        letterList.clear()

        val row1 = createResponsiveRow()
        val row2 = createResponsiveRow()

        // Managerdan kelgan harflar soniga qarab (crashni oldini olgan holda)
        val lettersCount = try { 12 } catch (e: Exception) { 10 }

        for (i in 0 until lettersCount) {
            try {
                val char = newGameManager.getLetterAtIndex(i)
                val btn = AppCompatButton(ContextThemeWrapper(requireContext(), R.style.letterBtn), null, 0)

                // HAR BIR TUGMA EKRANNI TENG BO'LIB OLADI
                val params = LinearLayout.LayoutParams(0, dpToPx(55), 1f)
                params.setMargins(6, 6, 6, 6)
                btn.layoutParams = params

                btn.text = char
                btn.setOnClickListener { letterClicked(it as AppCompatButton) }
                letterList.add(btn)

                if (i < lettersCount / 2) row1.addView(btn) else row2.addView(btn)
            } catch (e: Exception) { break }
        }

        binding.letterLayout.addView(row1)
        binding.letterLayout.addView(row2)
    }

    // Qator yaratish uchun yordamchi funksiya
    private fun createResponsiveRow(): LinearLayout {
        return LinearLayout(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            weightSum = 6f // Har bir qatorda max 6 ta tugma uchun joy
        }
    }

    // DP ni PIXEL ga o'tkazish (o'lchamlar aniq chiqishi uchun)
    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    // --- O'yin Logikasi (Core Logic) ---

    private fun letterClicked(button: AppCompatButton) {
        if (!button.isVisible) return

        // Birinchi bo'sh katakni topamiz
        val emptySlot = wordList.find { it.text.isEmpty() }

        if (emptySlot != null) {
            // Animatsiya bilan matnni o'tkazish
            emptySlot.text = button.text
            // Qaysi button bosilganini saqlab qo'yamiz (Reference)
            emptySlot.tag = button
            button.visibility = View.INVISIBLE

            // Tekshirish
            if (wordList.all { it.text.isNotEmpty() }) {
                if (checkWin()) {
                    next()
                } else {
                    // Xato bo'lsa qizil qilib ko'rsatish (optsiya)
                    wordList.forEach { it.setTextColor(Color.RED) }
                    binding.wordLayout.postDelayed({
                        wordList.forEach { it.setTextColor(ContextCompat.getColor(requireContext(), R.color.black)) } // Default rang
                    }, 500)
                }
            }
        }
    }

    private fun wordClicked(button: AppCompatButton) {
        // Agar tugma "Lock" qilingan bo'lsa (Hint orqali), uni bosib bo'lmaydi
        if (!button.isClickable) return

        if (button.text.isNotEmpty()) {
            val originalLetterBtn = button.tag as? AppCompatButton
            originalLetterBtn?.visibility = View.VISIBLE

            button.text = ""
            button.tag = null

            // Xatolik rangi qolgan bo'lsa tozalash
            button.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
        }
    }

    private fun checkWin(): Boolean {
        val typedWord = wordList.joinToString("") { it.text.toString() }
        val correctWord = newGameManager.getWordData()
        return typedWord.equals(correctWord, ignoreCase = true)
    }

    private fun next() {
        winDialog.show(20, adsManager)
        var currentReward = 20

        winDialog.setOnRewardAdLoad { onWin ->
            adsManager.showRewardedAds(requireActivity()) { reward, status ->
                if (status) {
                    currentReward = reward
                    onWin()
                }
            }
        }

        winDialog.setOnNextListener {
            coin += currentReward
            level++
            sharedPref.setCoinCount(coin)
            sharedPref.setLevelStatus(level)
            loadNewLevel()
        }

        winDialog.setOnBackListener {
            coin += currentReward
            level++
            sharedPref.setCoinCount(coin)
            sharedPref.setLevelStatus(level)
            navController.navigate(R.id.action_gameFragment_to_menuFragment)
        }
    }

    private fun loadNewLevel() {
        binding.loadingOverlay.isVisible = true
        newGameManager.setLevel(level)
        newGameManager.nextLevel {
            renderLevel()
            binding.loadingOverlay.isVisible = false
        }
    }

    // --- Buttons & Hints ---

    private fun uiButtons() {
        binding.btnBack.setOnClickListener {
            navController.navigate(R.id.action_gameFragment_to_menuFragment)
        }

        binding.btnClearWords.setOnClickListener {
            wordList.forEach { if(it.isClickable) wordClicked(it) }
        }

        binding.skipLevelBtn.setOnClickListener {
            skipLevelDialog.show(requireContext())
            skipLevelDialog.setOnBackYesListener {
                adsManager.showRewardedAds(requireActivity()) { _, status ->
                    if (status) {
                        level++
                        sharedPref.setLevelStatus(level)
                        loadNewLevel()
                    } else {
                        Toast.makeText(requireContext(), "Reklama ko'rilmadi", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        binding.btnHelp.setOnClickListener {
            helpDialog.show(requireContext())
            helpDialog.setOnHelpTypeListener { type ->
                // Coin tekshiruvi kerak bo'lsa shu yerga qo'shasan
                // if (coin >= narx) { ... }
                when (type) {
                    1 -> applyHintOneLetter()
                    2 -> applyHintRemoveWrong()
                    3 -> next()
                }
            }
        }
    }

    // 1. Hint: Bitta to'g'ri harfni ochish va joyiga mixlash
    private fun applyHintOneLetter() {
        val answer = newGameManager.getWordData().uppercase()

        // 1. Hali ochilmagan birinchi indeksni topamiz
        var targetIndex = -1
        for (i in wordList.indices) {
            if (wordList[i].isClickable) { // Agar allaqachon hint bilan ochilmagan bo'lsa
                // Agar foydalanuvchi to'g'ri yozgan bo'lsa, uni shunchaki qulflaymiz
                if (wordList[i].text.toString() == answer[i].toString()) {
                    wordList[i].isClickable = false
                    wordList[i].setTextColor(Color.parseColor("#4CAF50")) // Yashil
                    continue
                }
                targetIndex = i
                break
            }
        }

        if (targetIndex != -1) {
            val targetChar = answer[targetIndex].toString()

            // Bu harfni Bankdan (LetterList) qidiramiz
            var sourceBtn = letterList.find { it.isVisible && it.text == targetChar }

            // Agar bankda ko'rinmasa (demak u noto'g'ri joyda ishlatilgan)
            if (sourceBtn == null) {
                // Noto'g'ri joylashtirilgan katakni topamiz
                val wrongSlot = wordList.find { it.isClickable && it.text == targetChar }
                if (wrongSlot != null) {
                    sourceBtn = wrongSlot.tag as AppCompatButton // Asl egasini topamiz
                    wordClicked(wrongSlot) // Uni bo'shatamiz
                }
            }

            // Harfni joyiga qo'yamiz
            if (sourceBtn != null) {
                // Avval shu katakda boshqa narsa turgan bo'lsa bo'shatamiz
                if (wordList[targetIndex].text.isNotEmpty()) {
                    wordClicked(wordList[targetIndex])
                }

                wordList[targetIndex].text = targetChar
                wordList[targetIndex].tag = sourceBtn
                wordList[targetIndex].isClickable = false // MUHIM: Qulflaymiz
                wordList[targetIndex].setTextColor(Color.parseColor("#4CAF50"))
                sourceBtn.visibility = View.INVISIBLE

                // Hint bosilganda ham yutuq bo'lishi mumkin
                if (wordList.all { it.text.isNotEmpty() } && checkWin()) next()
            }
        }
    }

    // 2. Hint: Keraksiz harflarni olib tashlash
    private fun applyHintRemoveWrong() {
        val answer = newGameManager.getWordData().uppercase()

        // Javobdagi harflar sonini sanaymiz (Masalan: APPLE -> A:1, P:2, L:1, E:1)
        val answerCounts = answer.groupingBy { it }.eachCount().toMutableMap()

        // Hozirda to'g'ri joylashgan (locked) harflarni hisobdan ayiramiz
        wordList.forEach { btn ->
            if (!btn.isClickable && btn.text.isNotEmpty()) {
                val char = btn.text.first()
                if (answerCounts.containsKey(char)) {
                    answerCounts[char] = answerCounts[char]!! - 1
                }
            }
        }

        // LetterList bo'ylab yuramiz va ortiqchasini o'chiramiz
        letterList.forEach { btn ->
            if (btn.isVisible) {
                val char = btn.text.first()
                if (answerCounts.containsKey(char) && answerCounts[char]!! > 0) {
                    // Bu harf kerak, hisobdan bitta ayiramiz
                    answerCounts[char] = answerCounts[char]!! - 1
                } else {
                    // Bu harf ortiqcha yoki umuman yo'q -> O'chiramiz
                    btn.visibility = View.INVISIBLE
                }
            }
        }
    }

    private fun setupActions() {
        onFragmentBackPressed { navController.navigate(R.id.action_gameFragment_to_menuFragment) }
        uiButtons()
    }
}