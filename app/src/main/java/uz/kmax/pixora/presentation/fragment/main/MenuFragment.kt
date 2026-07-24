package uz.kmax.pixora.presentation.fragment.main

import android.util.Log
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageView
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.recyclerview.widget.GridLayoutManager
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.ads.AdsManager
import uz.kmax.pixora.data.extension.checkInternet
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.data.helper.DialogHelper
import uz.kmax.pixora.data.manager.MusicPlayer
import uz.kmax.pixora.data.manager.NetworkManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.data.manager.SoundEffects
import uz.kmax.pixora.databinding.DialogDailyRewardBinding
import uz.kmax.pixora.databinding.FragmentMenuBinding
import uz.kmax.pixora.domain.level.LevelData
import uz.kmax.pixora.domain.user.UserData
import uz.kmax.pixora.presentation.adapter.DailyRewardAdapter
import uz.kmax.pixora.presentation.adapter.RewardDay
import uz.kmax.pixora.presentation.adapter.RewardStatus
import uz.kmax.pixora.presentation.dialog.ExitDialog
import com.google.android.material.snackbar.Snackbar
import android.view.ViewGroup
import javax.inject.Inject

@AndroidEntryPoint
class MenuFragment : BaseFragmentNV<FragmentMenuBinding>(FragmentMenuBinding::inflate) {

    @Inject lateinit var firebaseManager: FirebaseManager
    @Inject lateinit var sharedPref: SharedPref
    @Inject lateinit var soundEffects: SoundEffects
    @Inject lateinit var adsManager: AdsManager
    @Inject lateinit var musicPlayer: MusicPlayer
    @Inject lateinit var networkManager: NetworkManager

    private var level = 1
    private var isFirstLoad = true
    private lateinit var exitDialog: ExitDialog

    override fun onViewCreated() {
        adsManager.init()
        exitDialog = ExitDialog(requireContext())
        musicPlayer.start()
        refreshLocalUI()

        if (isFirstLoad) {
            isFirstLoad = false
            checkInternet(networkManager) {
                syncUserData {
                    loadDataFromServer(level)
                    checkDailyReward()
                }
            }
        }
        
        binding.play.setOnClickListener {
            soundEffects.play("click")
            checkInternet(networkManager) {
                adsManager.showAds(requireActivity()) {
                    if (navController.currentDestination?.id == R.id.menuFragment) {
                        navController.navigate(R.id.action_menuFragment_to_gameFragment)
                    }
                }
            }
        }

        binding.btnDailyReward.setOnClickListener {
            soundEffects.play("click")
            openDailyRewardDialogManually()
        }

        binding.gameSettingBtn.setOnClickListener {
            soundEffects.play("click")
            if (navController.currentDestination?.id == R.id.menuFragment) {
                navController.navigate(R.id.action_menuFragment_to_settingsFragment)
            }
        }

        binding.gameShopBtn.setOnClickListener {
            soundEffects.play("click")
            if (navController.currentDestination?.id == R.id.menuFragment) {
                navController.navigate(R.id.action_menuFragment_to_shopFragment)
            }
        }

        binding.gameProfileBtn.setOnClickListener {
            soundEffects.play("click")
            val userLoginStatus = sharedPref.getUserLoginStatus()
            val userId = sharedPref.getUserToken() ?: ""
            
            if (navController.currentDestination?.id == R.id.menuFragment) {
                if (userLoginStatus && userId.isNotEmpty()) {
                    navController.navigate(R.id.action_menuFragment_to_profileFragment)
                } else {
                    navController.navigate(R.id.action_menuFragment_to_userRegisterFragment)
                }
            }
        }

        exitDialog.setOnExitListener {
            activity?.finish()
        }

        onFragmentBackPressed {
            exitDialog.show()
        }

        // Play tugmasi animatsiyasi (Breathing effect)
        val scaleDown = android.animation.ObjectAnimator.ofPropertyValuesHolder(
            binding.play,
            android.animation.PropertyValuesHolder.ofFloat("scaleX", 1.08f),
            android.animation.PropertyValuesHolder.ofFloat("scaleY", 1.08f)
        )
        scaleDown.duration = 800
        scaleDown.repeatCount = android.animation.ObjectAnimator.INFINITE
        scaleDown.repeatMode = android.animation.ObjectAnimator.REVERSE
        scaleDown.start()
    }

