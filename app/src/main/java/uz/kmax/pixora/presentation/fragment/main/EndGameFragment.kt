package uz.kmax.pixora.presentation.fragment.main

import dagger.hilt.android.AndroidEntryPoint
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.manager.SoundEffects
import uz.kmax.pixora.databinding.FragmentEndGameBinding
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class EndGameFragment : BaseFragmentNV<FragmentEndGameBinding>(FragmentEndGameBinding::inflate) {

    @Inject lateinit var soundEffects: SoundEffects

    override fun onViewCreated() {
        showKonfetti()
        soundEffects.play("success")

        binding.btnBackToMenu.setOnClickListener {
            soundEffects.play("click")
            navController.navigate(R.id.action_endGameFragment_to_menuFragment)
        }

        onFragmentBackPressed {
            navController.navigate(R.id.action_endGameFragment_to_menuFragment)
        }
    }

    private fun showKonfetti() {
        val party = Party(
            speed = 0f,
            maxSpeed = 30f,
            damping = 0.9f,
            spread = 360,
            colors = listOf(0xfce18a, 0xff726d, 0xf4306d, 0xb48def),
            position = Position.Relative(0.5, 0.3),
            emitter = Emitter(duration = 100, TimeUnit.MILLISECONDS).max(100)
        )
        binding.konfettiView.start(party)
    }
}