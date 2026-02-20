package uz.kmax.pixora.data.manager

import android.util.Log
import androidx.fragment.app.Fragment
import com.android.billingclient.api.*
import com.android.billingclient.api.BillingClient.BillingResponseCode

class BillingManager(
    private val fragment: Fragment,
    private val onPurchaseSuccess: (productId: String) -> Unit,
    private val onPurchaseFailed: (errorCode: Int) -> Unit
) {
    private val TAG = "BillingManager"
    private val activity = fragment.requireActivity()
    private lateinit var billingClient: BillingClient

    private var availableProducts = mutableMapOf<String, ProductDetails>()

    init {
        Log.d(TAG, "BillingManager: Inisializatsiya boshlandi")
        setupBillingClient()
    }

    private fun setupBillingClient() {
        billingClient = BillingClient.newBuilder(activity)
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
            .enablePendingPurchases()
            .build()

        startConnection()
    }

    private fun startConnection() {
        Log.d(TAG, "Google Play'ga ulanishga harakat qilinmoqda...")
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingResponseCode.OK) {
                    Log.d(TAG, "Google Play'ga ulanish muvaffaqiyatli yakunlandi")
                    loadAllAvailableProducts()
                    checkPurchases()
                } else {
                    Log.e(TAG, "Ulanishda xatolik: ${billingResult.debugMessage}")
                }
            }
            override fun onBillingServiceDisconnected() {
                Log.w(TAG, "Google Play'dan aloqa uzildi. Qayta ulanish boshlanmoqda...")
                startConnection()
            }
        })
    }

    private fun loadAllAvailableProducts() {
        val productIds = listOf(
            "coins_100", "coins_500", "coins_1200", "coins_2500", "coins_6000", "premium_ads_free"
        )

        val productList = productIds.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        val params = QueryProductDetailsParams.newBuilder().setProductList(productList).build()

        Log.d(TAG, "Mahsulot ma'lumotlarini serverdan so'ralmoqda...")
        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingResponseCode.OK) {
                Log.d(TAG, "Mahsulotlar muvaffaqiyatli yuklandi: ${productDetailsList.size} ta")
                productDetailsList.forEach {
                    availableProducts[it.productId] = it
                    Log.d(TAG, "Yuklangan mahsulot: ${it.productId} - Narxi: ${it.oneTimePurchaseOfferDetails?.formattedPrice}")
                }
            } else {
                Log.e(TAG, "Mahsulotlarni yuklashda xato: ${billingResult.debugMessage}")
            }
        }
    }

    fun launchPurchase(productId: String) {
        val productDetails = availableProducts[productId]

        if (productDetails != null) {
            Log.d(TAG, "Xarid oynasi ochilmoqda: $productId")
            val billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(
                    listOf(BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .build())
                )
                .build()
            billingClient.launchBillingFlow(activity, billingFlowParams)
        } else {
            Log.e(TAG, "Xatolik: $productId haqida ma'lumot topilmadi (Map bo'sh)!")
            loadAllAvailableProducts()
        }
    }

    private fun processPurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            val productId = purchase.products[0]
            Log.d(TAG, "Xarid qayta ishlanmoqda: $productId")

            val isConsumable = !productId.contains("premium", ignoreCase = true)

            if (isConsumable) {
                Log.d(TAG, "Consumable mahsulot (tanga) aniqlandi. Consume qilinmoqda...")
                val consumeParams = ConsumeParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.consumeAsync(consumeParams) { result, _ ->
                    if (result.responseCode == BillingResponseCode.OK) {
                        Log.d(TAG, "Mahsulot ishlatildi (consumed). Clientga xabar berildi.")
                        activity.runOnUiThread { onPurchaseSuccess(productId) }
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
                            activity.runOnUiThread { onPurchaseSuccess(productId) }
                        }
                    }
                } else {
                    Log.d(TAG, "Premium allaqachon tasdiqlangan.")
                    activity.runOnUiThread { onPurchaseSuccess(productId) }
                }
            }
        }
    }

    fun checkPurchases() {
        Log.d(TAG, "Eski xaridlarni tekshirish boshlandi...")
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(params) { result, purchases ->
            Log.d(TAG, "Eski xaridlar topildi: ${purchases.size} ta")
            purchases.forEach { processPurchase(it) }
        }
    }
}