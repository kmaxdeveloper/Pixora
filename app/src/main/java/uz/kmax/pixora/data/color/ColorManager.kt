package uz.kmax.pixora.data.color

import android.graphics.Color
import androidx.annotation.DrawableRes
import uz.kmax.pixora.R
import uz.kmax.pixora.data.extension.Resource

object ColorManager {
    fun getColor(type : String): Int{
        return when(type){
            "GOLD_PRICE"->{
                R.color.gold_price_color
            }
            "LEGEND_PRICE"->{
                R.color.legend_price_color
            }
            else -> {
                R.color.white
            }
        }
    }
}