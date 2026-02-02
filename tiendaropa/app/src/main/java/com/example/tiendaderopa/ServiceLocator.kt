package com.example.tiendaderopa

import android.content.Context
import com.example.tiendaderopa.api.RetrofitClient
import com.example.tiendaderopa.api.repository.ApiRepository
import com.example.tiendaderopa.data.local.AppDatabase
import com.example.tiendaderopa.data.repository.CartRepository
import com.example.tiendaderopa.data.repository.ProductRepository

object ServiceLocator {
    private var database: AppDatabase? = null
    
    @Volatile
    var productRepository: ProductRepository? = null
    
    @Volatile
    var cartRepository: CartRepository? = null
    
    @Volatile
    var apiRepository: ApiRepository? = null

    fun provideProductRepository(context: Context): ProductRepository {
        synchronized(this) {
            return productRepository ?: createProductRepository(context)
        }
    }

    fun provideCartRepository(context: Context): CartRepository {
        synchronized(this) {
            return cartRepository ?: createCartRepository(context)
        }
    }
    
    /**
     * Provee el repositorio de la API REST
     * Permite consumir todos los endpoints de la API Spring Boot
     */
    fun provideApiRepository(): ApiRepository {
        synchronized(this) {
            return apiRepository ?: createApiRepository()
        }
    }

    private fun createProductRepository(context: Context): ProductRepository {
        val newRepo = ProductRepository(
            productDao = getDatabase(context).productDao(),
            apiRepository = provideApiRepository()
        )
        productRepository = newRepo
        return newRepo
    }

    private fun createCartRepository(context: Context): CartRepository {
        val db = getDatabase(context)
        val newRepo = CartRepository(
            productDao = db.productDao(),
            orderDao = db.orderDao(),
            apiRepository = provideApiRepository()
        )
        cartRepository = newRepo
        return newRepo
    }
    
    private fun createApiRepository(): ApiRepository {
        val newRepo = ApiRepository(RetrofitClient.apiService)
        apiRepository = newRepo
        return newRepo
    }

    private fun getDatabase(context: Context): AppDatabase {
        return database ?: AppDatabase.getDatabase(context).also { database = it }
    }

    fun getUserDao(context: Context) = getDatabase(context).userDao()
    fun getOrderDao(context: Context) = getDatabase(context).orderDao()
}
