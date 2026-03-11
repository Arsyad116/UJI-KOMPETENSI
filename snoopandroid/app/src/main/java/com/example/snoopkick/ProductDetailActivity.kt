package com.example.snoopkick

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.snoopkick.data.CartManager
import com.example.snoopkick.data.FavoritesManager
import com.example.snoopkick.databinding.ActivityProductDetailBinding
import com.example.snoopkick.api.response.ProductData
import com.example.snoopkick.models.Product
import com.example.snoopkick.viewmodel.ProductViewModel
import com.example.snoopkick.repository.Result

class ProductDetailActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityProductDetailBinding
    private lateinit var viewModel: ProductViewModel
    private var productData: ProductData? = null
    
    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Make status bar transparent
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        
        viewModel = ViewModelProvider(this)[ProductViewModel::class.java]
        
        val productId = intent.getIntExtra(EXTRA_PRODUCT_ID, -1)
        
        if (productId == -1) {
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        setupClickListeners()
        observeProductDetail()
        
        // Load product from API
        viewModel.loadProductDetail(productId)
    }
    
    private fun observeProductDetail() {
        viewModel.productDetail.observe(this) { result ->
            when (result) {
                is Result.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.scrollView.visibility = View.GONE
                }
                is Result.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.scrollView.visibility = View.VISIBLE
                    val response = result.data
                    if (response.success && response.data != null) {
                        productData = response.data
                        setupUI()
                        setupAnimations()
                    } else {
                        Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                is Result.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, "Failed to load product", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
    
    private fun setupUI() {
        productData?.let { p ->
            // Load product image
            Glide.with(this)
                .load(p.imageUrl)
                .placeholder(R.drawable.bg_card_dark)
                .into(binding.ivProductImage)
            
            // Set product info
            binding.tvBrand.text = p.brand.uppercase()
            binding.tvProductName.text = p.name
            binding.tvPrice.text = "$${String.format("%,.2f", p.price)}"
            binding.tvDescription.text = p.description
            
            // Update favorite button state
            updateFavoriteButton()
        }
    }
    
    private fun updateFavoriteButton() {
        productData?.let { p ->
            if (FavoritesManager.isFavorite(p.id)) {
                binding.btnFavorite.setImageResource(R.drawable.ic_favorite)
            } else {
                binding.btnFavorite.setImageResource(R.drawable.ic_favorite_border)
            }
        }
    }
    
    private fun setupAnimations() {
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        binding.root.startAnimation(fadeIn)
    }
    
    private fun toProduct(p: ProductData): Product {
        return Product(
            id = p.id,
            name = p.name,
            brand = p.brand,
            price = p.price,
            imageUrl = p.imageUrl,
            size = p.size,
            condition = p.condition,
            description = p.description,
            isVerified = p.isVerified,
            year = p.year ?: "",
            hasOriginalBox = p.hasOriginalBox
        )
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        binding.btnFavorite.setOnClickListener {
            productData?.let { p ->
                val product = toProduct(p)
                val isFavorite = FavoritesManager.toggleFavorite(product)
                updateFavoriteButton()
                if (isFavorite) {
                    Toast.makeText(this, "Added to favorites!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        binding.btnShare.setOnClickListener {
            productData?.let { p ->
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, p.name)
                    putExtra(Intent.EXTRA_TEXT, "Check out ${p.name} on SnoopKick for $${String.format("%,.2f", p.price)}")
                }
                startActivity(Intent.createChooser(shareIntent, "Share via"))
            }
        }
        
        // Navigate to Reviews
        binding.layoutReviews.setOnClickListener {
            productData?.let { p ->
                val intent = Intent(this, ReviewsActivity::class.java).apply {
                    putExtra(ReviewsActivity.EXTRA_PRODUCT_ID, p.id)
                }
                startActivity(intent)
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }
        }
        
        binding.btnAddToCart.setOnClickListener {
            productData?.let { p ->
                val product = toProduct(p)
                CartManager.addToCart(product)
                
                // Button animation
                binding.btnAddToCart.animate()
                    .scaleX(0.95f)
                    .scaleY(0.95f)
                    .setDuration(100)
                    .withEndAction {
                        binding.btnAddToCart.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start()
                    }
                    .start()
                
                Toast.makeText(this, "Added to cart!", Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.btnPurchase.setOnClickListener {
            productData?.let { p ->
                val product = toProduct(p)
                CartManager.addToCart(product)
                val intent = Intent(this, CheckoutActivity::class.java)
                startActivity(intent)
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            }
        }
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
}
