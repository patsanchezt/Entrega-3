package com.example.tiendaderopa.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendaderopa.data.model.Product
import com.example.tiendaderopa.data.repository.CartRepository
import kotlinx.coroutines.launch

class CartViewModel(private val repository: CartRepository) : ViewModel() {
    
    private val _cartItems = MutableLiveData<List<Pair<Product, Int>>>()
    val cartItems: LiveData<List<Pair<Product, Int>>> = _cartItems
    
    private val _totalPrice = MutableLiveData<Double>()
    val totalPrice: LiveData<Double> = _totalPrice
    
    private val _cartSize = MutableLiveData<Int>()
    val cartSize: LiveData<Int> = _cartSize
    
    fun addToCart(productId: Long, quantity: Int = 1) {
        repository.addToCart(productId, quantity)
        refreshCart()
    }
    
    fun removeFromCart(productId: Long) {
        repository.removeFromCart(productId)
        refreshCart()
    }
    
    fun updateQuantity(productId: Long, quantity: Int) {
        repository.updateQuantity(productId, quantity)
        refreshCart()
    }
    
    fun refreshCart() {
        viewModelScope.launch {
            _cartItems.value = repository.getCartItems()
            _totalPrice.value = repository.getTotalPrice()
            _cartSize.value = repository.getCartSize()
        }
    }
    
    suspend fun checkout(userRut: String): Long {
        return repository.checkout(userRut)
    }
    
    fun clearCart() {
        repository.clearCart()
        refreshCart()
    }
}
