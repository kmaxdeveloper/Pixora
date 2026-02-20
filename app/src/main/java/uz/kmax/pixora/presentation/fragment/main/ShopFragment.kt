package uz.kmax.pixora.presentation.fragment.main

import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.adapter.ShopAdapter
import uz.kmax.pixora.data.manager.BillingManager
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.databinding.FragmentShopBinding
import uz.kmax.pixora.domain.shop.ShopData
import javax.inject.Inject

@AndroidEntryPoint
class ShopFragment : BaseFragmentNV<FragmentShopBinding>(FragmentShopBinding::inflate) {
    private val adapter by lazy {
        ShopAdapter()
    }
    @Inject lateinit var sharedPref : SharedPref
    private lateinit var billingManager: BillingManager
    private var coin = 0

    override fun onViewCreated() {

        val itemList = ArrayList<ShopData>()
        itemList.add(ShopData("+100 Coin",0.99,10,1,1,1,R.drawable.image_leaf_coin_p, itemBonus = 0, itemId = "coins_100", itemColor = "GOLD"))
        itemList.add(ShopData("+500 Coin",1.99,10,1,1,1,R.drawable.image_shop_leaf_pack_1,itemBonus = 100, itemId = "coins_500", itemColor = "GOLD"))
        itemList.add(ShopData("+1200 Coin",3.99,10,1,1,1,R.drawable.image_shop_leaf_pack_2,itemBonus = 400, itemId = "coins_1200"))
        itemList.add(ShopData("+2500 Coin",6.99,10,1,1,1,R.drawable.image_shop_leaf_pack_3,itemBonus = 1200, itemId = "coins_2500"))
        itemList.add(ShopData("+6000 Coin",12.99,10,1,1,1,R.drawable.image_shop_leaf_pack_4,itemBonus = 2500, itemId = "coins_6000"))
        itemList.add(ShopData("Premium",4.99,10,1,1,1,R.drawable.image_premium,itemBonus = 1000, itemId = "premium_ads_free", itemColor = "LEGEND"))
        adapter.setItems(itemList)

        binding.recyclerShop.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerShop.adapter = adapter

        coin = sharedPref.getCoinCount()

        billingManager = BillingManager(this,
            onPurchaseSuccess = { productId ->
                handleSuccess(productId)
            },
            onPurchaseFailed = { errorCode ->
                // Xatolikni ko'rsatish
            }
        )

        binding.userCoins.text = sharedPref.getCoinCount().toString()

        adapter.setOnItemSendListener {item->
            val productId = item.itemId
            billingManager.launchPurchase(productId)
            Toast.makeText(requireContext(), "${item.itemName} is clicked !!", Toast.LENGTH_SHORT).show()
        }

        binding.btnBack.setOnClickListener {
            navController.navigate(R.id.action_shopFragment_to_menuFragment)
        }
        onFragmentBackPressed {
            navController.navigate(R.id.action_shopFragment_to_menuFragment)
        }
    }

    private fun handleSuccess(id: String) {
        when (id) {
            "coins_100" -> {
                updateCoins(100)
                Toast.makeText(context, "+100 tanga qo'shildi!", Toast.LENGTH_SHORT).show()
            }
            "coins_500" -> {
                updateCoins(500)
                Toast.makeText(context, "+500 tanga qo'shildi!", Toast.LENGTH_SHORT).show()
            }
            "coins-1200" -> {
                updateCoins(1200)
                Toast.makeText(context, "+1200 tanga qo'shildi!", Toast.LENGTH_SHORT).show()
            }
            "coins-2500" -> {
                updateCoins(2500)
                Toast.makeText(context, "+2500 tanga qo'shildi!", Toast.LENGTH_SHORT).show()
            }
            "coins-6000" -> {
                updateCoins(6000)
                Toast.makeText(context, "+6000 tanga qo'shildi!", Toast.LENGTH_SHORT).show()
            }
            "premium-ads-free" -> {
                activatePremium()
                updateCoins(200) // Bonus
                Toast.makeText(context, "Premium faollashdi!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateCoins(amount: Int) {
        // Tanganing yangi qiymatini saqlash kodi (SharedPreferences)
        coin+=amount
        sharedPref.setCoinCount(coin)
    }

    private fun activatePremium() {
        // Reklamani o'chirish kodi
    }
}