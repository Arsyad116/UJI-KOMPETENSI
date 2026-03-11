package com.example.snoopkick.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.snoopkick.R
import com.example.snoopkick.databinding.ItemOrderBinding
import com.example.snoopkick.models.Order
import com.example.snoopkick.models.OrderStatus
import java.text.NumberFormat
import java.util.Locale

class OrderAdapter(
    private var orders: List<Order>,
    private val onOrderClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {
    
    private val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    
    inner class OrderViewHolder(private val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(order: Order) {
            binding.tvOrderNumber.text = order.orderNumber
            binding.tvOrderDate.text = order.date
            binding.tvPrice.text = formatter.format(order.totalAmount)
            binding.tvProductDetails.text = "${order.items.size} item${if (order.items.size > 1) "s" else ""}"
            
            // Set product name and image from first item
            if (order.items.isNotEmpty()) {
                val firstItem = order.items[0]
                binding.tvProductName.text = firstItem.product.name
                
                // Load product image
                Glide.with(binding.root.context)
                    .load(firstItem.product.imageUrl)
                    .placeholder(R.drawable.bg_card_dark)
                    .into(binding.ivProduct)
            } else {
                binding.tvProductName.text = "No items"
                binding.ivProduct.setImageResource(R.drawable.bg_card_dark)
            }
            
            // Set status badge
            binding.tvStatus.text = order.status.name.lowercase()
                .replaceFirstChar { it.uppercase() }
            
            val statusBackground = when (order.status) {
                OrderStatus.PENDING -> R.drawable.bg_status_processing
                OrderStatus.COMPLETED -> R.drawable.bg_status_completed
                OrderStatus.DELIVERED -> R.drawable.bg_status_completed
                OrderStatus.SHIPPED -> R.drawable.bg_status_shipped
                OrderStatus.PROCESSING -> R.drawable.bg_status_processing
                OrderStatus.CANCELLED -> R.drawable.bg_status_cancelled
            }
            binding.tvStatus.setBackgroundResource(statusBackground)
            
            val statusColor = when (order.status) {
                OrderStatus.PENDING -> R.color.warning
                OrderStatus.COMPLETED -> R.color.success
                OrderStatus.DELIVERED -> R.color.success
                OrderStatus.SHIPPED -> R.color.info
                OrderStatus.PROCESSING -> R.color.warning
                OrderStatus.CANCELLED -> R.color.error
            }
            binding.tvStatus.setTextColor(ContextCompat.getColor(binding.root.context, statusColor))
            
            // Click listener
            binding.root.setOnClickListener {
                binding.root.animate()
                    .scaleX(0.98f)
                    .scaleY(0.98f)
                    .setDuration(100)
                    .withEndAction {
                        binding.root.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start()
                        onOrderClick(order)
                    }
                    .start()
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }
    
    override fun getItemCount(): Int = orders.size
    
    fun updateOrders(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }
}
