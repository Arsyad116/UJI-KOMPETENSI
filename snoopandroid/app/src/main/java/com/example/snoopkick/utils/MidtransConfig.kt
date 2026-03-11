package com.example.snoopkick.utils

/**
 * Midtrans Configuration
 * 
 * PENTING: Ganti dengan credentials Midtrans Anda!
 * Dapatkan dari: https://dashboard.midtrans.com
 */
object MidtransConfig {
    
    // Environment: true for production, false for sandbox
    const val IS_PRODUCTION = false
    
    // Sandbox Client Key (for testing)
    const val SANDBOX_CLIENT_KEY = "Mid-client-74keD-xJPkASY1mn"
    
    // Production Client Key
    const val PRODUCTION_CLIENT_KEY = "Mid-client-Do7t135aF9wp8Hz8"
    
    // Get current client key based on environment
    val CLIENT_KEY: String
        get() = if (IS_PRODUCTION) PRODUCTION_CLIENT_KEY else SANDBOX_CLIENT_KEY
    
    // Merchant Server URL (your backend)
    // Server key tetap di backend, jangan simpan di Android!
}
