package com.example.snoopkick

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.snoopkick.databinding.ActivityShippingAddressBinding

class ShippingAddressActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityShippingAddressBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityShippingAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Make status bar transparent
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        
        setupUI()
        setupClickListeners()
    }
    
    private fun setupUI() {
        // Pre-fill with sample data
        binding.etStreet.setText("123 Main Street")
        binding.etCity.setText("New York")
        binding.etState.setText("NY")
        binding.etZipCode.setText("10001")
        binding.etCountry.setText("United States")
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        binding.btnSave.setOnClickListener {
            saveAddress()
        }
    }
    
    private fun saveAddress() {
        val street = binding.etStreet.text.toString().trim()
        val city = binding.etCity.text.toString().trim()
        val state = binding.etState.text.toString().trim()
        val zipCode = binding.etZipCode.text.toString().trim()
        val country = binding.etCountry.text.toString().trim()
        
        if (street.isEmpty() || city.isEmpty() || state.isEmpty() || zipCode.isEmpty() || country.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }
        
        Toast.makeText(this, "Address saved successfully!", Toast.LENGTH_SHORT).show()
        finish()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
    
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
