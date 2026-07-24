package uz.kmax.pixora.presentation.fragment.tools

import android.widget.Toast
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.data.manager.MusicPlayer
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.data.manager.SoundEffects
import uz.kmax.pixora.databinding.FragmentSettingsBinding
import uz.kmax.pixora.presentation.dialog.ResetProgressDialog
import javax.inject.Inject

@AndroidEntryPoint
class SettingsFragment : BaseFragmentNV<FragmentSettingsBinding>(FragmentSettingsBinding::inflate) {

    @Inject lateinit var musicPlayer: MusicPlayer
    @Inject lateinit var soundEffects: SoundEffects
    @Inject lateinit var sharedPref: SharedPref
    @Inject lateinit var firebaseManager: FirebaseManager

    private val resetDialog by lazy { ResetProgressDialog() }

    override fun onViewCreated() {
        setupUI()
        setupListeners()

        binding.btnBack.setOnClickListener {
            soundEffects.play("click")
            navController.navigate(R.id.action_settingsFragment_to_menuFragment)
        }

        onFragmentBackPressed {
            soundEffects.play("click")
            navController.navigate(R.id.action_settingsFragment_to_menuFragment)
        }
    }

    private fun setupUI() {
        binding.switchMusic.isChecked = sharedPref.getMusicStatus()
        binding.switchSfx.isChecked = sharedPref.getSFXStatus()

        val currentLang = sharedPref.getLanguage()
        binding.tvCurrentLanguage.text = when(currentLang) {
            "uz" -> getString(R.string.language_uzbek)
            "ru" -> getString(R.string.language_russian)
            else -> getString(R.string.language_english)
        }
    }

    private fun setupListeners() {
        // Musiqa on/off
        binding.switchMusic.setOnCheckedChangeListener { _, isOn ->
            sharedPref.setMusicStatus(isOn)
            musicPlayer.refreshSettings() // Biz yaratgan "aqlli" metod
            soundEffects.play("click")
        }

        // SFX on/off
        binding.switchSfx.setOnCheckedChangeListener { _, isOn ->
            sharedPref.setSFXStatus(isOn)
            soundEffects.play("click")
        }

        // Reset Game (Progressni o'chirish)
        binding.btnReset.setOnClickListener {
            soundEffects.play("click")
            resetDialog.show(requireContext())
            resetDialog.setOnConfirmListener {
                resetGameProgress()
            }
        }

        // Language Selection
        binding.cardLanguage.setOnClickListener {
            soundEffects.play("click")
            showLanguageDialog()
        }

        // Privacy Policy
        binding.cardPrivacy.setOnClickListener {
            soundEffects.play("click")
            openPrivacyPolicy()
        }
    }

    private fun openPrivacyPolicy() {
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
        intent.data = android.net.Uri.parse("https://kmaxdeveloper.github.io/pixora-privacy-policy") // Bu yerga haqiqiy havola qo'yiladi
        startActivity(intent)
    }

    private fun showLanguageDialog() {
        val languages = arrayOf(
            getString(R.string.language_uzbek), 
            getString(R.string.language_english), 
            getString(R.string.language_russian)
        )
        val codes = arrayOf("uz", "en", "ru")
        
        val currentLang = sharedPref.getLanguage()
        val checkedItem = codes.indexOf(currentLang).takeIf { it != -1 } ?: 1

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.language_title))
            .setSingleChoiceItems(languages, checkedItem) { dialog, which ->
                val selectedCode = codes[which]
                if (selectedCode != currentLang) {
                    sharedPref.setLanguage(selectedCode, requireContext())
                    requireActivity().recreate() 
                }
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.close)) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun resetGameProgress() {
        val userId = sharedPref.getUserToken() ?: ""
        
        sharedPref.setLevelStatus(1)
        sharedPref.setCoinCount(50)
        
        if (userId.isNotEmpty()) {
            firebaseManager.writeData("Users/$userId/coins", 50) { _, _ -> }
            firebaseManager.writeData("Users/$userId/userLevel", 1) { _, _ -> }
        }

        Toast.makeText(requireContext(), getString(R.string.progress_reset_success), Toast.LENGTH_SHORT).show()
        navController.navigate(R.id.action_settingsFragment_to_menuFragment)
    }
}
