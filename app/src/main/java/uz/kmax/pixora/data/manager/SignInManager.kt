package uz.kmax.pixora.data.manager

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import uz.kmax.pixora.domain.user.GoogleUserData

class SignInManager(private val context: Context) {

    private val credentialManager = CredentialManager.create(context)
    private val firebaseAuth = FirebaseAuth.getInstance()

    suspend fun signIn(serverClientId: String): Result<GoogleUserData> {
        try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                context = context,
                request = request
            )

            val credential = result.credential

            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {

                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)

                // 1. Firebase Authentication LOGIN (MUHIM QISM)
                firebaseAuthSignIn(googleCred.idToken)

                // 2. O'z apping uchun GoogleUserData qaytamiz
                val user = GoogleUserData(
                    email = googleCred.id,
                    displayName = googleCred.displayName,
                    profilePicUrl = googleCred.profilePictureUri?.toString(),
                    idToken = googleCred.idToken
                )

                return Result.success(user)
            } else {
                return Result.failure(Exception("Google credential qaytmadi jigar"))
            }

        } catch (e: GetCredentialException) {
            Log.e("GoogleAuth", "Kirishda xatolik: ${e.message}")
            return Result.failure(e)
        } catch (e: Exception) {
            Log.e("GoogleAuth", "Kutilmagan xatolik: ${e.message}")
            return Result.failure(e)
        }
    }

    // FIREBASE SIGN-IN
    private fun firebaseAuthSignIn2(idToken: String?) {
        if (idToken == null) {
            Log.e("GoogleAuth", "ID Token bo'sh jigar!")
            return
        }

        val credential = GoogleAuthProvider.getCredential(idToken, null)

        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("GoogleAuth", "Firebasega kirildi jigar!")
                } else {
                    Log.e("GoogleAuth", "Firebase xato berdi: ${task.exception?.message}")
                }
            }
    }

    suspend fun firebaseAuthSignIn(idToken: String?) {
        if (idToken.isNullOrEmpty()) {
            Log.e("GoogleAuth", "ID Token bo'sh jigar!")
            throw Exception("ID Token bo'sh jigar!")
        }

        val credential = GoogleAuthProvider.getCredential(idToken, null)

        try {
            firebaseAuth.signInWithCredential(credential).await()
            Log.d("GoogleAuth", "Firebasega kirildi jigar!")
        } catch (e: Exception) {
            Log.e("GoogleAuth", "Firebase xato berdi: ${e.message}")
            throw e
        }
    }

    suspend fun signOut() {
        try {
            firebaseAuth.signOut() // Firebase logout
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.e("GoogleAuth", "Chiqishda xatolik: ${e.message}")
        }
    }
}
