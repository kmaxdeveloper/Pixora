package uz.kmax.pixora.presentation.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import uz.kmax.pixora.R
import androidx.core.graphics.drawable.toDrawable
import uz.kmax.pixora.databinding.DialogHelpBinding


class HelpDialog {

    private var helpTypeClickListener : ((type : Int)-> Unit)? = null
    fun setOnHelpTypeListener(f: (type : Int)-> Unit){ helpTypeClickListener = f }

    fun show(context: Context){
        val dialog = Dialog(context,android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val binding = DialogHelpBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        dialog.setCancelable(false)

        dialog.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.BOTTOM)
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
            attributes.windowAnimations = R.style.BottomDialogAnim
        }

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

        binding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

}