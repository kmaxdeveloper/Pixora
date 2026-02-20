package uz.kmax.pixora.presentation.fragment.tools

import androidx.activity.viewModels
import androidx.fragment.app.activityViewModels
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.builtins.ShortArraySerializer
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.manager.MusicPlayer
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.data.manager.SoundEffects
import uz.kmax.pixora.databinding.FragmentSettingsBinding
import uz.kmax.pixora.presentation.viewmodel.SoundViewModel
import javax.inject.Inject
import kotlin.getValue

@AndroidEntryPoint
class SettingsFragment : BaseFragmentNV<FragmentSettingsBinding>(FragmentSettingsBinding::inflate) {

    @Inject lateinit var musicPlayer: MusicPlayer
    @Inject lateinit var soundEffects: SoundEffects
    @Inject lateinit var sharedPref: SharedPref
    private val controlSoundViewModel: SoundViewModel by activityViewModels()

    override fun onViewCreated() {
        setupMusicControls()
        setupSfxControls()

        onFragmentBackPressed {
            soundEffects.play("click")
            navController.navigate(R.id.action_settingsFragment_to_menuFragment)
        }

        binding.btnReset.setOnClickListener {
            soundEffects.play("click")
            navController.navigate(R.id.action_settingsFragment_to_menuFragment)
        }
    }

    private fun setupMusicControls() {
        binding.switchMusic.isChecked = sharedPref.getMusicStatus()
        //binding.musicSeek.progress = sharedPref.getMusicVolume().toInt()


        binding.switchMusic.setOnCheckedChangeListener { _, isOn ->
            sharedPref.setMusicStatus(isOn)
            controlSoundViewModel.isPlaying.value = isOn
            if (isOn) musicPlayer.start() else musicPlayer.pause()
        }


//        binding.musicSeek.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
//            override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
//                val vol = progress / 100f
//                musicPlayer.setVolume(vol)
//                sharedPref.setMusicVolume(progress.toFloat())
//                controlSoundViewModel.musicSeek.value = vol.toInt()
//            }
//            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
//            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
//        })
    }


    private fun setupSfxControls() {
        binding.switchSfx.isChecked = sharedPref.getSFXStatus()

        binding.switchSfx.setOnCheckedChangeListener { _, isOn ->
            controlSoundViewModel.isSFXPlaying.value = isOn
            sharedPref.setSFXStatus(isOn)
        }
    }
}