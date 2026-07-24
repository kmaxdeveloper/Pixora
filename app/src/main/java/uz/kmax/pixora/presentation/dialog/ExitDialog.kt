package uz.kmax.pixora.presentation.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import uz.kmax.pixora.databinding.DialogExitBinding

class ExitDialog(private val context: Context) {

    private var exitClickListener: (() -> Unit)? = null
    private val dialog: Dialog = Dialog(context)

    init {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val binding = DialogExitBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)
        
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setGravity(Gravity.CENTER)
            // Dialog kengligini ekran kengligining 90% qilib belgilaymiz (Rectangle look)
            val width = (context.resources.displayMetrics.widthPixels * 0.90).toInt()
            setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
            
            // Popup animatsiyasi qo'shish (ixtiyoriy, agar style bo'lsa)
            // attributes.windowAnimations = android.R.style.Animation_Dialog
        }

        dialog.setCancelable(true)

        binding.btnConfirmExit.setOnClickListener {
            dialog.dismiss()
            exitClickListener?.invoke()
        }

        binding.btnCancelExit.setOnClickListener {
            dialog.dismiss()
        }
    }

    fun setOnExitListener(f: () -> Unit) {
        exitClickListener = f
    }

    fun show() {
        if (!dialog.isShowing) {
            dialog.show()
        }
    }
}
