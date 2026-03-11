package com.example.snoopkick.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.snoopkick.api.response.LoginResponse
import com.example.snoopkick.api.response.RegisterResponse
import com.example.snoopkick.api.response.UserData
import com.example.snoopkick.repository.AuthRepository
import com.example.snoopkick.repository.Result
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    
    companion object {
        private const val TAG = "AuthViewModel"
    }
    
    private val repository = AuthRepository()
    
    private val _loginResult = MutableLiveData<Result<LoginResponse>>()
    val loginResult: LiveData<Result<LoginResponse>> = _loginResult
    
    private val _registerResult = MutableLiveData<Result<RegisterResponse>>()
    val registerResult: LiveData<Result<RegisterResponse>> = _registerResult
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    fun login(email: String, password: String) {
        _isLoading.postValue(true)
        _loginResult.postValue(Result.Loading)
        
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting login for: $email")
                val result = repository.login(email, password)
                Log.d(TAG, "Login result: $result")
                _loginResult.postValue(result)
            } catch (e: Exception) {
                Log.e(TAG, "Login exception: ${e.message}", e)
                _loginResult.postValue(Result.Error(e.message ?: "Login failed"))
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
    
    fun register(name: String, email: String, password: String) {
        _isLoading.postValue(true)
        _registerResult.postValue(Result.Loading)
        
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting registration for: $email")
                val result = repository.register(name, email, password)
                Log.d(TAG, "Register result: $result")
                _registerResult.postValue(result)
            } catch (e: Exception) {
                Log.e(TAG, "Register exception: ${e.message}", e)
                _registerResult.postValue(Result.Error(e.message ?: "Registration failed"))
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
    
    fun googleLogin(idToken: String, email: String, name: String?, photoUrl: String?) {
        _isLoading.postValue(true)
        _loginResult.postValue(Result.Loading)
        
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting Google login for: $email")
                val result = repository.googleLogin(idToken, email, name, photoUrl)
                Log.d(TAG, "Google login result: $result")
                _loginResult.postValue(result)
            } catch (e: Exception) {
                Log.e(TAG, "Google login exception: ${e.message}", e)
                _loginResult.postValue(Result.Error(e.message ?: "Google login failed"))
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}
