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
import uz.kmax.pixora.R
import uz.kmax.pixora.data.ads.AdsManager
import uz.kmax.pixora.data.helper.DialogHelper
import uz.kmax.pixora.databinding.DialogWinBinding

class WinDialog(private val context: Context) {

    private var nextClickListener: ((reward: Int) -> Unit)? = null
    private var backClickListener: ((reward: Int) -> Unit)? = null
    private var rewardAdLoader: ((onResult: (Boolean) -> Unit) -> Unit)? = null

    fun setOnNextListener(f: (Int) -> Unit) { nextClickListener = f }
    fun setOnBackListener(f: (Int) -> Unit) { backClickListener = f }
    fun setOnRewardAdLoad(f: (onResult: (Boolean) -> Unit) -> Unit) { rewardAdLoader = f }

    fun show(baseReward: Int, adsManager: AdsManager, solvedWord: String) {
        val dialog = Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val binding = DialogWinBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.parseColor("#A6000000")))
        dialog.setCancelable(false)
        
        dialog.window?.setFlags(
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        )
        hideSystemUI(dialog)
        dialog.window?.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)

        DialogHelper.showWithoutNavigation(dialog)

        var currentReward = baseReward
        binding.lottieRay.playAnimation()
        binding.coinText.text = "+$baseReward"
        binding.txtSolvedWord.text = solvedWord.uppercase()
        dialog.show()

        binding.btnX2.alpha = 0.5f
        binding.btnX2.isEnabled = false

        if (adsManager.admobRewardedAdsReady()) {
            activateX2Button(binding)
        } else {
            binding.root.postDelayed({
                if (adsManager.admobRewardedAdsReady()) activateX2Button(binding)
            }, 2000)
        }

        var adRequestInProgress = false

        binding.btnX2.setOnClickListener {
            if (adRequestInProgress) return@setOnClickListener
            adRequestInProgress = true
            binding.btnX2.isEnabled = false // prevent double click on ad button

            rewardAdLoader?.invoke { success ->
                if (success) {
                    // Ad succeeded, start animation. Disable Next/Back to force watching animation
                    binding.btnNext.isEnabled = false
                    binding.btnBack.isEnabled = false

                    binding.root.postDelayed({
                        binding.btnX2.animate().alpha(0f).setDuration(500)

                        for (i in 0..6) {
                            binding.root.postDelayed({ flyCoin(binding) }, (i * 200).toLong())
                        }

                        binding.root.postDelayed({
                            val oldReward = currentReward
                            currentReward = baseReward * 2
                            animateTextValue(binding.coinText, oldReward, currentReward)
                            
                            // Re-enable Next/Back after animation is done
                            binding.btnNext.isEnabled = true
                            binding.btnBack.isEnabled = true
                            adRequestInProgress = false
                        }, 2500)
                    }, 500)
                } else {
                    // Ad failed or cancelled, re-enable x2 button
                    binding.btnX2.isEnabled = true
                    adRequestInProgress = false
                }
            }
        }

        binding.btnNext.setOnClickListener { 
            binding.btnNext.isEnabled = false
            binding.btnBack.isEnabled = false
            dialog.dismiss()
            nextClickListener?.invoke(currentReward) 
        }
        
        binding.btnBack.setOnClickListener { 
            binding.btnNext.isEnabled = false
            binding.btnBack.isEnabled = false
            dialog.dismiss()
            backClickListener?.invoke(currentReward) 
        }
    }

    private fun flyCoin(binding: DialogWinBinding) {
        val coinSize = dpToPx(40)
        val coin = ImageView(context).apply {
            setImageResource(R.drawable.image_leaf_coin)
            layoutParams = ViewGroup.LayoutParams(coinSize, coinSize)
            elevation = 30f
            alpha = 0f
        }

        val root = binding.root as ViewGroup
        root.addView(coin)

        binding.root.post {
            val startLoc = IntArray(2)
            val endLoc = IntArray(2)

            binding.btnX2.getLocationOnScreen(startLoc)
            binding.coinIcon.getLocationOnScreen(endLoc)

            coin.x = startLoc[0].toFloat() + (binding.btnX2.width / 2)
            coin.y = startLoc[1].toFloat()

            coin.animate()
                .x(endLoc[0].toFloat())
                .y(endLoc[1].toFloat())
                .alpha(1f)
                .scaleX(0.8f)
                .scaleY(0.8f)
                .setDuration(1200)
                .setInterpolator(android.view.animation.AccelerateInterpolator())
                .withEndAction {
                    root.removeView(coin)
                    binding.coinText.animate().scaleX(1.3f).scaleY(1.3f).setDuration(150).withEndAction {
                        binding.coinText.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150)
                    }
                }
                .start()
        }
    }

    private fun animateTextValue(textView: AppCompatTextView, start: Int, end: Int) {
        val animator = ValueAnimator.ofInt(start, end)
        animator.duration = 600
        animator.addUpdateListener { anim -> textView.text = "+${anim.animatedValue}" }
        animator.start()
    }

    private fun dpToPx(dp: Int): Int = (dp * context.resources.displayMetrics.density).toInt()

    private fun hideSystemUI(dialog: Dialog) {
        val window = dialog.window ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.apply {
                hide(WindowInsets.Type.navigationBars() or WindowInsets.Type.statusBars())
                systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)
        }
    }

    private fun activateX2Button(binding: DialogWinBinding) {
        binding.btnX2.isEnabled = true
        binding.btnX2.alpha = 1f
        
        val scaleDown = android.animation.ObjectAnimator.ofPropertyValuesHolder(
            binding.btnX2,
            android.animation.PropertyValuesHolder.ofFloat("scaleX", 1.05f),
            android.animation.PropertyValuesHolder.ofFloat("scaleY", 1.05f)
        )
        scaleDown.duration = 800
        scaleDown.repeatCount = android.animation.ObjectAnimator.INFINITE
        scaleDown.repeatMode = android.animation.ObjectAnimator.REVERSE
        scaleDown.start()
    }
}
