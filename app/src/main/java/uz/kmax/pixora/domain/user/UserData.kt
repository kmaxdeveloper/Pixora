package uz.kmax.pixora.domain.user

data class UserData(
    val id: String = "",
    val userName: String = "",
    val email: String = "",
    val imageUrl: String = "",
    val coins: Int = 50,
    val userLevel: Int = 1,
    val userStatus: Boolean = true,
    val isPremium: Boolean = false,
    val isNoAds: Boolean = false,
    val achievementsData: List<String> = emptyList()
)