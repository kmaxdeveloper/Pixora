package uz.kmax.pixora.presentation.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import uz.kmax.pixora.databinding.DialogSkipLevelBinding


class SkipLevelDialog {

    private var logoutClickListener : (()-> Unit)? = null
    fun setOnBackYesListener(f: ()-> Unit){ logoutClickListener = f }

    fun show(context: Context){
        val dialog = Dialog(context,android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val binding = DialogSkipLevelBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)
        //dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(false)

        binding.showAdsBtn.setOnClickListener {
            dialog.dismiss()
            logoutClickListener?.invoke()
        }

        binding.dismissAdsBtn.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

}