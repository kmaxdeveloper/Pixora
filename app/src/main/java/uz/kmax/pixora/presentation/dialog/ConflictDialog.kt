package uz.kmax.pixora.presentation.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import uz.kmax.pixora.R
import uz.kmax.pixora.databinding.DialogConflictBinding
import uz.kmax.pixora.domain.user.UserData

class ConflictDialog(private val context: Context) {

    private var onLocalSelected: (() -> Unit)? = null
    private var onCloudSelected: (() -> Unit)? = null

    fun setOnLocalSelectedListener(listener: () -> Unit) {
        onLocalSelected = listener
    }

    fun setOnCloudSelectedListener(listener: () -> Unit) {
        onCloudSelected = listener
    }

    fun show(localLevel: Int, localCoins: Int, cloudData: UserData) {
        val dialog = Dialog(context)
        val binding = DialogConflictBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)
        
        dialog.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            attributes.windowAnimations = R.style.BottomDialogAnim
        }

        // Ma'lumotlarni o'rnatish
        binding.txtLocalLevel.text = localLevel.toString()
        binding.txtLocalCoins.text = localCoins.toString()
        
        binding.txtCloudLevel.text = cloudData.userLevel.toString()
        binding.txtCloudCoins.text = cloudData.coins.toString()

        // "BEST" tanlovni aniqlash
        if (localLevel > cloudData.userLevel) {
            binding.badgeLocal.visibility = android.view.View.VISIBLE
        } else if (cloudData.userLevel > localLevel) {
            binding.badgeCloud.visibility = android.view.View.VISIBLE
        } else {
            // Agar darajalar teng bo'lsa, tangalarni solishtiramiz
            if (localCoins > cloudData.coins) {
                binding.badgeLocal.visibility = android.view.View.VISIBLE
            } else if (cloudData.coins > localCoins) {
                binding.badgeCloud.visibility = android.view.View.VISIBLE
            }
        }

        binding.btnSelectLocal.setOnClickListener {
            onLocalSelected?.invoke()
            dialog.dismiss()
        }

        binding.btnSelectCloud.setOnClickListener {
            onCloudSelected?.invoke()
            dialog.dismiss()
        }
        
        binding.cardLocal.setOnClickListener { binding.btnSelectLocal.performClick() }
        binding.cardCloud.setOnClickListener { binding.btnSelectCloud.performClick() }

        dialog.show()
    }
}
