package com.example.snoopkick

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snoopkick.adapters.ReviewAdapter
import com.example.snoopkick.data.SampleDataExtended
import com.example.snoopkick.databinding.ActivityReviewsBinding

class ReviewsActivity : AppCompatActivity() {
    
    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
    }
    
    private lateinit var binding: ActivityReviewsBinding
    private lateinit var reviewAdapter: ReviewAdapter
    private var productId: Int = 0
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReviewsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        productId = intent.getIntExtra(EXTRA_PRODUCT_ID, 0)
        
        setupToolbar()
        setupRatingSummary()
        setupReviewsList()
        setupFilterChips()
        setupFab()
    }
    
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
    }
    
    private fun setupRatingSummary() {
        val avgRating = SampleDataExtended.getAverageRating(productId)
        val reviewCount = SampleDataExtended.getReviewCount(productId)
        
        // If no reviews for this product, show all reviews
        val displayRating = if (avgRating > 0) avgRating else 4.8f
        val displayCount = if (reviewCount > 0) reviewCount else SampleDataExtended.reviews.size
        
        binding.tvAverageRating.text = String.format("%.1f", displayRating)
        binding.ratingBarAverage.rating = displayRating
        binding.tvReviewCount.text = "Based on $displayCount reviews"
        
        // Set rating bars (mock data)
        setupRatingBar(binding.rating5.root, "5", 80)
        setupRatingBar(binding.rating4.root, "4", 45)
        setupRatingBar(binding.rating3.root, "3", 20)
        setupRatingBar(binding.rating2.root, "2", 8)
        setupRatingBar(binding.rating1.root, "1", 3)
    }
    
    private fun setupRatingBar(view: android.view.View, stars: String, progress: Int) {
        view.findViewById<android.widget.TextView>(R.id.tvStars).text = stars
        view.findViewById<android.widget.ProgressBar>(R.id.progressBar).progress = progress
        view.findViewById<android.widget.TextView>(R.id.tvCount).text = progress.toString()
    }
    
    private fun setupReviewsList() {
        val reviews = if (productId > 0) {
            SampleDataExtended.getReviewsForProduct(productId).ifEmpty { 
                SampleDataExtended.reviews 
            }
        } else {
            SampleDataExtended.reviews
        }
        
        reviewAdapter = ReviewAdapter(reviews) { review ->
            Toast.makeText(this, "Marked as helpful", Toast.LENGTH_SHORT).show()
        }
        
        binding.rvReviews.apply {
            layoutManager = LinearLayoutManager(this@ReviewsActivity)
            adapter = reviewAdapter
        }
    }
    
    private fun setupFilterChips() {
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            // Filter logic based on selected chip
            val filteredReviews = when {
                checkedIds.contains(R.id.chip5Star) -> {
                    SampleDataExtended.reviews.filter { it.rating >= 5.0f }
                }
                checkedIds.contains(R.id.chip4Star) -> {
                    SampleDataExtended.reviews.filter { it.rating >= 4.0f && it.rating < 5.0f }
                }
                checkedIds.contains(R.id.chipWithPhotos) -> {
                    SampleDataExtended.reviews.filter { it.images.isNotEmpty() }
                }
                else -> SampleDataExtended.reviews
            }
            reviewAdapter.updateReviews(filteredReviews)
        }
    }
    
    private fun setupFab() {
        binding.fabWriteReview.setOnClickListener {
            Toast.makeText(this, "Write Review - Coming soon!", Toast.LENGTH_SHORT).show()
        }
    }
}
