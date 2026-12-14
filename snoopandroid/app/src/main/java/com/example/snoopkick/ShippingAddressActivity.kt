package com.example.snoopkick

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.snoopkick.databinding.ActivityShippingAddressBinding
import com.example.snoopkick.repository.AuthRepository
import com.example.snoopkick.repository.Result
import com.example.snoopkick.utils.SessionManager
import kotlinx.coroutines.launch

class ShippingAddressActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityShippingAddressBinding
    private lateinit var sessionManager: SessionManager
    private val authRepository by lazy { AuthRepository() }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityShippingAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Make status bar transparent
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        window.statusBarColor = android.graphics.Color.TRANSPARENT

        sessionManager = SessionManager.getInstance(this)
        if (sessionManager.getUser() == null || sessionManager.getAuthToken().isNullOrBlank()) {
            Toast.makeText(this, "Silakan masuk untuk mengatur alamat", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        setupUI()
        setupClickListeners()
    }
    
    private fun setupUI() {
        val savedAddress = sessionManager.getUser()?.address?.trim().orEmpty()
        if (savedAddress.isBlank()) return

        val parts = savedAddress.split(", ")
        if (parts.size >= 5) {
            binding.etStreet.setText(parts.dropLast(4).joinToString(", "))
            binding.etCity.setText(parts[parts.size - 4])
            binding.etState.setText(parts[parts.size - 3])
            binding.etZipCode.setText(parts[parts.size - 2])
            binding.etCountry.setText(parts.last())
        } else {
            binding.etStreet.setText(savedAddress)
        }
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
        
        if (street.isEmpty()) {
            binding.etStreet.error = "Alamat jalan wajib diisi"
            return
        }
        if (city.isEmpty()) {
            binding.etCity.error = "Kota wajib diisi"
            return
        }
        if (state.isEmpty()) {
            binding.etState.error = "Provinsi wajib diisi"
            return
        }
        if (zipCode.isEmpty()) {
            binding.etZipCode.error = "Kode pos wajib diisi"
            return
        }
        if (country.isEmpty()) {
            binding.etCountry.error = "Negara wajib diisi"
            return
        }

        val user = sessionManager.getUser()
        val token = sessionManager.getAuthToken()
        if (user == null || token.isNullOrBlank()) {
            Toast.makeText(this, "Sesi login berakhir. Silakan masuk kembali.", Toast.LENGTH_SHORT).show()
            return
        }

        val address = listOf(street, city, state, zipCode, country).joinToString(", ")
        setSaving(true)
        lifecycleScope.launch {
            when (val result = authRepository.updateProfile(
                token = token,
                name = user.name,
                phone = user.phone.orEmpty(),
                address = address
            )) {
                is Result.Success -> {
                    sessionManager.saveUser(user.copy(address = address))
                    Toast.makeText(
                        this@ShippingAddressActivity,
                        "Alamat berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
                }
                is Result.Error -> {
                    setSaving(false)
                    Toast.makeText(this@ShippingAddressActivity, result.message, Toast.LENGTH_LONG).show()
                }
                is Result.Loading -> Unit
            }
        }
    }

    private fun setSaving(isSaving: Boolean) {
        binding.btnSave.isEnabled = !isSaving
        binding.btnSave.text = if (isSaving) "Menyimpan..." else "Save Address"
    }
    
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
