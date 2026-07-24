package uz.kmax.pixora.presentation.fragment.welcome

import android.os.CountDownTimer
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.manager.NotificationScheduler
import uz.kmax.pixora.databinding.FragmentSplashBinding

/**
 * SplashFragment — ilovani ishga tushirishda 2 soniya ko'rsatiladi.
 * Internet nazorati MainActivity darajasida boshqariladi (global NoInternetDialog).
 * Bu yerda checkInternet ishlatilmaydi — aks holda internet yo'qda splash'da qotib qoladi.
 */
@AndroidEntryPoint
class SplashFragment : BaseFragmentNV<FragmentSplashBinding>(FragmentSplashBinding::inflate) {

    override fun onViewCreated() {
        NotificationScheduler.scheduleDailyNotification(requireContext())
        
        // Deep Link tekshiruvi: Agar boshqa sahifaga yo'naltirilgan bo'lsak, taymerni ishlatmaymiz
        if (navController.currentDestination?.id != R.id.splashFragment) {
            return
        }

        startTimer()
    }

    private fun startTimer() {
        object : CountDownTimer(2000, 100) {
            override fun onFinish() {
                if (isAdded) {
                    navController.navigate(R.id.action_splashFragment_to_menuFragment)
                }
            }
            override fun onTick(value: Long) {}
        }.start()
    }
}
