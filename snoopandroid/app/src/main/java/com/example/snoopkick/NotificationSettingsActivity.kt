package com.example.snoopkick

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.snoopkick.databinding.ActivityNotificationSettingsBinding

class NotificationSettingsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityNotificationSettingsBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityNotificationSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Make status bar transparent
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        
        setupUI()
        setupClickListeners()
    }
    
    private fun setupUI() {
        // Set default states
        binding.switchPushNotifications.isChecked = true
        binding.switchOrderUpdates.isChecked = true
        binding.switchPromotions.isChecked = false
        binding.switchPriceAlerts.isChecked = true
        binding.switchNewArrivals.isChecked = true
        binding.switchEmailNotifications.isChecked = true
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        binding.switchPushNotifications.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(this, "Push notifications ${if (isChecked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
        }
        
        binding.switchOrderUpdates.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(this, "Order updates ${if (isChecked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
        }
        
        binding.switchPromotions.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(this, "Promotions ${if (isChecked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
        }
        
        binding.switchPriceAlerts.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(this, "Price alerts ${if (isChecked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
        }
        
        binding.switchNewArrivals.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(this, "New arrivals ${if (isChecked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
        }
        
        binding.switchEmailNotifications.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(this, "Email notifications ${if (isChecked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
        }
    }
    
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
