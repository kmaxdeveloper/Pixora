package uz.kmax.pixora.domain.user

data class UserProgressData(
    var levelCompleted : Boolean = false,
    var levelCompletedAt : Long = 0L,
    var timeSpent : Int = 0
)