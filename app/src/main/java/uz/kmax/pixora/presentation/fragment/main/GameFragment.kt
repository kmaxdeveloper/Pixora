package uz.kmax.pixora.presentation.fragment.main

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.view.ContextThemeWrapper
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.ads.AdmobNativeAdsManager
import uz.kmax.pixora.data.ads.AdsManager
import uz.kmax.pixora.data.extension.checkInternet
import uz.kmax.pixora.data.manager.HapticFeedbackManager
import uz.kmax.pixora.data.manager.NetworkManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.data.manager.SoundEffects
import uz.kmax.pixora.databinding.FragmentGameBinding
import uz.kmax.pixora.data.helper.NotificationHelper
import uz.kmax.pixora.data.helper.ReviewHelper
import uz.kmax.pixora.presentation.dialog.HelpDialog
import uz.kmax.pixora.presentation.dialog.SkipLevelDialog
import uz.kmax.pixora.presentation.dialog.WinDialog
import uz.kmax.pixora.presentation.viewmodel.GameViewModel
import javax.inject.Inject

@AndroidEntryPoint
class GameFragment : BaseFragmentNV<FragmentGameBinding>(FragmentGameBinding::inflate) {

    private val gameViewModel: GameViewModel by viewModels()

    private val imageList = ArrayList<AppCompatImageView>()
    private val wordList  = ArrayList<AppCompatButton>()
    private val letterList = ArrayList<AppCompatButton>()

    @Inject lateinit var sharedPref: SharedPref
    @Inject lateinit var adsManager: AdsManager
    @Inject lateinit var soundEffects: SoundEffects
    @Inject lateinit var networkManager: NetworkManager
    @Inject lateinit var hapticFeedbackManager: HapticFeedbackManager

    private val nativeAdsManager = AdmobNativeAdsManager()
    private val helpDialog       = HelpDialog()
    private val skipLevelDialog  = SkipLevelDialog()
    private lateinit var winDialog: WinDialog
    
    private var winDialogShown = false
    private var levelsSolvedInSession = 0

    override fun onViewCreated() {
        winDialog = WinDialog(requireContext())
        imageList.clear()
        imageList.addAll(listOf(binding.img1, binding.img2, binding.img3, binding.img4))

        checkInternet(networkManager) {
            setupAds()
            setupObservers()
            setupActions()
            if (gameViewModel.uiState.value.answerSize == 0) {
                gameViewModel.loadGame()
            }
        }
    }

