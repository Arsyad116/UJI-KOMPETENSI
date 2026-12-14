package com.example.snoopkick

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.snoopkick.databinding.ActivityEditProfileBinding
import com.example.snoopkick.repository.AuthRepository
import com.example.snoopkick.repository.Result
import com.example.snoopkick.utils.SessionManager
import kotlinx.coroutines.launch

class EditProfileActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var sessionManager: SessionManager
    private val authRepository by lazy { AuthRepository() }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Make status bar transparent
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        window.statusBarColor = android.graphics.Color.TRANSPARENT

        sessionManager = SessionManager.getInstance(this)
        if (sessionManager.getUser() == null || sessionManager.getAuthToken().isNullOrBlank()) {
            Toast.makeText(this, "Silakan masuk untuk mengedit profil", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        setupUI()
        setupClickListeners()
    }
    
    private fun setupUI() {
        val user = sessionManager.getUser() ?: return
        binding.etFullName.setText(user.name)
        binding.etEmail.setText(user.email)
        binding.etPhone.setText(user.phone.orEmpty())
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        binding.btnSave.setOnClickListener {
            saveProfile()
        }
        
        binding.btnChangePhoto.setOnClickListener {
            Toast.makeText(this, "Change photo", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun saveProfile() {
        val name = binding.etFullName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val user = sessionManager.getUser()
        val token = sessionManager.getAuthToken()
        
        if (name.isEmpty()) {
            binding.etFullName.error = "Name is required"
            return
        }
        
        if (user == null || token.isNullOrBlank()) {
            Toast.makeText(this, "Sesi login berakhir. Silakan masuk kembali.", Toast.LENGTH_SHORT).show()
            return
        }
        
        setSaving(true)
        lifecycleScope.launch {
            when (val result = authRepository.updateProfile(
                token = token,
                name = name,
                phone = phone,
                address = user.address.orEmpty()
            )) {
                is Result.Success -> {
                    sessionManager.saveUser(user.copy(name = name, phone = phone))
                    Toast.makeText(
                        this@EditProfileActivity,
                        "Profil berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
                }
                is Result.Error -> {
                    setSaving(false)
                    Toast.makeText(this@EditProfileActivity, result.message, Toast.LENGTH_LONG).show()
                }
                is Result.Loading -> Unit
            }
        }
    }

    private fun setSaving(isSaving: Boolean) {
        binding.btnSave.isEnabled = !isSaving
        binding.btnSave.text = if (isSaving) "Menyimpan..." else "Save Changes"
    }
    
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
