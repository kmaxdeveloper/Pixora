package uz.kmax.pixora.data.helper

import android.app.Dialog
import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager

object DialogHelper {

    fun showWithoutNavigation(dialog: Dialog) {
        dialog.window?.setFlags(
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        )

        hideSystemUI(dialog)
        dialog.window?.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
    }

    private fun hideSystemUI(dialog: Dialog) {
        val window = dialog.window ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // --- Yangi API (Android 11 va undan yuqori) ---
            window.setDecorFitsSystemWindows(false)
            val controller = window.insetsController
            if (controller != null) {
                // Navigatsiya va Status barni yashirish
                controller.hide(WindowInsets.Type.navigationBars() or WindowInsets.Type.statusBars())
                // Foydalanuvchi ekranga tegsa ham navigatsiya qaytib chiqmasligi uchun (Sticky)
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            // --- Eski API (Android 10 va undan past) ---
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
}