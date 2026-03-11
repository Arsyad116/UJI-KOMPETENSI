package com.example.snoopkick

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.snoopkick.databinding.ActivitySplashBinding

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySplashBinding
    private val splashDuration = 3000L
    
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Make status bar transparent
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        
        startAnimations()
        
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToLogin()
        }, splashDuration)
    }
    
    private fun startAnimations() {
        // Logo animation - fade in and scale up
        val logoFadeIn = AlphaAnimation(0f, 1f).apply {
            duration = 800
            startOffset = 200
        }
        
        val logoScale = ScaleAnimation(
            0.7f, 1f,
            0.7f, 1f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 800
            startOffset = 200
            interpolator = AccelerateDecelerateInterpolator()
        }
        
        val logoAnimSet = AnimationSet(true).apply {
            addAnimation(logoFadeIn)
            addAnimation(logoScale)
            fillAfter = true
        }
        binding.logoContainer.startAnimation(logoAnimSet)
        
        // Brand name animation - fade in with slight delay
        val brandFadeIn = AlphaAnimation(0f, 1f).apply {
            duration = 600
            startOffset = 600
            fillAfter = true
        }
        binding.brandName.startAnimation(brandFadeIn)
        
        // Tagline animation - fade in with more delay
        val taglineFadeIn = AlphaAnimation(0f, 1f).apply {
            duration = 600
            startOffset = 900
            fillAfter = true
        }
        binding.tagline.startAnimation(taglineFadeIn)
        
        // Center content fade in
        val centerFadeIn = AlphaAnimation(0f, 1f).apply {
            duration = 800
            startOffset = 1000
            fillAfter = true
        }
        binding.centerContent.startAnimation(centerFadeIn)
    }
    
    private fun navigateToLogin() {
        // Fade out animation before transition
        val fadeOut = AlphaAnimation(1f, 0f).apply {
            duration = 300
            fillAfter = true
        }
        
        fadeOut.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}
            override fun onAnimationRepeat(animation: Animation?) {}
            override fun onAnimationEnd(animation: Animation?) {
                val intent = Intent(this@SplashActivity, LoginActivity::class.java)
                startActivity(intent)
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                finish()
            }
        })
        
        binding.root.startAnimation(fadeOut)
    }
}
