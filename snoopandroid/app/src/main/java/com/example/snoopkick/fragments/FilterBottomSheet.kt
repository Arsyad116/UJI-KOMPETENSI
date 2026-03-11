package com.example.snoopkick.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.snoopkick.R
import com.example.snoopkick.databinding.BottomSheetFilterBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class FilterBottomSheet : BottomSheetDialogFragment() {
    
    private var _binding: BottomSheetFilterBinding? = null
    private val binding get() = _binding!!
    
    private var onApplyFilter: ((FilterOptions) -> Unit)? = null
    
    data class FilterOptions(
        val minPrice: Double?,
        val maxPrice: Double?,
        val sizeRange: String?,
        val condition: String?,
        val sortBy: String
    )
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetFilterBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupButtons()
    }
    
    private fun setupButtons() {
        binding.btnReset.setOnClickListener {
            resetFilters()
        }
        
        binding.btnApply.setOnClickListener {
            applyFilters()
        }
    }
    
    private fun resetFilters() {
        binding.etMinPrice.text?.clear()
        binding.etMaxPrice.text?.clear()
        binding.chipSizeAll.isChecked = true
        binding.chipConditionAll.isChecked = true
        binding.chipSortRelevance.isChecked = true
    }
    
    private fun applyFilters() {
        val minPrice = binding.etMinPrice.text?.toString()?.toDoubleOrNull()
        val maxPrice = binding.etMaxPrice.text?.toString()?.toDoubleOrNull()
        
        val sizeRange = when {
            binding.chipGroupSize.checkedChipId == R.id.chipSizeAll -> null
            else -> {
                val chip = binding.chipGroupSize.findViewById<com.google.android.material.chip.Chip>(
                    binding.chipGroupSize.checkedChipId
                )
                chip?.text?.toString()
            }
        }
        
        val condition = when {
            binding.chipGroupCondition.checkedChipId == R.id.chipConditionAll -> null
            else -> {
                val chip = binding.chipGroupCondition.findViewById<com.google.android.material.chip.Chip>(
                    binding.chipGroupCondition.checkedChipId
                )
                chip?.text?.toString()
            }
        }
        
        val sortBy = binding.chipGroupSort.findViewById<com.google.android.material.chip.Chip>(
            binding.chipGroupSort.checkedChipId
        )?.text?.toString() ?: "Relevance"
        
        val filterOptions = FilterOptions(
            minPrice = minPrice,
            maxPrice = maxPrice,
            sizeRange = sizeRange,
            condition = condition,
            sortBy = sortBy
        )
        
        onApplyFilter?.invoke(filterOptions)
        dismiss()
    }
    
    fun setOnApplyFilterListener(listener: (FilterOptions) -> Unit) {
        onApplyFilter = listener
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    
    companion object {
        const val TAG = "FilterBottomSheet"
        
        fun newInstance(): FilterBottomSheet {
            return FilterBottomSheet()
        }
    }
}
