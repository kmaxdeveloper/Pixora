package uz.kmax.pixora.data.adapter

import android.graphics.Color
import android.graphics.PorterDuff
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import uz.kmax.base.recycleview.BaseRecycleViewDU
import uz.kmax.pixora.R
import uz.kmax.pixora.databinding.ItemAchievementsBinding
import uz.kmax.pixora.domain.user.AchievementsData

class AchievementsAdapter : BaseRecycleViewDU<ItemAchievementsBinding, AchievementsData>(
    ItemAchievementsBinding::inflate
){
    override fun areContentsTheSame(
        oldItem: AchievementsData,
        newItem: AchievementsData
    ) = oldItem == newItem

    override fun areItemsTheSame(
        oldItem: AchievementsData,
        newItem: AchievementsData
    ) = oldItem.title == newItem.title

    override fun bind(
        binding: ItemAchievementsBinding,
        item: AchievementsData,
        position: Int
    ) {
        binding.achievementIcon.setImageResource(item.icon)
        binding.achievementTitle.text = item.title
        binding.achievementIcon.setOnClickListener {
            sendData(item)
        }

        if (item.isUnlocked) {
            // ✅ OLIN GAN — rangli
            binding.achievementIcon.alpha = 1f
            binding.achievementTitle.alpha = 1f
            binding.achievementIcon.clearColorFilter()
        } else {
            // 🔒 OLINMAGAN — kulrang
            binding.achievementIcon.alpha = 0.4f
            binding.achievementTitle.alpha = 0.4f
            binding.achievementIcon.setColorFilter(
                Color.GRAY,
                PorterDuff.Mode.SRC_IN
            )
        }
    }
}
