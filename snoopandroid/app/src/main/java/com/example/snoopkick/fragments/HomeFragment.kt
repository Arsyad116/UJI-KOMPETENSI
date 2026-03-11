package com.example.snoopkick.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snoopkick.ProductDetailActivity
import com.example.snoopkick.R
import com.example.snoopkick.adapters.FeaturedProductAdapter
import com.example.snoopkick.adapters.ProductGridAdapter
import com.example.snoopkick.api.response.ProductData
import com.example.snoopkick.data.SampleData
import com.example.snoopkick.databinding.FragmentHomeBinding
import com.example.snoopkick.models.Product
import com.example.snoopkick.repository.Result
import com.example.snoopkick.viewmodel.ProductViewModel

class HomeFragment : Fragment() {
    
    companion object {
        private const val TAG = "HomeFragment"
    }
    
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private val productViewModel: ProductViewModel by viewModels()
    
    private lateinit var featuredAdapter: FeaturedProductAdapter
    private lateinit var trendingAdapter: ProductGridAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupFeaturedProducts()
        setupTrendingProducts()
        setupAnimations()
        observeViewModel()
        
        // Load from API
        productViewModel.loadFeaturedProducts()
        productViewModel.loadTrendingProducts()
    }
    
    private fun observeViewModel() {
        productViewModel.featuredProducts.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Result.Loading -> {
                    // Show loading
                }
                is Result.Success -> {
                    val products = result.data.data?.map { it.toProduct() } ?: emptyList()
                    Log.d(TAG, "Loaded ${products.size} featured products from API")
                    if (products.isNotEmpty()) {
                        featuredAdapter.updateProducts(products)
                        binding.rvFeatured.scheduleLayoutAnimation()
                    }
                }
                is Result.Error -> {
                    Log.e(TAG, "Error loading featured: ${result.message}")
                    // Already using sample data as fallback
                }
            }
        }
        
        productViewModel.trendingProducts.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Result.Loading -> {
                    // Show loading
                }
                is Result.Success -> {
                    val products = result.data.data?.map { it.toProduct() } ?: emptyList()
                    Log.d(TAG, "Loaded ${products.size} trending products from API")
                    if (products.isNotEmpty()) {
                        trendingAdapter.updateProducts(products)
                        binding.rvTrending.scheduleLayoutAnimation()
                    }
                }
                is Result.Error -> {
                    Log.e(TAG, "Error loading trending: ${result.message}")
                    // Already using sample data as fallback
                }
            }
        }
    }
    
    // Extension function to convert API response to local model
    private fun ProductData.toProduct(): Product {
        return Product(
            id = this.id,
            name = this.name,
            brand = this.brand,
            price = this.price,
            imageUrl = this.imageUrl,
            size = this.size,
            condition = this.condition,
            description = this.description,
            isVerified = this.isVerified,
            year = this.year ?: "2024",
            hasOriginalBox = this.hasOriginalBox
        )
    }
    
    private fun setupFeaturedProducts() {
        // Initialize with sample data, will be updated when API responds
        featuredAdapter = FeaturedProductAdapter(SampleData.featuredProducts) { product ->
            navigateToProductDetail(product.id)
        }
        
        binding.rvFeatured.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = featuredAdapter
        }
    }
    
    private fun setupTrendingProducts() {
        // Initialize with sample data, will be updated when API responds
        trendingAdapter = ProductGridAdapter(SampleData.trendingProducts) { product ->
            navigateToProductDetail(product.id)
        }
        
        binding.rvTrending.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = trendingAdapter
        }
    }
    
    private fun setupAnimations() {
        val fadeIn = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in)
        
        // RecyclerView layout animation
        binding.rvFeatured.layoutAnimation = AnimationUtils.loadLayoutAnimation(
            requireContext(),
            R.anim.layout_animation
        )
        binding.rvTrending.layoutAnimation = AnimationUtils.loadLayoutAnimation(
            requireContext(),
            R.anim.layout_animation
        )
        
        binding.rvFeatured.scheduleLayoutAnimation()
        binding.rvTrending.postDelayed({
            binding.rvTrending.scheduleLayoutAnimation()
        }, 200)
    }
    
    private fun navigateToProductDetail(productId: Int) {
        val intent = Intent(requireContext(), ProductDetailActivity::class.java).apply {
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, productId)
        }
        startActivity(intent)
        activity?.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
