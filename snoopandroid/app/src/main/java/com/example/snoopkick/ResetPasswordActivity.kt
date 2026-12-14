package com.example.snoopkick

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.snoopkick.databinding.ActivityResetPasswordBinding
import com.example.snoopkick.repository.Result
import com.example.snoopkick.utils.NetworkUtils
import com.example.snoopkick.viewmodel.AuthViewModel

/**
 * Allows setting a new password after OTP verification.
 * Expects extra: "email"
 */
class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResetPasswordBinding
    private val authViewModel: AuthViewModel by viewModels()

    private var email: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        email = intent.getStringExtra("email") ?: ""

        binding.btnUpdatePassword.setOnClickListener {
            val newPw = binding.etNewPassword.text.toString().trim()
            val confirm = binding.etConfirmPassword.text.toString().trim()

            if (newPw.length < 8) {
                binding.etNewPassword.error = "Password must be at least 8 characters"
                return@setOnClickListener
            }
            if (newPw != confirm) {
                binding.etConfirmPassword.error = "Passwords do not match"
                return@setOnClickListener
            }
            if (!NetworkUtils.isNetworkAvailable(this)) {
                Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Call ViewModel to update password
            authViewModel.resetPassword(email, newPw)
        }

        authViewModel.resetPasswordResult.observe(this) { result ->
            when (result) {
                is Result.Loading -> { /* show loader if desired */ }
                is Result.Success -> {
                    Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show()
                    // Navigate back to Login screen
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                is Result.Error -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
