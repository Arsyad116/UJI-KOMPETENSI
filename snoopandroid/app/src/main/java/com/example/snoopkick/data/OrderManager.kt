package com.example.snoopkick.data

import android.content.Context
import android.content.SharedPreferences
import com.example.snoopkick.models.CartItem
import com.example.snoopkick.models.Order
import com.example.snoopkick.models.OrderStatus
import com.example.snoopkick.models.Product
import com.example.snoopkick.models.TrackingInfo
import com.example.snoopkick.models.TrackingStep
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

object OrderManager {
    
    private const val PREFS_NAME = "orders_prefs"
    private const val KEY_ORDERS = "orders"
    
    private lateinit var prefs: SharedPreferences
    private val gson = Gson()
    private var isInitialized = false
    
    private val _orders = mutableListOf<Order>()
    val orders: List<Order> get() = _orders.toList()
    
    private val _trackingInfoMap = mutableMapOf<String, TrackingInfo>()
    
    fun init(context: Context) {
        if (isInitialized) {
            android.util.Log.d("OrderManager", "Already initialized, skipping")
            return
        }
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadOrders()
        isInitialized = true
    }
    
    private fun loadOrders() {
        val json = prefs.getString(KEY_ORDERS, null)
        if (json != null) {
            try {
                android.util.Log.d("OrderManager", "Loading orders from JSON: $json")
                val type = object : TypeToken<List<Order>>() {}.type
                val savedOrders: List<Order> = gson.fromJson(json, type)
                _orders.clear()
                _orders.addAll(savedOrders)
                
                // Log loaded orders
                savedOrders.forEach { order ->
                    android.util.Log.d("OrderManager", "Loaded order: ${order.id}, items: ${order.items.size}")
                    order.items.forEach { item ->
                        android.util.Log.d("OrderManager", "  - Product: ${item.product.name}, ${item.product.size}")
                    }
                    _trackingInfoMap[order.id] = generateTrackingInfo(order)
                }
            } catch (e: Exception) {
                android.util.Log.e("OrderManager", "Error loading orders", e)
                e.printStackTrace()
            }
        }
    }
    
    private fun saveOrders() {
        val json = gson.toJson(_orders)
        android.util.Log.d("OrderManager", "Saving orders JSON: $json")
        prefs.edit().putString(KEY_ORDERS, json).apply()
    }
    
    fun createOrder(
        items: List<CartItem>,
        shippingName: String,
        shippingAddress: String,
        shippingCityZip: String
    ): Order {
        val orderId = UUID.randomUUID().toString().take(8)
        val orderNumber = "#SK-${(1000..9999).random()}"
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        val currentDate = dateFormat.format(Date())
        
        val totalAmount = items.sumOf { it.totalPrice }
        
        // Deep copy the cart items to preserve product data
        val orderItems = items.map { cartItem ->
            CartItem(
                product = Product(
                    id = cartItem.product.id,
                    name = cartItem.product.name,
                    brand = cartItem.product.brand,
                    price = cartItem.product.price,
                    imageUrl = cartItem.product.imageUrl,
                    size = cartItem.product.size,
                    condition = cartItem.product.condition,
                    description = cartItem.product.description,
                    isVerified = cartItem.product.isVerified,
                    year = cartItem.product.year,
                    hasOriginalBox = cartItem.product.hasOriginalBox
                ),
                quantity = cartItem.quantity
            )
        }
        
        val order = Order(
            id = orderId,
            orderNumber = orderNumber,
            date = currentDate,
            status = OrderStatus.PROCESSING,
            items = orderItems,
            totalAmount = totalAmount,
            shippingName = shippingName,
            shippingAddress = shippingAddress,
            shippingCityZip = shippingCityZip
        )
        
        _orders.add(0, order)  // Add to beginning
        _trackingInfoMap[order.id] = generateTrackingInfo(order)
        saveOrders()
        
        return order
    }
    
    fun getOrder(orderId: String): Order? {
        return _orders.find { it.id == orderId }
    }
    
