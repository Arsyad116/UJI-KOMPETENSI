package com.example.snoopkick.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.snoopkick.R
import com.example.snoopkick.databinding.ItemTrackingStepBinding
import com.example.snoopkick.models.TrackingStep

class TrackingStepAdapter(
    private var steps: List<TrackingStep>
) : RecyclerView.Adapter<TrackingStepAdapter.TrackingStepViewHolder>() {
    
    inner class TrackingStepViewHolder(
        private val binding: ItemTrackingStepBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(step: TrackingStep, isLast: Boolean) {
            binding.apply {
                tvTitle.text = step.title
                tvDescription.text = step.description
                
                if (step.timestamp != null) {
                    tvTimestamp.text = step.timestamp
                    tvTimestamp.visibility = android.view.View.VISIBLE
                } else {
                    tvTimestamp.visibility = android.view.View.GONE
                }
                
                // Set step indicator based on status
                when {
                    step.isCompleted -> {
                        ivStepIndicator.setImageResource(R.drawable.ic_check_circle)
                        ivStepIndicator.setColorFilter(
                            ContextCompat.getColor(itemView.context, R.color.success)
                        )
                        tvTitle.setTextColor(
                            ContextCompat.getColor(itemView.context, R.color.text_primary)
                        )
                        tvDescription.setTextColor(
                            ContextCompat.getColor(itemView.context, R.color.text_secondary)
                        )
                        lineConnector.setBackgroundColor(
                            ContextCompat.getColor(itemView.context, R.color.success)
                        )
                    }
                    step.isCurrent -> {
                        ivStepIndicator.setImageResource(R.drawable.ic_radio_button_checked)
                        ivStepIndicator.setColorFilter(
                            ContextCompat.getColor(itemView.context, R.color.primary)
                        )
                        tvTitle.setTextColor(
                            ContextCompat.getColor(itemView.context, R.color.primary)
                        )
                        tvDescription.setTextColor(
                            ContextCompat.getColor(itemView.context, R.color.text_secondary)
                        )
                        lineConnector.setBackgroundColor(
                            ContextCompat.getColor(itemView.context, R.color.divider)
                        )
                    }
                    else -> {
                        ivStepIndicator.setImageResource(R.drawable.ic_radio_button_unchecked)
                        ivStepIndicator.setColorFilter(
                            ContextCompat.getColor(itemView.context, R.color.divider)
                        )
                        tvTitle.setTextColor(
                            ContextCompat.getColor(itemView.context, R.color.text_disabled)
                        )
                        tvDescription.setTextColor(
                            ContextCompat.getColor(itemView.context, R.color.text_disabled)
                        )
                        lineConnector.setBackgroundColor(
                            ContextCompat.getColor(itemView.context, R.color.divider)
                        )
                    }
                }
                
                // Hide connector line for last item
                lineConnector.visibility = if (isLast) android.view.View.INVISIBLE else android.view.View.VISIBLE
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackingStepViewHolder {
        val binding = ItemTrackingStepBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TrackingStepViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: TrackingStepViewHolder, position: Int) {
        holder.bind(steps[position], position == steps.lastIndex)
    }
    
    override fun getItemCount() = steps.size
    
    fun updateSteps(newSteps: List<TrackingStep>) {
        steps = newSteps
        notifyDataSetChanged()
    }
}
