package com.example.snoopkick.repository

import com.example.snoopkick.api.ApiConfig
import com.example.snoopkick.api.response.*
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: Int? = null) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

class AuthRepository {

    private val apiService = ApiConfig.apiService
    private val gson = Gson()

    private fun <T> responseError(response: Response<T>, action: String): Result.Error {
        val serverMessage = try {
            response.errorBody()?.string()
                ?.let { gson.fromJson(it, BaseResponse::class.java)?.message }
        } catch (_: Exception) {
            null
        }
        return Result.Error(serverMessage ?: "$action failed: ${response.message()}", response.code())
    }

    private fun normalizeNetworkError(e: Exception, fallback: String): String {
        val message = e.message?.lowercase() ?: ""

        return when {
            e is java.net.ConnectException ||
                e is java.net.UnknownHostException ||
                e is java.net.SocketTimeoutException ||
                message.contains("failed to connect") ||
                message.contains("timed out") ||
                message.contains("etimedout") ||
                message.contains("connection refused") -> {
                "Server tidak dapat dijangkau. Pastikan XAMPP/APACHE sedang aktif dan URL API benar."
            }
            message.contains("ssl") || message.contains("handshake") -> {
                "Koneksi ke server tidak aman. Cek konfigurasi HTTPS / sertifikat."
            }
            else -> fallback
        }
    }

    suspend fun login(email: String, password: String, captchaToken: String): Result<LoginResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.login(email, password, captchaToken)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    responseError(response, "Login")
                }
            } catch (e: Exception) {
                Result.Error(normalizeNetworkError(e, e.message ?: "Unknown error occurred"))
            }
        }
    }

    suspend fun register(
        name: String,
        email: String,
        password: String,
        captchaToken: String
    ): Result<RegisterResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.register(name, email, password, captchaToken)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    responseError(response, "Registration")
                }
            } catch (e: Exception) {
                Result.Error(normalizeNetworkError(e, e.message ?: "Unknown error occurred"))
            }
        }
    }

    suspend fun getProfile(token: String): Result<ProfileResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getProfile("Bearer $token")
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to get profile: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(normalizeNetworkError(e, e.message ?: "Unknown error occurred"))
            }
        }
    }

    suspend fun sendOtp(
        to: String,
        flow: String = "login",
        captchaToken: String? = null
    ): Result<com.example.snoopkick.api.response.OtpResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val body = buildMap {
                    put("to", to)
                    put("flow", flow)
                    captchaToken?.takeIf { it.isNotBlank() }?.let { put("captcha_token", it) }
                }
                val response = apiService.sendOtp(body)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    responseError(response, "Send OTP")
                }
            } catch (e: Exception) {
                Result.Error(normalizeNetworkError(e, e.message ?: "Unknown error occurred"))
            }
        }
    }

    suspend fun verifyOtp(to: String, code: String): Result<BaseResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val body = mapOf("to" to to, "code" to code)
                val response = apiService.verifyOtp(body)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    responseError(response, "Verify OTP")
                }
            } catch (e: Exception) {
                Result.Error(normalizeNetworkError(e, e.message ?: "Unknown error occurred"))
            }
        }
    }

    suspend fun resetPassword(email: String, newPassword: String): Result<BaseResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.resetPassword(email, newPassword)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Reset password failed: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(normalizeNetworkError(e, e.message ?: "Unknown error occurred"))
            }
        }
    }

    suspend fun googleLogin(
        idToken: String,
        email: String,
        name: String?,
        photoUrl: String?
    ): Result<LoginResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.googleLogin(idToken, email, name, photoUrl)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Google login failed: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(normalizeNetworkError(e, e.message ?: "Unknown error occurred"))
            }
        }
    }

    suspend fun updateProfile(
        token: String,
        name: String,
        phone: String,
        address: String
    ): Result<BaseResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.updateProfile("Bearer $token", name, phone, address)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.success) {
                            Result.Success(it)
                        } else {
                            Result.Error(it.message)
                        }
                    } ?: Result.Error("Empty response")
                } else {
                    Result.Error("Failed to update profile: ${response.message()}", response.code())
                }
            } catch (e: Exception) {
                Result.Error(normalizeNetworkError(e, e.message ?: "Unknown error occurred"))
            }
        }
    }
}
