package com.example.snoopkick

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.snoopkick.data.CartManager
import com.example.snoopkick.data.OrderManager
import com.example.snoopkick.databinding.ActivityCheckoutBinding
import com.example.snoopkick.databinding.ItemCheckoutBinding
import com.example.snoopkick.repository.CartRepository
import com.example.snoopkick.repository.OrderRepository
import com.example.snoopkick.repository.Result
import com.example.snoopkick.utils.PurchaseUnit
import com.example.snoopkick.utils.MidtransConfig
import com.example.snoopkick.utils.NetworkUtils
import com.example.snoopkick.utils.FormatUtils
import com.example.snoopkick.utils.SessionManager
import com.example.snoopkick.viewmodel.PaymentViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class CheckoutActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "CheckoutActivity"
    }
    
    private lateinit var binding: ActivityCheckoutBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var paymentViewModel: PaymentViewModel
    private val orderRepository = OrderRepository()
    private val cartRepository = CartRepository()
    
    // For storing current order info during payment
    private var currentOrderNumber: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Initialize managers
        sessionManager = SessionManager.getInstance(this)
        paymentViewModel = ViewModelProvider(this)[PaymentViewModel::class.java]
        OrderManager.init(this)
        
        // Make status bar transparent
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        
        setupAnimations()
        setupClickListeners()
        observePaymentViewModel()
        updateCheckoutSummary()
        prefillUserInfo()
        setupOrderItems()
    }

    private fun updateCheckoutSummary() {
        val subtotal = CartManager.getSubtotal()
        val total = CartManager.getTotal()

        binding.tvCheckoutSubtotal.text = FormatUtils.formatRupiah(subtotal)
        binding.tvCheckoutShipping.text =
            FormatUtils.formatRupiah(CartManager.getShippingCost().toDouble())
        binding.tvCheckoutTotal.text = FormatUtils.formatRupiah(total)
        binding.tvItemCount.text = "Subtotal (${CartManager.getItemCount()} items)"
    }

    private fun setupOrderItems() {
        binding.orderItemsContainer.removeAllViews()

        CartManager.getCartItems().forEach { item ->
            val itemBinding = ItemCheckoutBinding.inflate(
                layoutInflater,
                binding.orderItemsContainer,
                false
            )
            val product = item.product

            Glide.with(this)
                .load(product.imageUrl)
                .transform(RoundedCorners(16))
                .placeholder(R.drawable.bg_card_dark)
                .into(itemBinding.ivProduct)

            itemBinding.tvProductName.text = product.name
            itemBinding.tvProductDetails.text = buildString {
                append("Size ${product.size} · ${product.condition} · Qty ${item.quantity}")
                if (item.unit != PurchaseUnit.PCS) {
                    append(" · ${item.unit.label}")
                }
            }
            itemBinding.tvProductPrice.text = FormatUtils.formatRupiah(item.pricing.subtotal)
            binding.orderItemsContainer.addView(itemBinding.root)
        }
    }
    
    private fun observePaymentViewModel() {
        paymentViewModel.snapToken.observe(this) { snapTokenData ->
            snapTokenData?.let { data ->
                Log.d(TAG, "Received snap token: ${data.snapToken}")
                currentOrderNumber = data.orderNumber
                
                // Start Midtrans payment UI
                startMidtransPayment(data.snapToken, data.clientKey)
                
                // Clear the token after use
                paymentViewModel.clearSnapToken()
            }
        }
        
        paymentViewModel.isLoading.observe(this) { isLoading ->
            binding.btnPay.isEnabled = !isLoading
            binding.btnPay.text = if (isLoading) "Processing..." else "Pay Now"
        }
        
        paymentViewModel.error.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
                binding.btnPay.isEnabled = true
                binding.btnPay.text = "Pay Now"
                paymentViewModel.clearError()
            }
        }
    }
    
    private fun startMidtransPayment(snapToken: String, clientKey: String) {
        // Open Midtrans Snap in WebView or browser
        // For Midtrans SDK 2.0, we use the redirect URL
        val intent = Intent(this, MidtransPaymentActivity::class.java).apply {
            putExtra(MidtransPaymentActivity.EXTRA_SNAP_TOKEN, snapToken)
            putExtra(MidtransPaymentActivity.EXTRA_CLIENT_KEY, clientKey)
            putExtra(MidtransPaymentActivity.EXTRA_ORDER_NUMBER, currentOrderNumber)
        }
        midtransPaymentLauncher.launch(intent)
    }
    
    private val midtransPaymentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        when (result.resultCode) {
            Activity.RESULT_OK -> {
                // Payment successful
                val orderNumber = result.data?.getStringExtra(MidtransPaymentActivity.EXTRA_ORDER_NUMBER)
                Toast.makeText(this, "Payment successful!", Toast.LENGTH_LONG).show()
                
                // Clear cart
                CartManager.clearCart()
                
                // Navigate to order tracking
                orderNumber?.let {
                    navigateToTrackOrder(it)
                } ?: run {
                    finish()
                }
            }
            Activity.RESULT_CANCELED -> {
                // Payment cancelled or pending
                val status = result.data?.getStringExtra("status") ?: "cancelled"
                when (status) {
                    "pending" -> {
                        Toast.makeText(this, "Payment pending. Please complete the payment.", Toast.LENGTH_LONG).show()
                    }
                    else -> {
                        Toast.makeText(this, "Payment cancelled", Toast.LENGTH_SHORT).show()
                        binding.btnPay.isEnabled = true
                        binding.btnPay.text = "Pay Now"
                    }
                }
            }
        }
    }
    
    private fun prefillUserInfo() {
        if (sessionManager.isLoggedIn()) {
            sessionManager.getUser()?.let { user ->
                if (!user.name.isNullOrEmpty()) {
                    binding.etFullName.setText(user.name)
                }
                if (!user.address.isNullOrEmpty()) {
                    binding.etAddress.setText(user.address)
                }
            }
        }

        updateShippingAddressPreview()
    }

    private fun updateShippingAddressPreview() {
        val address = binding.etAddress.text.toString().trim()
        val cityZip = binding.etCityZip.text.toString().trim()
        val summary = listOf(address, cityZip)
            .filter { it.isNotEmpty() }
            .joinToString(", ")

        binding.tvShippingAddress.text = summary.ifEmpty { "Add your shipping address" }
    }

    private fun showAddressEditor() {
        binding.addressForm.visibility = View.VISIBLE
        binding.btnChangeAddress.text = "Done"
        binding.scrollView.post {
            binding.scrollView.smoothScrollTo(0, binding.addressForm.bottom)
        }
    }
    
    private fun setupAnimations() {
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        binding.root.startAnimation(fadeIn)
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        binding.btnChangeAddress.setOnClickListener {
            if (binding.addressForm.visibility == View.VISIBLE) {
                updateShippingAddressPreview()
                binding.addressForm.visibility = View.GONE
                binding.btnChangeAddress.text = "Change"
            } else {
                showAddressEditor()
            }
        }
        
        binding.btnPay.setOnClickListener {
            placeOrder()
        }
    }
    
    private fun placeOrder() {
        // Validate form
        val fullName = binding.etFullName.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()
        val cityZip = binding.etCityZip.text.toString().trim()
        
        if (fullName.isEmpty()) {
            showAddressEditor()
            binding.etFullName.error = "Full name is required"
            binding.etFullName.requestFocus()
            return
        } else {
            binding.etFullName.error = null
        }
        
        if (address.isEmpty()) {
            showAddressEditor()
            binding.etAddress.error = "Address is required"
            binding.etAddress.requestFocus()
            return
        } else {
            binding.etAddress.error = null
        }
        
        if (cityZip.isEmpty()) {
            showAddressEditor()
            binding.etCityZip.error = "City & ZIP is required"
            binding.etCityZip.requestFocus()
            return
        } else {
            binding.etCityZip.error = null
        }
        
        // Get cart items
        val cartItems = CartManager.getCartItems()
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Log cart items before creating order
        Log.d(TAG, "Cart items count: ${cartItems.size}")
        cartItems.forEach { item ->
            Log.d(TAG, "Cart item: ${item.product.name}, qty: ${item.quantity}")
        }
        
        // Disable button and show loading
        binding.btnPay.isEnabled = false
        binding.btnPay.text = "Processing..."
        
        // Parse city and zip
        val cityZipParts = cityZip.split(",").map { it.trim() }
        val city = cityZipParts.getOrNull(0) ?: cityZip
        val zip = cityZipParts.getOrNull(1) ?: ""
        
        // Check if logged in and has network - use Midtrans payment
        val token = sessionManager.getAuthToken()
        if (!token.isNullOrEmpty() && NetworkUtils.isNetworkAvailable(this)) {
            // Start Midtrans payment flow
            startMidtransPaymentFlow(token, fullName, address, city, zip)
        } else if (!token.isNullOrEmpty()) {
            Toast.makeText(this, "Please check your internet connection", Toast.LENGTH_SHORT).show()
            binding.btnPay.isEnabled = true
            binding.btnPay.text = "Pay Now"
        } else {
            Toast.makeText(this, "Please login to continue", Toast.LENGTH_SHORT).show()
            binding.btnPay.isEnabled = true
            binding.btnPay.text = "Pay Now"
        }
    }
    
    private fun startMidtransPaymentFlow(
        token: String,
        fullName: String,
        address: String,
        city: String,
        zip: String
    ) {
        // Get phone number from user profile, use default if empty
        val userPhone = sessionManager.getUser()?.phone
        val phone = if (!userPhone.isNullOrEmpty()) userPhone else "000000000000"
        
        Log.d(TAG, "Starting Midtrans payment flow - Name: $fullName, Phone: $phone")
        
        // First sync cart to server
        lifecycleScope.launch {
            try {
                val cartItems = CartManager.getCartItems()
                Log.d(TAG, "Replacing server cart with ${cartItems.size} selected cart items...")

                val clearResult = cartRepository.clearCart(token)
                if (clearResult is Result.Error) {
                    throw IllegalStateException("Failed to synchronize cart: ${clearResult.message}")
                }
                
                for (item in cartItems) {
                    val addResult = cartRepository.addToCart(token, item.product.id, item.quantity, item.unit)
                    if (addResult is Result.Error) {
                        throw IllegalStateException(
                            "Failed to synchronize cart item '${item.product.name}': ${addResult.message}"
                        )
                    }
                }
                
                // Request snap token from server
                paymentViewModel.getSnapToken(
                    token = token,
                    shippingName = fullName,
                    shippingAddress = address,
                    shippingPhone = phone,
                    shippingCity = city,
                    shippingPostalCode = zip,
                    shippingCost = CartManager.getShippingCost()
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing cart: ${e.message}")
                Toast.makeText(
                    this@CheckoutActivity,
                    "Checkout failed: ${e.message ?: "Please try again"}",
                    Toast.LENGTH_LONG
                ).show()
                binding.btnPay.isEnabled = true
                binding.btnPay.text = "Pay Now"
            }
        }
    }
    
    private fun navigateToTrackOrder(orderId: String) {
        // Navigate to Track Order page to show the new order
        val intent = Intent(this, TrackOrderActivity::class.java).apply {
            putExtra(TrackOrderActivity.EXTRA_ORDER_ID, orderId)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        Log.d(TAG, "Navigating to TrackOrder with orderId: $orderId")
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        finish()
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
}
