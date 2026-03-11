package com.example.snoopkick.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.snoopkick.databinding.ItemSearchHistoryBinding

class SearchHistoryAdapter(
    private var history: List<String>,
    private val onItemClick: (String) -> Unit,
    private val onRemoveClick: (String) -> Unit
) : RecyclerView.Adapter<SearchHistoryAdapter.SearchHistoryViewHolder>() {
    
    inner class SearchHistoryViewHolder(
        private val binding: ItemSearchHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(query: String) {
            binding.apply {
                tvQuery.text = query
                root.setOnClickListener { onItemClick(query) }
                btnRemove.setOnClickListener { onRemoveClick(query) }
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchHistoryViewHolder {
        val binding = ItemSearchHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SearchHistoryViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: SearchHistoryViewHolder, position: Int) {
        holder.bind(history[position])
    }
    
    override fun getItemCount() = history.size
    
    fun updateHistory(newHistory: List<String>) {
        history = newHistory
        notifyDataSetChanged()
    }
}
