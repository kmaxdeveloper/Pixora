package uz.kmax.pixora.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.android.billingclient.api.ProductDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import uz.kmax.pixora.R
import uz.kmax.pixora.data.firebase.FirebaseManager
import uz.kmax.pixora.data.manager.AchievementsManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.domain.shop.ShopData
import uz.kmax.pixora.domain.user.Achievement
import javax.inject.Inject

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val sharedPref: SharedPref,
    private val firebaseManager: FirebaseManager,
    private val achievementsManager: AchievementsManager
) : ViewModel() {

    private val _coinCount = MutableStateFlow(0)
    val coinCount: StateFlow<Int> = _coinCount.asStateFlow()

    private val _shopItems = MutableStateFlow<List<ShopData>>(emptyList())
    val shopItems: StateFlow<List<ShopData>> = _shopItems.asStateFlow()

    private var userId: String = ""

    init {
        _coinCount.value = sharedPref.getCoinCount()
        userId = sharedPref.getUserToken() ?: ""
        initStaticItems()
    }

    private fun initStaticItems() {
        val itemList = ArrayList<ShopData>()
        itemList.add(ShopData("+100 Coin", "...", itemImageRes = R.drawable.image_leaf_coin_p, itemId = "coins_100", itemColor = "GOLD"))
        itemList.add(ShopData("+500 Coin", "...", itemImageRes = R.drawable.image_shop_leaf_pack_1, itemBonus = 100, itemId = "coins_500", itemColor = "GOLD"))
        itemList.add(ShopData("+1200 Coin", "...", itemImageRes = R.drawable.image_shop_leaf_pack_2, itemBonus = 400, itemId = "coins_1200"))
        itemList.add(ShopData("+2500 Coin", "...", itemImageRes = R.drawable.image_shop_leaf_pack_3, itemBonus = 1200, itemId = "coins_2500"))
        itemList.add(ShopData("+6000 Coin", "...", itemImageRes = R.drawable.image_shop_leaf_pack_4, itemBonus = 2500, itemId = "coins_6000"))
        if (!sharedPref.getNoAdsStatus()) {
            itemList.add(ShopData("No-Ads", "...", itemImageRes = R.drawable.ic_remove_ads, itemBonus = 1000, itemId = "no_ads", itemColor = "LEGEND"))
        }
        _shopItems.value = itemList
    }

    fun updateShopUI(detailsList: List<ProductDetails>) {
        val itemList = ArrayList<ShopData>()
        val sortedList = detailsList.sortedBy { details ->
            when(details.productId) {
                "coins_100" -> 1
                "coins_500" -> 2
                "coins_1200" -> 3
                "coins_2500" -> 4
                "coins_6000" -> 5
                "no_ads" -> 6
                else -> 99
            }
        }

        sortedList.forEach { details ->
            val productId = details.productId
            val formattedPrice = details.oneTimePurchaseOfferDetails?.formattedPrice ?: "N/A"
            
            val item = when(productId) {
                "coins_100" -> ShopData("+100 Coin", formattedPrice, itemImageRes = R.drawable.image_leaf_coin_p, itemBonus = 0, itemId = productId, itemColor = "GOLD")
                "coins_500" -> ShopData("+500 Coin", formattedPrice, itemImageRes = R.drawable.image_shop_leaf_pack_1, itemBonus = 100, itemId = productId, itemColor = "GOLD")
                "coins_1200" -> ShopData("+1200 Coin", formattedPrice, itemImageRes = R.drawable.image_shop_leaf_pack_2, itemBonus = 400, itemId = productId)
                "coins_2500" -> ShopData("+2500 Coin", formattedPrice, itemImageRes = R.drawable.image_shop_leaf_pack_3, itemBonus = 1200, itemId = productId)
                "coins_6000" -> ShopData("+6000 Coin", formattedPrice, itemImageRes = R.drawable.image_shop_leaf_pack_4, itemBonus = 2500, itemId = productId)
                "no_ads" -> {
                    if (!sharedPref.getNoAdsStatus()) {
                        ShopData("No-Ads", formattedPrice, itemImageRes = R.drawable.ic_remove_ads, itemBonus = 1000, itemId = productId, itemColor = "LEGEND")
                    } else null
                }
                else -> null
            }
            item?.let { itemList.add(it) }
        }
        _shopItems.value = itemList
    }

    fun handlePurchaseSuccess(id: String): Int? { // Qaytarilgan String msg resource ID
        val purchaseData = when (id) {
            "coins_100" -> Pair(100 + 0, R.string.purchase_success_100)
            "coins_500" -> Pair(500 + 100, R.string.purchase_success_500)
            "coins_1200" -> Pair(1200 + 400, R.string.purchase_success_1200)
            "coins_2500" -> Pair(2500 + 1200, R.string.purchase_success_2500)
            "coins_6000" -> Pair(6000 + 2500, R.string.purchase_success_6000)
            "no_ads" -> {
                activateNoAds()
                Pair(1000, R.string.purchase_success_premium)
            }
            else -> null
        }

        purchaseData?.let { (amount, messageRes) ->
            updateCoins(amount)
            return messageRes
        }
        return null
    }

    private fun updateCoins(amount: Int) {
        val newCoinLocal = _coinCount.value + amount
        
        // 1. Optimistic Update
        sharedPref.setCoinCount(newCoinLocal)
        _coinCount.value = newCoinLocal

        // 2. Background Sync
        if (userId.isNotEmpty()) {
            firebaseManager.addCoinsTransaction(userId, amount) { success, serverCoinCount ->
                if(success && serverCoinCount != null) {
                    val coin = serverCoinCount.toInt()
                    sharedPref.setCoinCount(coin)
                    _coinCount.value = coin
                }
            }
        }
    }

    private fun activateNoAds() {
        sharedPref.setNoAdsStatus(true)
        achievementsManager.checkAndUnlock(Achievement.NO_ADS_BUYER.id)
        if (userId.isNotEmpty()) {
            firebaseManager.writeData("Users/$userId/isNoAds", true) { _, _ -> }
        }
        // Reklamalar o'chgandan so'ng UI dan No-Ads bandini olib tashlash uchun qayta yuklash mumkin
        val currentItems = _shopItems.value.toMutableList()
        currentItems.removeAll { it.itemId == "no_ads" }
        _shopItems.value = currentItems
    }
}
