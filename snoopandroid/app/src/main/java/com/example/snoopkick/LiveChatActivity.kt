package com.example.snoopkick

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.snoopkick.databinding.ActivityLiveChatBinding

class LiveChatActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLiveChatBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityLiveChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        binding.btnSend.setOnClickListener {
            val message = binding.etMessage.text.toString().trim()
            if (message.isNotEmpty()) {
                Toast.makeText(this, "Message sent! Our team will respond shortly.", Toast.LENGTH_SHORT).show()
                binding.etMessage.text?.clear()
            }
        }
        
        binding.chipOrderStatus.setOnClickListener {
            binding.etMessage.setText("Hi, I'd like to check my order status.")
        }
        
        binding.chipReturns.setOnClickListener {
            binding.etMessage.setText("Hi, I need help with a return.")
        }
        
        binding.chipOther.setOnClickListener {
            binding.etMessage.setText("Hi, I have a question about ")
            binding.etMessage.setSelection(binding.etMessage.text?.length ?: 0)
        }
    }
    
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
