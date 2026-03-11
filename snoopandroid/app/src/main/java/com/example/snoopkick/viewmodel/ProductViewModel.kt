package com.example.snoopkick.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.snoopkick.api.response.CategoryListResponse
import com.example.snoopkick.api.response.ProductData
import com.example.snoopkick.api.response.ProductDetailResponse
import com.example.snoopkick.api.response.ProductListResponse
import com.example.snoopkick.repository.ProductRepository
import com.example.snoopkick.repository.Result
import kotlinx.coroutines.launch

class ProductViewModel : ViewModel() {
    
    private val repository = ProductRepository()
    
    private val _products = MutableLiveData<Result<ProductListResponse>>()
    val products: LiveData<Result<ProductListResponse>> = _products
    
    private val _featuredProducts = MutableLiveData<Result<ProductListResponse>>()
    val featuredProducts: LiveData<Result<ProductListResponse>> = _featuredProducts
    
    private val _trendingProducts = MutableLiveData<Result<ProductListResponse>>()
    val trendingProducts: LiveData<Result<ProductListResponse>> = _trendingProducts
    
    private val _productDetail = MutableLiveData<Result<ProductDetailResponse>>()
    val productDetail: LiveData<Result<ProductDetailResponse>> = _productDetail
    
    private val _categories = MutableLiveData<Result<CategoryListResponse>>()
    val categories: LiveData<Result<CategoryListResponse>> = _categories
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    fun loadProducts(category: String? = null, search: String? = null, page: Int = 1) {
        _isLoading.value = true
        _products.value = Result.Loading
        
        viewModelScope.launch {
            val result = repository.getProducts(category, search, page)
            _products.value = result
            _isLoading.value = false
        }
    }
    
    fun loadFeaturedProducts() {
        _featuredProducts.value = Result.Loading
        
        viewModelScope.launch {
            val result = repository.getFeaturedProducts()
            _featuredProducts.value = result
        }
    }
    
    fun loadTrendingProducts() {
        _trendingProducts.value = Result.Loading
        
        viewModelScope.launch {
            val result = repository.getTrendingProducts()
            _trendingProducts.value = result
        }
    }
    
    fun loadProductDetail(productId: Int) {
        _isLoading.value = true
        _productDetail.value = Result.Loading
        
        viewModelScope.launch {
            val result = repository.getProductDetail(productId)
            _productDetail.value = result
            _isLoading.value = false
        }
    }
    
    fun loadCategories() {
        _categories.value = Result.Loading
        
        viewModelScope.launch {
            val result = repository.getCategories()
            _categories.value = result
        }
    }
}
