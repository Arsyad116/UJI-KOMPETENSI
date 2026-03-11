package com.example.snoopkick.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.snoopkick.R
import com.example.snoopkick.databinding.ItemCategoryBinding

class CategoryAdapter(
    private val categories: List<String>,
    private var selectedCategory: String,
    private val onCategoryClick: (String) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {
    
    inner class CategoryViewHolder(private val binding: ItemCategoryBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(category: String) {
            binding.tvCategory.text = category
            
            val isSelected = category == selectedCategory
            
            if (isSelected) {
                binding.root.setBackgroundResource(R.drawable.bg_category_selected)
                binding.tvCategory.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.background_dark)
                )
            } else {
                binding.root.setBackgroundResource(R.drawable.bg_category)
                binding.tvCategory.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.text_secondary)
                )
            }
            
            binding.root.setOnClickListener {
                // Animate click
                binding.root.animate()
                    .scaleX(0.95f)
                    .scaleY(0.95f)
                    .setDuration(100)
                    .withEndAction {
                        binding.root.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start()
                        onCategoryClick(category)
                    }
                    .start()
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CategoryViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(categories[position])
    }
    
    override fun getItemCount(): Int = categories.size
    
    fun updateSelected(category: String) {
        selectedCategory = category
        notifyDataSetChanged()
    }
}
