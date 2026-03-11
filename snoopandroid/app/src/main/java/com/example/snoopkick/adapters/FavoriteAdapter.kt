package com.example.snoopkick.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.snoopkick.R
import com.example.snoopkick.databinding.ItemFavoriteBinding
import com.example.snoopkick.models.Product
import java.text.NumberFormat
import java.util.Locale

class FavoriteAdapter(
    private var favorites: List<Product>,
    private val onItemClick: (Product) -> Unit,
    private val onRemoveClick: (Product) -> Unit
) : RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder>() {

    private val formatter = NumberFormat.getCurrencyInstance(Locale.US)

    inner class FavoriteViewHolder(private val binding: ItemFavoriteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            // Load product image
            Glide.with(binding.root.context)
                .load(product.imageUrl)
                .transform(RoundedCorners(16))
                .placeholder(R.drawable.bg_card_dark)
                .into(binding.ivProduct)

            // Set product info
            binding.tvBrand.text = product.brand.uppercase()
            binding.tvProductName.text = product.name
            binding.tvPrice.text = formatter.format(product.price)
            binding.tvSize.text = product.size

            // Click listeners
            binding.root.setOnClickListener {
                onItemClick(product)
            }

            binding.btnRemove.setOnClickListener {
                onRemoveClick(product)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val binding = ItemFavoriteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FavoriteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
        holder.bind(favorites[position])
    }

    override fun getItemCount(): Int = favorites.size

    fun updateFavorites(newFavorites: List<Product>) {
        favorites = newFavorites
        notifyDataSetChanged()
    }
}
