package uz.kmax.pixora.data.manager

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import uz.kmax.pixora.R
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicPlayer @Inject constructor(
    @ApplicationContext val context: Context,
    private val sharedPref: SharedPref
) : AudioManager.OnAudioFocusChangeListener {

    private var mediaPlayer: MediaPlayer? = null
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null

    /**
     * Musiqani boshlash. Audio Focus orqali tizim bilan bog'lanadi.
     */
    fun start() {
        if (!sharedPref.getMusicStatus()) return

        if (requestAudioFocus()) {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer.create(context, R.raw.game_background_sound)
                mediaPlayer?.isLooping = true
                
                // AudioAttributes orqali tizimga bu o'yin musiqasi ekanligini bildiramiz
                val attributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                mediaPlayer?.setAudioAttributes(attributes)
                
                updateVolume()
            }

            if (mediaPlayer?.isPlaying == false) {
                mediaPlayer?.start()
            }
        }
    }

    /**
     * Ovozni tizim balandligiga moslab yangilash.
     * MediaPlayer STREAM_MUSIC oqimida bo'lgani uchun tizim ovozi o'zgarganda avtomatik moslashadi.
     */
    fun updateVolume() {
        val appVolumeSetting = sharedPref.getMusicVolume() / 100f // 0.0 - 1.0
        // O'yin ichidagi sozlama tizimning hardware ovoziga ko'paytma (gain) sifatida qo'llaniladi
        mediaPlayer?.setVolume(appVolumeSetting, appVolumeSetting)
    }

    /**
     * Slider yoki boshqa boshqaruv orqali ovozni o'zgartirish
     */
    fun setVolume(volume: Float) {
        sharedPref.setMusicVolume(volume)
        updateVolume()
    }

    override fun onAudioFocusChange(focusChange: Int) {
        when (focusChange) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                updateVolume()
                if (sharedPref.getMusicStatus()) mediaPlayer?.start()
            }
            AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                pause()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                // Bildirishnoma kelganda musiqani 10% gacha pasaytirish
                mediaPlayer?.setVolume(0.1f, 0.1f)
            }
        }
    }

    private fun requestAudioFocus(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build())
                .setOnAudioFocusChangeListener(this)
                .build()
            audioManager.requestAudioFocus(focusRequest!!) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(this, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    fun pause() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        }
    }

    fun stop() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        // Focusni bo'shatish
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(this)
        }
    }

    fun refreshSettings() {
        if (sharedPref.getMusicStatus()) start() else pause()
        updateVolume()
    }
}