    fun getTrackingInfo(orderId: String): TrackingInfo {
        return _trackingInfoMap[orderId] ?: run {
            val order = getOrder(orderId)
            if (order != null) {
                val trackingInfo = generateTrackingInfo(order)
                _trackingInfoMap[orderId] = trackingInfo
                trackingInfo
            } else {
                // Return default tracking info
                TrackingInfo(
                    orderNumber = "#SK-0000",
                    courierName = "SnoopKick Express",
                    trackingNumber = "SKX000000000",
                    estimatedDelivery = "Processing",
                    steps = listOf(
                        TrackingStep(
                            title = "Order Placed",
                            description = "Your order has been placed",
                            timestamp = "Just now",
                            isCompleted = true,
                            isCurrent = true
                        )
                    )
                )
            }
        }
    }
    
    private fun generateTrackingInfo(order: Order): TrackingInfo {
        val trackingNumber = "SKX${(100000000..999999999).random()}"
        
        // Calculate estimated delivery (5-7 days from order)
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, (5..7).random())
        val estimatedDelivery = dateFormat.format(calendar.time)
        
        val steps = when (order.status) {
            OrderStatus.PENDING -> listOf(
                TrackingStep(
                    title = "Order Placed",
                    description = "Your order has been confirmed",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = true
                ),
                TrackingStep(
                    title = "Processing",
                    description = "Waiting to be processed",
                    timestamp = "Pending",
                    isCompleted = false,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Shipped",
                    description = "Package handed to courier",
                    timestamp = "Pending",
                    isCompleted = false,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Delivered",
                    description = "Package delivered",
                    timestamp = "Pending",
                    isCompleted = false,
                    isCurrent = false
                )
            )
            OrderStatus.PROCESSING -> listOf(
                TrackingStep(
                    title = "Order Placed",
                    description = "Your order has been confirmed",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Processing",
                    description = "We're preparing your order",
                    timestamp = "In progress",
                    isCompleted = false,
                    isCurrent = true
                ),
                TrackingStep(
                    title = "Shipped",
                    description = "Package handed to courier",
                    timestamp = "Pending",
                    isCompleted = false,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Out for Delivery",
                    description = "Package is on the way",
                    timestamp = "Pending",
                    isCompleted = false,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Delivered",
                    description = "Package delivered",
                    timestamp = "Pending",
                    isCompleted = false,
                    isCurrent = false
                )
            )
            OrderStatus.SHIPPED -> listOf(
                TrackingStep(
                    title = "Order Placed",
                    description = "Your order has been confirmed",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Processing",
                    description = "Order has been processed",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Shipped",
                    description = "Package handed to courier",
                    timestamp = "Today",
                    isCompleted = true,
                    isCurrent = true
                ),
                TrackingStep(
                    title = "Out for Delivery",
                    description = "Package is on the way",
                    timestamp = "Pending",
                    isCompleted = false,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Delivered",
                    description = "Package delivered",
                    timestamp = "Pending",
                    isCompleted = false,
                    isCurrent = false
                )
            )
            OrderStatus.COMPLETED -> listOf(
                TrackingStep(
                    title = "Order Placed",
                    description = "Your order has been confirmed",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Processing",
                    description = "Order has been processed",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Shipped",
                    description = "Package handed to courier",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Out for Delivery",
                    description = "Package was out for delivery",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Delivered",
                    description = "Package has been delivered",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = true
                )
            )
            OrderStatus.DELIVERED -> listOf(
                TrackingStep(
                    title = "Order Placed",
                    description = "Your order has been confirmed",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Processing",
                    description = "Order has been processed",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Shipped",
                    description = "Package handed to courier",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Delivered",
                    description = "Package has been delivered",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = true
                )
            )
            OrderStatus.CANCELLED -> listOf(
                TrackingStep(
                    title = "Order Placed",
                    description = "Your order was placed",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = false
                ),
                TrackingStep(
                    title = "Cancelled",
                    description = "Order has been cancelled",
                    timestamp = order.date,
                    isCompleted = true,
                    isCurrent = true
                )
            )
        }
        
        return TrackingInfo(
            orderNumber = order.orderNumber,
            courierName = "SnoopKick Express",
            trackingNumber = trackingNumber,
            estimatedDelivery = estimatedDelivery,
            steps = steps
        )
    }
    
    fun getAllOrders(): List<Order> {
        return _orders.toList()
    }
    
    fun clearOrders() {
        _orders.clear()
        _trackingInfoMap.clear()
        prefs.edit().remove(KEY_ORDERS).apply()
    }
}
