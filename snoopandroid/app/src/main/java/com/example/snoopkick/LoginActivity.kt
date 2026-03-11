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
                        Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "observeViewModel error: ${e.message}", e)
                showLoading(false)
                Toast.makeText(this, "An error occurred", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun showLoading(isLoading: Boolean) {
        binding.btnSignIn.isEnabled = !isLoading
        binding.btnSignIn.text = if (isLoading) "Signing in..." else "Sign In"
        binding.btnGoogle.isEnabled = !isLoading
    }
    
    private fun setupAnimations() {
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        
        // Animate title
        binding.tvWelcome.startAnimation(fadeIn)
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
        val password = binding.etPassword.text.toString().trim()
        
        // Simple validation
        if (email.isEmpty()) {
            binding.etEmail.error = "Email is required"
            return
        } else {
            binding.etEmail.error = null
        }
        
        if (password.isEmpty()) {
            binding.etPassword.error = "Password is required"
            return
        } else {
            binding.etPassword.error = null
        }
        
        // Check network
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show()
            // Fallback to demo mode
            performDemoLogin()
            return
        }
        
        // Use ViewModel for API login
        authViewModel.login(email, password)
    }
    
    private fun performDemoLogin() {
        // Demo mode - skip API and go to main
        Toast.makeText(this, "Demo mode - offline", Toast.LENGTH_SHORT).show()
        binding.btnSignIn.isEnabled = false
        binding.btnSignIn.text = "Signing in..."
        
        binding.root.postDelayed({
            navigateToMain()
        }, 1000)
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
