package com.example.snoopkick.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.snoopkick.R
import com.example.snoopkick.databinding.ItemPaymentMethodBinding
import com.example.snoopkick.models.PaymentMethod

class PaymentMethodAdapter(
    private var paymentMethods: List<PaymentMethod>,
    private var selectedId: Int = -1,
    private val onItemClick: (PaymentMethod) -> Unit
) : RecyclerView.Adapter<PaymentMethodAdapter.PaymentMethodViewHolder>() {
    
    inner class PaymentMethodViewHolder(
        private val binding: ItemPaymentMethodBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(paymentMethod: PaymentMethod, isSelected: Boolean) {
            binding.apply {
                tvName.text = paymentMethod.name
                ivIcon.setImageResource(paymentMethod.icon)
                
                if (paymentMethod.isDefault) {
                    tvDefault.visibility = android.view.View.VISIBLE
                } else {
                    tvDefault.visibility = android.view.View.GONE
                }
                
                // Show selected state
                if (isSelected) {
                    cardPayment.strokeColor = ContextCompat.getColor(itemView.context, R.color.primary)
                    cardPayment.strokeWidth = 4
                    ivCheck.visibility = android.view.View.VISIBLE
                } else {
                    cardPayment.strokeColor = ContextCompat.getColor(itemView.context, R.color.divider)
                    cardPayment.strokeWidth = 2
                    ivCheck.visibility = android.view.View.GONE
                }
                
                // Disabled state
                if (!paymentMethod.isAvailable) {
                    root.alpha = 0.5f
                    root.isClickable = false
                } else {
                    root.alpha = 1f
                    root.isClickable = true
                    root.setOnClickListener { 
                        selectItem(paymentMethod.id)
                        onItemClick(paymentMethod) 
                    }
                }
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentMethodViewHolder {
        val binding = ItemPaymentMethodBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PaymentMethodViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: PaymentMethodViewHolder, position: Int) {
        val method = paymentMethods[position]
        holder.bind(method, method.id == selectedId)
    }
    
    override fun getItemCount() = paymentMethods.size
    
    fun selectItem(id: Int) {
        val oldSelected = selectedId
        selectedId = id
        
        // Notify changes for old and new selection
        val oldPosition = paymentMethods.indexOfFirst { it.id == oldSelected }
        val newPosition = paymentMethods.indexOfFirst { it.id == id }
        
        if (oldPosition >= 0) notifyItemChanged(oldPosition)
        if (newPosition >= 0) notifyItemChanged(newPosition)
    }
    
    fun getSelectedMethod(): PaymentMethod? {
        return paymentMethods.find { it.id == selectedId }
    }
}
