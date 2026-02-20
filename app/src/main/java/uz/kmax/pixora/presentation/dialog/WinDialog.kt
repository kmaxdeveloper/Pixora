package uz.kmax.pixora.presentation.dialog

import android.animation.ValueAnimator
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.ImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.view.isVisible
import uz.kmax.pixora.R
import uz.kmax.pixora.data.ads.AdsManager
import uz.kmax.pixora.data.helper.DialogHelper
import uz.kmax.pixora.databinding.DialogWinBinding

class WinDialog(private val context: Context) {

    private var nextClickListener: ((reward: Int) -> Unit)? = null
    private var backClickListener: ((reward: Int) -> Unit)? = null
    private var rewardAdLoader: ((onRewardEarned: () -> Unit) -> Unit)? = null

    // Listenerlar
    fun setOnNextListener(f: (Int) -> Unit) { nextClickListener = f }
    fun setOnBackListener(f: (Int) -> Unit) { backClickListener = f }
    fun setOnRewardAdLoad(f: (onWin: () -> Unit) -> Unit) { rewardAdLoader = f }

    fun show(baseReward: Int, adsManager: AdsManager) {
        val dialog = Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val binding = DialogWinBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(false)
        dialog.window?.setFlags(
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        )

        hideSystemUI(dialog)
        dialog.window?.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)

        DialogHelper.showWithoutNavigation(dialog)

        var currentReward = baseReward

        // 1. Boshlang'ich holat
        binding.lottieRay.playAnimation()
        binding.coinText.text = "+$baseReward"
        dialog.show()

        binding.btnX2.alpha = 0.5f
        binding.btnX2.isEnabled = false

        if (adsManager.admobRewardedAdsReady()) {
            activateX2Button(binding)
        } else {
            checkAdAvailability(binding,adsManager)
        }


        // 2. X2 Tugmasi (Reklama va Tangalar uchishi)
        binding.btnX2.setOnClickListener {
            rewardAdLoader?.invoke {
                // 1. Reklama yopilgach, 1 soniya kutamiz (UI o'ziga kelishi uchun)
                binding.root.postDelayed({

                    binding.btnX2.isEnabled = false
                    binding.btnX2.animate().alpha(0f).setDuration(500)

                    // 2. Tangalarni bittalab, oraliq masofa bilan chiqaramiz
                    for (i in 0..6) {
                        binding.root.postDelayed({
                            flyCoin(binding)
                        }, (i * 300).toLong()) // Har bir tanga orasida 0.3 soniya farq
                    }

                    // 3. Raqamlar aylanishini hamma tangalar yetib borganda boshlaymiz
                    // (6-tanga * 300ms) + 1500ms animatsiya = taxminan 3300ms
                    binding.root.postDelayed({
                        val oldReward = currentReward
                        currentReward = baseReward * 2
                        animateTextValue(binding.coinText, oldReward, currentReward)
                    }, 3000)

                }, 1000) // Reklamadan qaytgandagi eng muhim delay!
            }
        }

        // 3. Next Tugmasi
        binding.btnNext.setOnClickListener {
            dialog.dismiss()
            nextClickListener?.invoke(currentReward)
        }

        // 4. Back Tugmasi
        binding.btnBack.setOnClickListener {
            dialog.dismiss()
            backClickListener?.invoke(currentReward)
        }
    }

    // Tilla uchish animatsiyasi
    private fun flyCoin(binding: DialogWinBinding) {
        val coin = ImageView(context).apply {
            setImageResource(R.drawable.image_leaf_coin)
            // Tangani o'lchamini kattaroq qilamiz, ko'rinishi oson bo'lsin
            layoutParams = ViewGroup.LayoutParams(250, 250)
            elevation = 20f // Hammasidan ustida turishi shart!
            alpha = 0f
        }

        val root = binding.root as ViewGroup
        root.addView(coin)

        // View-lar tayyor bo'lishi uchun post qilamiz
        binding.root.post {
            val startLoc = IntArray(2)
            val endLoc = IntArray(2)

            // Ekranga nisbatan aniq koordinatalarni olish
            binding.btnX2.getLocationOnScreen(startLoc)
            binding.coinIcon.getLocationOnScreen(endLoc)

            // Dialog ichidagi koordinataga o'girish (chunki Dialog fullscreen)
            val startX = startLoc[0].toFloat() + (binding.btnX2.width / 4)
            val startY = startLoc[1].toFloat()

            val endX = endLoc[0].toFloat() + (binding.coinIcon.width / 4)
            val endY = endLoc[1].toFloat()

            coin.x = startX
            coin.y = startY

            // ANIMATSIYA: Sekin va trayektoriya bilan
            coin.animate()
                .x(endX)
                .y(endY)
                .alpha(1f)
                .scaleX(0.7f)
                .scaleY(0.7f)
                .setDuration(1500) // 1.5 soniya - juda sekin va aniq ko'rinadi
                .setInterpolator(android.view.animation.AccelerateDecelerateInterpolator())
                .withEndAction {
                    root.removeView(coin)
                    // Matn "sakrashi"
                    binding.coinText.animate().scaleX(1.4f).scaleY(1.4f).setDuration(200).withEndAction {
                        binding.coinText.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200)
                    }
                }
                .start()
        }
    }

    // Sonlarni animatsiya bilan o'zgartirish
    private fun animateTextValue(textView: AppCompatTextView, start: Int, end: Int) {
        textView.post {
            val animator = ValueAnimator.ofInt(start, end)
            animator.duration = 800
            animator.addUpdateListener { anim ->
                val v = anim.animatedValue.toString()
                textView.text = "+$v"
                Log.d("WIN_DIALOG", "Animation Text Working ! ")
                // Majburiy chizdirish
                textView.invalidate()
            }
            animator.start()
        }
    }

    private fun hideSystemUI(dialog: Dialog) {
        val window = dialog.window ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            val controller = window.insetsController
            if (controller != null) {
                controller.hide(WindowInsets.Type.navigationBars() or WindowInsets.Type.statusBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_FULLSCREEN
                    )
        }
    }

    private fun checkAdAvailability(binding: DialogWinBinding,adsManager: AdsManager) {
        binding.root.postDelayed({
            if (adsManager.admobRewardedAdsReady()) {
                activateX2Button(binding)
            } else {
                // Agar hali ham yuklanmagan bo'lsa, yana 2 soniya kutib ko'rish mumkin
                // (Lekin foydalanuvchi uzoq kutib qolmasligi kerak)
            }
        }, 2000)
    }

    private fun activateX2Button(binding: DialogWinBinding) {
        binding.btnX2.isEnabled = true
        binding.btnX2.animate()
            .alpha(1f) // Xiralikni yo'qotamiz
            .scaleX(1.1f).scaleY(1.1f) // Bir marta "puls" beramiz
            .setDuration(300)
            .withEndAction {
                binding.btnX2.animate().scaleX(1f).scaleY(1f).setDuration(200)
            }
            .start()
    }
}
