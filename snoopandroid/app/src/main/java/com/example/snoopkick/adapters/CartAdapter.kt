package com.example.snoopkick.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.snoopkick.R
import com.example.snoopkick.databinding.ItemCartBinding
import com.example.snoopkick.models.CartItem
import com.example.snoopkick.utils.FormatUtils
import com.example.snoopkick.utils.PurchaseUnit

class CartAdapter(
    private var cartItems: MutableList<CartItem>,
    private val onQuantityChanged: (productId: Int, quantity: Int) -> Unit,
    private val onRemoveItem: (productId: Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {
    
    
    inner class CartViewHolder(private val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(item: CartItem) {
            val product = item.product
            
            // Load image
            Glide.with(binding.root.context)
                .load(product.imageUrl)
                .transform(RoundedCorners(16))
                .placeholder(R.drawable.bg_card_dark)
                .into(binding.ivProduct)
            
            // Set product info
            binding.tvProductName.text = product.name
            val pricing = item.pricing
            binding.tvProductDetails.text = buildString {
                append("Size ${product.size} · ${product.condition}")
                if (item.unit != PurchaseUnit.PCS) {
                    append(" · ${item.unit.label}")
                }
            }
            binding.tvProductPrice.text = FormatUtils.formatRupiah(pricing.subtotal / item.quantity)
            binding.tvQuantity.text = item.quantity.toString()
            
            // Quantity controls
            binding.btnDecrease.setOnClickListener {
                if (item.quantity > 1) {
                    onQuantityChanged(product.id, item.quantity - 1)
                } else {
                    // Remove item when quantity would go to 0
                    binding.root.animate()
                        .alpha(0f)
                        .translationX(-binding.root.width.toFloat())
                        .setDuration(200)
                        .withEndAction {
                            onRemoveItem(product.id)
                        }
                        .start()
                }
            }
            
            binding.btnIncrease.setOnClickListener {
                onQuantityChanged(product.id, item.quantity + 1)
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CartViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(cartItems[position])
    }
    
    override fun getItemCount(): Int = cartItems.size
    
    fun updateItems(newItems: List<CartItem>) {
        cartItems.clear()
        cartItems.addAll(newItems)
        notifyDataSetChanged()
    }
}
