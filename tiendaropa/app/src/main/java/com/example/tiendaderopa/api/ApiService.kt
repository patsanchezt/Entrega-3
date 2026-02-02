package com.example.tiendaderopa.api

import com.example.tiendaderopa.api.dto.CreateOrderRequest
import com.example.tiendaderopa.api.dto.LoginRequest
import com.example.tiendaderopa.api.dto.UpdateStockRequest
import com.example.tiendaderopa.data.model.Order
import com.example.tiendaderopa.data.model.OrderItem
import com.example.tiendaderopa.data.model.Product
import com.example.tiendaderopa.data.model.User
import retrofit2.Response
import retrofit2.http.*

/**
 * Interface que define todos los endpoints de la API REST
 */
interface ApiService {
    
    // ========== USERS ==========
    
    @GET("users")
    suspend fun getAllUsers(): Response<List<User>>
    
    @GET("users/{rut}")
    suspend fun getUserByRut(@Path("rut") rut: String): Response<User>
    
    @POST("users/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<User>
    
    @POST("users")
    suspend fun createUser(@Body user: User): Response<User>
    
    @PUT("users/{rut}")
    suspend fun updateUser(@Path("rut") rut: String, @Body user: User): Response<User>
    
    @DELETE("users/{rut}")
    suspend fun deleteUser(@Path("rut") rut: String): Response<Void>
    
    // ========== PRODUCTS ==========
    
    @GET("products")
    suspend fun getAllProducts(): Response<List<Product>>
    
    @GET("products/{id}")
    suspend fun getProductById(@Path("id") id: Long): Response<Product>
    
    @GET("products/category/{category}")
    suspend fun getProductsByCategory(@Path("category") category: String): Response<List<Product>>
    
    @POST("products")
    suspend fun createProduct(@Body product: Product): Response<Product>
    
    @PUT("products/{id}")
    suspend fun updateProduct(@Path("id") id: Long, @Body product: Product): Response<Product>
    
    @PATCH("products/{id}/stock")
    suspend fun updateStock(@Path("id") id: Long, @Body request: UpdateStockRequest): Response<Product>
    
    @DELETE("products/{id}")
    suspend fun deleteProduct(@Path("id") id: Long): Response<Void>
    
    // ========== ORDERS ==========
    
    @GET("orders")
    suspend fun getAllOrders(): Response<List<Order>>
    
    @GET("orders/{id}")
    suspend fun getOrderById(@Path("id") id: Long): Response<Order>
    
    @GET("orders/user/{userRut}")
    suspend fun getOrdersByUserRut(@Path("userRut") userRut: String): Response<List<Order>>
    
    @GET("orders/{id}/items")
    suspend fun getOrderItems(@Path("id") orderId: Long): Response<List<OrderItem>>
    
    @POST("orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<Order>
    
    @PUT("orders/{id}")
    suspend fun updateOrder(@Path("id") id: Long, @Body order: Order): Response<Order>
    
    @DELETE("orders/{id}")
    suspend fun deleteOrder(@Path("id") id: Long): Response<Void>
    
    // ========== ORDER ITEMS ==========
    
    @GET("order-items")
    suspend fun getAllOrderItems(): Response<List<OrderItem>>
    
    @GET("order-items/{id}")
    suspend fun getOrderItemById(@Path("id") id: Long): Response<OrderItem>
    
    @GET("order-items/order/{orderId}")
    suspend fun getOrderItemsByOrderId(@Path("orderId") orderId: Long): Response<List<OrderItem>>
    
    @POST("order-items")
    suspend fun createOrderItem(@Body orderItem: OrderItem): Response<OrderItem>
    
    @PUT("order-items/{id}")
    suspend fun updateOrderItem(@Path("id") id: Long, @Body orderItem: OrderItem): Response<OrderItem>
    
    @DELETE("order-items/{id}")
    suspend fun deleteOrderItem(@Path("id") id: Long): Response<Void>
}
