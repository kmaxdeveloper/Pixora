package uz.kmax.pixora

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import uz.kmax.pixora.data.manager.MusicPlayer
import uz.kmax.pixora.data.manager.NetworkManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.data.manager.UpdateManager
import uz.kmax.pixora.databinding.ActivityMainBinding
import uz.kmax.pixora.presentation.dialog.NoInternetDialog
import uz.kmax.pixora.presentation.viewmodel.SoundViewModel
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject lateinit var musicPlayer : MusicPlayer
    @Inject lateinit var sharedPref: SharedPref
    @Inject lateinit var networkManager: NetworkManager

    private lateinit var binding: ActivityMainBinding
    private val controlSoundViewModel: SoundViewModel by viewModels()
    private var noInternetDialog: NoInternetDialog? = null
    private lateinit var updateManager: UpdateManager

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission granted
        } else {
            // Permission denied
        }
    }

    override fun attachBaseContext(newBase: android.content.Context) {
        val prefs = newBase.getSharedPreferences("PIXORA", android.content.Context.MODE_PRIVATE)
        val lang = prefs.getString("LANG", "uz") ?: "uz"
        
        val locale = java.util.Locale(lang)
        java.util.Locale.setDefault(locale)
        
        val configuration = newBase.resources.configuration
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        
        val context = newBase.createConfigurationContext(configuration)
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        askNotificationPermission()
        volumeControlStream = AudioManager.STREAM_MUSIC
        noInternetDialog = NoInternetDialog(this)
        
        updateManager = UpdateManager(this)
        updateManager.checkForUpdates()

        setupNetworkObserver()
        soundControl()

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    private fun setupNetworkObserver() {
        lifecycleScope.launch {
            networkManager.observeNetwork().collectLatest { isAvailable ->
                if (isAvailable) {
                    noInternetDialog?.dismiss()
                } else {
                    noInternetDialog?.show()
                }
            }
        }
        
        noInternetDialog?.setOnRetryListener {
            if (networkManager.isNetworkAvailable()) {
                noInternetDialog?.dismiss()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateManager.resumeUpdate()
        if (sharedPref.getMusicStatus()) {
            musicPlayer.start()
        }
    }

    override fun onPause() {
        super.onPause()
        musicPlayer.pause()
    }

    override fun onDestroy() {
        updateManager.unregisterListener()
        musicPlayer.stop()
        super.onDestroy()
    }

    private fun soundControl(){
        controlSoundViewModel.isPlaying.observe(this) { isOn ->
            if (isOn == true) musicPlayer.start() else musicPlayer.pause()
        }

        controlSoundViewModel.isSFXPlaying.observe(this) { state ->
            sharedPref.setSFXStatus(state)
        }

        controlSoundViewModel.musicSeek.observe(this) { volume ->
            musicPlayer.setVolume(volume.toFloat())
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                // Permission already granted
            } else {
                // Directly ask for the permission
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
