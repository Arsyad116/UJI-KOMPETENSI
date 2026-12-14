package com.example.snoopkick

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.snoopkick.databinding.ActivityLoginBinding
import com.example.snoopkick.repository.Result
import com.example.snoopkick.utils.GoogleSignInHelper
import com.example.snoopkick.utils.NetworkUtils
import com.example.snoopkick.utils.SessionManager
import com.example.snoopkick.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "LoginActivity"
    }
    
    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var googleSignInHelper: GoogleSignInHelper
    private val authViewModel: AuthViewModel by viewModels()
    private var isAuthLoading = false
    private var wasCooldownActive = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            binding = ActivityLoginBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            sessionManager = SessionManager.getInstance(this)
            googleSignInHelper = GoogleSignInHelper(this)
            
            // Check if already logged in
            if (sessionManager.isLoggedIn()) {
                navigateToMain()
                return
            }
            
            // Make status bar transparent
            window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
            window.statusBarColor = android.graphics.Color.TRANSPARENT

            setupAnimations()
            setupClickListeners()
            observeViewModel()

            binding.btnOtpLogin.setOnClickListener {
                val to = binding.etEmail.text.toString().trim()
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(to).matches()) {
                    binding.etEmail.error = "Enter a valid email address"
                    return@setOnClickListener
                }

                if (!NetworkUtils.isNetworkAvailable(this)) {
                    Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Trigger OTP send via ViewModel
                authViewModel.sendOtp(to, "login")
            }
        } catch (e: Exception) {
            Log.e(TAG, "onCreate error: ${e.message}", e)
        }
    }
    
    private fun observeViewModel() {
        authViewModel.loginResult.observe(this) { result ->
            try {
                Log.d(TAG, "Login result received: $result")
                when (result) {
                    is Result.Loading -> {
                        showLoading(true)
                    }
                    is Result.Success -> {
                        showLoading(false)
                        binding.tvLoginNotice.visibility = View.GONE
                        val loginData = result.data.data
                        if (loginData != null) {
                            // Save session
                            sessionManager.login(
                                token = loginData.token,
                                user = loginData.user,
                                rememberMe = false
                            )
                            Toast.makeText(this, "Welcome back, ${loginData.user.name}!", Toast.LENGTH_SHORT).show()
                            navigateToMain()
                        } else {
                            Toast.makeText(this, result.data.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                    is Result.Error -> {
                        showLoading(false)
                        Log.e(TAG, "Login error: ${result.message}")
                        val protectionState = authViewModel.loginProtectionState.value
                        val message = when {
                            result.code == 404 ->
                                "Akun belum terdaftar. Silakan buat akun terlebih dahulu."
                            result.code == 401 -> result.message
                            else -> result.message
                        }
                        val cooldownActive = (protectionState?.remainingSeconds ?: 0L) > 0L
                        val notice = if (result.code == 401 && cooldownActive) {
                            "$message Coba lagi dalam ${formatCountdown(protectionState?.remainingSeconds ?: 0L)}."
                        } else {
                            message
                        }
                        showLoginNotice(notice, cooldownActive)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "observeViewModel error: ${e.message}", e)
                showLoading(false)
                Toast.makeText(this, "An error occurred", Toast.LENGTH_SHORT).show()
            }
        }

        authViewModel.loginProtectionState.observe(this) { state ->
            val cooldownActive = state.remainingSeconds > 0L
            refreshSignInButton()

            if (cooldownActive) {
                showLoginNotice(
                    "Password salah (Peringatan ${state.failedAttempts} dari 5). " +
                        "Coba lagi dalam ${formatCountdown(state.remainingSeconds)}.",
                    isCooldown = true
                )
            } else if (wasCooldownActive) {
                showLoginNotice("Masa jeda selesai. Anda dapat mencoba login kembali.", isCooldown = false)
            }

            wasCooldownActive = cooldownActive
        }

        authViewModel.sendOtpResult.observe(this) { result ->
            when (result) {
                is Result.Loading -> {
                binding.btnOtpLogin.isEnabled = false
                binding.btnOtpLogin.text = "Sending OTP..."
                Toast.makeText(this, "Sending OTP...", Toast.LENGTH_SHORT).show()
            }
            is Result.Success -> {
                binding.btnOtpLogin.isEnabled = true
                binding.btnOtpLogin.text = "Login with OTP"
                Toast.makeText(this, "OTP sent", Toast.LENGTH_SHORT).show()
                    val to = binding.etEmail.text.toString().trim()
                    val intent = android.content.Intent(this, OtpActivity::class.java)
                    intent.putExtra("flow", "login")
                    intent.putExtra("to", to)
                    startActivity(intent)
                }
                is Result.Error -> {
                    binding.btnOtpLogin.isEnabled = true
                    binding.btnOtpLogin.text = "Login with OTP"
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        authViewModel.verifyOtpResult.observe(this) { result ->
            when (result) {
                is Result.Loading -> {
                    Toast.makeText(this, "Verifying OTP...", Toast.LENGTH_SHORT).show()
                }
                is Result.Success -> {
                    val loginData = result.data.data
                    if (loginData != null) {
                        sessionManager.login(
                            token = loginData.token,
                            user = loginData.user,
                            rememberMe = false
                        )
                        Toast.makeText(this, "OTP verified. You are logged in.", Toast.LENGTH_SHORT).show()
                        navigateToMain()
                    } else {
                        Toast.makeText(this, "Login data is missing", Toast.LENGTH_SHORT).show()
                    }
                }
                is Result.Error -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun showLoading(isLoading: Boolean) {
        isAuthLoading = isLoading
        refreshSignInButton()
        binding.btnGoogle.isEnabled = !isLoading
        binding.btnOtpLogin.isEnabled = !isLoading
    }

    private fun refreshSignInButton() {
        val remainingSeconds = authViewModel.loginProtectionState.value?.remainingSeconds ?: 0L
        binding.btnSignIn.isEnabled = !isAuthLoading && remainingSeconds == 0L
        binding.btnSignIn.text = when {
            remainingSeconds > 0L -> "Try again in ${formatCountdown(remainingSeconds)}"
            isAuthLoading -> "Signing in..."
            else -> "Sign In"
        }
    }

    private fun showLoginNotice(message: String, isCooldown: Boolean) {
        binding.tvLoginNotice.text = message
        binding.tvLoginNotice.setTextColor(
            getColor(if (isCooldown) R.color.gold_primary else R.color.error)
        )
        binding.tvLoginNotice.visibility = View.VISIBLE
    }

    private fun formatCountdown(totalSeconds: Long): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%02d:%02d".format(minutes, seconds)
    }
    
    private fun setupAnimations() {
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        
        // Animate title
        binding.tvWelcome.startAnimation(fadeIn)
        binding.tvWelcomeAccent.startAnimation(fadeIn)
        binding.tvSubtitle.startAnimation(fadeIn)
        
        // Animate form with slide up effect
        slideUp.startOffset = 200
        binding.etEmail.startAnimation(slideUp)
        binding.passwordContainer.startAnimation(slideUp)
        
        // Animate button
        val buttonFade = AnimationUtils.loadAnimation(this, R.anim.fade_in).apply {
            startOffset = 400
        }
        binding.btnSignIn.startAnimation(buttonFade)
        
        // Animate social buttons
        val socialFade = AnimationUtils.loadAnimation(this, R.anim.fade_in).apply {
            startOffset = 500
        }
        binding.socialButtons.startAnimation(socialFade)
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        binding.btnSignIn.setOnClickListener {
            performLogin()
        }
        
        binding.tvForgot.setOnClickListener {
            Toast.makeText(this, "Password reset link sent!", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnGoogle.setOnClickListener {
            performGoogleSignIn()
        }
        
        binding.btnApple.setOnClickListener {
            Toast.makeText(this, "Apple Sign-in", Toast.LENGTH_SHORT).show()
            navigateToMain()
        }
        
        binding.tvSignUp.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }
    
    private fun performLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        
        // Simple validation
        if (email.isEmpty()) {
            binding.etEmail.error = "Email is required"
            showLoginNotice("Masukkan email akun Anda.", isCooldown = false)
            return
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Enter a valid email address"
            showLoginNotice("Masukkan alamat email yang valid.", isCooldown = false)
            return
        } else {
            binding.etEmail.error = null
        }
        
        if (password.isEmpty()) {
            binding.etPassword.error = "Password is required"
            showLoginNotice("Masukkan password Anda.", isCooldown = false)
            return
        } else {
            binding.etPassword.error = null
        }

        if ((authViewModel.loginProtectionState.value?.remainingSeconds ?: 0L) > 0L) {
            Toast.makeText(
                this,
                "Terlalu banyak percobaan. Tunggu hingga cooldown selesai.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (isAuthLoading) return
        
        // Check network
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show()
            return
        }
        
        // The ViewModel obtains and submits a single-use CAPTCHA token before login.
        showLoading(true)
        authViewModel.login(email, password)
    }
    
    private fun performGoogleSignIn() {
        // Check network
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show()
            return
        }
        
        showLoading(true)
        binding.btnGoogle.isEnabled = false
        
        lifecycleScope.launch {
            try {
                val result = googleSignInHelper.signIn()
                
                result.fold(
                    onSuccess = { googleResult ->
                        Log.d(TAG, "Google Sign-In successful: ${googleResult.email}")
                        // Send to backend for verification and JWT token
                        authViewModel.googleLogin(
                            idToken = googleResult.idToken,
                            email = googleResult.email,
                            name = googleResult.displayName,
                            photoUrl = googleResult.profilePictureUrl
                        )
                    },
                    onFailure = { exception ->
                        Log.e(TAG, "Google Sign-In failed: ${exception.message}", exception)
                        showLoading(false)
                        binding.btnGoogle.isEnabled = true
                        Toast.makeText(
                            this@LoginActivity,
                            "Google Sign-In failed: ${exception.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Google Sign-In error: ${e.message}", e)
                showLoading(false)
                binding.btnGoogle.isEnabled = true
                Toast.makeText(this@LoginActivity, "Google Sign-In error", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        finish()
    }
}
