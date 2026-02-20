package uz.kmax.pixora.presentation.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SoundViewModel : ViewModel() {
    val isPlaying = MutableLiveData<Boolean>()
    val musicSeek = MutableLiveData<Int>()
    val isSFXPlaying = MutableLiveData<Boolean>()
}