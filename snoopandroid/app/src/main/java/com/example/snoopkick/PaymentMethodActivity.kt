package com.example.snoopkick

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snoopkick.adapters.PaymentMethodAdapter
import com.example.snoopkick.data.SampleDataExtended
import com.example.snoopkick.databinding.ActivityPaymentMethodBinding

class PaymentMethodActivity : AppCompatActivity() {
    
    companion object {
        const val RESULT_PAYMENT_METHOD = "result_payment_method"
    }
    
    private lateinit var binding: ActivityPaymentMethodBinding
    private lateinit var paymentMethodAdapter: PaymentMethodAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentMethodBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupPaymentMethods()
        setupButtons()
    }
    
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }
    
    private fun setupPaymentMethods() {
        val paymentMethods = SampleDataExtended.paymentMethods
        
        // Find default payment method
        val defaultId = paymentMethods.find { it.isDefault }?.id ?: paymentMethods.first().id
        
        paymentMethodAdapter = PaymentMethodAdapter(
            paymentMethods = paymentMethods,
            selectedId = defaultId
        ) { method ->
            // Payment method selected
        }
        
        binding.rvPaymentMethods.apply {
            layoutManager = LinearLayoutManager(this@PaymentMethodActivity)
            adapter = paymentMethodAdapter
        }
    }
    
    private fun setupButtons() {
        binding.cardAddPayment.setOnClickListener {
            Toast.makeText(this, "Add Payment Method - Coming soon!", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnContinue.setOnClickListener {
            val selectedMethod = paymentMethodAdapter.getSelectedMethod()
            if (selectedMethod != null) {
                // Return selected payment method
                intent.putExtra(RESULT_PAYMENT_METHOD, selectedMethod.name)
                setResult(RESULT_OK, intent)
                finish()
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
            } else {
                Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
