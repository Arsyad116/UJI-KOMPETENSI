package com.example.snoopkick

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.snoopkick.databinding.ActivityMidtransPaymentBinding
import com.example.snoopkick.utils.MidtransConfig

class MidtransPaymentActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "MidtransPayment"
        const val EXTRA_SNAP_TOKEN = "extra_snap_token"
        const val EXTRA_CLIENT_KEY = "extra_client_key"
        const val EXTRA_ORDER_NUMBER = "extra_order_number"
    }
    
    private lateinit var binding: ActivityMidtransPaymentBinding
    private var snapToken: String = ""
    private var clientKey: String = ""
    private var orderNumber: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMidtransPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Get extras
        snapToken = intent.getStringExtra(EXTRA_SNAP_TOKEN) ?: ""
        clientKey = intent.getStringExtra(EXTRA_CLIENT_KEY) ?: MidtransConfig.CLIENT_KEY
        orderNumber = intent.getStringExtra(EXTRA_ORDER_NUMBER) ?: ""
        
        if (snapToken.isEmpty()) {
            Toast.makeText(this, "Invalid payment token", Toast.LENGTH_SHORT).show()
            setResult(Activity.RESULT_CANCELED)
            finish()
            return
        }
        
        setupToolbar()
        setupWebView()
        loadPaymentPage()
    }
    
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            showCancelDialog()
        }
    }
    
    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        binding.webView.apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            settings.builtInZoomControls = false
            settings.displayZoomControls = false
            settings.setSupportZoom(false)
            
            webViewClient = PaymentWebViewClient()
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    binding.progressBar.progress = newProgress
                    if (newProgress == 100) {
                        binding.progressBar.visibility = View.GONE
                    }
                }
            }
        }
    }
    
    private fun loadPaymentPage() {
        // Build Midtrans Snap URL
        val baseUrl = if (MidtransConfig.IS_PRODUCTION) {
            "https://app.midtrans.com/snap/v2/vtweb/"
        } else {
            "https://app.sandbox.midtrans.com/snap/v2/vtweb/"
        }
        
        val paymentUrl = "$baseUrl$snapToken"
        Log.d(TAG, "Loading payment URL: $paymentUrl")
        
        binding.progressBar.visibility = View.VISIBLE
        binding.webView.loadUrl(paymentUrl)
    }
    
    private inner class PaymentWebViewClient : WebViewClient() {
        
        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            Log.d(TAG, "Page started: $url")
            binding.progressBar.visibility = View.VISIBLE
        }
        
        override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
            Log.d(TAG, "Page finished: $url")
            binding.progressBar.visibility = View.GONE
        }
        
        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            val url = request?.url?.toString() ?: return false
            Log.d(TAG, "URL loading: $url")
            
            // Handle deep link callback
            if (url.startsWith("snoopkick://")) {
                handleDeepLink(url)
                return true
            }
            
            // Check for success indicators
            if (url.contains("status_code=200") || 
                url.contains("transaction_status=capture") ||
                url.contains("transaction_status=settlement")) {
                handlePaymentSuccess()
                return true
            }
            
            // Check for pending
            if (url.contains("transaction_status=pending")) {
                handlePaymentPending()
                return true
            }
            
            // Check for cancel/deny
            if (url.contains("transaction_status=cancel") ||
                url.contains("transaction_status=deny") ||
                url.contains("transaction_status=expire")) {
                handlePaymentFailed()
                return true
            }
            
            // Handle external apps (GoPay, OVO, etc.)
            if (url.startsWith("gojek://") || 
                url.startsWith("shopeeid://") ||
                url.startsWith("intent://")) {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    startActivity(intent)
                    return true
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to open external app: ${e.message}")
                }
            }
            
            return false
        }
    }
    
    private fun handleDeepLink(url: String) {
        Log.d(TAG, "Handling deep link: $url")
        
        val uri = Uri.parse(url)
        val path = uri.path
        
        when {
            path?.contains("finish") == true -> {
                // Check status from query params
                val transactionStatus = uri.getQueryParameter("transaction_status")
                when (transactionStatus) {
                    "capture", "settlement" -> handlePaymentSuccess()
                    "pending" -> handlePaymentPending()
                    else -> handlePaymentFailed()
                }
            }
            path?.contains("error") == true || path?.contains("cancel") == true -> {
                handlePaymentFailed()
            }
            else -> {
                // Default success if we reach finish callback
                handlePaymentSuccess()
            }
        }
    }
    
    private fun handlePaymentSuccess() {
        Log.d(TAG, "Payment success for order: $orderNumber")
        val resultIntent = Intent().apply {
            putExtra(EXTRA_ORDER_NUMBER, orderNumber)
        }
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }
    
    private fun handlePaymentPending() {
        Log.d(TAG, "Payment pending for order: $orderNumber")
        val resultIntent = Intent().apply {
            putExtra(EXTRA_ORDER_NUMBER, orderNumber)
            putExtra("status", "pending")
        }
        setResult(Activity.RESULT_CANCELED, resultIntent)
        finish()
    }
    
    private fun handlePaymentFailed() {
        Log.d(TAG, "Payment failed/cancelled for order: $orderNumber")
        val resultIntent = Intent().apply {
            putExtra(EXTRA_ORDER_NUMBER, orderNumber)
            putExtra("status", "cancelled")
        }
        setResult(Activity.RESULT_CANCELED, resultIntent)
        finish()
    }
    
    private fun showCancelDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Cancel Payment")
            .setMessage("Are you sure you want to cancel this payment?")
            .setPositiveButton("Yes") { _, _ ->
                handlePaymentFailed()
            }
            .setNegativeButton("No", null)
            .show()
    }
    
    override fun onBackPressed() {
        if (binding.webView.canGoBack()) {
            binding.webView.goBack()
        } else {
            showCancelDialog()
        }
    }
}
