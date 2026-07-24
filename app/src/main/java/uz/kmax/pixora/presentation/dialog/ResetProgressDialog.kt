package uz.kmax.pixora.presentation.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import uz.kmax.pixora.R
import uz.kmax.pixora.data.helper.DialogHelper
import uz.kmax.pixora.databinding.DialogResetProgressBinding

class ResetProgressDialog {

    private var resetClickListener: (() -> Unit)? = null
    fun setOnConfirmListener(f: () -> Unit) { resetClickListener = f }

    fun show(context: Context) {
        val dialog = Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val binding = DialogResetProgressBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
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

        DialogHelper.showWithoutNavigation(dialog)

        binding.btnConfirmReset.setOnClickListener {
            dialog.dismiss()
            resetClickListener?.invoke()
        }

        binding.btnCancelReset.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}