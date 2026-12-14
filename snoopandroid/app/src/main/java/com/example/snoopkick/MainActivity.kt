package com.example.snoopkick

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.snoopkick.databinding.ActivityMainBinding
import com.example.snoopkick.fragments.CartFragment
import com.example.snoopkick.fragments.HomeFragment
import com.example.snoopkick.fragments.ProfileFragment
import com.example.snoopkick.fragments.ShopFragment

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    
    private val homeFragment = HomeFragment()
    private val shopFragment = ShopFragment()
    private val cartFragment = CartFragment()
    private val profileFragment = ProfileFragment()
    
    private var activeFragment: Fragment = homeFragment
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Make status bar transparent
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        
        setupFragments()
        setupBottomNavigation()
    }
    
    private fun setupFragments() {
        supportFragmentManager.beginTransaction().apply {
            add(R.id.fragmentContainer, profileFragment, "profile").hide(profileFragment)
            add(R.id.fragmentContainer, cartFragment, "cart").hide(cartFragment)
            add(R.id.fragmentContainer, shopFragment, "shop").hide(shopFragment)
            add(R.id.fragmentContainer, homeFragment, "home")
        }.commit()
    }
    
    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    showFragment(homeFragment)
                    true
                }
                R.id.nav_shop -> {
                    showFragment(shopFragment)
                    true
                }
                R.id.nav_cart -> {
                    showFragment(cartFragment)
                    true
                }
                R.id.nav_profile -> {
                    showFragment(profileFragment)
                    true
                }
                else -> false
            }
        }
    }
    
    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction().apply {
            hide(activeFragment)
            show(fragment)
            setCustomAnimations(
                R.anim.fade_in,
                R.anim.fade_out
            )
        }.commit()
        activeFragment = fragment
        binding.bottomNavigation.visibility =
            if (fragment === cartFragment) View.GONE else View.VISIBLE
    }

    fun navigateToHome() {
        binding.bottomNavigation.selectedItemId = R.id.nav_home
    }
    
    fun navigateToCart() {
        binding.bottomNavigation.selectedItemId = R.id.nav_cart
    }
    
    fun navigateToShop() {
        binding.bottomNavigation.selectedItemId = R.id.nav_shop
    }
}