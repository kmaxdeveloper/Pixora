package uz.kmax.pixora.presentation.fragment.user

import android.util.Log
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.extension.checkInternet
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.data.manager.EmailKeyManager
import uz.kmax.pixora.data.manager.NetworkManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.data.manager.SignInManager
import uz.kmax.pixora.presentation.dialog.ConflictDialog
import uz.kmax.pixora.presentation.dialog.LogoutDialog
import uz.kmax.pixora.databinding.FragmentUserRegisterBinding
import uz.kmax.pixora.domain.user.UserData
import uz.kmax.pixora.BuildConfig
import javax.inject.Inject

@AndroidEntryPoint
class UserRegisterFragment :
    BaseFragmentNV<FragmentUserRegisterBinding>(FragmentUserRegisterBinding::inflate) {

    @Inject lateinit var signInManager: SignInManager
    @Inject lateinit var firebaseManager: FirebaseManager
    @Inject lateinit var sharedPref: SharedPref
    @Inject lateinit var networkManager: NetworkManager

    private val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID

    override fun onViewCreated() {
        binding.btnBack.setOnClickListener {
            navController.navigate(R.id.action_userRegisterFragment_to_menuFragment)
        }

        onFragmentBackPressed {
            navController.navigate(R.id.action_userRegisterFragment_to_menuFragment)
        }

        binding.btnGoogleSignIn.setOnClickListener {
            checkInternet(networkManager) {
                performGoogleLogin()
            }
        }
    }

    private fun performGoogleLogin() {
        viewLifecycleOwner.lifecycleScope.launch {
            val result = signInManager.signIn(webClientId)
            result.onSuccess { googleUser ->
                val currentUser = FirebaseAuth.getInstance().currentUser
                if (currentUser == null) {
                    Toast.makeText(requireContext(), getString(R.string.login_error), Toast.LENGTH_LONG).show()
                    return@onSuccess
                }

                val uid = currentUser.uid
                val email = currentUser.email ?: "no-email@pixora.uz"
                val safeEmail = EmailKeyManager.toSafeKey(email)

                // Mahalliy progressni olish
                val localLevel = sharedPref.getLevelStatus()
                val localCoins = sharedPref.getCoinCount()
                val localPremium = sharedPref.getPremiumStatus()
                val localNoAds = sharedPref.getNoAdsStatus()
                val localAchievements = sharedPref.getUnlockedAchievements()

                val userData = UserData(
                    id = uid,
                    userName = currentUser.displayName ?: "No Name",
                    email = safeEmail,
                    imageUrl = currentUser.photoUrl?.toString() ?: "",
                    coins = localCoins,
                    userLevel = localLevel,
                    userStatus = true,
                    isPremium = localPremium,
                    isNoAds = localNoAds,
                    achievementsData = localAchievements
                )

                // Foydalanuvchini bazadan tekshirish va yaratish
                firebaseManager.checkUser("Users/${uid}") { _, exists ->
                    if (exists) {
                        firebaseManager.readData("Users/${uid}", UserData::class.java) { cloudUser, _ ->
                            if (cloudUser != null) {
                                // 1. Avtomatik tiklash: Agar telefonda hali o'yin boshlanmagan bo'lsa (Level 1)
                                // Yoki serverdagi natija telefondagidan har tomonlama yuqori bo'lsa
                                if (localLevel <= 1 || (cloudUser.userLevel > localLevel && cloudUser.coins >= localCoins)) {
                                    val finalPremium = localPremium || cloudUser.isPremium
                                    val finalNoAds = localNoAds || cloudUser.isNoAds
                                    val finalAchievements = (localAchievements + (cloudUser.achievementsData ?: emptyList())).distinct()
                                    
                                    val finalData = cloudUser.copy(
                                        isPremium = finalPremium,
                                        isNoAds = finalNoAds,
                                        achievementsData = finalAchievements
                                    )
                                    
                                    syncAndNavigate(uid, finalData)
                                    Toast.makeText(requireContext(), getString(R.string.congratulations), Toast.LENGTH_SHORT).show()
                                } 
                                // 2. Haqiqiy ziddiyat: Ikkala tomonda ham sezilarli progress bor
                                else if (cloudUser.userLevel != localLevel || cloudUser.coins != localCoins) {
                                    val dialog = ConflictDialog(requireContext())
                                    dialog.setOnLocalSelectedListener {
                                        // Foydalanuvchi TELEFONdagini tanladi
                                        val finalNoAds = localNoAds || cloudUser.isNoAds
                                        val finalPremium = localPremium || cloudUser.isPremium
                                        val finalAchievements = (localAchievements + (cloudUser.achievementsData ?: emptyList())).distinct()
                                        
                                        val finalData = cloudUser.copy(
                                            userLevel = localLevel,
                                            coins = localCoins,
                                            isNoAds = finalNoAds,
                                            isPremium = finalPremium,
                                            achievementsData = finalAchievements
                                        )
                                        syncAndNavigate(uid, finalData)
                                    }
                                    dialog.setOnCloudSelectedListener {
                                        // Foydalanuvchi SERVERdagini tanladi
                                        val finalNoAds = localNoAds || cloudUser.isNoAds
                                        val finalPremium = localPremium || cloudUser.isPremium
                                        val finalAchievements = (localAchievements + (cloudUser.achievementsData ?: emptyList())).distinct()

                                        val finalData = cloudUser.copy(
                                            isNoAds = finalNoAds,
                                            isPremium = finalPremium,
                                            achievementsData = finalAchievements
                                        )
                                        syncAndNavigate(uid, finalData)
                                    }
                                    dialog.show(localLevel, localCoins, cloudUser)
                                } 
                                // 3. Hammasi bir xil
                                else {
                                    saveUserDataToPref(uid, cloudUser.userName, cloudUser.coins, cloudUser.userLevel, cloudUser.isPremium || localPremium, cloudUser.isNoAds || localNoAds)
                                    navigateToProfile()
                                }
                            }
                        }
                    } else {
                        // Yangi foydalanuvchi: Mahalliy progressni yuklaymiz
                        firebaseManager.createUser("Users/${uid}", userData) { success, _ ->
                            if (success) {
                                saveUserDataToPref(uid, userData.userName, userData.coins, userData.userLevel, userData.isPremium, userData.isNoAds)
                                navigateToProfile()
                            } else {
                                Log.e("FirebaseLog", " Firebase RTDB Error creating user")
                            }
                        }
                    }
                }
            }.onFailure { error ->
                Log.e("PixoraLogin", "Google Sign-In Failure: ${error.message}")
                Toast.makeText(requireContext(), "${getString(R.string.login_error)}: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun syncAndNavigate(uid: String, finalData: UserData) {
        firebaseManager.writeData("Users/${uid}", finalData) { _, _ -> }
        saveUserDataToPref(
            uid,
            finalData.userName,
            finalData.coins,
            finalData.userLevel,
            finalData.isPremium,
            finalData.isNoAds
        )
        sharedPref.setUnlockedAchievements(finalData.achievementsData ?: emptyList())
        navigateToProfile()
    }

    private fun saveUserDataToPref(uid: String, name: String, coins: Int, level: Int, premium: Boolean, noAds: Boolean) {
        sharedPref.apply {
            setUserToken(uid)
            setUserName(name)
            setUserLoginStatus(true)
            setCoinCount(coins)
            setLevelStatus(level)
            setPremiumStatus(premium)
            setNoAdsStatus(noAds)
        }
    }

    private fun navigateToProfile() {
        if (navController.currentDestination?.id == R.id.userRegisterFragment) {
            navController.navigate(R.id.action_userRegisterFragment_to_profileFragment)
        }
    }
}
