package com.example.snoopkick.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.snoopkick.R
import com.example.snoopkick.databinding.ItemReviewBinding
import com.example.snoopkick.models.Review

class ReviewAdapter(
    private var reviews: List<Review>,
    private val onHelpfulClick: (Review) -> Unit
) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    inner class ReviewViewHolder(private val binding: ItemReviewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(review: Review) {
            // Set user info
            binding.tvUserName.text = review.userName
            binding.tvDate.text = review.date
            binding.ratingBar.rating = review.rating
            binding.tvComment.text = review.comment

            // Load avatar
            if (!review.userAvatar.isNullOrEmpty()) {
                Glide.with(binding.root.context)
                    .load(review.userAvatar)
                    .placeholder(R.drawable.bg_seller_avatar)
                    .into(binding.ivAvatar)
            } else {
                binding.ivAvatar.setImageResource(R.drawable.bg_seller_avatar)
            }

            // Verified purchase badge
            if (review.isVerifiedPurchase) {
                binding.tvVerifiedPurchase.visibility = View.VISIBLE
                binding.ivVerified.visibility = View.VISIBLE
            } else {
                binding.tvVerifiedPurchase.visibility = View.GONE
                binding.ivVerified.visibility = View.GONE
            }

            // Helpful button
            val helpfulText = if (review.helpfulCount > 0) {
                "Helpful (${review.helpfulCount})"
            } else {
                "Helpful"
            }
            binding.btnHelpful.text = helpfulText
            binding.btnHelpful.setOnClickListener {
                onHelpfulClick(review)
            }

            // Review images
            if (review.images.isNotEmpty()) {
                binding.scrollImages.visibility = View.VISIBLE
                binding.layoutImages.removeAllViews()

                review.images.forEach { imageUrl ->
                    val imageCard = CardView(binding.root.context).apply {
                        layoutParams = ViewGroup.MarginLayoutParams(
                            dpToPx(80),
                            dpToPx(80)
                        ).apply {
                            marginEnd = dpToPx(8)
                        }
                        radius = dpToPx(8).toFloat()
                        cardElevation = 0f
                    }

                    val imageView = ImageView(binding.root.context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        scaleType = ImageView.ScaleType.CENTER_CROP
                    }

                    Glide.with(binding.root.context)
                        .load(imageUrl)
                        .transform(RoundedCorners(8))
                        .placeholder(R.drawable.bg_card_dark)
                        .into(imageView)

                    imageCard.addView(imageView)
                    binding.layoutImages.addView(imageCard)
                }
            } else {
                binding.scrollImages.visibility = View.GONE
            }
        }

        private fun dpToPx(dp: Int): Int {
            val density = binding.root.context.resources.displayMetrics.density
            return (dp * density).toInt()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val binding = ItemReviewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        holder.bind(reviews[position])
    }

    override fun getItemCount(): Int = reviews.size

    fun updateReviews(newReviews: List<Review>) {
        reviews = newReviews
        notifyDataSetChanged()
    }
}
