package com.example.snoopkick

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snoopkick.adapters.FavoriteAdapter
import com.example.snoopkick.data.FavoritesManager
import com.example.snoopkick.databinding.ActivityFavoritesBinding

class FavoritesActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityFavoritesBinding
    private lateinit var favoriteAdapter: FavoriteAdapter
    
    private val favoritesListener = {
        updateFavoritesList()
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupRecyclerView()
        setupEmptyState()
        
        FavoritesManager.addListener(favoritesListener)
    }
    
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }
    
    private fun setupRecyclerView() {
        favoriteAdapter = FavoriteAdapter(
            favorites = FavoritesManager.getFavorites(),
            onItemClick = { product ->
                val intent = Intent(this, ProductDetailActivity::class.java).apply {
                    putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, product.id)
                }
                startActivity(intent)
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            },
            onRemoveClick = { product ->
                FavoritesManager.removeFromFavorites(product.id)
            }
        )
        
        binding.rvFavorites.apply {
            layoutManager = LinearLayoutManager(this@FavoritesActivity)
            adapter = favoriteAdapter
        }
    }
    
    private fun setupEmptyState() {
        binding.btnExplore.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }
    
    private fun updateFavoritesList() {
        val favorites = FavoritesManager.getFavorites()
        favoriteAdapter.updateFavorites(favorites)
        
        if (favorites.isEmpty()) {
            binding.rvFavorites.visibility = View.GONE
            binding.layoutEmpty.visibility = View.VISIBLE
        } else {
            binding.rvFavorites.visibility = View.VISIBLE
            binding.layoutEmpty.visibility = View.GONE
        }
    }
    
    override fun onResume() {
        super.onResume()
        updateFavoritesList()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        FavoritesManager.removeListener(favoritesListener)
    }
}
