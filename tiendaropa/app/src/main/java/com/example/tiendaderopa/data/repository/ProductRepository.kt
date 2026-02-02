package com.example.tiendaderopa.data.repository

import android.util.Log
import com.example.tiendaderopa.api.repository.ApiRepository
import com.example.tiendaderopa.data.local.dao.ProductDao
import com.example.tiendaderopa.data.model.Product
import kotlinx.coroutines.flow.Flow

class ProductRepository(
    private val productDao: ProductDao,
    private val apiRepository: ApiRepository? = null
) {
    
    private val TAG = "ProductRepository"
    
    fun getAllProducts(): Flow<List<Product>> = productDao.getAllProducts()
    
    suspend fun getProductById(id: Long): Product? = productDao.getProductById(id)
    
    fun getProductsByCategory(category: String): Flow<List<Product>> = 
        productDao.getProductsByCategory(category)
    
    suspend fun insertProduct(product: Product): Long {
        // Try API first if available
        apiRepository?.let { api ->
            try {
                Log.d(TAG, "Attempting to create product in API: ${product.name}")
                val response = api.createProduct(product)
                if (response.isSuccessful && response.body() != null) {
                    val createdProduct = response.body()!!
                    Log.d(TAG, "✅ Product created in API with ID: ${createdProduct.id}")
                    // Save to local database with the server-generated ID
                    return productDao.insert(createdProduct)
                } else {
                    Log.e(TAG, "❌ API error: ${response.code()} - ${response.message()}")
                    throw Exception("Error del servidor: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Failed to create product in API: ${e.message}")
                throw e
            }
        }
        
        // Fallback to local only if no API
        Log.d(TAG, "No API available, saving to local DB only")
        return productDao.insert(product)
    }
    
    suspend fun updateProduct(product: Product) {
        // Try API first if available
        apiRepository?.let { api ->
            try {
                Log.d(TAG, "Attempting to update product in API: ID ${product.id}")
                val response = api.updateProduct(product.id, product)
                if (response.isSuccessful) {
                    Log.d(TAG, "✅ Product updated in API")
                    // Update local database
                    productDao.update(product)
                } else {
                    Log.e(TAG, "❌ API error: ${response.code()}")
                    throw Exception("Error del servidor: ${response.code()}")
                }
                return
            } catch (e: Exception) {
                Log.e(TAG, "❌ Failed to update product in API: ${e.message}")
                throw e
            }
        }
        
        // Fallback to local only
        productDao.update(product)
    }
    
    suspend fun deleteProduct(product: Product) {
        // Try API first if available
        apiRepository?.let { api ->
            try {
                Log.d(TAG, "Attempting to delete product from API: ID ${product.id}")
                val response = api.deleteProduct(product.id)
                if (response.isSuccessful) {
                    Log.d(TAG, "✅ Product deleted from API")
                    // Delete from local database
                    productDao.delete(product)
                } else {
                    Log.e(TAG, "❌ API error: ${response.code()}")
                    throw Exception("Error del servidor: ${response.code()}")
                }
                return
            } catch (e: Exception) {
                Log.e(TAG, "❌ Failed to delete product from API: ${e.message}")
                throw e
            }
        }
        
        // Fallback to local only
        productDao.delete(product)
    }
    
    suspend fun updateStock(productId: Long, newStock: Int) = 
        productDao.updateStock(productId, newStock)
    
    /**
     * Sincroniza productos desde la API al caché local de manera inteligente
     * - Los productos nuevos se agregan
     * - Los existentes se actualizan
     * - Los que ya no existen en la API se eliminan del caché local
     * @return true si la sincronización fue exitosa, false si falló
     */
    suspend fun syncProductsFromApi(): Boolean {
        apiRepository?.let { api ->
            try {
                Log.d(TAG, "Syncing products from API...")
                val response = api.getAllProducts()
                if (response.isSuccessful && response.body() != null) {
                    val apiProducts = response.body()!!
                    val localProducts = productDao.getAllProductsList()
                    
                    Log.d(TAG, "✅ Received ${apiProducts.size} products from API, ${localProducts.size} in local DB")
                    
                    // Crear mapas para búsqueda eficiente
                    val apiProductsMap = apiProducts.associateBy { it.id }
                    val localProductsMap = localProducts.associateBy { it.id }
                    
                    var newCount = 0
                    var updatedCount = 0
                    var deletedCount = 0
                    
                    // 1. Agregar productos nuevos y actualizar existentes
                    apiProducts.forEach { apiProduct ->
                        if (localProductsMap.containsKey(apiProduct.id)) {
                            // Producto existe localmente - actualizar
                            val localProduct = localProductsMap[apiProduct.id]!!
                            if (hasProductChanged(localProduct, apiProduct)) {
                                productDao.update(apiProduct)
                                updatedCount++
                                Log.d(TAG, "  📝 Updated product: ${apiProduct.name} (ID: ${apiProduct.id})")
                            }
                        } else {
                            // Producto nuevo - insertar
                            productDao.insert(apiProduct)
                            newCount++
                            Log.d(TAG, "  ➕ Added new product: ${apiProduct.name} (ID: ${apiProduct.id})")
                        }
                    }
                    
                    // 2. Eliminar productos que ya no existen en la API
                    localProducts.forEach { localProduct ->
                        if (!apiProductsMap.containsKey(localProduct.id)) {
                            productDao.delete(localProduct)
                            deletedCount++
                            Log.d(TAG, "  ➖ Removed product (no longer in API): ${localProduct.name} (ID: ${localProduct.id})")
                        }
                    }
                    
                    Log.d(TAG, "✅ Sync complete: +$newCount new, ~$updatedCount updated, -$deletedCount removed")
                    return true
                } else {
                    Log.e(TAG, "❌ API error: ${response.code()}")
                    return false
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Failed to sync products from API: ${e.message}")
                return false
            }
        }
        
        Log.w(TAG, "⚠️ No API repository available for sync")
        return false
    }
    
    /**
     * Comprueba si un producto ha cambiado comparando sus campos
     */
    private fun hasProductChanged(local: Product, api: Product): Boolean {
        return local.name != api.name ||
               local.description != api.description ||
               local.price != api.price ||
               local.stock != api.stock ||
               local.category != api.category ||
               local.imageUrl != api.imageUrl
    }
}
