package com.example.snoopkick

import android.content.Intent
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.graphics.Typeface
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.snoopkick.databinding.ActivityRegisterBinding
import com.example.snoopkick.repository.Result
import com.example.snoopkick.utils.AuthValidator
import com.example.snoopkick.utils.NetworkUtils
import com.example.snoopkick.utils.SessionManager
import com.example.snoopkick.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var sessionManager: SessionManager
    private val authViewModel: AuthViewModel by viewModels()
    
    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false
    private var otpFlowStarted = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        otpFlowStarted = savedInstanceState?.getBoolean("otp_flow_started") ?: false
        
        sessionManager = SessionManager.getInstance(this)
        setupTermsCopy()
        
        // Make status bar transparent
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        
        setupAnimations()
        setupClickListeners()
        observeViewModel()
    }
    
    private fun observeViewModel() {
        authViewModel.registerResult.observe(this) { result ->
            when (result) {
                is Result.Loading -> {
                    showLoading(true)
                }
                is Result.Success -> {
                    showLoading(false)
                    result.data.data?.let { loginData ->
                        // Save session
                        sessionManager.login(
                            token = loginData.token,
                            user = loginData.user
                        )
                        Toast.makeText(this, "Welcome to SnoopKick, ${loginData.user.name}!", Toast.LENGTH_SHORT).show()
                        navigateToMain()
                    }
                }
                is Result.Error -> {
                    showLoading(false)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun showLoading(isLoading: Boolean) {
        binding.btnRegister.isEnabled = !isLoading
        binding.btnRegister.text = if (isLoading) "Sending verification..." else "Create Account"
    }
    
    private fun setupAnimations() {
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        
        binding.tvTitle.startAnimation(fadeIn)
        binding.tvSubtitle.startAnimation(fadeIn)
        
        slideUp.startOffset = 200
        binding.formContainer.startAnimation(slideUp)
    }

    private fun setupTermsCopy() {
        val text = "I agree to the Terms of Service and Privacy Policy"
        val styledText = SpannableString(text)
        val highlightColor = ContextCompat.getColor(this, R.color.gold_primary)

        listOf("Terms of Service", "Privacy Policy").forEach { phrase ->
            val start = text.indexOf(phrase)
            val end = start + phrase.length
            styledText.setSpan(
                ForegroundColorSpan(highlightColor),
                start,
                end,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            styledText.setSpan(
                StyleSpan(Typeface.BOLD),
                start,
                end,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        binding.tvTermsCopy.text = styledText
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        binding.btnTogglePassword.setOnClickListener {
            togglePasswordVisibility()
        }
        
        binding.btnToggleConfirmPassword.setOnClickListener {
            toggleConfirmPasswordVisibility()
        }
        
        binding.btnRegister.setOnClickListener {
            performRegister()
        }
        
        binding.tvSignIn.setOnClickListener {
            finish()
        }
    }
    
    private fun togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible
        if (isPasswordVisible) {
            binding.etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            binding.btnTogglePassword.setImageResource(R.drawable.ic_visibility)
        } else {
            binding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            binding.btnTogglePassword.setImageResource(R.drawable.ic_visibility_off)
        }
        binding.etPassword.setSelection(binding.etPassword.text?.length ?: 0)
    }
    
    private fun toggleConfirmPasswordVisibility() {
        isConfirmPasswordVisible = !isConfirmPasswordVisible
        if (isConfirmPasswordVisible) {
            binding.etConfirmPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            binding.btnToggleConfirmPassword.setImageResource(R.drawable.ic_visibility)
        } else {
            binding.etConfirmPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            binding.btnToggleConfirmPassword.setImageResource(R.drawable.ic_visibility_off)
        }
        binding.etConfirmPassword.setSelection(binding.etConfirmPassword.text?.length ?: 0)
    }
    
    private fun performRegister() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()
        binding.errorContainer.visibility = View.GONE

        if (name.isEmpty()) {
            binding.etName.error = "Username is required"
            showValidationError(
                "Username wajib diisi, diawali huruf kapital A-Z, mengandung minimal satu _, . atau -, " +
                    "dan hanya memakai huruf ASCII, angka, serta simbol tersebut tanpa spasi."
            )
            return
        }

        val usernameErrors = AuthValidator.validateUsername(name)
        if (usernameErrors.isNotEmpty()) {
            binding.etName.error = usernameErrors.first()
            showValidationError("Username tidak valid:\n- ${usernameErrors.joinToString("\n- ")}")
            return
        }
        binding.etName.error = null
        
        if (email.isEmpty()) {
            binding.etEmail.error = "Email is required"
            showValidationError("Email wajib diisi.")
            return
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Invalid email format"
            showValidationError("Masukkan alamat email yang valid.")
            return
        }
        binding.etEmail.error = null
        
        val passwordErrors = AuthValidator.validatePassword(password)
        if (passwordErrors.isNotEmpty()) {
            binding.etPassword.error = passwordErrors.first()
            showValidationError("Password tidak valid:\n- ${passwordErrors.joinToString("\n- ")}")
            return
        }
        binding.etPassword.error = null
        
        if (confirmPassword != password) {
            binding.etConfirmPassword.error = "Passwords do not match"
            showValidationError("Konfirmasi password harus sama persis dengan password.")
            return
        }
        binding.etConfirmPassword.error = null
        
        if (!binding.cbTerms.isChecked) {
            showValidationError("Setujui Terms of Service dan Privacy Policy untuk melanjutkan.")
            return
        }
        
        if (!NetworkUtils.isNetworkAvailable(this)) {
            showValidationError("Tidak ada koneksi internet. Periksa jaringan lalu coba kembali.")
            return
        }
        
        otpFlowStarted = false
        showLoading(true)
        authViewModel.sendOtp(email, "register")
    }

    private fun showValidationError(message: String) {
        binding.tvError.text = message
        binding.errorContainer.visibility = View.VISIBLE
    }

    override fun onStart() {
        super.onStart()
        authViewModel.sendOtpResult.observe(this) { result ->
            when (result) {
                is Result.Loading -> showLoading(true)
                is Result.Success -> {
                    showLoading(false)
                    if (!otpFlowStarted) {
                        otpFlowStarted = true
                        val intent = Intent(this, OtpActivity::class.java)
                        intent.putExtra("flow", "register")
                        intent.putExtra("to", binding.etEmail.text.toString().trim())
                        intent.putExtra("name", binding.etName.text.toString().trim())
                        intent.putExtra("password", binding.etPassword.text.toString())
                        startActivity(intent)
                    }
                }
                is Result.Error -> {
                    showLoading(false)
                    showValidationError(result.message)
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("otp_flow_started", otpFlowStarted)
        super.onSaveInstanceState(outState)
    }
    
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        finish()
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
}
