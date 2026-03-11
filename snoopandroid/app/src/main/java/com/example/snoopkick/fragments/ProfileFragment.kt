package com.example.snoopkick.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.snoopkick.EditProfileActivity
import com.example.snoopkick.FavoritesActivity
import com.example.snoopkick.HelpCenterActivity
import com.example.snoopkick.LoginActivity
import com.example.snoopkick.NotificationSettingsActivity
import com.example.snoopkick.NotificationsActivity
import com.example.snoopkick.OrderHistoryActivity
import com.example.snoopkick.PrivacyPolicyActivity
import com.example.snoopkick.R
import com.example.snoopkick.ShippingAddressActivity
import com.example.snoopkick.databinding.FragmentProfileBinding
import com.example.snoopkick.utils.SessionManager

class ProfileFragment : Fragment() {
    
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sessionManager = SessionManager.getInstance(requireContext())
        
        setupUI()
        setupClickListeners()
        setupAnimations()
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh user data when returning to this fragment
        setupUI()
    }
    
    private fun setupUI() {
        // Get user info from session
        val user = sessionManager.getUser()
        if (user != null) {
            binding.tvName.text = user.name
            binding.tvEmail.text = user.email
        } else {
            // Default guest user
            binding.tvName.text = "Guest User"
            binding.tvEmail.text = "Sign in to see your profile"
        }
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            // Do nothing or navigate back
        }
        
        binding.btnNotifications.setOnClickListener {
            navigateToNotifications()
        }
        
        binding.btnFavorites.setOnClickListener {
            navigateToFavorites()
        }

        // Account Settings
        binding.itemEditProfile.setOnClickListener {
            navigateToEditProfile()
        }
        
        binding.itemShippingAddress.setOnClickListener {
            navigateToShippingAddress()
        }
        
        binding.itemNotificationSettings.setOnClickListener {
            navigateToNotificationSettings()
        }
        
        binding.itemOrderHistory.setOnClickListener {
            navigateToOrderHistory()
        }
        
        // Support & More
        binding.itemHelpCenter.setOnClickListener {
            navigateToHelpCenter()
        }
        
        binding.itemPrivacyPolicy.setOnClickListener {
            navigateToPrivacyPolicy()
        }
        
        binding.btnLogout.setOnClickListener {
            signOut()
        }
    }
    
    private fun setupAnimations() {
        val fadeIn = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in)
        binding.root.startAnimation(fadeIn)
    }
    
    private fun navigateToEditProfile() {
        val intent = Intent(requireContext(), EditProfileActivity::class.java)
        startActivity(intent)
        activity?.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
    
    private fun navigateToFavorites() {
        val intent = Intent(requireContext(), FavoritesActivity::class.java)
        startActivity(intent)
        activity?.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
    
    private fun navigateToNotifications() {
        val intent = Intent(requireContext(), NotificationsActivity::class.java)
        startActivity(intent)
        activity?.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
    
    private fun navigateToShippingAddress() {
        val intent = Intent(requireContext(), ShippingAddressActivity::class.java)
        startActivity(intent)
        activity?.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
    
    private fun navigateToNotificationSettings() {
        val intent = Intent(requireContext(), NotificationSettingsActivity::class.java)
        startActivity(intent)
        activity?.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
    
    private fun navigateToOrderHistory() {
        val intent = Intent(requireContext(), OrderHistoryActivity::class.java)
        startActivity(intent)
        activity?.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
    
    private fun navigateToHelpCenter() {
        val intent = Intent(requireContext(), HelpCenterActivity::class.java)
        startActivity(intent)
        activity?.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
    
    private fun navigateToPrivacyPolicy() {
        val intent = Intent(requireContext(), PrivacyPolicyActivity::class.java)
        startActivity(intent)
        activity?.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }
    
    private fun signOut() {
        Toast.makeText(requireContext(), "Signing out...", Toast.LENGTH_SHORT).show()
        
        // Clear session
        sessionManager.logout()
        
        // Navigate to login
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        activity?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
