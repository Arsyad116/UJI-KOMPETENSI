package com.example.snoopkick

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.snoopkick.databinding.ActivityOtpBinding
import com.example.snoopkick.repository.Result
import com.example.snoopkick.utils.NetworkUtils
import com.example.snoopkick.utils.SessionManager
import com.example.snoopkick.viewmodel.AuthViewModel

/**
 * Reusable OTP verification activity used for both Registration and Reset Password flows.
 * Expects extras:
 *  - "flow" : "register" or "reset_password"
 *  - "to" : recipient email
 *  - For register flow: "name", "password"
 */
class OtpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpBinding
    private lateinit var sessionManager: SessionManager
    private val authViewModel: AuthViewModel by viewModels()

    private var recipient: String = ""
    private var flow: String = ""
    private var nameForRegister: String? = null
    private var passwordForRegister: String? = null
    private var registrationOtpVerified = false

    private var countdownTimer: CountDownTimer? = null
    private val resendIntervalMs = 60_000L // 60 seconds
    private lateinit var otpDigitViews: List<TextView>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sessionManager = SessionManager.getInstance(this)

        // Read extras passed by caller
        flow = intent.getStringExtra("flow") ?: ""
        recipient = intent.getStringExtra("to") ?: ""
        nameForRegister = intent.getStringExtra("name")
        passwordForRegister = intent.getStringExtra("password")
        registrationOtpVerified = savedInstanceState?.getBoolean("registration_otp_verified") ?: false

        if (recipient.isBlank() || flow !in setOf("login", "register", "reset_password")) {
            Toast.makeText(this, "OTP session is invalid. Please try again.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.tvOtpSubtitle.text = "We sent a 6-digit code to"
        binding.tvOtpEmail.text = recipient
        binding.tvDevOtp.text = ""
        if (registrationOtpVerified) {
            binding.btnVerifyOtp.text = "Retry Registration"
        }
        otpDigitViews = listOf(
            binding.tvOtpDigit1,
            binding.tvOtpDigit2,
            binding.tvOtpDigit3,
            binding.tvOtpDigit4,
            binding.tvOtpDigit5,
            binding.tvOtpDigit6
        )
        updateOtpDigitBoxes("")

        binding.etOtpCode.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateOtpDigitBoxes(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.tvChangeEmail.setOnClickListener {
            finish()
        }

        // Verify button handler
        binding.btnVerifyOtp.setOnClickListener {
            if (flow == "register" && registrationOtpVerified) {
                submitRegistration()
                return@setOnClickListener
            }

            val code = binding.etOtpCode.text.toString().trim()
            if (!code.matches(Regex("\\d{6}"))) {
                binding.tvOtpStatus.text = "ENTER THE 6-DIGIT CODE"
                binding.tvOtpStatus.setTextColor(getColor(R.color.error))
                return@setOnClickListener
            }

            if (!NetworkUtils.isNetworkAvailable(this)) {
                Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Call verify OTP in ViewModel
            authViewModel.verifyOtp(recipient, code)
        }

        // Resend OTP handler
        binding.tvResendOtp.setOnClickListener {
            if (!NetworkUtils.isNetworkAvailable(this)) {
                Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // Disable resend and start countdown
            startResendCountdown()
            authViewModel.sendOtp(recipient, flow.ifBlank { "login" })
        }

        // Observe verify result
        authViewModel.verifyOtpResult.observe(this) { result ->
            when (result) {
                is Result.Loading -> showLoading(true)
                is Result.Success -> {
                    showLoading(false)
                    // OTP verified: branch by flow
                    if (flow == "register") {
                        if (!registrationOtpVerified) {
                            registrationOtpVerified = true
                            submitRegistration()
                        }
                    } else if (flow == "reset_password") {
                        // Move to ResetPasswordActivity to collect new password
                        val intent = Intent(this, ResetPasswordActivity::class.java)
                        intent.putExtra("email", recipient)
                        startActivity(intent)
                        finish()
                    } else if (flow == "login") {
                        val loginData = result.data.data
                        if (loginData != null) {
                            sessionManager.login(
                                token = loginData.token,
                                user = loginData.user,
                                rememberMe = false
                            )
                            Toast.makeText(this, "Login berhasil", Toast.LENGTH_SHORT).show()
                            navigateToMain()
                        } else {
                            Toast.makeText(this, "Data login tidak ditemukan", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this, "OTP verified", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                is Result.Error -> {
                    showLoading(false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Observe registration result when used in register flow
        authViewModel.registerResult.observe(this) { result ->
            when (result) {
                is Result.Loading -> showLoading(true)
                is Result.Success -> {
                    showLoading(false)
                    // On success save session and go to main
                    val loginData = result.data.data
                    if (loginData != null) {
                        sessionManager.login(
                            token = loginData.token,
                            user = loginData.user
                        )
                        navigateToMain()
                    } else {
                        Toast.makeText(this, result.data.message, Toast.LENGTH_SHORT).show()
                    }
                }
                is Result.Error -> {
                    showLoading(false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        authViewModel.sendOtpResult.observe(this) { result ->
            when (result) {
                is Result.Loading -> { /* optional */ }
                is Result.Success -> {
                    binding.tvDevOtp.text = ""
                }
                is Result.Error -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Start initial resend countdown when activity opened
        startResendCountdown()
    }

    private fun showLoading(show: Boolean) {
        binding.btnVerifyOtp.isEnabled = !show
        binding.btnVerifyOtp.text = when {
            show && flow == "register" && registrationOtpVerified -> "Creating account..."
            show -> "Verifying..."
            flow == "register" && registrationOtpVerified -> "Retry Registration"
            else -> "Verify"
        }
    }

    private fun submitRegistration() {
        val name = nameForRegister.orEmpty()
        val password = passwordForRegister.orEmpty()
        if (name.isBlank() || password.isBlank()) {
            Toast.makeText(this, "Missing registration data. Please start again.", Toast.LENGTH_SHORT).show()
            return
        }

        showLoading(true)
        authViewModel.register(name, recipient, password)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("registration_otp_verified", registrationOtpVerified)
        super.onSaveInstanceState(outState)
    }

    private fun updateOtpDigitBoxes(code: String) {
        val digits = code.take(otpDigitViews.size)
        otpDigitViews.forEachIndexed { index, digitView ->
            digitView.text = digits.getOrNull(index)?.toString().orEmpty()
            digitView.setBackgroundResource(
                if (index == digits.length && digits.length < otpDigitViews.size) {
                    R.drawable.bg_otp_digit_active
                } else {
                    R.drawable.bg_otp_digit_normal
                }
            )
        }
        binding.tvOtpStatus.text = when {
            digits.length == otpDigitViews.size -> "CODE READY TO VERIFY"
            digits.isNotEmpty() -> "CODE IN PROGRESS"
            else -> "WAITING FOR CODE"
        }
        binding.tvOtpStatus.setTextColor(getColor(R.color.cart_text_muted))
    }

    // Starts a 60s countdown disabling resend link
    private fun startResendCountdown() {
        binding.tvResendOtp.isEnabled = false
        binding.tvResendOtp.alpha = 0.55f
        binding.tvResendOtp.text = "Resend Code"
        binding.tvResendPrompt.text = "Didn't get it? Resend in"
        countdownTimer?.cancel()
        countdownTimer = object : CountDownTimer(resendIntervalMs, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSeconds = (millisUntilFinished + 999) / 1000
                val minutes = totalSeconds / 60
                val seconds = totalSeconds % 60
                binding.tvResendTimer.text = "%02d:%02d".format(minutes, seconds)
            }

            override fun onFinish() {
                binding.tvResendPrompt.text = "Didn't get it? You can request a new code"
                binding.tvResendTimer.text = ""
                binding.tvResendOtp.isEnabled = true
                binding.tvResendOtp.alpha = 1f
            }
        }.start()
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        countdownTimer?.cancel()
    }
}
