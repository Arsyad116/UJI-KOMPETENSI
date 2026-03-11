package com.example.snoopkick

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.snoopkick.adapters.TrackingStepAdapter
import com.example.snoopkick.api.response.OrderData
import com.example.snoopkick.data.SampleDataExtended
import com.example.snoopkick.databinding.ActivityTrackOrderBinding
import com.example.snoopkick.models.CartItem
import com.example.snoopkick.models.Order
import com.example.snoopkick.models.OrderStatus
import com.example.snoopkick.models.Product
import com.example.snoopkick.models.TrackingInfo
import com.example.snoopkick.models.TrackingStep
import com.example.snoopkick.repository.Result
import com.example.snoopkick.utils.FormatUtils
import com.example.snoopkick.utils.SessionManager
import com.example.snoopkick.viewmodel.OrderViewModel
import java.text.SimpleDateFormat
import java.util.*

class TrackOrderActivity : AppCompatActivity() {
    
    companion object {
        const val EXTRA_ORDER_ID = "extra_order_id"
    }
    
    private lateinit var binding: ActivityTrackOrderBinding
    private lateinit var trackingStepAdapter: TrackingStepAdapter
    private lateinit var viewModel: OrderViewModel
    private lateinit var sessionManager: SessionManager
    private var orderId: String = ""
    private var order: Order? = null
    private var trackingInfo: TrackingInfo? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrackOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Initialize ViewModel and SessionManager
        viewModel = ViewModelProvider(this)[OrderViewModel::class.java]
        sessionManager = SessionManager.getInstance(this)
        
        orderId = intent.getStringExtra(EXTRA_ORDER_ID) ?: ""
        
