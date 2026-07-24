package uz.kmax.pixora.data.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.core.content.ContextCompat
import uz.kmax.base.recycleview.BaseRecycleViewDU
import uz.kmax.pixora.R
import uz.kmax.pixora.databinding.ItemShopBinding
import uz.kmax.pixora.domain.shop.ShopData

class ShopAdapter : BaseRecycleViewDU<ItemShopBinding, ShopData>(
    ItemShopBinding::inflate
) {
    private var onInfoClick: ((ShopData) -> Unit)? = null

    fun setOnInfoClickListener(block: (ShopData) -> Unit) {
        onInfoClick = block
    }

    override fun areContentsTheSame(oldItem: ShopData, newItem: ShopData) = oldItem.itemName == newItem.itemName
    override fun areItemsTheSame(oldItem: ShopData, newItem: ShopData) = oldItem == newItem

    override fun bind(binding: ItemShopBinding, item: ShopData, position: Int) {
        val context = binding.root.context
        binding.itemName.text = item.itemName
        binding.itemImage.setImageResource(item.itemImageRes)
        binding.itemPrice.text = item.itemPrice

        if (item.itemBonus > 0) {
            binding.txtBonus.visibility = View.VISIBLE
            binding.txtBonus.text = context.getString(R.string.bonus_label, item.itemBonus)
        } else {
            binding.txtBonus.visibility = View.GONE
        }

        binding.shopItemCard.setOnClickListener { sendData(item) }
        binding.btnInfo.setOnClickListener { onInfoClick?.invoke(item) }

        val colors = when(item.itemColor) {
            "GOLD" -> intArrayOf(
                ContextCompat.getColor(context, R.color.shop_gold_start),
                ContextCompat.getColor(context, R.color.shop_gold_end)
            )
            "LEGEND" -> intArrayOf(
                ContextCompat.getColor(context, R.color.shop_legend_start),
                ContextCompat.getColor(context, R.color.shop_legend_end)
            )
            else -> intArrayOf(
                ContextCompat.getColor(context, R.color.shop_blue_start),
                ContextCompat.getColor(context, R.color.shop_blue_end)
            )
        }

        val gradient = GradientDrawable(GradientDrawable.Orientation.TL_BR, colors)
        binding.itemContainer.background = gradient
        
        if (item.itemColor == "LEGEND") {
            binding.btnBuy.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.orange_1))
            binding.itemPrice.setTextColor(ContextCompat.getColor(context, R.color.black))
        } else {
            binding.btnBuy.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.shop_item_bg))
            binding.itemPrice.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        }
    }
}
