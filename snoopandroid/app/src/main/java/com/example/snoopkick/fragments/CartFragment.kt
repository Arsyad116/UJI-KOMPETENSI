package com.example.snoopkick.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snoopkick.CheckoutActivity
import com.example.snoopkick.MainActivity
import com.example.snoopkick.R
import com.example.snoopkick.adapters.CartAdapter
import com.example.snoopkick.data.CartManager
import com.example.snoopkick.databinding.FragmentCartBinding
import com.example.snoopkick.utils.FormatUtils

class CartFragment : Fragment() {
    
    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var cartAdapter: CartAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupCartList()
        setupClickListeners()
        setupAnimations()
        updateUI()
    }
    
    override fun onResume() {
        super.onResume()
        updateUI()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && _binding != null && ::cartAdapter.isInitialized) {
            updateUI()
        }
    }
    
    private fun setupCartList() {
        cartAdapter = CartAdapter(
            cartItems = CartManager.getCartItems().toMutableList(),
            onQuantityChanged = { productId, quantity ->
                CartManager.updateQuantity(productId, quantity)
                updateUI()
            },
            onRemoveItem = { productId ->
                CartManager.removeFromCart(productId)
                updateUI()
            }
        )
        
        binding.rvCartItems.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = cartAdapter
            layoutAnimation = AnimationUtils.loadLayoutAnimation(
                requireContext(),
                R.anim.layout_animation
            )
        }
    }
    
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            val mainActivity = activity as? MainActivity
            if (mainActivity != null) {
                mainActivity.navigateToHome()
            } else {
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }

        binding.btnApplyPromo.setOnClickListener {
            val promoCode = binding.etPromoCode.text.toString().trim()
            if (promoCode.isNotEmpty()) {
                Toast.makeText(requireContext(), "Promo code applied!", Toast.LENGTH_SHORT).show()
                binding.etPromoCode.text?.clear()
            } else {
                Toast.makeText(requireContext(), "Please enter a promo code", Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.btnCheckout.setOnClickListener {
            if (CartManager.getCartItems().isEmpty()) {
                Toast.makeText(requireContext(), "Your cart is empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val intent = Intent(requireContext(), CheckoutActivity::class.java)
            startActivity(intent)
            activity?.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }
    
    private fun setupAnimations() {
        // RecyclerView animation
        binding.rvCartItems.layoutAnimation = AnimationUtils.loadLayoutAnimation(
            requireContext(),
            R.anim.layout_animation
        )
        binding.rvCartItems.scheduleLayoutAnimation()
    }
    
    private fun updateUI() {
        val cartItems = CartManager.getCartItems()
        cartAdapter.updateItems(cartItems)
        binding.tvCartCount.text = CartManager.getItemCount().toString()
        binding.rvCartItems.visibility = if (cartItems.isEmpty()) View.GONE else View.VISIBLE
        binding.tvEmptyCart.visibility = if (cartItems.isEmpty()) View.VISIBLE else View.GONE
        
        val subtotal = CartManager.getSubtotal()
        val total = CartManager.getTotal()
        binding.tvSubtotal.text = FormatUtils.formatRupiah(subtotal)
        binding.tvShipping.text = FormatUtils.formatRupiah(CartManager.getShippingCost().toDouble())
        binding.tvTotal.text = FormatUtils.formatRupiah(total)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
