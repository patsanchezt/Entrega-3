package com.example.tiendaderopa

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupActionBarWithNavController
import com.example.tiendaderopa.databinding.ActivityMainBinding
import com.example.tiendaderopa.utils.SessionManager
import com.example.tiendaderopa.viewmodel.CartViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager
    private var cartBadge: TextView? = null
    private var isUserLoggedIn: Boolean = false
    private var isUserManager: Boolean = false
    private val cartViewModel: CartViewModel by lazy {
        val factory = ViewModelFactory(applicationContext)
        factory.create(CartViewModel::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager(applicationContext)

        // Get NavHostFragment and NavController
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        
        // Setup action bar with nav controller
        setupActionBarWithNavController(navController)
        
        // Observe cart size to update badge
        cartViewModel.cartSize.observe(this) { size ->
            updateCartBadge(size)
        }
        
        // Refresh cart to get initial count
        cartViewModel.refreshCart()
        
        // Observe login state
        lifecycleScope.launch {
            sessionManager.userRut.collect { rut ->
                isUserLoggedIn = !rut.isNullOrEmpty()
                if (isUserLoggedIn && !rut.isNullOrEmpty()) {
                    // Check if user is a manager
                    val userDao = ServiceLocator.getUserDao(applicationContext)
                    val user = userDao.getUserByRut(rut)
                    isUserManager = user?.isManager == true
                } else {
                    isUserManager = false
                }
                invalidateOptionsMenu()
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Update login state and invalidate menu
        lifecycleScope.launch {
            val userRut = sessionManager.userRut.first()
            isUserLoggedIn = !userRut.isNullOrEmpty()
            if (isUserLoggedIn && !userRut.isNullOrEmpty()) {
                // Check if user is a manager
                val userDao = ServiceLocator.getUserDao(applicationContext)
                val user = userDao.getUserByRut(userRut)
                isUserManager = user?.isManager == true
            } else {
                isUserManager = false
            }
            invalidateOptionsMenu()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        
        // Get the cart badge view
        val cartItem = menu?.findItem(R.id.action_cart)
        val actionView = cartItem?.actionView
        cartBadge = actionView?.findViewById(R.id.cart_badge)
        
        // Set click listener for cart icon
        actionView?.setOnClickListener {
            onOptionsItemSelected(cartItem)
        }
        
        return true
    }
    
    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        // This is called every time the menu is displayed
        // Use cached login state instead of async call
        
        if (isUserManager) {
            // Manager: Show only Home, Add Product, Logout
            menu?.findItem(R.id.action_home)?.isVisible = true
            menu?.findItem(R.id.action_add_product)?.isVisible = true
            menu?.findItem(R.id.action_logout)?.isVisible = true
            menu?.findItem(R.id.action_order_history)?.isVisible = false
            menu?.findItem(R.id.action_cart)?.isVisible = false
        } else if (isUserLoggedIn) {
            // Regular logged in user: Show all except Add Product
            menu?.findItem(R.id.action_home)?.isVisible = true
            menu?.findItem(R.id.action_add_product)?.isVisible = false
            menu?.findItem(R.id.action_logout)?.isVisible = true
            menu?.findItem(R.id.action_order_history)?.isVisible = true
            menu?.findItem(R.id.action_cart)?.isVisible = true
        } else {
            // Not logged in: Show only Home and Cart
            menu?.findItem(R.id.action_home)?.isVisible = true
            menu?.findItem(R.id.action_add_product)?.isVisible = false
            menu?.findItem(R.id.action_logout)?.isVisible = false
            menu?.findItem(R.id.action_order_history)?.isVisible = false
            menu?.findItem(R.id.action_cart)?.isVisible = true
        }
        
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_home -> {
                val navHostFragment = supportFragmentManager
                    .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
                val navController = navHostFragment.navController
                
                // Navigate to home
                try {
                    navController.navigate(R.id.action_global_homeFragment)
                } catch (e: Exception) {
                    // Fallback to direct navigation
                    try {
                        navController.navigate(R.id.homeFragment)
                    } catch (ex: Exception) {
                        // Already on home or unable to navigate
                    }
                }
                true
            }
            R.id.action_order_history -> {
                val navHostFragment = supportFragmentManager
                    .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
                val navController = navHostFragment.navController
                
                // Navigate to order history
                try {
                    navController.navigate(R.id.action_global_orderHistoryFragment)
                } catch (e: Exception) {
                    // Fallback to direct navigation
                    try {
                        navController.navigate(R.id.orderHistoryFragment)
                    } catch (ex: Exception) {
                        // Unable to navigate
                    }
                }
                true
            }
            R.id.action_cart -> {
                val navHostFragment = supportFragmentManager
                    .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
                val navController = navHostFragment.navController
                
                // Navigate to cart using global action
                try {
                    navController.navigate(R.id.action_global_cartFragment)
                } catch (e: Exception) {
                    // Fallback to direct navigation
                    try {
                        navController.navigate(R.id.cartFragment)
                    } catch (ex: Exception) {
                        // Already on cart or unable to navigate
                    }
                }
                true
            }
            R.id.action_logout -> {
                showLogoutDialog()
                true
            }
            R.id.action_add_product -> {
                val navHostFragment = supportFragmentManager
                    .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
                val navController = navHostFragment.navController
                
                // Navigate to manager fragment with argument to show form
                try {
                    val bundle = Bundle().apply {
                        putBoolean("showForm", true)
                    }
                    navController.navigate(R.id.managerFragment, bundle)
                } catch (e: Exception) {
                    // If already on ManagerFragment, use a different approach
                    // Find the current fragment and trigger form display
                    val currentFragment = navHostFragment.childFragmentManager.fragments.firstOrNull()
                    if (currentFragment is com.example.tiendaderopa.ui.manager.ManagerFragment) {
                        currentFragment.showFormFromActionBar()
                    }
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Cerrar Sesión")
            .setMessage("¿Estás seguro que deseas cerrar sesión?")
            .setPositiveButton("Sí") { _, _ ->
                logout()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun logout() {
        lifecycleScope.launch {
            sessionManager.clearUserRut()
            cartViewModel.clearCart()
            
            // Navigate to home using global action
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            val navController = navHostFragment.navController
            navController.navigate(R.id.action_global_homeFragment)
            
            // Invalidate options menu to hide logout button
            invalidateOptionsMenu()
        }
    }

    private fun updateCartBadge(count: Int) {
        cartBadge?.let {
            if (count > 0) {
                it.visibility = View.VISIBLE
                it.text = if (count > 99) "99+" else count.toString()
            } else {
                it.visibility = View.GONE
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
