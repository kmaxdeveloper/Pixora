package uz.kmax.pixora.presentation.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import uz.kmax.pixora.R
import uz.kmax.pixora.databinding.DialogLogoutBinding
import kotlin.math.log


class LogoutDialog {

    private var logoutClickListener : (()-> Unit)? = null
    fun setOnBackYesListener(f: ()-> Unit){ logoutClickListener = f }

    fun show(context: Context){
        val dialog = Dialog(context,android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val binding = DialogLogoutBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(false)

        dialog.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.BOTTOM)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            attributes.windowAnimations = R.style.BottomDialogAnim
        }

        binding.btnConfirmLogout.setOnClickListener {
            dialog.dismiss()
            logoutClickListener?.invoke()
        }

        binding.btnCancelLogout.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

}