        setupToolbar()
        setupButtons()
        observeOrderDetail()
        loadOrderFromApi()
    }
    
    private fun loadOrderFromApi() {
        val token = sessionManager.getAuthToken()
        if (token != null && orderId.isNotEmpty()) {
            viewModel.loadOrderDetail(token, orderId)
        } else {
            Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
    
    private fun observeOrderDetail() {
        viewModel.orderDetail.observe(this) { result ->
            when (result) {
                is Result.Loading -> {
                    // Show loading
                }
                is Result.Success -> {
                    val response = result.data
                    if (response.success && response.data != null) {
                        order = convertToOrder(response.data)
                        trackingInfo = generateTrackingInfo(response.data)
                        setupOrderInfo()
                        setupOrderItems()
                        setupTrackingSteps()
                    } else {
                        Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                is Result.Error -> {
                    Toast.makeText(this, "Failed to load order", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
    
    private fun convertToOrder(orderData: OrderData): Order {
        val items = orderData.items?.map { item ->
            CartItem(
                product = Product(
                    id = item.productId,
                    name = item.productName,
                    brand = "",
                    price = item.price,
                    imageUrl = item.productImage,
                    size = "",
                    condition = "",
                    description = ""
                ),
                quantity = item.quantity
            )
        } ?: emptyList()
        
        return Order(
            id = orderData.id,
            orderNumber = orderData.orderNumber,
            date = orderData.createdAt,
            status = parseOrderStatus(orderData.status),
            items = items,
            totalAmount = orderData.total,
            shippingAddress = "${orderData.shippingName ?: ""}\n${orderData.shippingAddress ?: ""}"
        )
    }
    
    private fun parseOrderStatus(status: String): OrderStatus {
        return when (status.lowercase()) {
            "pending" -> OrderStatus.PENDING
            "processing" -> OrderStatus.PROCESSING
            "shipped" -> OrderStatus.SHIPPED
            "delivered" -> OrderStatus.DELIVERED
            "completed" -> OrderStatus.COMPLETED
            "cancelled" -> OrderStatus.CANCELLED
            else -> OrderStatus.PENDING
        }
    }
    
    private fun generateTrackingInfo(orderData: OrderData): TrackingInfo {
        val steps = mutableListOf<TrackingStep>()
        val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US)
        val currentTime = Date()
        
        // Generate tracking steps based on status
        steps.add(TrackingStep(
            title = "Order Placed",
            description = "Your order has been placed successfully",
            timestamp = orderData.createdAt,
            isCompleted = true,
            isCurrent = orderData.status == "pending"
        ))
        
        if (orderData.status in listOf("processing", "shipped", "delivered", "completed")) {
            steps.add(TrackingStep(
                title = "Processing",
                description = "Your order is being processed",
                timestamp = dateFormat.format(currentTime),
                isCompleted = true,
                isCurrent = orderData.status == "processing"
            ))
        }
        
        if (orderData.status in listOf("shipped", "delivered", "completed")) {
            steps.add(TrackingStep(
                title = "Shipped",
                description = "Your order has been shipped",
                timestamp = dateFormat.format(currentTime),
                isCompleted = true,
                isCurrent = orderData.status == "shipped"
            ))
        }
        
        if (orderData.status in listOf("delivered", "completed")) {
            steps.add(TrackingStep(
                title = "Delivered",
                description = "Your order has been delivered",
                timestamp = dateFormat.format(currentTime),
                isCompleted = true,
                isCurrent = orderData.status == "delivered"
            ))
        }
        
        if (orderData.status == "completed") {
            steps.add(TrackingStep(
                title = "Completed",
                description = "Order completed successfully",
                timestamp = dateFormat.format(currentTime),
                isCompleted = true,
                isCurrent = true
            ))
        }
        
        return TrackingInfo(
            orderNumber = orderData.orderNumber,
            courierName = "SnoopKick Express",
            trackingNumber = "SK${orderData.id.padStart(8, '0')}",
            estimatedDelivery = "3-5 Business Days",
            steps = steps
        )
    }
    
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }
    
    private fun setupOrderInfo() {
        trackingInfo?.let { tracking ->
            binding.tvOrderNumber.text = tracking.orderNumber
            binding.tvCourier.text = tracking.courierName
            binding.tvTrackingNumber.text = tracking.trackingNumber
            binding.tvEstimatedDelivery.text = tracking.estimatedDelivery
        }
    }
    
    private fun setupOrderItems() {
        order?.let { ord ->
            if (ord.items.isNotEmpty()) {
                binding.layoutOrderItems.removeAllViews()
                
                for (item in ord.items) {
                    addOrderItemView(item)
                }
                
                // Add total
                addTotalView(ord.totalAmount)
                
                binding.cardOrderItems.visibility = View.VISIBLE
            } else {
                binding.cardOrderItems.visibility = View.GONE
            }
        } ?: run {
            binding.cardOrderItems.visibility = View.GONE
        }
    }
    
    private fun addOrderItemView(cartItem: CartItem) {
        val itemView = LayoutInflater.from(this).inflate(
            R.layout.item_order_product, 
            binding.layoutOrderItems, 
            false
        )
        
        val ivProductImage = itemView.findViewById<ImageView>(R.id.ivProductImage)
        val tvProductName = itemView.findViewById<TextView>(R.id.tvProductName)
        val tvProductSize = itemView.findViewById<TextView>(R.id.tvProductSize)
        val tvQuantity = itemView.findViewById<TextView>(R.id.tvQuantity)
        val tvProductPrice = itemView.findViewById<TextView>(R.id.tvProductPrice)
        
        // Get product data
        val product = cartItem.product
        val productName = product.name
        val productSize = product.size
        val productImage = product.imageUrl
        
        // Log for debugging
        android.util.Log.d("TrackOrderActivity", "Product: name=$productName, size=$productSize, image=$productImage")
        
        // Load product image
        Glide.with(this)
            .load(productImage)
            .placeholder(R.drawable.bg_card_dark)
            .into(ivProductImage)
        
        tvProductName.text = productName
        tvProductSize.text = productSize
        tvQuantity.text = "Qty: ${cartItem.quantity}"
        tvProductPrice.text = FormatUtils.formatPrice(cartItem.totalPrice)
        
        binding.layoutOrderItems.addView(itemView)
    }
    
    private fun addTotalView(total: Double) {
        val divider = View(this).apply {
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                1
            ).apply {
                topMargin = 16
                bottomMargin = 16
            }
            setBackgroundResource(R.color.divider)
        }
        binding.layoutOrderItems.addView(divider)
        
        val totalView = LayoutInflater.from(this).inflate(
            android.R.layout.simple_list_item_2,
            binding.layoutOrderItems,
            false
        ) as android.widget.TwoLineListItem
        
        // Create a simple total row
        val totalLayout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        
        val labelText = TextView(this).apply {
            text = "Total"
            setTextColor(resources.getColor(R.color.text_primary, null))
            textSize = 16f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            layoutParams = android.widget.LinearLayout.LayoutParams(
                0,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        
        val priceText = TextView(this).apply {
            text = FormatUtils.formatPrice(total)
            setTextColor(resources.getColor(R.color.text_primary, null))
            textSize = 16f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        
        totalLayout.addView(labelText)
        totalLayout.addView(priceText)
        binding.layoutOrderItems.addView(totalLayout)
    }
    
    private fun setupTrackingSteps() {
        trackingInfo?.let { tracking ->
            trackingStepAdapter = TrackingStepAdapter(tracking.steps)
            
            binding.rvTrackingSteps.apply {
                layoutManager = LinearLayoutManager(this@TrackOrderActivity)
                adapter = trackingStepAdapter
            }
        }
    }
    
    private fun setupButtons() {
        binding.btnCopyTracking.setOnClickListener {
            trackingInfo?.let { tracking ->
                copyToClipboard(tracking.trackingNumber)
                Toast.makeText(this, "Tracking number copied", Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.btnContactSupport.setOnClickListener {
            val intent = Intent(this, HelpCenterActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }
    
    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Tracking Number", text)
        clipboard.setPrimaryClip(clip)
    }
}
