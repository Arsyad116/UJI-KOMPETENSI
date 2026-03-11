package com.example.snoopkick

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snoopkick.adapters.NotificationAdapter
import com.example.snoopkick.data.SampleDataExtended
import com.example.snoopkick.databinding.ActivityNotificationsBinding
import com.example.snoopkick.models.Notification

class NotificationsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityNotificationsBinding
    private lateinit var notificationAdapter: NotificationAdapter
    private var notifications = mutableListOf<Notification>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupNotificationsList()
    }
    
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
        
        binding.tvMarkAllRead.setOnClickListener {
            markAllAsRead()
        }
    }
    
    private fun setupNotificationsList() {
        notifications = SampleDataExtended.notifications.toMutableList()
        
        notificationAdapter = NotificationAdapter(notifications) { notification ->
            handleNotificationClick(notification)
        }
        
        binding.rvNotifications.apply {
            layoutManager = LinearLayoutManager(this@NotificationsActivity)
            adapter = notificationAdapter
        }
        
        updateEmptyState()
    }
    
    private fun handleNotificationClick(notification: Notification) {
        // Mark as read
        val index = notifications.indexOfFirst { it.id == notification.id }
        if (index >= 0 && !notification.isRead) {
            notifications[index] = notification.copy(isRead = true)
            notificationAdapter.updateNotifications(notifications)
        }
        
        // Handle action based on type
        Toast.makeText(this, notification.title, Toast.LENGTH_SHORT).show()
    }
    
    private fun markAllAsRead() {
        notifications = notifications.map { it.copy(isRead = true) }.toMutableList()
        notificationAdapter.updateNotifications(notifications)
        Toast.makeText(this, "All notifications marked as read", Toast.LENGTH_SHORT).show()
    }
    
    private fun updateEmptyState() {
        if (notifications.isEmpty()) {
            binding.rvNotifications.visibility = View.GONE
            binding.layoutEmpty.visibility = View.VISIBLE
        } else {
            binding.rvNotifications.visibility = View.VISIBLE
            binding.layoutEmpty.visibility = View.GONE
        }
    }
}
