package uz.kmax.pixora.domain.shop

data class ShopData(
    var itemName : String = "",
    var itemPrice : String = "",
    var itemDiscount : Int = 0,
    var itemNewOld : Int = 0,
    var itemVisibility : Int = 0,
    var itemType : Int = 0,
    var itemImageRes : Int = 0,
    var itemAnyWay : Int = 0,
    var itemUnlockedLevel : Int= 0,
    var itemBonus : Int = 0,
    var itemId : String = "",
    var itemColor : String = ""
)