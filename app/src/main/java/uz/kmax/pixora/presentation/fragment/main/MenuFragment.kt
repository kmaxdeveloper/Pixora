package uz.kmax.pixora.presentation.fragment.main

import android.util.Log
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageView
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.ads.AdsManager
import uz.kmax.pixora.data.extension.ImageLoader
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.data.manager.SoundEffects
import uz.kmax.pixora.databinding.FragmentMenuBinding
import uz.kmax.pixora.domain.level.LevelData
import javax.inject.Inject

@AndroidEntryPoint
class MenuFragment : BaseFragmentNV<FragmentMenuBinding>(FragmentMenuBinding::inflate) {

    private lateinit var firebaseManager: FirebaseManager
    private lateinit var sharedPref: SharedPref
    @Inject lateinit var soundEffects: SoundEffects
    private var level = 1
    @Inject lateinit var adsManager: AdsManager

    override fun onViewCreated() {
        sharedPref = SharedPref(requireContext())
        firebaseManager = FirebaseManager()
        level = sharedPref.getLevelStatus()
        adsManager.init()

        binding.level.text = "Level $level"
        binding.coinCount.text = sharedPref.getCoinCount().toString()

        loadDataFromServer(level)
        binding.play.setOnClickListener {
            soundEffects.play("click")

            adsManager.showAds(requireActivity()){
                navController.navigate(R.id.action_menuFragment_to_gameFragment)
            }
        }

        // Ads - Code
        adsManager.setOnAdDismissListener {
            navController.navigate(R.id.action_menuFragment_to_gameFragment)
        }
        // Ads - Code

        binding.gameSettingBtn.setOnClickListener {
            soundEffects.play("click")
            navController.navigate(R.id.action_menuFragment_to_settingsFragment)
        }

        binding.gameShopBtn.setOnClickListener {
            soundEffects.play("click")
            navController.navigate(R.id.action_menuFragment_to_shopFragment)
        }

        binding.gameProfileBtn.setOnClickListener {
            soundEffects.play("click")
            Toast.makeText(requireContext(), "COMING SOON !", Toast.LENGTH_SHORT).show()
            val userLoginStatus = sharedPref.getUserLoginStatus()
            val username = sharedPref.getUserName()!!
            if (userLoginStatus && username.isNotEmpty()){
                navController.navigate(R.id.action_menuFragment_to_profileFragment)
            }else{
                navController.navigate(R.id.action_menuFragment_to_userRegisterFragment)
            }
        }

        onFragmentBackPressed {
            activity?.finish()
        }
    }

    private fun loadDataFromServer(level : Int){
        val imageList = ArrayList<AppCompatImageView>()
        for (i in 0 until binding.levelImages.childCount){
            imageList.add(binding.levelImages.getChildAt(i) as AppCompatImageView)
        }

        firebaseManager.readData("Level/Level$level", LevelData::class.java){data, string ->
            if (data != null){
                Log.d("FIREBASE_LOADED", "loadDataFromServer: is loaded")
                data.imageList.forEachIndexed { index, url ->
                    Log.d("FIREBASE_LOADED", "loadDataFromServer: is loaded \n index $index data-> $url")
                    Glide.with(this)
                        .load(url)
                        .centerCrop()
                        .placeholder(R.drawable.pixora_corner_20)
                        .error(R.drawable.image_clear)
                        .into(imageList[index])
                }
            }else{
                Log.d("FIREBASE_ERROR", "loadDataFromServer: $string")
                Toast.makeText(requireContext(), "Error ! $string", Toast.LENGTH_SHORT).show()
            }
        }
    }
}