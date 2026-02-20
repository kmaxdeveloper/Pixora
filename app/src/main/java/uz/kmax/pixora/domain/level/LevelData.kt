package uz.kmax.pixora.domain.level

data class LevelData(
    var level : Int = 1,
    var levelAnswer : String = "",
    var levelLetter : String = "",
    var levelVisibility : Int = 1,
    var levelAnyWay : Int = 0,
    var imageList : ArrayList<String> = ArrayList()
)