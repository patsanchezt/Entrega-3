package com.example.tiendaderopa.data.repository

import android.util.Log
import com.example.tiendaderopa.api.dto.CreateOrderRequest
import com.example.tiendaderopa.api.repository.ApiRepository
import com.example.tiendaderopa.data.local.dao.OrderDao
import com.example.tiendaderopa.data.local.dao.ProductDao
import com.example.tiendaderopa.data.model.Order
import com.example.tiendaderopa.data.model.OrderItem
import com.example.tiendaderopa.data.model.Product

class CartRepository(
    private val productDao: ProductDao,
    private val orderDao: OrderDao,
    private val apiRepository: ApiRepository
) {
    companion object {
        private const val TAG = "CartRepository"
    }
    private val cartItems = mutableMapOf<Long, Int>() // productId to quantity

    fun addToCart(productId: Long, quantity: Int = 1) {
        val currentQty = cartItems[productId] ?: 0
        cartItems[productId] = currentQty + quantity
    }

    fun removeFromCart(productId: Long) {
        cartItems.remove(productId)
    }

    fun updateQuantity(productId: Long, quantity: Int) {
        if (quantity <= 0) {
            cartItems.remove(productId)
        } else {
            cartItems[productId] = quantity
        }
    }

    suspend fun getCartItems(): List<Pair<Product, Int>> {
        return cartItems.mapNotNull { (productId, quantity) ->
            val product = productDao.getProductById(productId)
            product?.let { it to quantity }
        }
    }

    fun getCartSize(): Int = cartItems.values.sum()

    suspend fun getTotalPrice(): Double {
        var total = 0.0
        cartItems.forEach { (productId, quantity) ->
            val product = productDao.getProductById(productId)
            product?.let {
                total += it.price * quantity
            }
        }
        return total
    }

    suspend fun checkout(userRut: String): Long {
        val totalAmount = getTotalPrice()
        
        // Preparar items para la API
        val items = mutableListOf<CreateOrderRequest.OrderItemDto>()
        cartItems.forEach { (productId, quantity) ->
            val product = productDao.getProductById(productId)
            product?.let {
                items.add(
                    CreateOrderRequest.OrderItemDto(
                        productId = productId,
                        productName = it.name,
                        quantity = quantity,
                        priceAtPurchase = it.price
                    )
                )
            }
        }
        
        Log.d(TAG, "Attempting checkout for user: $userRut with ${items.size} items")
        
        try {
            // 1. Crear orden en la API primero
            val createOrderRequest = CreateOrderRequest(
                userRut = userRut,
                totalAmount = totalAmount,
                status = "Completado",
                items = items
            )
            
            val response = apiRepository.createOrder(createOrderRequest)
            
            if (response.isSuccessful && response.body() != null) {
                val createdOrder = response.body()!!
                Log.d(TAG, "✅ Order created in API with ID: ${createdOrder.id}")
                
                // 2. Guardar en Room con el ID del servidor (caché local)
                val localOrder = Order(
                    id = createdOrder.id,
                    userRut = createdOrder.userRut,
                    totalAmount = createdOrder.totalAmount,
                    status = createdOrder.status,
                    createdAt = createdOrder.createdAt
                )
                orderDao.insertOrder(localOrder)
                
                // 3. Guardar items en Room
                cartItems.forEach { (productId, quantity) ->
                    val product = productDao.getProductById(productId)
                    product?.let {
                        val orderItem = OrderItem(
                            orderId = createdOrder.id,
                            productId = productId,
                            productName = it.name,
                            quantity = quantity,
                            priceAtPurchase = it.price
                        )
                        orderDao.insertOrderItem(orderItem)
                    }
                }
                
                // 4. Actualizar stock localmente (ya se actualizó en API)
                cartItems.forEach { (productId, quantity) ->
                    val product = productDao.getProductById(productId)
                    product?.let {
                        val newStock = it.stock - quantity
                        productDao.updateStock(productId, newStock)
                    }
                }
                
                // 5. Limpiar carrito
                cartItems.clear()
                
                Log.d(TAG, "✅ Order saved to local database as cache")
                return createdOrder.id
                
            } else {
                Log.e(TAG, "❌ Failed to create order in API: ${response.code()}")
                throw Exception("Error del servidor al crear la orden: ${response.code()}")
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error creating order in API: ${e.message}")
            
            // Fallback: guardar solo localmente si API falla
            Log.d(TAG, "⚠️ Attempting to save order locally (offline mode)")
            
            val order = Order(
                userRut = userRut,
                totalAmount = totalAmount,
                status = "Pendiente (Offline)"
            )
            
            val orderId = orderDao.insertOrder(order)
            
            // Insert order items and update stock locally
            cartItems.forEach { (productId, quantity) ->
                val product = productDao.getProductById(productId)
                product?.let {
                    val orderItem = OrderItem(
                        orderId = orderId,
                        productId = productId,
                        productName = it.name,
                        quantity = quantity,
                        priceAtPurchase = it.price
                    )
                    orderDao.insertOrderItem(orderItem)
                    
                    // Update stock
                    val newStock = it.stock - quantity
                    productDao.updateStock(productId, newStock)
                }
            }
            
            // Clear cart
            cartItems.clear()
            
            Log.d(TAG, "⚠️ Order saved locally only (offline). Will sync when API is available.")
            
            // Re-lanzar la excepción para que el usuario sepa que hubo un problema
            throw Exception("Orden guardada localmente. Verifique que la API esté activa: ${e.message}")
        }
    }

    fun clearCart() {
        cartItems.clear()
    }
}
