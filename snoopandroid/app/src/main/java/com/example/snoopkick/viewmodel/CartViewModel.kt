package com.example.snoopkick.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.snoopkick.api.response.BaseResponse
import com.example.snoopkick.api.response.CartResponse
import com.example.snoopkick.repository.CartRepository
import com.example.snoopkick.repository.Result
import kotlinx.coroutines.launch

class CartViewModel : ViewModel() {
    
    private val repository = CartRepository()
    
    private val _cart = MutableLiveData<Result<CartResponse>>()
    val cart: LiveData<Result<CartResponse>> = _cart
    
    private val _cartOperation = MutableLiveData<Result<BaseResponse>>()
    val cartOperation: LiveData<Result<BaseResponse>> = _cartOperation
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    fun loadCart(token: String) {
        _isLoading.value = true
        _cart.value = Result.Loading
        
        viewModelScope.launch {
            val result = repository.getCart(token)
            _cart.value = result
            _isLoading.value = false
        }
    }
    
    fun addToCart(token: String, productId: Int, quantity: Int = 1) {
        viewModelScope.launch {
            val result = repository.addToCart(token, productId, quantity)
            _cartOperation.value = result
        }
    }
    
    fun updateQuantity(token: String, productId: Int, quantity: Int) {
        viewModelScope.launch {
            val result = repository.updateQuantity(token, productId, quantity)
            _cartOperation.value = result
            
            // Reload cart after update
            if (result is Result.Success) {
                loadCart(token)
            }
        }
    }
    
    fun removeFromCart(token: String, productId: Int) {
        viewModelScope.launch {
            val result = repository.removeFromCart(token, productId)
            _cartOperation.value = result
            
            // Reload cart after removal
            if (result is Result.Success) {
                loadCart(token)
            }
        }
    }
    
    fun clearCart(token: String) {
        viewModelScope.launch {
            val result = repository.clearCart(token)
            _cartOperation.value = result
            
            // Reload cart after clear
            if (result is Result.Success) {
                loadCart(token)
            }
        }
    }
}
