package uz.kmax.pixora.presentation.fragment.main

import android.util.Log
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import org.jetbrains.annotations.ApiStatus
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.adapter.AchievementsAdapter
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.data.firebase.FirestoreManager
import uz.kmax.pixora.data.manager.EmailKeyManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.databinding.FragmentProfileBinding
import uz.kmax.pixora.domain.user.AchievementsData
import uz.kmax.pixora.domain.user.UserData
import uz.kmax.pixora.presentation.dialog.LogoutDialog
import javax.inject.Inject
import kotlin.math.log

@AndroidEntryPoint
class ProfileFragment : BaseFragmentNV<FragmentProfileBinding>(FragmentProfileBinding::inflate) {

    @Inject lateinit var sharedPref: SharedPref
    private lateinit var firebaseManager: FirebaseManager
    private var logoutDialog = LogoutDialog()
    private val adapter by lazy{ AchievementsAdapter() }

    override fun onViewCreated() {
        val uuidToken = sharedPref.getUserToken()
        firebaseManager = FirebaseManager()

        binding.recycleView.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recycleView.isNestedScrollingEnabled = true
        binding.recycleView.setHasFixedSize(true)

        val achievements = listOf(
            AchievementsData(R.drawable.image_achievements, "First Win", true),
            AchievementsData(R.drawable.image_profile, "Collector", false),
            AchievementsData(R.drawable.image_back, "Back Game", true),
            AchievementsData(R.drawable.image_google, "Account", false),
            AchievementsData(R.drawable.image_shop, "First Shop", false),
            AchievementsData(R.drawable.image_clear, "Clear Reward", false)
        )
        val list = ArrayList<AchievementsData>()

        list.addAll(achievements)

        adapter.setOnItemSendListener {
            if (it.isUnlocked){
                Toast.makeText(requireContext(), "Bu yutuq olingan !", Toast.LENGTH_SHORT).show()
            }else{
                Toast.makeText(requireContext(), "Bu yutuq olinmagan !", Toast.LENGTH_SHORT).show()
            }
        }

        binding.recycleView.adapter = adapter

        adapter.setItems(list)

        binding.btnBack.setOnClickListener {
            navController.navigate(R.id.action_profileFragment_to_menuFragment)
        }

        onFragmentBackPressed {
            navController.navigate(R.id.action_profileFragment_to_menuFragment)
        }

        binding.btnLogout.setOnClickListener {
            logoutDialog.show(requireContext())
            logoutDialog.setOnBackYesListener {
                sharedPref.apply {
                    setUserToken("")
                    setUserName("")
                    setUserLoginStatus(false)
                }
                navController.navigate(R.id.action_profileFragment_to_menuFragment)
                Toast.makeText(requireContext(), "Tizimdan muaffaqiyatli chiqildi !", Toast.LENGTH_SHORT).show()
            }
        }

        firebaseManager.readData("Users/$uuidToken", UserData::class.java){ user, error->
            if (user != null){
                setDataToView(user)
            }else{
                Log.d("FirebaseLog", "Firebase RTDB Error : $error")
            }
        }
    }

    fun setDataToView(user: UserData){
        binding.userName.text = user.userName
        val email = EmailKeyManager.fromSafeKey(user.email)
        binding.userEmail.text = email
        binding.userLevel.text = " ${user.userLevel}"
        if (user.userStatus){
            binding.userStatus.text = " active"
        }else{
            binding.userStatus.text = " inactive"
        }
        binding.userCoin.text = " ${user.coinCount}"
        if (user.premiumStatus){
            binding.userPremium.text = " yes"
        }else{
            binding.userPremium.text = " no"
        }
        binding.userAchievements.text = " ${user.achievementsData.size}"
        Glide.with(this)
            .load(user.imageUrl)
            .circleCrop()
            .placeholder(R.drawable.image_profile)
            .error(R.drawable.image_profile)
            .into(binding.imgProfile)
    }
}