    private fun setupAds() {
        adsManager.initRewardedAds()
        if (!sharedPref.getNoAdsStatus()) {
            nativeAdsManager.init(binding.nativeAdCard, binding.nativeAdView, binding.yandexBannerView)
            nativeAdsManager.loadNativeAd(requireContext(), adsManager.yandexManager)
        } else {
            binding.nativeAdCard.visibility = View.GONE
        }
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                gameViewModel.uiState.collectLatest { state ->
                    binding.loadingOverlay.isVisible = state.isLoading
                    binding.level.text = getString(R.string.level_placeholder, state.level)
                    binding.coins.text = state.coinCount.toString()

                    // Rasm yuklash
                    if (state.imageUrls.isNotEmpty()) {
                        loadImages(state.imageUrls)
                    }

                    // UI tugmalarni yaratish (agar kerak bo'lsa)
                    if (state.answerSize > 0 && wordList.size != state.answerSize) {
                        createWordSlots(state.answerSize)
                    }
                    if (state.availableLetters.isNotEmpty() && letterList.size != state.availableLetters.size) {
                        createLetterButtons(state.availableLetters.size)
                    }

                    // Tugmalar holatini yangilash
                    if (wordList.size == state.wordSlots.size) {
                        state.wordSlots.forEachIndexed { index, slot ->
                            val btn = wordList[index]
                            btn.text = slot.char?.toString()?.uppercase() ?: ""
                            
                            if (slot.char != null) {
                                btn.setBackgroundResource(R.drawable.word_btn_selector)
                            } else {
                                btn.setBackgroundResource(R.drawable.word_slot_empty)
                            }

                            if (slot.isSuccess) {
                                btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_success))
                                btn.isClickable = false
                            } else if (slot.isError) {
                                btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_danger))
                                btn.isClickable = true
                            } else {
                                btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                                btn.isClickable = slot.char != null
                            }
                        }
                    }

                    if (letterList.size == state.availableLetters.size) {
                        state.availableLetters.forEachIndexed { index, letterItem ->
                            val btn = letterList[index]
                            btn.text = letterItem.char.toString().uppercase()
                            btn.visibility = if (letterItem.isVisible) View.VISIBLE else View.INVISIBLE
                        }
                    }

                    if (state.isShakeError) {
                        soundEffects.play("error")
                        hapticFeedbackManager.vibrateError()
                        shakeWordLayout()
                        gameViewModel.errorAnimationFinished()
                    }

                    if (state.isWin && !winDialogShown) {
                        winDialogShown = true
                        soundEffects.play("success")
                        hapticFeedbackManager.vibrateSuccess()
                        gameViewModel.saveWinImmediately(20) // Darhol natijani saqlash
                        val solvedWord = state.wordSlots.joinToString("") { it.char?.toString() ?: "" }
                        showWin(solvedWord)
                    }

                    if (state.isGameFinished) {
                        navController.navigate(R.id.action_gameFragment_to_endGameFragment)
                    }
                }
            }
        }
    }

    private fun loadImages(urls: List<String>) {
        imageList.forEachIndexed { index, view ->
            if (index < urls.size) {
                Glide.with(this)
                    .load(urls[index])
                    .centerCrop()
                    .placeholder(R.drawable.pixora_corner_25)
                    .error(R.drawable.pixora_corner_25)
                    .into(view)
            } else {
                view.setImageResource(R.drawable.pixora_corner_25)
            }
        }
    }

    private fun createWordSlots(length: Int) {
        binding.wordLayout.removeAllViews()
        wordList.clear()

        val columns = if (length > 7) (length + 1) / 2 else length
        val row1Count = if (length > 7) columns else length
        val row2Count = length - row1Count

        val maxButtonsInRow = maxOf(row1Count, row2Count)
        val screenWidthPx = resources.displayMetrics.widthPixels
        val availableWordWidthPx = screenWidthPx - dpToPx(28)
        val marginPx = dpToPx(4)
        val btnSizePx = (availableWordWidthPx / maxButtonsInRow) - (marginPx * 2)

        val row1 = createHorizontalRow()
        val row2 = if (row2Count > 0) createHorizontalRow() else null

        for (i in 0 until length) {
            val btn = AppCompatButton(ContextThemeWrapper(requireContext(), R.style.wordBtn), null, 0).apply {
                layoutParams = LinearLayout.LayoutParams(btnSizePx, btnSizePx).also {
                    it.setMargins(marginPx, marginPx, marginPx, marginPx)
                }
                setBackgroundResource(R.drawable.word_slot_empty)
                setOnClickListener { 
                    soundEffects.play("click")
                    hapticFeedbackManager.vibrateClick()
                    gameViewModel.onWordSlotClicked(i) 
                }
            }
            wordList.add(btn)
            if (i < row1Count) row1.addView(btn) else row2?.addView(btn)
        }

        binding.wordLayout.addView(row1)
        row2?.let { binding.wordLayout.addView(it) }
    }

    private fun createLetterButtons(totalLetters: Int) {
        binding.letterLayout.removeAllViews()
        letterList.clear()
        
        val perRow = (totalLetters + 1) / 2
        val screenWidthPx = resources.displayMetrics.widthPixels
        val availableWidthPx = screenWidthPx - dpToPx(24)
        val keyboardWidthPx = availableWidthPx - dpToPx(62)
        val marginPx = dpToPx(3)
        val letterSizePx = (keyboardWidthPx / perRow) - (marginPx * 2)

        val helperSizePx = letterSizePx * 1.1f
        val helperSizeInt = helperSizePx.toInt()
        
        binding.btnHelp.layoutParams = LinearLayout.LayoutParams(helperSizeInt, helperSizeInt).apply {
            bottomMargin = dpToPx(6)
        }
        binding.btnClearWords.layoutParams = LinearLayout.LayoutParams(helperSizeInt, helperSizeInt)

        val row1 = createHorizontalRow()
        val row2 = createHorizontalRow()
        for (i in 0 until totalLetters) {
            val btn = AppCompatButton(ContextThemeWrapper(requireContext(), R.style.letterBtn), null, 0).apply {
                layoutParams = LinearLayout.LayoutParams(letterSizePx, letterSizePx).also {
                    it.setMargins(marginPx, marginPx, marginPx, marginPx)
                }
                setOnClickListener { 
                    soundEffects.play("click")
                    hapticFeedbackManager.vibrateClick()
                    val letterItem = gameViewModel.uiState.value.availableLetters.getOrNull(i)
                    if (letterItem != null) {
                        gameViewModel.onLetterClicked(letterItem.id) 
                    }
                }
            }
            letterList.add(btn)
            if (i < perRow) row1.addView(btn) else row2.addView(btn)
        }
        binding.letterLayout.addView(row1)
        binding.letterLayout.addView(row2)
    }

    private fun showFloatingText(targetView: android.view.View, text: String, colorRes: Int) {
        val floatingText = androidx.appcompat.widget.AppCompatTextView(requireContext()).apply {
            this.text = text
            this.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), colorRes))
            this.textSize = 24f
            this.setTypeface(null, android.graphics.Typeface.BOLD)
            layoutParams = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams(
                androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.WRAP_CONTENT,
                androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.WRAP_CONTENT
            )
        }

        binding.root.addView(floatingText)

        targetView.post {
            val location = IntArray(2)
            targetView.getLocationInWindow(location)
            val rootLocation = IntArray(2)
            binding.root.getLocationInWindow(rootLocation)

            val x = location[0] - rootLocation[0] + targetView.width / 2f - 30f // markazga to'g'rilash
            val y = location[1] - rootLocation[1] - 50f // sal tepadan boshlash

            floatingText.x = x
            floatingText.y = y

            floatingText.animate()
                .translationYBy(-150f)
                .alpha(0f)
                .setDuration(1200)
                .withEndAction {
                    binding.root.removeView(floatingText)
                }
                .start()
        }
    }

    private fun createHorizontalRow(): LinearLayout {
        return LinearLayout(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            orientation = LinearLayout.HORIZONTAL
            gravity     = Gravity.CENTER
        }
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    private fun shakeWordLayout() {
        shakeView(binding.wordLayout)
    }

    private fun shakeView(view: android.view.View) {
        view.animate().translationX(15f).setDuration(50).withEndAction {
            view.animate().translationX(-15f).setDuration(50).withEndAction {
                view.animate().translationX(0f).setDuration(50).start()
            }.start()
        }.start()
    }

    private fun showWin(solvedWord: String) {
        val currentLevel = gameViewModel.uiState.value.level
        if (currentLevel == 5 || currentLevel == 10 || currentLevel == 20) {
            ReviewHelper.showReviewDialog(requireActivity())
        }

        winDialog.show(20, adsManager, solvedWord)
        winDialog.setOnRewardAdLoad { onResult ->
            checkInternet(networkManager) {
                adsManager.showRewardedAds(requireActivity()) { reward, status ->
                    onResult(status)
                }
            }
            // Internet yo'q bo'lsa checkInternet o'zi NoInternetDialog ko'rsatadi,
            // lekin onResult false bilan chaqirilmasligi sababli x2 tugmani qayta yoqamiz
            if (!networkManager.isNetworkAvailable()) {
                onResult(false)
            }
        }
        winDialog.setOnNextListener { totalReward -> 
            val extra = totalReward - 20
            if (extra > 0) gameViewModel.giveExtraReward(extra)
            gameViewModel.clearWinState()
            loadNewLevel() 
        }
        winDialog.setOnBackListener { totalReward -> 
            val extra = totalReward - 20
            if (extra > 0) gameViewModel.giveExtraReward(extra)
            gameViewModel.clearWinState()
            navController.navigate(R.id.action_gameFragment_to_menuFragment) 
        }
    }

    private fun loadNewLevel() {
        if (view == null) return
        winDialogShown = false
        levelsSolvedInSession++

        if (levelsSolvedInSession >= 3) {
            levelsSolvedInSession = 0
            adsManager.showAds(requireActivity()) {
                // Ad yopilgandan keyin yoki xato bo'lsa darajani yuklaymiz
                performLevelLoading()
            }
        } else {
            performLevelLoading()
        }
    }

    private fun performLevelLoading() {
        gameViewModel.loadNextLevel { success ->
            if (!success) {
                if (navController.currentDestination?.id == R.id.gameFragment) {
                    navController.navigate(R.id.action_gameFragment_to_endGameFragment)
                }
            }
        }
    }

    private fun setupActions() {
        onFragmentBackPressed { navController.navigate(R.id.action_gameFragment_to_menuFragment) }
        binding.btnBack.setOnClickListener { navController.navigate(R.id.action_gameFragment_to_menuFragment) }
        
        binding.btnClearWords.setOnClickListener { 
            soundEffects.play("click")
            hapticFeedbackManager.vibrateClick()
            gameViewModel.clearAllWords() 
        }
        
        binding.skipLevelBtn.setOnClickListener {
            skipLevelDialog.show(requireContext())
            skipLevelDialog.setOnBackYesListener {
                checkInternet(networkManager) {
                    adsManager.showRewardedAds(requireActivity()) { _, status ->
                        if (status && isAdded && view != null) {
                            gameViewModel.skipLevel()
                            // Skip qilinganda ham WinDialog chiqishi kerak
                            val correctWord = gameViewModel.getCorrectWord()
                            showWin(correctWord)
                        }
                    }
                }
            }
        }
        
        binding.btnHelp.setOnClickListener {
            helpDialog.show(requireContext())
            helpDialog.setOnHelpTypeListener { type ->
                var success = false
                when (type) {
                    1 -> {
                        success = gameViewModel.applyHintOneLetter()
                        if (success) {
                            soundEffects.play("success")
                            hapticFeedbackManager.vibrateSuccess()
                            showFloatingText(binding.helpUi, "-40", R.color.color_danger)
                        }
                    }
                    2 -> {
                        success = gameViewModel.applyHintRemoveWrong()
                        if (success) {
                            soundEffects.play("success")
                            hapticFeedbackManager.vibrateSuccess()
                            showFloatingText(binding.helpUi, "-90", R.color.color_danger)
                        }
                    }
                    3 -> {
                        success = gameViewModel.applyHintShowWin()
                        if (success) {
                            soundEffects.play("success")
                            hapticFeedbackManager.vibrateSuccess()
                            showFloatingText(binding.helpUi, "-180", R.color.color_danger)
                        }
                    }
                    4 -> {
                        // Do'stdan so'rash (Ulashish)
                        success = true
                        shareGameProgress()
                    }
                }
                if (!success) {
                    soundEffects.play("error")
                    hapticFeedbackManager.vibrateError()
                    Toast.makeText(requireContext(), getString(R.string.insufficient_coins), Toast.LENGTH_SHORT).show()
                    shakeView(binding.btnHelp)
                }
            }
        }

        // Zoom image click listeners
        binding.card1.setOnClickListener { showZoomImage(0) }
        binding.card2.setOnClickListener { showZoomImage(1) }
        binding.card3.setOnClickListener { showZoomImage(2) }
        binding.card4.setOnClickListener { showZoomImage(3) }

        binding.btnCloseZoom.setOnClickListener {
            soundEffects.play("click")
            hapticFeedbackManager.vibrateClick()
            binding.zoomOverlay.visibility = View.GONE
        }
    }

    private fun shareGameProgress() {
        try {
            // Skrinshot uchun asosiy konteynerni aniqlaymiz (Rasmlar + Word Slots + Letters)
            // Bizga klaviaturadan Help va Clear tugmalari kerak emas, ularni vaqtincha yashiramiz
            binding.helpUi.visibility = View.INVISIBLE
            
            // Umumiy skrinshot olinadigan View (imagesLayout, wordLayout va letterLayout ni o'z ichiga olgan qism)
            val shareContainer = binding.imagesLayout.parent as View 
            
            val bitmap = android.graphics.Bitmap.createBitmap(shareContainer.width, shareContainer.height, android.graphics.Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            shareContainer.draw(canvas)

            // Tugmalarni darhol qaytaramiz
            binding.helpUi.visibility = View.VISIBLE

            val imagePath = java.io.File(requireContext().cacheDir, "images")
            if (!imagePath.exists()) imagePath.mkdirs()
            
            val newFile = java.io.File(imagePath, "shared_puzzle.png")
            val stream = java.io.FileOutputStream(newFile)
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, stream)
            stream.flush()
            stream.close()

            val contentUri = androidx.core.content.FileProvider.getUriForFile(
                requireContext(),
                "${uz.kmax.pixora.BuildConfig.APPLICATION_ID}.fileprovider",
                newFile
            )

            if (contentUri != null) {
                val shareIntent = android.content.Intent().apply {
                    action = android.content.Intent.ACTION_SEND
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    putExtra(android.content.Intent.EXTRA_STREAM, contentUri)
                    putExtra(android.content.Intent.EXTRA_TEXT, getString(R.string.share_message, gameViewModel.uiState.value.level))
                    type = "image/png"
                }
                startActivity(android.content.Intent.createChooser(shareIntent, "Ask a friend"))
            }
        } catch (e: Exception) {
            binding.helpUi.visibility = View.VISIBLE
            android.util.Log.e("ShareError", "Error: ${e.message}", e)
            Toast.makeText(requireContext(), "Error sharing", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showZoomImage(index: Int) {
        val urls = gameViewModel.uiState.value.imageUrls
        val url = urls.getOrNull(index)
        if (url.isNullOrEmpty()) return
        
        soundEffects.play("click")
        Glide.with(this)
            .load(url)
            .into(binding.zoomImage)
        binding.zoomOverlay.visibility = View.VISIBLE
    }
}
