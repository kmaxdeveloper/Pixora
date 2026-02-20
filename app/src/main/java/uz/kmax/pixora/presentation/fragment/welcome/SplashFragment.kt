package uz.kmax.pixora.presentation.fragment.welcome

import android.os.CountDownTimer
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.databinding.FragmentSplashBinding

class SplashFragment : BaseFragmentNV<FragmentSplashBinding>(FragmentSplashBinding::inflate) {
    override fun onViewCreated() {
        object : CountDownTimer(2000, 100) {
            override fun onFinish() {
                navController.navigate(R.id.action_splashFragment_to_menuFragment)
            }
            override fun onTick(value: Long) {}
        }.start()
    }
}