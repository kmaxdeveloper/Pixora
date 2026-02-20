package uz.kmax.pixora.data.adapter

import uz.kmax.base.recycleview.BaseRecycleViewDU
import uz.kmax.pixora.databinding.ItemShopBinding
import uz.kmax.pixora.domain.shop.ShopData
import androidx.core.graphics.toColorInt

class ShopAdapter : BaseRecycleViewDU<ItemShopBinding, ShopData>(
    ItemShopBinding::inflate
) {
    override fun areContentsTheSame(
        oldItem: ShopData,
        newItem: ShopData
    ) = oldItem.itemName == newItem.itemName

    override fun areItemsTheSame(
        oldItem: ShopData,
        newItem: ShopData
    ) = oldItem == newItem

    override fun bind(
        binding: ItemShopBinding,
        item: ShopData,
        position: Int
    ) {
        binding.itemName.text = item.itemName
        binding.itemImage.setImageResource(item.itemImageRes)
        binding.itemPrice.text = item.itemPrice.toString() + " $"

        binding.shopItemCard.setOnClickListener {
            sendData(item)
        }

        val colorRes = when(item.itemColor) {
            "GOLD" -> "#DA8E19"   // Oltin rang (och sarg'ish)
            "LEGEND" -> "#9734C7" // Afsonaviy (och binafsha)
            else -> "#29B6F6"     // Oddiy oq
        }

        binding.shopItemCard.setCardBackgroundColor(colorRes.toColorInt())
    }


}
