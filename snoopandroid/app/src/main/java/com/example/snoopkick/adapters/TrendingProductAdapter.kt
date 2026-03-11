package com.example.snoopkick.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.snoopkick.R
import com.example.snoopkick.databinding.ItemTrendingProductBinding
import com.example.snoopkick.models.Product
import java.text.NumberFormat
import java.util.Locale

class TrendingProductAdapter(
    private val products: List<Product>,
    private val onProductClick: (Product) -> Unit
) : RecyclerView.Adapter<TrendingProductAdapter.TrendingViewHolder>() {
    
    private val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    
    inner class TrendingViewHolder(private val binding: ItemTrendingProductBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(product: Product) {
            // Load image
            Glide.with(binding.root.context)
                .load(product.imageUrl)
                .transform(RoundedCorners(16))
                .placeholder(R.drawable.bg_card_dark)
                .into(binding.ivProduct)
            
            // Set product info
            binding.tvProductName.text = product.name
            binding.tvPrice.text = formatter.format(product.price)
            
            // Click listener
            binding.root.setOnClickListener {
                // Animate click
                binding.root.animate()
                    .scaleX(0.95f)
                    .scaleY(0.95f)
                    .setDuration(100)
                    .withEndAction {
                        binding.root.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start()
                        onProductClick(product)
                    }
                    .start()
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrendingViewHolder {
        val binding = ItemTrendingProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TrendingViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: TrendingViewHolder, position: Int) {
        holder.bind(products[position])
    }
    
    override fun getItemCount(): Int = products.size
}
