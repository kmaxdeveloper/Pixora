package uz.kmax.pixora.presentation.fragment.main

import android.util.Log
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.adapter.AchievementsAdapter
import uz.kmax.pixora.data.extension.checkInternet
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.data.manager.EmailKeyManager
import uz.kmax.pixora.data.manager.NetworkManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.databinding.FragmentProfileBinding
import uz.kmax.pixora.domain.user.Achievement
import uz.kmax.pixora.domain.user.AchievementsData
import uz.kmax.pixora.domain.user.UserData
import uz.kmax.pixora.presentation.dialog.LogoutDialog
import javax.inject.Inject

@AndroidEntryPoint
class ProfileFragment : BaseFragmentNV<FragmentProfileBinding>(FragmentProfileBinding::inflate) {

    @Inject lateinit var sharedPref: SharedPref
    @Inject lateinit var firebaseManager: FirebaseManager 
    @Inject lateinit var networkManager: NetworkManager
    
    private var logoutDialog = LogoutDialog()
    private val adapter by lazy{ AchievementsAdapter() }

    override fun onViewCreated() {
        val uuidToken = sharedPref.getUserToken()

        binding.recycleView.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.recycleView.isNestedScrollingEnabled = true
        binding.recycleView.setHasFixedSize(true)

        val unlockedIds = sharedPref.getUnlockedAchievements()
        val list = ArrayList<AchievementsData>()

        Achievement.values().forEach { achievement ->
            list.add(
                AchievementsData(
                    icon = achievement.iconRes,
                    title = getString(achievement.titleRes),
                    isUnlocked = unlockedIds.contains(achievement.id)
                )
            )
        }

        adapter.setOnItemSendListener {
            if (it.isUnlocked){
                Toast.makeText(requireContext(), getString(R.string.achievement_unlocked), Toast.LENGTH_SHORT).show()
            }else{
                Toast.makeText(requireContext(), getString(R.string.achievement_locked), Toast.LENGTH_SHORT).show()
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
                // Firebase logout
                FirebaseAuth.getInstance().signOut()
                
                // Mahalliy ma'lumotlarni tozalash
                sharedPref.clearUserData()

                navController.navigate(R.id.action_profileFragment_to_menuFragment)
                Toast.makeText(requireContext(), getString(R.string.logout_success), Toast.LENGTH_SHORT).show()
            }
        }

        checkInternet(networkManager) {
            firebaseManager.readData("Users/$uuidToken", UserData::class.java){ user, error->
                if (user != null){
                    sharedPref.setUnlockedAchievements(user.achievementsData) // Firebase'dan kelganini sinxronlash
                    if (view != null) {
                        setDataToView(user)
                        refreshAchievementsUI() // UI'ni qayta chizish
                    }
                }else{
                    Log.e("FirebaseLog", "Firebase RTDB Error : $error")
                }
            }
        }
    }

    private fun refreshAchievementsUI() {
        val unlockedIds = sharedPref.getUnlockedAchievements()
        val list = ArrayList<AchievementsData>()
        Achievement.values().forEach { achievement ->
            list.add(
                AchievementsData(
                    icon = achievement.iconRes,
                    title = getString(achievement.titleRes),
                    isUnlocked = unlockedIds.contains(achievement.id)
                )
            )
        }
        adapter.setItems(list)
    }

    fun setDataToView(user: UserData){
        binding.userName.text = user.userName
        val email = EmailKeyManager.fromSafeKey(user.email)
        binding.userEmail.text = email

        // Coin Stat
        binding.statCoin.statIcon.setImageResource(R.drawable.image_leaf_coin)
        binding.statCoin.statTitle.text = getString(R.string.userCoinCount)
        binding.statCoin.statValue.text = getString(R.string.stat_value_placeholder, user.coins)

        // Level Stat
        binding.statLevel.statIcon.setImageResource(R.drawable.image_level)
        binding.statLevel.statTitle.text = getString(R.string.userLevelCount)
        binding.statLevel.statValue.text = getString(R.string.stat_value_placeholder, user.userLevel)

        // Status Stat
        binding.statStatus.statIcon.setImageResource(R.drawable.image_green_point)
        binding.statStatus.statTitle.text = getString(R.string.userStatus)
        binding.statStatus.statValue.text = if (user.userStatus) getString(R.string.status_active) else getString(R.string.status_inactive)

        // Premium Stat
        binding.statPremium.statIcon.setImageResource(R.drawable.image_premium)
        binding.statPremium.statTitle.text = getString(R.string.userPremium)
        binding.statPremium.statValue.text = if (user.isPremium) getString(R.string.premium_yes) else getString(R.string.premium_no)

        // No Ads Stat
        binding.statNoAds.statIcon.setImageResource(R.drawable.ic_remove_ads)
        binding.statNoAds.statTitle.text = getString(R.string.userNoAds)
        binding.statNoAds.statValue.text = if (user.isNoAds) getString(R.string.status_active) else getString(R.string.status_inactive)
        
        // Achievements Stat
        binding.statAchievements.statIcon.setImageResource(R.drawable.image_achievements)
        binding.statAchievements.statTitle.text = getString(R.string.userAchievements)
        binding.statAchievements.statValue.text = getString(R.string.stat_value_placeholder, user.achievementsData.size)

        Glide.with(this)
            .load(user.imageUrl)
            .circleCrop()
            .placeholder(R.drawable.image_profile)
            .error(R.drawable.image_profile)
            .into(binding.imgProfile)
    }
}
