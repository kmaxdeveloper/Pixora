package uz.kmax.pixora.presentation.fragment.main

import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import uz.kmax.base.extension.onFragmentBackPressed
import uz.kmax.base.fragment.BaseFragmentNV
import uz.kmax.pixora.R
import uz.kmax.pixora.data.adapter.ShopAdapter
import uz.kmax.pixora.data.extension.checkInternet
import uz.kmax.pixora.data.helper.DialogHelper
import uz.kmax.pixora.data.manager.BillingManager
import uz.kmax.pixora.data.manager.NetworkManager
import uz.kmax.pixora.data.manager.SoundEffects
import uz.kmax.pixora.data.manager.SharedPref
import uz.kmax.pixora.databinding.DialogShopInfoBinding
import uz.kmax.pixora.databinding.FragmentShopBinding
import uz.kmax.pixora.domain.shop.ShopData
import uz.kmax.pixora.presentation.viewmodel.ShopViewModel
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class ShopFragment : BaseFragmentNV<FragmentShopBinding>(FragmentShopBinding::inflate) {
    private val adapter by lazy { ShopAdapter() }
    
    private val shopViewModel: ShopViewModel by viewModels()

    @Inject lateinit var soundEffects: SoundEffects
    @Inject lateinit var networkManager: NetworkManager
    @Inject lateinit var sharedPref: SharedPref
    
    private lateinit var billingManager: BillingManager

    override fun onViewCreated() {
        binding.recyclerShop.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerShop.adapter = adapter

        billingManager = BillingManager(this,
            onPurchaseSuccess = { productId ->
                handleSuccess(productId)
            },
            onPurchaseFailed = { errorCode ->
                Toast.makeText(context, getString(R.string.purchase_failed, errorCode), Toast.LENGTH_SHORT).show()
            },
            onProductsLoaded = { detailsList ->
                if (detailsList.isNotEmpty()) {
                    shopViewModel.updateShopUI(detailsList)
                }
            }
        )

        // ViewModel State larni tinglash
        viewLifecycleOwner.lifecycleScope.launch {
            shopViewModel.coinCount.collectLatest { coins ->
                binding.userCoins.text = coins.toString()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            shopViewModel.shopItems.collectLatest { items ->
                if (items.isNotEmpty()) {
                    binding.shimmerView.stopShimmer()
                    binding.shimmerView.visibility = android.view.View.GONE
                    binding.recyclerShop.visibility = android.view.View.VISIBLE
                    adapter.setItems(ArrayList(items))
                }
            }
        }

        adapter.setOnItemSendListener { item ->
            soundEffects.play("click")
            checkInternet(networkManager) {
                if (item.itemId.isNotEmpty()) {
                    if (sharedPref.getUserLoginStatus()) {
                        billingManager.launchPurchase(item.itemId)
                    } else {
                        showGuestWarningDialog(item.itemId)
                    }
                }
            }
        }

        adapter.setOnInfoClickListener { item ->
            soundEffects.play("click")
            showInfoDialog(item)
        }

        binding.btnBack.setOnClickListener {
            soundEffects.play("click")
            if (navController.currentDestination?.id == R.id.shopFragment) {
                navController.navigate(R.id.action_shopFragment_to_menuFragment)
            }
        }
        onFragmentBackPressed {
            if (navController.currentDestination?.id == R.id.shopFragment) {
                navController.navigate(R.id.action_shopFragment_to_menuFragment)
            }
        }
    }

    private fun showGuestWarningDialog(itemId: String) {
        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.guest_warning_title)
            .setMessage(R.string.guest_warning_message)
            .setPositiveButton(R.string.guest_login) { d, _ ->
                d.dismiss()
                if (navController.currentDestination?.id == R.id.shopFragment) {
                    navController.navigate(R.id.action_shopFragment_to_userRegisterFragment)
                }
            }
            .setNegativeButton(R.string.guest_continue) { d, _ ->
                d.dismiss()
                billingManager.launchPurchase(itemId)
            }
            .setNeutralButton(R.string.close) { d, _ ->
                d.dismiss()
            }
            .create()
        dialog.show()
    }

    private fun showInfoDialog(item: ShopData) {
        val dialog = BottomSheetDialog(requireContext())
        val dialogBinding = DialogShopInfoBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        dialogBinding.imgProduct.setImageResource(item.itemImageRes)
        dialogBinding.txtTitle.text = item.itemName
        
        val description = when(item.itemId) {
            "coins_100" -> getString(R.string.shop_desc_100)
            "coins_500" -> getString(R.string.shop_desc_500, item.itemBonus)
            "coins_1200" -> getString(R.string.shop_desc_1200, item.itemBonus)
            "coins_2500" -> getString(R.string.shop_desc_2500, item.itemBonus)
            "coins_6000" -> getString(R.string.shop_desc_6000, item.itemBonus)
            "no_ads" -> getString(R.string.shop_desc_no_ads, item.itemBonus)
            else -> getString(R.string.shop_desc_not_found)
        }
        
        dialogBinding.txtDescription.text = description
        dialogBinding.btnClose.setOnClickListener {
            soundEffects.play("click")
            dialog.dismiss()
        }

        DialogHelper.showWithoutNavigation(dialog)
        dialog.show()
    }

    private fun handleSuccess(id: String) {
        showKonfetti()
        soundEffects.play("success")
        
        val messageRes = shopViewModel.handlePurchaseSuccess(id)
        if (messageRes != null) {
            Toast.makeText(context, getString(messageRes), Toast.LENGTH_SHORT).show()
        }
    }

    private fun showKonfetti() {
        if (view == null) return
        val party = Party(
            speed = 0f,
            maxSpeed = 30f,
            damping = 0.9f,
            spread = 360,
            colors = listOf(0xfce18a, 0xff726d, 0xf4306d, 0xb48def),
            position = Position.Relative(0.5, 0.3),
            emitter = Emitter(duration = 100, TimeUnit.MILLISECONDS).max(100)
        )
        binding.konfettiView.start(party)
    }
}
