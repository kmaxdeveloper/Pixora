package uz.kmax.pixora.data.manager
//
//import android.app.Activity
//import android.content.Context
//import com.android.billingclient.api.BillingClient
//import com.android.billingclient.api.BillingClientStateListener
//import com.android.billingclient.api.BillingFlowParams
//import com.android.billingclient.api.BillingResult
//import com.android.billingclient.api.Purchase
//import com.android.billingclient.api.PurchasesUpdatedListener
//import com.android.billingclient.api.QueryProductDetailsParams
//import uz.kmax.pixora.data.transfer.PurchaseCallback
//
//class PurchaseManager(
//    private val context: Context,
//    private val callback: PurchaseCallback
//) : PurchasesUpdatedListener {
//
//    private val billingClient: BillingClient
//    private val securePrefs: SharedPreferences
//
//    init {
//        securePrefs = EncryptedSharedPreferences.create(
//            context,
//            "pixora_secure",
//            MasterKey.Builder(context)
//                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
//                .build(),
//            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
//            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
//        )
//
//        billingClient = BillingClient.newBuilder(context)
//            .enablePendingPurchases()
//            .setListener(this)
//            .build()
//
//        connectBilling()
//    }
//
//    // ---------------- CONNECT ----------------
//
//    private fun connectBilling() {
//        billingClient.startConnection(object : BillingClientStateListener {
//            override fun onBillingSetupFinished(result: BillingResult) {}
//            override fun onBillingServiceDisconnected() {}
//        })
//    }
//
//    // ---------------- PUBLIC API (UI FAQAT SHUNI KO‘RADI) ----------------
//
//    fun buyPremium(activity: Activity) {
//        startPurchase(activity, PRODUCT_PREMIUM)
//    }
//
//    fun buyCoins100(activity: Activity) {
//        startPurchase(activity, PRODUCT_COINS_100)
//    }
//
//    fun buyCoins500(activity: Activity) {
//        startPurchase(activity, PRODUCT_COINS_500)
//    }
//
//    // ---------------- INTERNAL PURCHASE FLOW ----------------
//
//    private fun startPurchase(activity: Activity, productId: String) {
//        val params = QueryProductDetailsParams.newBuilder()
//            .setProductList(
//                listOf(
//                    QueryProductDetailsParams.Product.newBuilder()
//                        .setProductId(productId)
//                        .setProductType(BillingClient.ProductType.INAPP)
//                        .build()
//                )
//            ).build()
//
//        billingClient.queryProductDetailsAsync(params) { _, products ->
//            val product = products.firstOrNull()
//            if (product == null) {
//                callback.onPurchaseError("Product not found")
//                return@queryProductDetailsAsync
//            }
//
//            val flowParams = BillingFlowParams.newBuilder()
//                .setProductDetailsParamsList(
//                    listOf(
//                        BillingFlowParams.ProductDetailsParams.newBuilder()
//                            .setProductDetails(product)
//                            .build()
//                    )
//                ).build()
//
//            billingClient.launchBillingFlow(activity, flowParams)
//        }
//    }
//
//    // ---------------- RESULT ----------------
//
//    override fun onPurchasesUpdated(
//        result: BillingResult,
//        purchases: MutableList<Purchase>?
//    ) {
//        when (result.responseCode) {
//
//            BillingClient.BillingResponseCode.OK -> {
//                purchases?.forEach { handlePurchase(it) }
//            }
//
//            BillingClient.BillingResponseCode.USER_CANCELED -> {
//                callback.onPurchaseCancelled()
//            }
//
//            else -> {
//                callback.onPurchaseError(result.debugMessage)
//            }
//        }
//    }
//
//    // ---------------- HANDLE PURCHASE ----------------
//
//    private fun handlePurchase(purchase: Purchase) {
//        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return
//
//        when {
//            purchase.products.contains(PRODUCT_PREMIUM) -> {
//                cachePremium()
//                callback.onPurchaseSuccess(PurchaseType.PREMIUM)
//            }
//
//            purchase.products.contains(PRODUCT_COINS_100) -> {
//                addCoins(100)
//                callback.onPurchaseSuccess(PurchaseType.COINS)
//            }
//
//            purchase.products.contains(PRODUCT_COINS_500) -> {
//                addCoins(500)
//                callback.onPurchaseSuccess(PurchaseType.COINS)
//            }
//        }
//
//        acknowledge(purchase)
//    }
//
//    // ---------------- ACK ----------------
//
//    private fun acknowledge(purchase: Purchase) {
//        if (purchase.isAcknowledged) return
//
//        val params = AcknowledgePurchaseParams.newBuilder()
//            .setPurchaseToken(purchase.purchaseToken)
//            .build()
//
//        billingClient.acknowledgePurchase(params) {}
//    }
//
//    // ---------------- PREMIUM CACHE (UI UCHUN) ----------------
//
//    private fun cachePremium() {
//        securePrefs.edit()
//            .putBoolean("premium_cached", true)
//            .apply()
//    }
//
//    fun isPremiumCached(): Boolean =
//        securePrefs.getBoolean("premium_cached", false)
//
//    // ---------------- COINS (ENCRYPTED) ----------------
//
//    private val deviceSalt =
//        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
//
//    fun getCoins(): Int {
//        val enc = securePrefs.getInt("coins", 0)
//        return enc xor deviceSalt.hashCode()
//    }
//
//    private fun saveCoins(value: Int) {
//        securePrefs.edit()
//            .putInt("coins", value xor deviceSalt.hashCode())
//            .apply()
//    }
//
//    private fun addCoins(amount: Int) {
//        saveCoins(getCoins() + amount)
//    }
//}
