package uz.kmax.pixora.data.transfer

import uz.kmax.pixora.data.type.PurchaseType

interface PurchaseCallback {
    fun onPurchaseSuccess(type: PurchaseType)
    fun onPurchaseCancelled()
    fun onPurchaseError(message: String)
}
