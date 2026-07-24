package uz.kmax.pixora.data.manager

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import dagger.hilt.android.qualifiers.ApplicationContext
import uz.kmax.pixora.R
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SoundEffects @Inject constructor(
    @ApplicationContext val context: Context,
    private val sharedPref: SharedPref
) {

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(10)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val sounds = mutableMapOf<String, Int>()

    init {
        sounds["click"] = soundPool.load(context, R.raw.btn_sound, 1)
        sounds["success"] = soundPool.load(context, R.raw.sound_success, 1)
        sounds["error"] = soundPool.load(context, R.raw.sound_error, 1)
    }

    /**
     * Ovoz effektini chalish.
     * Sozlamalarni avtomatik tekshiradi.
     */
    fun play(name: String) {
        if (!sharedPref.getSFXStatus()) return

        sounds[name]?.let { soundId ->
            val volume = (sharedPref.getSFXVolume() / 100f) * 0.8f
            soundPool.play(soundId, volume, volume, 1, 0, 1f)
        }
    }
}
