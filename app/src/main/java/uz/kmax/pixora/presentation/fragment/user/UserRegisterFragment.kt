package uz.kmax.pixora.presentation.fragment.user

import android.util.Log
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.firebase.AuthManager
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.data.firebase.FirestoreManager
import uz.kmax.pixora.data.manager.EmailKeyManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.data.manager.SignInManager
import uz.kmax.pixora.databinding.FragmentUserRegisterBinding
import uz.kmax.pixora.domain.user.UserData
import javax.inject.Inject
import kotlin.math.sign

@AndroidEntryPoint
class UserRegisterFragment :
    BaseFragmentNV<FragmentUserRegisterBinding>(FragmentUserRegisterBinding::inflate) {

    private lateinit var signInManager: SignInManager
    var webClientId = "566663210842-lt32p4r1mf5615v1v77gqboueukp48l0.apps.googleusercontent.com"
    private lateinit var firebaseManager: FirebaseManager

    @Inject
    lateinit var sharedPref: SharedPref

    override fun onViewCreated() {
        firebaseManager = FirebaseManager()
        signInManager = SignInManager(requireContext())
        binding.btnGoogleSignIn.setOnClickListener {
            performGoogleLogin()
        }
    }

    private fun performGoogleLogin() {
        viewLifecycleOwner.lifecycleScope.launch {
            val result = signInManager.signIn(webClientId)
            result.onSuccess { googleUser ->
                val currentUser = FirebaseAuth.getInstance().currentUser
                if (currentUser == null) {
                    Toast.makeText(requireContext(), "Tizimga kirishda xatolik (Firebase User not found)", Toast.LENGTH_LONG).show()
                    return@onSuccess
                }

                val uid = currentUser.uid
                val email = currentUser.email ?: "no-email@pixora.uz" // Null bo'lsa default qiymat
                val safeEmail = EmailKeyManager.toSafeKey(email)

                val userData = UserData(
                    id = uid,
                    userName = currentUser.displayName ?: "No Name",
                    email = safeEmail, // Keyinroq qidirish uchun safe email
                    imageUrl = currentUser.photoUrl?.toString() ?: "", // Rasm bo'lmasa bo'sh string
                    coinCount = 50,
                    userLevel = 1,
                    userStatus = true,
                    premiumStatus = false
                )

                firebaseManager.checkUser("Users/${uid}"){type,status->
                    if (status){
                        firebaseManager.readData("Users/${uid}", UserData::class.java){user, string ->
                            if (user != null){
                                sharedPref.apply {
                                    setUserToken(uid)
                                    setUserName(user.userName) // Bazadan qaytgan ismni olamiz
                                    setUserLoginStatus(true)
                                    setCoinCount(user.coinCount)
                                }

                                if (navController.currentDestination?.id == R.id.userRegisterFragment) {
                                    navController.navigate(R.id.action_userRegisterFragment_to_profileFragment)
                                }
                            }
                        }
                    }else{
                        firebaseManager.createUser("Users/${uid}", userData){ status, error->
                            if (status){
                                sharedPref.apply {
                                    setUserToken(uid)
                                    setUserName(userData.userName)
                                    setUserLoginStatus(true)
                                    setCoinCount(userData.coinCount)
                                }
                                navController.navigate(R.id.action_userRegisterFragment_to_profileFragment)
                            }else{
                                Log.d("FirebaseLog", " Firebase RTDB Error : $error")
                            }
                        }
                    }
                }
            }.onFailure { error ->
                Log.e("PixoraLogin", "Google Sign-In Failure: ${error.message}")
                Toast.makeText(requireContext(), "Kirishda xatolik: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }
}