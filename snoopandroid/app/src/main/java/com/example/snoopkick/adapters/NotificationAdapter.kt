package com.example.snoopkick.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.snoopkick.R
import com.example.snoopkick.databinding.ItemNotificationBinding
import com.example.snoopkick.models.Notification
import com.example.snoopkick.models.NotificationType

class NotificationAdapter(
    private var notifications: List<Notification>,
    private val onItemClick: (Notification) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {
    
    inner class NotificationViewHolder(
        private val binding: ItemNotificationBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(notification: Notification) {
            binding.apply {
                tvTitle.text = notification.title
                tvMessage.text = notification.message
                tvTimestamp.text = notification.timestamp
                
                // Set icon based on notification type
                val (iconRes, iconBgColor) = when (notification.type) {
                    NotificationType.ORDER_UPDATE -> Pair(R.drawable.ic_shipping, R.color.primary)
                    NotificationType.PROMOTION -> Pair(R.drawable.ic_discount, R.color.accent)
                    NotificationType.PRICE_DROP -> Pair(R.drawable.ic_price_drop, R.color.success)
                    NotificationType.NEW_ARRIVAL -> Pair(R.drawable.ic_new_arrival, R.color.gold_primary)
                    NotificationType.SYSTEM -> Pair(R.drawable.ic_notification, R.color.secondary)
                }
                
                ivIcon.setImageResource(iconRes)
                cardIcon.setCardBackgroundColor(
                    ContextCompat.getColor(itemView.context, iconBgColor)
                )
                
                // Show unread indicator
                if (!notification.isRead) {
                    viewUnread.visibility = android.view.View.VISIBLE
                    root.setBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.surface_variant)
                    )
                } else {
                    viewUnread.visibility = android.view.View.GONE
                    root.setBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.surface)
                    )
                }
                
                root.setOnClickListener { onItemClick(notification) }
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = ItemNotificationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NotificationViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(notifications[position])
    }
    
    override fun getItemCount() = notifications.size
    
    fun updateNotifications(newNotifications: List<Notification>) {
        notifications = newNotifications
        notifyDataSetChanged()
    }
    
    fun getUnreadCount(): Int {
        return notifications.count { !it.isRead }
    }
}
