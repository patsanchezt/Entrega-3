package com.example.tiendaderopa.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.tiendaderopa.data.model.Product
import com.example.tiendaderopa.data.repository.ProductRepository
import kotlinx.coroutines.launch

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {
    
    val allProducts: LiveData<List<Product>> = repository.getAllProducts().asLiveData()
    
    suspend fun getProductById(id: Long): Product? = repository.getProductById(id)
    
    fun getProductsByCategory(category: String): LiveData<List<Product>> = 
        repository.getProductsByCategory(category).asLiveData()
    
    fun insertProduct(product: Product) = viewModelScope.launch {
        repository.insertProduct(product)
    }
    
    fun updateProduct(product: Product) = viewModelScope.launch {
        repository.updateProduct(product)
    }
    
    fun deleteProduct(product: Product) = viewModelScope.launch {
        repository.deleteProduct(product)
    }
}
