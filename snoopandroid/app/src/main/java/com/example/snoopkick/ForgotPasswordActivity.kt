package com.example.snoopkick

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.snoopkick.databinding.ActivityForgotPasswordBinding
import com.example.snoopkick.repository.Result
import com.example.snoopkick.utils.NetworkUtils
import com.example.snoopkick.viewmodel.AuthViewModel

/**
 * Activity to start the 'forgot password' flow: user enters email and requests OTP.
 */
class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSendCode.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isEmpty()) {
                binding.etEmail.error = "Email is required"
                return@setOnClickListener
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.etEmail.error = "Invalid email format"
                return@setOnClickListener
            }
            if (!NetworkUtils.isNetworkAvailable(this)) {
                Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Send OTP via ViewModel
            authViewModel.sendOtp(email, "reset_password")
        }

        authViewModel.sendOtpResult.observe(this) { result ->
            when (result) {
                is Result.Loading -> { /* show loader */ }
                is Result.Success -> {
                    Toast.makeText(this, "OTP sent to your email", Toast.LENGTH_SHORT).show()
                    // Navigate to OTP screen for reset flow
                    val intent = Intent(this, OtpActivity::class.java)
                    intent.putExtra("flow", "reset_password")
                    intent.putExtra("to", binding.etEmail.text.toString().trim())
                    startActivity(intent)
                }
                is Result.Error -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
