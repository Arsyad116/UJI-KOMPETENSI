package com.example.snoopkick.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.snoopkick.api.response.CreateOrderResponse
import com.example.snoopkick.api.response.OrderDetailResponse
import com.example.snoopkick.api.response.OrderListResponse
import com.example.snoopkick.repository.OrderRepository
import com.example.snoopkick.repository.Result
import kotlinx.coroutines.launch

class OrderViewModel : ViewModel() {
    
    private val repository = OrderRepository()
    
    private val _orders = MutableLiveData<Result<OrderListResponse>>()
    val orders: LiveData<Result<OrderListResponse>> = _orders
    
    private val _orderDetail = MutableLiveData<Result<OrderDetailResponse>>()
    val orderDetail: LiveData<Result<OrderDetailResponse>> = _orderDetail
    
    private val _createOrderResult = MutableLiveData<Result<CreateOrderResponse>>()
    val createOrderResult: LiveData<Result<CreateOrderResponse>> = _createOrderResult
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    fun loadOrders(token: String) {
        _isLoading.value = true
        _orders.value = Result.Loading
        
        viewModelScope.launch {
            val result = repository.getOrders(token)
            _orders.value = result
            _isLoading.value = false
        }
    }
    
    fun loadOrderDetail(token: String, orderId: String) {
        _isLoading.value = true
        _orderDetail.value = Result.Loading
        
        viewModelScope.launch {
            val result = repository.getOrderDetail(token, orderId)
            _orderDetail.value = result
            _isLoading.value = false
        }
    }
    
    fun createOrder(
        token: String,
        shippingName: String,
        shippingAddress: String,
        shippingCity: String,
        shippingZip: String,
        paymentMethod: String
    ) {
        _isLoading.value = true
        _createOrderResult.value = Result.Loading
        
        viewModelScope.launch {
            val result = repository.createOrder(
                token,
                shippingName,
                shippingAddress,
                shippingCity,
                shippingZip,
                paymentMethod
            )
            _createOrderResult.value = result
            _isLoading.value = false
        }
    }
}
