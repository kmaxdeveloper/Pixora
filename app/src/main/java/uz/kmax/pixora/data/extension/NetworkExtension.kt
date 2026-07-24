package uz.kmax.pixora.data.extension

import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import uz.kmax.pixora.data.manager.NetworkManager
import uz.kmax.pixora.presentation.dialog.NoInternetDialog

/**
 * Internetni tekshiradi. Agar internet bo'lsa [onAvailable] blokini bajaradi.
 * Internet bo'lmasa, [NoInternetDialog] chiqaradi va internet ulanganda 
 * AVTOMATIK ravishda dialog yopilib, [onAvailable] bajariladi.
 */
fun Fragment.checkInternet(networkManager: NetworkManager, onAvailable: () -> Unit) {
    if (networkManager.isNetworkAvailable()) {
        onAvailable()
    } else {
        val dialog = NoInternetDialog(requireContext())
        var hasExecuted = false
        
        // Internet qaytganda avtomatik ishga tushishi uchun kuzatamiz
        viewLifecycleOwner.lifecycleScope.launch {
            networkManager.observeNetwork().collectLatest { isAvailable ->
                if (isAvailable && !hasExecuted) {
                    hasExecuted = true
                    dialog.dismiss()
                    onAvailable()
                }
            }
        }

        dialog.setOnRetryListener {
            if (networkManager.isNetworkAvailable() && !hasExecuted) {
                hasExecuted = true
                dialog.dismiss()
                onAvailable()
            }
        }
        dialog.show()
    }
}