    private fun loadDataFromServer(level: Int) {
        val imageViews = listOf(binding.img1, binding.img2, binding.img3, binding.img4)
        
        firebaseManager.readData("Level/Level$level", LevelData::class.java) { data, error ->
            if (view != null && isAdded) {
                if (data != null) {
                    binding.level.text = getString(R.string.level_placeholder, level)
                    loadImagesToViews(data.imageList, imageViews)
                } else {
                    // Agar bu level topilmasa - Bazadagi eng oxirgi mavjud darajani bir marta so'raymiz
                    loadLastActualLevel()
                    Log.e("FirebaseError", "Level $level not found, loading last available.")
                }
            }
        }
    }

    private fun loadLastActualLevel() {
        val imageViews = listOf(binding.img1, binding.img2, binding.img3, binding.img4)
        // Rekursiya o'rniga Firebase'dan oxirgi bitta levelni so'raymiz
        firebaseManager.getLevels(1, 1000) { allLevels ->
            if (view != null && isAdded && allLevels.isNotEmpty()) {
                val lastLevelData = allLevels.last()
                binding.level.text = getString(R.string.max_level)
                loadImagesToViews(lastLevelData.imageList, imageViews)
            }
        }
    }

    private fun loadImagesToViews(urls: List<String>, views: List<AppCompatImageView>) {
        urls.forEachIndexed { index, url ->
            if (index < views.size) {
                Glide.with(this)
                    .load(url)
                    .centerCrop()
                    .placeholder(R.drawable.pixora_corner_20)
                    .error(R.drawable.image_clear)
                    .into(views[index])
            }
        }
    }

    private fun syncUserData(onComplete: () -> Unit) {
        val userId = sharedPref.getUserToken() ?: ""
        if (userId.isNotEmpty()) {
            firebaseManager.readData("Users/$userId", UserData::class.java) { user, _ ->
                if (user != null) {
                    sharedPref.setCoinCount(user.coins)
                    sharedPref.setLevelStatus(user.userLevel)
                    sharedPref.setPremiumStatus(user.isPremium)
                    sharedPref.setNoAdsStatus(user.isNoAds)
                    sharedPref.setUnlockedAchievements(user.achievementsData)

                    if (view != null) {
                        binding.coinCount.text = user.coins.toString()
                        binding.level.text = getString(R.string.level_placeholder, user.userLevel)
                    }
                    level = user.userLevel
                }
                onComplete()
            }
        } else {
            onComplete()
        }
    }

    override fun onResume() {
        super.onResume()
        musicPlayer.start()
        // O'yindan yoki boshqa ekrandan qaytganda UI ni yangilaymiz
        refreshLocalUI()
    }

    /**
     * SharedPref'dan coin va leverni qayta o'qib, UI'ga yozadi.
     * onViewCreated va onResume'da chaqiriladi.
     */
    private fun refreshLocalUI() {
        level = sharedPref.getLevelStatus()
        binding.level.text = getString(R.string.level_placeholder, level)
        binding.coinCount.text = sharedPref.getCoinCount().toString()
    }

    private fun checkDailyReward() {
        // UX: Ilovani ilk bor o'rnatgan yangi foydalanuvchiga (Level 1) darrov bonus chiqarmaymiz
        // Bu uni bezovta qilishi mumkin. Kamida bitta level yutsin yoki keyingi kun kirsin.
        val currentLevel = sharedPref.getLevelStatus()
        val lastRewardDay = sharedPref.getLastRewardDay()
        
        if (currentLevel <= 1 && lastRewardDay == -1) {
            return
        }

        val localOffset = java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis())
        val currentAbsoluteDay = ((System.currentTimeMillis() + localOffset) / (1000 * 60 * 60 * 24)).toInt()
        val canClaim = currentAbsoluteDay > lastRewardDay

