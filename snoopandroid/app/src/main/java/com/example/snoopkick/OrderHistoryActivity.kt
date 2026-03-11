package com.example.snoopkick

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snoopkick.adapters.OrderAdapter
import com.example.snoopkick.api.response.OrderData
import com.example.snoopkick.databinding.ActivityOrderHistoryBinding
import com.example.snoopkick.models.CartItem
import com.example.snoopkick.models.Order
import com.example.snoopkick.models.OrderStatus
import com.example.snoopkick.models.Product
import com.example.snoopkick.repository.Result
import com.example.snoopkick.utils.SessionManager
import com.example.snoopkick.viewmodel.OrderViewModel

class OrderHistoryActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityOrderHistoryBinding
    private lateinit var orderAdapter: OrderAdapter
    private lateinit var viewModel: OrderViewModel
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityOrderHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Initialize ViewModel and SessionManager
        viewModel = ViewModelProvider(this)[OrderViewModel::class.java]
        sessionManager = SessionManager.getInstance(this)
        
        // Make status bar transparent
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        
        setupUI()
        setupAnimations()
        setupClickListeners()
        observeOrders()
        loadOrdersFromApi()
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh orders list when returning to this screen
        loadOrdersFromApi()
    }
    
    private fun loadOrdersFromApi() {
        val token = sessionManager.getAuthToken()
        if (token != null) {
            viewModel.loadOrders(token)
        } else {
            updateEmptyState(emptyList())
        }
    }
    
    private fun observeOrders() {
        viewModel.orders.observe(this) { result ->
            when (result) {
                is Result.Loading -> {
                    binding.rvOrders.visibility = View.GONE
                    // Show loading indicator if available
                }
                is Result.Success -> {
                    val response = result.data
                    if (response.success && response.data != null) {
                        val orders = response.data.map { orderData -> 
                            convertToOrder(orderData) 
                        }
                        orderAdapter.updateOrders(orders)
                        updateEmptyState(orders)
                    } else {
                        updateEmptyState(emptyList())
                    }
                }
                is Result.Error -> {
                    Toast.makeText(this, "Failed to load orders", Toast.LENGTH_SHORT).show()
                    updateEmptyState(emptyList())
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
    
    private fun setupUI() {
        orderAdapter = OrderAdapter(emptyList()) { order ->
            // Navigate to Track Order
            val intent = Intent(this, TrackOrderActivity::class.java).apply {
                putExtra(TrackOrderActivity.EXTRA_ORDER_ID, order.id)
            }
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
        
        binding.rvOrders.apply {
            layoutManager = LinearLayoutManager(this@OrderHistoryActivity)
            adapter = orderAdapter
            layoutAnimation = AnimationUtils.loadLayoutAnimation(
                this@OrderHistoryActivity,
                R.anim.layout_animation
            )
        }
    }
    
    private fun updateEmptyState(orders: List<Order>) {
        if (orders.isEmpty()) {
            binding.rvOrders.visibility = View.GONE
            // Show empty state if you have one
        } else {
            binding.rvOrders.visibility = View.VISIBLE
        }
    }
    
    private fun setupAnimations() {
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        binding.header.startAnimation(fadeIn)
        
        // Delay RecyclerView animation to start after header
        binding.rvOrders.postDelayed({
            binding.rvOrders.scheduleLayoutAnimation()
        }, 200)
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        binding.btnFilter.setOnClickListener {
            // Filter functionality
        }
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
}
