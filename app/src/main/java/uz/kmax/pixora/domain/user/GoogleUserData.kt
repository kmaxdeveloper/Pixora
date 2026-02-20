package uz.kmax.pixora.domain.user

data class GoogleUserData(
    val email: String,
    val displayName: String?,
    val profilePicUrl: String?,
    val idToken: String // Backendga yuboriladigan token
)