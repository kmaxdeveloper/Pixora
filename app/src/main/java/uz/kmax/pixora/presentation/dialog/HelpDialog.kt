package uz.kmax.pixora.presentation.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import uz.kmax.pixora.R
import uz.kmax.pixora.data.helper.DialogHelper
import uz.kmax.pixora.databinding.DialogHelpBinding


class HelpDialog {

    private var helpTypeClickListener : ((type : Int)-> Unit)? = null
    fun setOnHelpTypeListener(f: (type : Int)-> Unit){ helpTypeClickListener = f }

    fun show(context: Context){
        val dialog = Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val binding = DialogHelpBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(true)

        dialog.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.BOTTOM)
            attributes.windowAnimations = R.style.BottomDialogAnim
            
            setFlags(
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            )
        }

        DialogHelper.showWithoutNavigation(dialog)
        dialog.window?.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)

        binding.letter.setOnClickListener {
            dialog.dismiss()
            helpTypeClickListener?.invoke(1)
        }

        binding.remove.setOnClickListener {
            dialog.dismiss()
            helpTypeClickListener?.invoke(2)
        }

        binding.solve.setOnClickListener {
            dialog.dismiss()
            helpTypeClickListener?.invoke(3)
        }

        binding.share.setOnClickListener {
            dialog.dismiss()
            helpTypeClickListener?.invoke(4)
        }

        binding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}