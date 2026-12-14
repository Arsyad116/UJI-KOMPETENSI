package com.example.snoopkick.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snoopkick.ProductDetailActivity
import com.example.snoopkick.R
import com.example.snoopkick.adapters.CategoryAdapter
import com.example.snoopkick.adapters.CategoryFilter
import com.example.snoopkick.adapters.ProductGridAdapter
import com.example.snoopkick.api.response.CategoryData
import com.example.snoopkick.api.response.ProductData
import com.example.snoopkick.data.SearchHistoryManager
import com.example.snoopkick.databinding.FragmentShopBinding
import com.example.snoopkick.models.Product
import com.example.snoopkick.repository.Result
import com.example.snoopkick.viewmodel.ProductViewModel

class ShopFragment : Fragment() {
    
    companion object {
        private const val TAG = "ShopFragment"
    }
    
    private var _binding: FragmentShopBinding? = null
    private val binding get() = _binding!!
    
    private val productViewModel: ProductViewModel by viewModels()
    
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var productAdapter: ProductGridAdapter
    
    private var selectedCategoryId: Int? = null
    private var allProducts = mutableListOf<Product>()
    // Filter options
    private var filterMinPrice: Double? = null
    private var filterMaxPrice: Double? = null
    private var filterCondition: String? = null
    private var sortBy: String = "Relevance"
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShopBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize search history
        SearchHistoryManager.init(requireContext())
        
        setupCategories()
        setupProducts()
        setupSearch()
        setupFilter()
        setupAnimations()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        loadCategoriesFromApi()
        loadProductsFromApi()
    }
    
    private fun observeViewModel() {
        productViewModel.products.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Result.Loading -> {
                    Unit
                }
                is Result.Success -> {
                    val productDataList = result.data.data ?: emptyList()
                    allProducts = productDataList.map { it.toProduct() }.toMutableList()
                    Log.d(TAG, "Loaded ${allProducts.size} products from API")
                    filterProducts()
                }
                is Result.Error -> {
                    Log.e(TAG, "Error loading products: ${result.message}")
                    allProducts = mutableListOf()
                    filterProducts()
                }
            }
        }
        
        // Observe categories
        productViewModel.categories.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Result.Loading -> {
                    Log.d(TAG, "Loading categories...")
                }
                is Result.Success -> {
                    val categories = result.data.data.orEmpty()
                    Log.d(TAG, "Loaded ${categories.size} categories from API")
                    updateCategories(categories)
                }
                is Result.Error -> {
                    Log.e(TAG, "Error loading categories: ${result.message}")
                    updateCategories(emptyList())
                }
            }
        }
    }
    
    private fun loadCategoriesFromApi() {
        productViewModel.loadCategories()
    }
    
    private fun loadProductsFromApi() {
        productViewModel.loadProducts()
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
            hasOriginalBox = this.hasOriginalBox,
            supportsWholesale = this.supportsWholesale,
            bulkDiscountPercent = this.bulkDiscountPercent,
            categoryId = this.categoryId,
            categoryName = this.categoryName,
        )
    }
    
    private fun setupCategories() {
        binding.rvCategories.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
        }
        updateCategories(emptyList())
    }
    
    private fun updateCategories(newCategories: List<CategoryData>) {
        if (selectedCategoryId != null && newCategories.none { it.id == selectedCategoryId }) {
            selectedCategoryId = null
        }

        val categoryFilters = listOf(CategoryFilter(null, "All")) +
            newCategories
                .filterNot { it.name.equals("All", ignoreCase = true) }
                .map { CategoryFilter(it.id, it.name) }

        categoryAdapter = CategoryAdapter(categoryFilters, selectedCategoryId) { category ->
            selectedCategoryId = category.id
            filterProducts()
            categoryAdapter.updateSelected(category.id)
        }
        binding.rvCategories.adapter = categoryAdapter
    }
    
    private fun setupProducts() {
        productAdapter = ProductGridAdapter(allProducts) { product ->
            navigateToProductDetail(product.id)
        }
        
        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = productAdapter
            layoutAnimation = AnimationUtils.loadLayoutAnimation(
                requireContext(),
                R.anim.layout_animation
            )
        }
    }
    
    private fun setupSearch() {
        // Real-time search as user types
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterProducts()
            }
        })
        
        // Also handle keyboard search action
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.etSearch.text.toString().trim()
                if (query.isNotEmpty()) {
                    SearchHistoryManager.addSearch(query)
                }
                filterProducts()
                // Hide keyboard
                binding.etSearch.clearFocus()
                true
            } else {
                false
            }
        }
    }
    
    private fun setupFilter() {
        binding.btnFilter.setOnClickListener {
            val filterBottomSheet = FilterBottomSheet.newInstance()
            filterBottomSheet.setOnApplyFilterListener { options ->
                filterMinPrice = options.minPrice
                filterMaxPrice = options.maxPrice
                filterCondition = options.condition
                sortBy = options.sortBy
                filterProducts()
            }
            filterBottomSheet.show(childFragmentManager, FilterBottomSheet.TAG)
        }
    }
    
    private fun filterProducts() {
        val searchQuery = binding.etSearch.text.toString().lowercase()
        
        var filteredProducts: List<Product> = allProducts.toList()
        
        // Filter by category
        selectedCategoryId?.let { categoryId ->
            filteredProducts = filteredProducts.filter { it.categoryId == categoryId }
        }
        
        // Filter by search query
        if (searchQuery.isNotEmpty()) {
            filteredProducts = filteredProducts.filter { product ->
                product.name.lowercase().contains(searchQuery) ||
                product.brand.lowercase().contains(searchQuery)
            }
        }
        
        // Filter by price range
        filterMinPrice?.let { min ->
            filteredProducts = filteredProducts.filter { it.price >= min }
        }
        filterMaxPrice?.let { max ->
            filteredProducts = filteredProducts.filter { it.price <= max }
        }
        
        // Filter by condition
        filterCondition?.let { condition ->
            filteredProducts = filteredProducts.filter { product ->
                when (condition) {
                    "Brand New" -> product.condition.contains("Brand New", ignoreCase = true)
                    "Excellent" -> product.condition.contains("Excellent", ignoreCase = true)
                    "Good" -> product.condition.contains("Good", ignoreCase = true)
                    else -> true
                }
            }
        }
        
        // Sort products
        filteredProducts = when (sortBy) {
            "Price: Low to High" -> filteredProducts.sortedBy { it.price }
            "Price: High to Low" -> filteredProducts.sortedByDescending { it.price }
            "Newest" -> filteredProducts.sortedByDescending { it.id }
            else -> filteredProducts
        }
        
        productAdapter.updateProducts(filteredProducts)
        binding.rvProducts.scheduleLayoutAnimation()
    }
    
    private fun setupAnimations() {
        // RecyclerView layout animation
        binding.rvProducts.layoutAnimation = AnimationUtils.loadLayoutAnimation(
            requireContext(),
            R.anim.layout_animation
        )
        
        binding.rvProducts.postDelayed({
            binding.rvProducts.scheduleLayoutAnimation()
        }, 100)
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
