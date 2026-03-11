package com.example.snoopkick.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.snoopkick.models.PaymentStatusData
import com.example.snoopkick.models.SnapTokenData
import com.example.snoopkick.repository.PaymentRepository
import com.example.snoopkick.repository.Result
import kotlinx.coroutines.launch

class PaymentViewModel : ViewModel() {
    
    private val repository = PaymentRepository()
    
    private val _snapToken = MutableLiveData<SnapTokenData?>()
    val snapToken: LiveData<SnapTokenData?> = _snapToken
    
    private val _paymentStatus = MutableLiveData<PaymentStatusData?>()
    val paymentStatus: LiveData<PaymentStatusData?> = _paymentStatus
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    /**
     * Get Snap Token for Midtrans payment
     */
    fun getSnapToken(
        token: String,
        shippingName: String,
        shippingAddress: String,
        shippingPhone: String,
        shippingCity: String = "",
        shippingPostalCode: String = "",
        shippingCost: Int = 15000
    ) {
        _isLoading.value = true
        _error.value = null
        
        viewModelScope.launch {
            val result = repository.getSnapToken(
                token = token,
                shippingName = shippingName,
                shippingAddress = shippingAddress,
                shippingPhone = shippingPhone,
                shippingCity = shippingCity,
                shippingPostalCode = shippingPostalCode,
                shippingCost = shippingCost
            )
            
            _isLoading.value = false
            
            when (result) {
                is Result.Success -> {
                    _snapToken.value = result.data
                }
                is Result.Error -> {
                    _error.value = result.message
                }
                is Result.Loading -> { /* do nothing */ }
            }
        }
    }
    
    /**
     * Check payment status
     */
    fun checkPaymentStatus(token: String, orderNumber: String) {
        _isLoading.value = true
        _error.value = null
        
        viewModelScope.launch {
            val result = repository.checkPaymentStatus(token, orderNumber)
            
            _isLoading.value = false
            
            when (result) {
                is Result.Success -> {
                    _paymentStatus.value = result.data
                }
                is Result.Error -> {
                    _error.value = result.message
                }
                is Result.Loading -> { /* do nothing */ }
            }
        }
    }
    
    /**
     * Clear error message
     */
    fun clearError() {
        _error.value = null
    }
    
    /**
     * Clear snap token data
     */
    fun clearSnapToken() {
        _snapToken.value = null
    }
}
