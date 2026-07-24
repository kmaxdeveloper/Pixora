package uz.kmax.pixora.presentation.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import uz.kmax.pixora.R
import uz.kmax.pixora.databinding.ItemDailyRewardBinding

enum class RewardStatus {
    CLAIMED,
    CURRENT,
    UPCOMING
}

data class RewardDay(
    val day: Int,
    val coinAmount: Int,
    val status: RewardStatus,
    val imageResId: Int
)

class DailyRewardAdapter(
    private val items: List<RewardDay>,
    private val onItemClick: (RewardDay) -> Unit
) : RecyclerView.Adapter<DailyRewardAdapter.RewardViewHolder>() {

    inner class RewardViewHolder(val binding: ItemDailyRewardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: RewardDay) {
            val context = binding.root.context
            binding.txtDayTitle.text = context.getString(R.string.day_n_placeholder, item.day)
            binding.txtCoinAmount.text = item.coinAmount.toString()
            binding.imgCoin.setImageResource(item.imageResId)
            
            binding.rootLayout.setOnClickListener {
                onItemClick(item)
            }

            when (item.status) {
                RewardStatus.CLAIMED -> {
                    binding.rootLayout.backgroundTintList = ContextCompat.getColorStateList(context, R.color.grey_100)
                    binding.overlayClaimed.visibility = View.VISIBLE
                    binding.imgCheck.visibility = View.VISIBLE
                    
                    binding.txtDayTitle.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    binding.txtCoinAmount.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                }
                RewardStatus.CURRENT -> {
                    // Current/Active status - highlighting
                    binding.rootLayout.backgroundTintList = ContextCompat.getColorStateList(context, R.color.button_bg)
                    binding.rootLayout.setBackgroundResource(R.drawable.rounded) // if we have a glow effect we can apply here
                    
                    binding.overlayClaimed.visibility = View.GONE
                    binding.imgCheck.visibility = View.GONE
                    
                    binding.txtDayTitle.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                    binding.txtCoinAmount.setTextColor(ContextCompat.getColor(context, R.color.color_coin))
                    
                    // Add breathing animation to the current day
                    val scaleDown = android.animation.ObjectAnimator.ofPropertyValuesHolder(
                        binding.rootLayout,
                        android.animation.PropertyValuesHolder.ofFloat("scaleX", 1.05f),
                        android.animation.PropertyValuesHolder.ofFloat("scaleY", 1.05f)
                    )
                    scaleDown.duration = 800
                    scaleDown.repeatCount = android.animation.ObjectAnimator.INFINITE
                    scaleDown.repeatMode = android.animation.ObjectAnimator.REVERSE
                    scaleDown.start()
                }
                RewardStatus.UPCOMING -> {
                    binding.rootLayout.backgroundTintList = ContextCompat.getColorStateList(context, R.color.surface_color)
                    binding.overlayClaimed.visibility = View.GONE
                    binding.imgCheck.visibility = View.GONE
                    
                    binding.txtDayTitle.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    binding.txtCoinAmount.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RewardViewHolder {
        val binding = ItemDailyRewardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RewardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RewardViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}
