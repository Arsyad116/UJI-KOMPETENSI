package com.example.snoopkick.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.view.animation.LinearInterpolator
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.snoopkick.R
import com.example.snoopkick.databinding.ItemFeaturedProductBinding
import com.example.snoopkick.models.Product
import com.example.snoopkick.utils.FormatUtils

class FeaturedProductAdapter(
    private var products: List<Product>,
    private val onProductClick: (Product) -> Unit
) : RecyclerView.Adapter<FeaturedProductAdapter.FeaturedViewHolder>() {
    
    
    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
    
    inner class FeaturedViewHolder(private val binding: ItemFeaturedProductBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private var imagePanAnimator: ObjectAnimator? = null
        
        fun bind(product: Product) {
            stopImagePan()
            // Load image
            Glide.with(binding.root.context)
                .load(product.imageUrl)
                .transform(RoundedCorners(20))
                .placeholder(R.drawable.bg_card_dark)
                .into(binding.ivProduct)
            startImagePan()
            
            // Set product info
            binding.tvBrand.text = product.brand
            binding.tvProductName.text = product.name
            binding.tvPrice.text = FormatUtils.formatPrice(product.price)
            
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

        fun startImagePan() {
            stopImagePan()
            val image = binding.ivProduct
            val distance = 8f * binding.root.resources.displayMetrics.density
            image.scaleX = 1.08f
            image.scaleY = 1.08f
            image.translationX = -distance
            imagePanAnimator = ObjectAnimator.ofFloat(image, "translationX", -distance, distance).apply {
                duration = 7000
                repeatMode = ValueAnimator.REVERSE
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                start()
            }
        }

        fun stopImagePan() {
            imagePanAnimator?.cancel()
            imagePanAnimator = null
            binding.ivProduct.translationX = 0f
            binding.ivProduct.scaleX = 1f
            binding.ivProduct.scaleY = 1f
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeaturedViewHolder {
        val binding = ItemFeaturedProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FeaturedViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: FeaturedViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun onViewAttachedToWindow(holder: FeaturedViewHolder) {
        super.onViewAttachedToWindow(holder)
        holder.startImagePan()
    }

    override fun onViewDetachedFromWindow(holder: FeaturedViewHolder) {
        holder.stopImagePan()
        super.onViewDetachedFromWindow(holder)
    }

    override fun onViewRecycled(holder: FeaturedViewHolder) {
        holder.stopImagePan()
        super.onViewRecycled(holder)
    }
    
    override fun getItemCount(): Int = products.size
}
