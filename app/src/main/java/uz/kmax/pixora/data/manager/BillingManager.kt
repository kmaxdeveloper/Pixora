package uz.kmax.pixora.data.manager

import android.util.Log
import androidx.fragment.app.Fragment
import com.android.billingclient.api.*
import com.android.billingclient.api.BillingClient.BillingResponseCode

class BillingManager(
    private val fragment: Fragment,
    private val onPurchaseSuccess: (productId: String) -> Unit,
    private val onPurchaseFailed: (errorCode: Int) -> Unit,
    private val onProductsLoaded: (List<ProductDetails>) -> Unit = {}
) {
    private val TAG = "BillingManager"
    private val activity get() = fragment.activity
    private lateinit var billingClient: BillingClient

    private var availableProducts = mutableMapOf<String, ProductDetails>()
    private var reconnectAttempts = 0
    private val maxReconnectAttempts = 3

    init {
        Log.d(TAG, "BillingManager: Inisializatsiya boshlandi")
        setupBillingClient()
    }

    private fun setupBillingClient() {
        val act = activity
        if (act == null) {
            Log.e(TAG, "BillingManager: Activity is null during initialization")
            return
        }
        billingClient = BillingClient.newBuilder(act)
            .setListener { billingResult, purchases ->
                Log.d(TAG, "OnPurchasesUpdated: Kod = ${billingResult.responseCode}")
                if (billingResult.responseCode == BillingResponseCode.OK && purchases != null) {
                    for (purchase in purchases) {
                        Log.d(TAG, "Xarid muvaffaqiyatli: ${purchase.products}")
                        processPurchase(purchase)
                    }
                } else {
                    Log.e(TAG, "Xaridda xatolik: ${billingResult.debugMessage}")
                    onPurchaseFailed(billingResult.responseCode)
                }
            }
            .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
            .build()

        startConnection()
    }

    private fun startConnection() {
        if (!::billingClient.isInitialized) {
            Log.e(TAG, "startConnection: billingClient is not initialized")
            return
        }
        Log.d(TAG, "Google Play'ga ulanishga harakat qilinmoqda...")
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingResponseCode.OK) {
                    Log.d(TAG, "Google Play'ga ulanish muvaffaqiyatli yakunlandi")
                    reconnectAttempts = 0
                    loadAllAvailableProducts()
                    checkPurchases()
                } else {
                    Log.e(TAG, "Ulanishda xatolik: ${billingResult.debugMessage}")
                }
            }
            override fun onBillingServiceDisconnected() {
                Log.w(TAG, "Google Play'dan aloqa uzildi. Qayta ulanish boshlanmoqda...")
                if (reconnectAttempts < maxReconnectAttempts) {
                    reconnectAttempts++
                    val delayMillis = 2000L * reconnectAttempts
                    Log.d(TAG, "Qayta ulanishga urinish: $reconnectAttempts. Kutish vaqti: $delayMillis ms")
                    
                    val handler = android.os.Handler(android.os.Looper.getMainLooper())
                    handler.postDelayed({
                        val act = activity
                        if (act != null && !act.isFinishing && !act.isDestroyed) {
                            startConnection()
                        }
                    }, delayMillis)
                } else {
                    Log.e(TAG, "Google Play ulanish chegarasi tugadi ($maxReconnectAttempts marta).")
                }
            }
        })
    }

    private fun loadAllAvailableProducts() {
        val productIds = listOf(
            "coins_100", "coins_500", "coins_1200", "coins_2500", "coins_6000", "no_ads"
        )

        val productList = productIds.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        val params = QueryProductDetailsParams.newBuilder().setProductList(productList).build()

        Log.d(TAG, "Mahsulot ma'lumotlarini serverdan so'ralmoqda...")
        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            val productDetailsList = result.productDetailsList
            
            if (billingResult.responseCode == BillingResponseCode.OK) {
                Log.d(TAG, "Mahsulotlar muvaffaqiyatli yuklandi: ${productDetailsList.size} ta")
                productDetailsList.forEach { productDetails ->
                    availableProducts[productDetails.productId] = productDetails
                    Log.d(TAG, "Yuklangan mahsulot: ${productDetails.productId} - Narxi: ${productDetails.oneTimePurchaseOfferDetails?.formattedPrice}")
                }
                activity?.runOnUiThread {
                    onProductsLoaded(productDetailsList)
                }
            } else {
                Log.e(TAG, "Mahsulotlarni yuklashda xato: ${billingResult.debugMessage}")
            }
        }
    }

    fun launchPurchase(productId: String) {
        val productDetails = availableProducts[productId]
        val act = activity

        if (productDetails != null && act != null) {
            Log.d(TAG, "Xarid oynasi ochilmoqda: $productId")
            val billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(
                    listOf(BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .build())
                )
                .build()
            billingClient.launchBillingFlow(act, billingFlowParams)
        } else {
            Log.e(TAG, "Xatolik: $productId haqida ma'lumot topilmadi yoki Activity null!")
            loadAllAvailableProducts()
        }
    }

    private fun processPurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            // firstOrNull() — bo'sh ro'yxat holatida IndexOutOfBoundsException dan himoya
            val productId = purchase.products.firstOrNull() ?: return
            Log.d(TAG, "Xarid qayta ishlanmoqda: $productId")

            // Aniq ro'yxat bilan tekshirish — "premium" so'ziga bog'liq emas
            val nonConsumableProducts = setOf("no_ads", "premium_bundle")
            val isConsumable = productId !in nonConsumableProducts

            if (isConsumable) {
                Log.d(TAG, "Consumable mahsulot (tanga) aniqlandi. Consume qilinmoqda...")
                val consumeParams = ConsumeParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.consumeAsync(consumeParams) { result, _ ->
                    if (result.responseCode == BillingResponseCode.OK) {
                        Log.d(TAG, "Mahsulot ishlatildi (consumed). Clientga xabar berildi.")
                        activity?.runOnUiThread { onPurchaseSuccess(productId) }
                    }
                }
            } else {
                Log.d(TAG, "Non-consumable (premium) aniqlandi. Acknowledge qilinmoqda...")
                if (!purchase.isAcknowledged) {
                    val acknowledgeParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    billingClient.acknowledgePurchase(acknowledgeParams) { result ->
                        if (result.responseCode == BillingResponseCode.OK) {
                            Log.d(TAG, "Premium tasdiqlandi (acknowledged).")
                            activity?.runOnUiThread { onPurchaseSuccess(productId) }
                        }
                    }
                } else {
                    Log.d(TAG, "Premium allaqachon tasdiqlangan.")
                    activity?.runOnUiThread { onPurchaseSuccess(productId) }
                }
            }
        }
    }

    fun checkPurchases() {
        if (!::billingClient.isInitialized) {
            Log.e(TAG, "checkPurchases: billingClient is not initialized")
            return
        }
        Log.d(TAG, "Eski xaridlarni tekshirish boshlandi...")
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingResponseCode.OK) {
                Log.d(TAG, "Eski xaridlar topildi: ${purchases.size} ta")
                purchases.forEach { processPurchase(it) }
            }
        }
    }
}