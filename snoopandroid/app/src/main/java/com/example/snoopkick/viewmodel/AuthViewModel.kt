package com.example.snoopkick.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.snoopkick.api.response.LoginResponse
import com.example.snoopkick.api.response.RegisterResponse
import com.example.snoopkick.api.response.UserData
import com.example.snoopkick.repository.AuthRepository
import com.example.snoopkick.repository.Result
import com.example.snoopkick.utils.RecaptchaManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class LoginProtectionState(
    val failedAttempts: Int,
    val remainingSeconds: Long
)

class AuthViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    
    companion object {
        private const val TAG = "AuthViewModel"
        private const val MAX_FAILED_LOGIN_ATTEMPTS = 5
        private const val LOGIN_COOLDOWN_MS = 60_000L
        private const val KEY_FAILED_LOGIN_ATTEMPTS = "failed_login_attempts"
        private const val KEY_LOGIN_COOLDOWN_UNTIL = "login_cooldown_until"
    }
    
    private val repository = AuthRepository()
    
    private val _loginResult = MutableLiveData<Result<LoginResponse>>()
    val loginResult: LiveData<Result<LoginResponse>> = _loginResult
    
    private val _registerResult = MutableLiveData<Result<RegisterResponse>>()
    val registerResult: LiveData<Result<RegisterResponse>> = _registerResult

    private val _sendOtpResult = MutableLiveData<Result<com.example.snoopkick.api.response.OtpResponse>>()
    val sendOtpResult: LiveData<Result<com.example.snoopkick.api.response.OtpResponse>> = _sendOtpResult

    private val _verifyOtpResult = MutableLiveData<Result<com.example.snoopkick.api.response.BaseResponse>>()
    val verifyOtpResult: LiveData<Result<com.example.snoopkick.api.response.BaseResponse>> = _verifyOtpResult

    private val _resetPasswordResult = MutableLiveData<Result<com.example.snoopkick.api.response.BaseResponse>>()
    val resetPasswordResult: LiveData<Result<com.example.snoopkick.api.response.BaseResponse>> = _resetPasswordResult
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _loginProtectionState = MutableLiveData(
        LoginProtectionState(
            failedAttempts = failedLoginAttempts(),
            remainingSeconds = loginCooldownRemainingSeconds()
        )
    )
    val loginProtectionState: LiveData<LoginProtectionState> = _loginProtectionState

    private var loginRequestInProgress = false
    private var registerRequestInProgress = false
    private var otpSendInProgress = false
    private var otpVerifyInProgress = false
    private var cooldownJob: Job? = null

    init {
        when {
            loginCooldownRemainingSeconds() > 0L -> startCooldownTimer()
            failedLoginAttempts() >= MAX_FAILED_LOGIN_ATTEMPTS -> resetLoginProtection()
        }
    }
    
    fun login(email: String, password: String) {
        if (loginRequestInProgress) return

        if (loginCooldownRemainingSeconds() > 0L) {
            _loginProtectionState.value = LoginProtectionState(
                failedAttempts = failedLoginAttempts(),
                remainingSeconds = loginCooldownRemainingSeconds()
            )
            _loginResult.value = Result.Error("Login is temporarily locked. Please wait for the cooldown.", 429)
            return
        }

        loginRequestInProgress = true
        _isLoading.postValue(true)
        _loginResult.postValue(Result.Loading)
        
        viewModelScope.launch {
            try {
                val captchaToken = RecaptchaManager.execute("login")
                Log.d(TAG, "Starting password login for: $email")
                val result = repository.login(email, password, captchaToken)
                val handledResult = when {
                    result is Result.Success -> {
                        resetLoginProtection()
                        result
                    }
                    result is Result.Error && result.code == 401 -> {
                        val attempts = recordIncorrectPassword()
                        Result.Error(
                            "Password salah (Peringatan $attempts dari $MAX_FAILED_LOGIN_ATTEMPTS).",
                            401
                        )
                    }
                    else -> result
                }
                _loginResult.postValue(handledResult)
            } catch (e: Exception) {
                Log.e(TAG, "Login exception: ${e.message}", e)
                _loginResult.postValue(Result.Error(e.message ?: "Login failed"))
            } finally {
                loginRequestInProgress = false
                _isLoading.postValue(false)
            }
        }
    }
    
    fun register(name: String, email: String, password: String) {
        if (registerRequestInProgress) return
        registerRequestInProgress = true
        _isLoading.postValue(true)
        _registerResult.postValue(Result.Loading)
        
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting registration for: $email")
                val captchaToken = RecaptchaManager.execute("signup")
                val result = repository.register(name, email, password, captchaToken)
                Log.d(TAG, "Register result: $result")
                _registerResult.postValue(result)
            } catch (e: Exception) {
                Log.e(TAG, "Register exception: ${e.message}", e)
                _registerResult.postValue(Result.Error(e.message ?: "Registration failed"))
            } finally {
                registerRequestInProgress = false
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

    fun sendOtp(to: String, flow: String = "login") {
        if (otpSendInProgress) return
        otpSendInProgress = true
        _isLoading.postValue(true)
        _sendOtpResult.postValue(Result.Loading)

        viewModelScope.launch {
            try {
                val captchaToken = if (flow == "register") {
                    RecaptchaManager.execute("signup")
                } else {
                    null
                }
                val result = repository.sendOtp(to, flow, captchaToken)
                _sendOtpResult.postValue(result)
            } catch (e: Exception) {
                _sendOtpResult.postValue(Result.Error(e.message ?: "Send OTP failed"))
            } finally {
                otpSendInProgress = false
                _isLoading.postValue(false)
            }
        }
    }

    fun verifyOtp(to: String, code: String) {
        if (otpVerifyInProgress) return
        otpVerifyInProgress = true
        _isLoading.postValue(true)
        _verifyOtpResult.postValue(Result.Loading)

        viewModelScope.launch {
            try {
                val result = repository.verifyOtp(to, code)
                _verifyOtpResult.postValue(result)
            } catch (e: Exception) {
                _verifyOtpResult.postValue(Result.Error(e.message ?: "Verify OTP failed"))
            } finally {
                otpVerifyInProgress = false
                _isLoading.postValue(false)
            }
        }
    }

    fun resetPassword(email: String, newPassword: String) {
        _isLoading.postValue(true)
        _resetPasswordResult.postValue(Result.Loading)

        viewModelScope.launch {
            try {
                val result = repository.resetPassword(email, newPassword)
                _resetPasswordResult.postValue(result)
            } catch (e: Exception) {
                _resetPasswordResult.postValue(Result.Error(e.message ?: "Reset password failed"))
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    private fun recordIncorrectPassword(): Int {
        val attempts = (failedLoginAttempts() + 1).coerceAtMost(MAX_FAILED_LOGIN_ATTEMPTS)
        savedStateHandle[KEY_FAILED_LOGIN_ATTEMPTS] = attempts

        if (attempts == MAX_FAILED_LOGIN_ATTEMPTS) {
            savedStateHandle[KEY_LOGIN_COOLDOWN_UNTIL] = System.currentTimeMillis() + LOGIN_COOLDOWN_MS
            _loginProtectionState.value = LoginProtectionState(attempts, LOGIN_COOLDOWN_MS / 1000)
            startCooldownTimer()
        } else {
            _loginProtectionState.value = LoginProtectionState(attempts, 0)
        }

        return attempts
    }

    private fun startCooldownTimer() {
        if (cooldownJob?.isActive == true) return

        cooldownJob = viewModelScope.launch {
            while (true) {
                val remainingMs = loginCooldownRemainingMs()
                if (remainingMs <= 0L) break

                _loginProtectionState.value = LoginProtectionState(
                    failedAttempts = failedLoginAttempts(),
                    remainingSeconds = (remainingMs + 999L) / 1000L
                )
                delay(minOf(1_000L, remainingMs))
            }

            resetLoginProtection()
            cooldownJob = null
        }
    }

    private fun resetLoginProtection() {
        cooldownJob?.cancel()
        cooldownJob = null
        savedStateHandle[KEY_FAILED_LOGIN_ATTEMPTS] = 0
        savedStateHandle[KEY_LOGIN_COOLDOWN_UNTIL] = 0L
        _loginProtectionState.value = LoginProtectionState(0, 0)
    }

    private fun failedLoginAttempts(): Int =
        savedStateHandle[KEY_FAILED_LOGIN_ATTEMPTS] ?: 0

    private fun loginCooldownRemainingMs(): Long {
        val cooldownUntil = savedStateHandle[KEY_LOGIN_COOLDOWN_UNTIL] ?: 0L
        return (cooldownUntil - System.currentTimeMillis()).coerceAtLeast(0L)
    }

    private fun loginCooldownRemainingSeconds(): Long {
        val remainingMs = loginCooldownRemainingMs()
        return if (remainingMs == 0L) 0L else (remainingMs + 999L) / 1000L
    }
}
