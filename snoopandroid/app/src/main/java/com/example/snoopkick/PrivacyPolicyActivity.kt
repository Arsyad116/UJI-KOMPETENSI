package com.example.snoopkick

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.snoopkick.databinding.ActivityPrivacyPolicyBinding

class PrivacyPolicyActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityPrivacyPolicyBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityPrivacyPolicyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Make status bar transparent
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        
        setupClickListeners()
        loadPrivacyPolicy()
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
    
    private fun loadPrivacyPolicy() {
        val privacyText = """
            <h3>Privacy Policy</h3>
            <p><b>Last updated:</b> January 1, 2026</p>
            
            <h4>1. Information We Collect</h4>
            <p>We collect information you provide directly to us, including your name, email address, phone number, shipping address, and payment information when you create an account or make a purchase.</p>
            
            <h4>2. How We Use Your Information</h4>
            <p>We use the information we collect to:</p>
            <p>• Process your orders and payments</p>
            <p>• Send you order confirmations and updates</p>
            <p>• Respond to your comments and questions</p>
            <p>• Send promotional communications (with your consent)</p>
            <p>• Improve our services</p>
            
            <h4>3. Information Sharing</h4>
            <p>We do not sell, trade, or rent your personal information to third parties. We may share your information with:</p>
            <p>• Service providers who assist in our operations</p>
            <p>• Payment processors to complete transactions</p>
            <p>• Shipping carriers to deliver your orders</p>
            
            <h4>4. Data Security</h4>
            <p>We implement appropriate security measures to protect your personal information against unauthorized access, alteration, disclosure, or destruction.</p>
            
            <h4>5. Your Rights</h4>
            <p>You have the right to:</p>
            <p>• Access your personal data</p>
            <p>• Correct inaccurate data</p>
            <p>• Request deletion of your data</p>
            <p>• Opt-out of marketing communications</p>
            
            <h4>6. Contact Us</h4>
            <p>If you have questions about this Privacy Policy, please contact us at privacy@snoopkick.com</p>
        """.trimIndent()
        
        binding.tvPrivacyContent.text = android.text.Html.fromHtml(privacyText, android.text.Html.FROM_HTML_MODE_COMPACT)
    }
    
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
