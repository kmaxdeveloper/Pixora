package uz.kmax.pixora.data.manager

import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.domain.user.Achievement
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementsManager @Inject constructor(
    private val sharedPref: SharedPref,
    private val firebaseManager: FirebaseManager
) {
    fun checkAndUnlock(achievementId: String) {
        val currentAchievements = sharedPref.getUnlockedAchievements().toMutableSet()
        
        if (!currentAchievements.contains(achievementId)) {
            currentAchievements.add(achievementId)
            sharedPref.setUnlockedAchievements(currentAchievements.toList())
            
            val userId = sharedPref.getUserToken() ?: ""
            if (userId.isNotEmpty()) {
                firebaseManager.writeData("Users/$userId/achievementsData", currentAchievements.toList()) { _, _ -> }
            }
        }
    }

    fun checkProgress(level: Int, coins: Int) {
        if (level >= 2) checkAndUnlock(Achievement.FIRST_WIN.id)
        if (level >= 10) checkAndUnlock(Achievement.LEVEL_10.id)
        if (level >= 50) checkAndUnlock(Achievement.LEVEL_50.id)
        if (coins >= 500) checkAndUnlock(Achievement.COIN_500.id)
    }
}