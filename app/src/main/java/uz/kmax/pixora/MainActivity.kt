package uz.kmax.pixora

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.activityViewModels
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.pixora.data.manager.MusicPlayer
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.databinding.ActivityMainBinding
import uz.kmax.pixora.presentation.viewmodel.SoundViewModel
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject lateinit var musicPlayer : MusicPlayer
    @Inject lateinit var sharedPref: SharedPref

    private lateinit var binding: ActivityMainBinding
    private val controlSoundViewModel: SoundViewModel by viewModels()

    private var musicStatus = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        musicStatus = sharedPref.getMusicStatus()

        if (!musicStatus){
            musicPlayer.stop()
        }
        soundControl()

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars()) // status + nav bar yashiradi
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onResume() {
        super.onResume()
        if (musicStatus) {
            musicPlayer.start()
        }
    }

    override fun onPause() {
        super.onPause()
        if (musicStatus){
            musicPlayer.pause()
        }
    }

    override fun onDestroy() {
        if (musicStatus) {
            musicPlayer.stop()
        }
        super.onDestroy()
    }

    private fun soundControl(){
        controlSoundViewModel.isPlaying.observe(this) { state ->
            if (state == true) {
                musicPlayer.start()
            } else {
                musicPlayer.stop()
            }
        }

        controlSoundViewModel.isSFXPlaying.observe(this) { state ->
            sharedPref.setSFXStatus(state)
        }

        controlSoundViewModel.musicSeek.observe(this) { state ->
            musicPlayer.setVolume(state.toFloat())
        }
    }
}