        if (canClaim) {
            // Silliqroq chiqishi uchun 1.5 soniya kechikish bilan chiqaramiz
            binding.root.postDelayed({
                if (view != null && isAdded) {
                    var streak = sharedPref.getDailyRewardStreak()
                    if (lastRewardDay != -1 && currentAbsoluteDay - lastRewardDay > 1) {
                        streak = 1
                    }
                    if (streak > 7) streak = 1
                    showDailyRewardDialog(streak, currentAbsoluteDay, true)
                }
            }, 1500)
        }
    }

    private fun openDailyRewardDialogManually() {
        val localOffset = java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis())
        val currentAbsoluteDay = ((System.currentTimeMillis() + localOffset) / (1000 * 60 * 60 * 24)).toInt()
        val lastRewardDay = sharedPref.getLastRewardDay()
        val canClaim = currentAbsoluteDay > lastRewardDay
        
        var streak = sharedPref.getDailyRewardStreak()
        if (canClaim) {
            if (lastRewardDay != -1 && currentAbsoluteDay - lastRewardDay > 1) streak = 1
            if (streak > 7) streak = 1
        }
        
        showDailyRewardDialog(streak, currentAbsoluteDay, canClaim)
    }

    private fun showDailyRewardDialog(streak: Int, currentAbsoluteDay: Int, canClaim: Boolean) {
        val dialog = Dialog(requireContext())
        val dialogBinding = DialogDailyRewardBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            attributes?.windowAnimations = R.style.BottomDialogAnim // Silliq ochilish animatsiyasi
        }

        dialogBinding.btnClose.setOnClickListener {
            soundEffects.play("click")
            dialog.dismiss()
        }

        val rewardAmount = streak * 50 // 1-kun 50, 2-kun 100...

        // 7 kunlik ro'yxatni shakllantirish
        val drawables = listOf(
            R.drawable.image_leaf_coin,
            R.drawable.image_leaf_coin,
            R.drawable.image_shop_leaf_pack_1,
            R.drawable.image_shop_leaf_pack_2,
            R.drawable.image_shop_leaf_pack_3,
            R.drawable.image_shop_leaf_pack_4,
            R.drawable.image_shop_star_pack_1
        )

        val todayDay = if (canClaim) streak else (if (streak == 1) 7 else streak - 1)

        val daysList = mutableListOf<RewardDay>()
        for (i in 1..7) {
            val amount = i * 50
            val status = if (canClaim) {
                when {
                    i < todayDay -> RewardStatus.CLAIMED
                    i == todayDay -> RewardStatus.CURRENT
                    else -> RewardStatus.UPCOMING
                }
            } else {
                if (i <= todayDay) RewardStatus.CLAIMED else RewardStatus.UPCOMING
            }
            daysList.add(RewardDay(i, amount, status, drawables[i - 1]))
        }

        // RecyclerView va Adapter
        val adapter = DailyRewardAdapter(daysList) { clickedItem ->
            when (clickedItem.status) {
                RewardStatus.CLAIMED -> {
                    Toast.makeText(requireContext(), getString(R.string.reward_already_claimed), Toast.LENGTH_SHORT).show()
                }
                RewardStatus.CURRENT -> {
                    Toast.makeText(requireContext(), getString(R.string.tap_to_claim), Toast.LENGTH_SHORT).show()
                }
                RewardStatus.UPCOMING -> {
                    val daysLeft = clickedItem.day - todayDay
                    val text = if(daysLeft == 1) getString(R.string.bonus_available_tomorrow) else getString(R.string.bonus_in_n_days, daysLeft)
                    Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show()
                }
            }
        }
        val layoutManager = GridLayoutManager(requireContext(), 3)
        // 7-kun o'rtada katta bo'lishi uchun span size (3 column bo'lsa, 7-item 3 ta joy oladi)
        layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return if (position == 6) 3 else 1
            }
        }
        dialogBinding.rvDailyRewards.layoutManager = layoutManager
        dialogBinding.rvDailyRewards.adapter = adapter

        if (canClaim) {
            dialogBinding.btnClaim.text = getString(R.string.claim_n_coins, rewardAmount)
            dialogBinding.btnClaim.visibility = android.view.View.VISIBLE
            dialogBinding.txtTimer.visibility = android.view.View.GONE

            dialogBinding.btnClaim.setOnClickListener {
                dialogBinding.btnClaim.isEnabled = false // ⛔ Double-click exploit oldini olish
                soundEffects.play("success")
                
                // Saqlash (Database va Pref update ni animatsiya tugagach qilamiz)
                sharedPref.setLastRewardDay(currentAbsoluteDay)
                sharedPref.setDailyRewardStreak(streak + 1)

                dialog.dismiss()

                animateFlyingCoins {
                    // 1. Optimistic Update (Local first)
                    val newCoinLocal = sharedPref.getCoinCount() + rewardAmount
                    sharedPref.setCoinCount(newCoinLocal)
                    refreshLocalUI()

                    // 2. Background Sync
                    val userId = sharedPref.getUserToken() ?: ""
                    if (userId.isNotEmpty()) {
                        firebaseManager.addCoinsTransaction(userId, rewardAmount) { success, serverCoinCount ->
                            if(success && serverCoinCount != null) {
                                sharedPref.setCoinCount(serverCoinCount.toInt())
                                refreshLocalUI()
                            }
                        }
                    }
                }
            }
        } else {
            dialogBinding.btnClaim.visibility = android.view.View.GONE
            dialogBinding.txtTimer.visibility = android.view.View.VISIBLE
            
            // Taymer hisoblash
            val calendar = java.util.Calendar.getInstance()
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
            calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
            calendar.set(java.util.Calendar.MINUTE, 0)
            calendar.set(java.util.Calendar.SECOND, 0)
            val midnight = calendar.timeInMillis

            val timer = object : android.os.CountDownTimer(midnight - System.currentTimeMillis(), 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val h = (millisUntilFinished / 3600000)
                    val m = (millisUntilFinished % 3600000) / 60000
                    val s = (millisUntilFinished % 60000) / 1000
                    dialogBinding.txtTimer.text = getString(R.string.next_bonus_timer, h, m, s)
                }
                override fun onFinish() {
                    dialogBinding.txtTimer.text = getString(R.string.bonus_ready)
                }
            }
            timer.start()
            
            dialog.setOnDismissListener { timer.cancel() }
        }

        dialog.setCancelable(!canClaim) // Faqat olish mumkin bo'lmasa yopish mumkin bo'ladi
        DialogHelper.showWithoutNavigation(dialog)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.show()
    }

    private fun animateFlyingCoins(onFinish: () -> Unit) {
        val currentBinding = if (view != null) binding else null
        if (currentBinding == null) {
            onFinish() // Animatsiyasiz davom etamiz
            return
        }

        val root = currentBinding.root
        val startX = resources.displayMetrics.widthPixels / 2f
        val startY = resources.displayMetrics.heightPixels / 2f

        val targetView = currentBinding.coinsContainer
        val targetLocation = IntArray(2)
        targetView.getLocationInWindow(targetLocation)
        
        val rootLocation = IntArray(2)
        root.getLocationInWindow(rootLocation)

        val targetX = targetLocation[0].toFloat() - rootLocation[0] + targetView.width / 4f
        val targetY = targetLocation[1].toFloat() - rootLocation[1] + targetView.height / 4f

        val coinCount = 10 
        var completedAnimations = 0

        for (i in 0 until coinCount) {
            val coin = AppCompatImageView(requireContext()).apply {
                setImageResource(R.drawable.image_leaf_coin)
                layoutParams = android.view.ViewGroup.LayoutParams(70, 70) 
                x = startX
                y = startY
                alpha = 0f
            }
            root.addView(coin)

            val randomXOffset = (Math.random() - 0.5) * 300
            val randomYOffset = (Math.random() - 0.5) * 300

            coin.animate()
                .alpha(1f)
                .translationXBy(randomXOffset.toFloat())
                .translationYBy(randomYOffset.toFloat())
                .setDuration(450)
                .setStartDelay((i * 60).toLong())
                .setInterpolator(android.view.animation.DecelerateInterpolator())
                .withEndAction {
                    // Har bir bosqichda fragment mavjudligini tekshiramiz
                    if (view == null) return@withEndAction

                    coin.animate()
                        .x(targetX)
                        .y(targetY)
                        .setDuration(800)
                        .setInterpolator(android.view.animation.AccelerateInterpolator())
                        .withEndAction {
                            if (view != null) {
                                root.removeView(coin)
                                soundEffects.play("click") 
                                completedAnimations++
                                if (completedAnimations == coinCount) {
                                    onFinish()
                                }
                            }
                        }.start()
                }.start()
        }
    }
}
