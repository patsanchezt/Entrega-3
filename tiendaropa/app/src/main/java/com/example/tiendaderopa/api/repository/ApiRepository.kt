package com.example.tiendaderopa.api.repository

import com.example.tiendaderopa.api.ApiService
import com.example.tiendaderopa.api.dto.CreateOrderRequest
import com.example.tiendaderopa.api.dto.LoginRequest
import com.example.tiendaderopa.api.dto.UpdateStockRequest
import com.example.tiendaderopa.data.model.Order
import com.example.tiendaderopa.data.model.OrderItem
import com.example.tiendaderopa.data.model.Product
import com.example.tiendaderopa.data.model.User
import retrofit2.Response

/**
 * Repositorio para gestionar todas las llamadas a la API REST
 * Actúa como intermediario entre los ViewModels y el ApiService
 */
class ApiRepository(private val apiService: ApiService) {
    
    // ========== USERS ==========
    
    /**
     * Autenticar usuario
     */
    suspend fun login(rut: String, password: String): Response<User> {
        return apiService.login(LoginRequest(rut, password))
    }
    
    /**
     * Crear nuevo usuario
     */
    suspend fun createUser(user: User): Response<User> {
        return apiService.createUser(user)
    }
    
    /**
     * Obtener usuario por RUT
     */
    suspend fun getUserByRut(rut: String): Response<User> {
        return apiService.getUserByRut(rut)
    }
    
    /**
     * Actualizar usuario
     */
    suspend fun updateUser(rut: String, user: User): Response<User> {
        return apiService.updateUser(rut, user)
    }
    
    /**
     * Eliminar usuario
     */
    suspend fun deleteUser(rut: String): Response<Void> {
        return apiService.deleteUser(rut)
    }
    
    /**
     * Obtener todos los usuarios
     */
    suspend fun getAllUsers(): Response<List<User>> {
        return apiService.getAllUsers()
    }
    
    // ========== PRODUCTS ==========
    
    /**
     * Obtener todos los productos
     */
    suspend fun getAllProducts(): Response<List<Product>> {
        return apiService.getAllProducts()
    }
    
    /**
     * Obtener producto por ID
     */
    suspend fun getProductById(id: Long): Response<Product> {
        return apiService.getProductById(id)
    }
    
    /**
     * Obtener productos por categoría
     */
    suspend fun getProductsByCategory(category: String): Response<List<Product>> {
        return apiService.getProductsByCategory(category)
    }
    
    /**
     * Crear nuevo producto
     */
    suspend fun createProduct(product: Product): Response<Product> {
        return apiService.createProduct(product)
    }
    
    /**
     * Actualizar producto
     */
    suspend fun updateProduct(id: Long, product: Product): Response<Product> {
        return apiService.updateProduct(id, product)
    }
    
    /**
     * Actualizar solo el stock de un producto
     */
    suspend fun updateStock(id: Long, newStock: Int): Response<Product> {
        return apiService.updateStock(id, UpdateStockRequest(newStock))
    }
    
    /**
     * Eliminar producto
     */
    suspend fun deleteProduct(id: Long): Response<Void> {
        return apiService.deleteProduct(id)
    }
    
    // ========== ORDERS ==========
    
    /**
     * Obtener todas las órdenes
     */
    suspend fun getAllOrders(): Response<List<Order>> {
        return apiService.getAllOrders()
    }
    
    /**
     * Obtener órdenes por RUT de usuario
     */
    suspend fun getOrdersByUserRut(userRut: String): Response<List<Order>> {
        return apiService.getOrdersByUserRut(userRut)
    }
    
    /**
     * Obtener orden por ID
     */
    suspend fun getOrderById(id: Long): Response<Order> {
        return apiService.getOrderById(id)
    }
    
    /**
     * Obtener items de una orden
     */
    suspend fun getOrderItems(orderId: Long): Response<List<OrderItem>> {
        return apiService.getOrderItems(orderId)
    }
    
    /**
     * Crear nueva orden con sus items
     */
    suspend fun createOrder(request: CreateOrderRequest): Response<Order> {
        return apiService.createOrder(request)
    }
    
    /**
     * Actualizar orden
     */
    suspend fun updateOrder(id: Long, order: Order): Response<Order> {
        return apiService.updateOrder(id, order)
    }
    
    /**
     * Eliminar orden
     */
    suspend fun deleteOrder(id: Long): Response<Void> {
        return apiService.deleteOrder(id)
    }
    
    // ========== ORDER ITEMS ==========
    
    /**
     * Obtener todos los items de órdenes
     */
    suspend fun getAllOrderItems(): Response<List<OrderItem>> {
        return apiService.getAllOrderItems()
    }
    
    /**
     * Obtener item por ID
     */
    suspend fun getOrderItemById(id: Long): Response<OrderItem> {
        return apiService.getOrderItemById(id)
    }
    
    /**
     * Obtener items por ID de orden
     */
    suspend fun getOrderItemsByOrderId(orderId: Long): Response<List<OrderItem>> {
        return apiService.getOrderItemsByOrderId(orderId)
    }
    
    /**
     * Crear nuevo item de orden
     */
    suspend fun createOrderItem(orderItem: OrderItem): Response<OrderItem> {
        return apiService.createOrderItem(orderItem)
    }
    
    /**
     * Actualizar item de orden
     */
    suspend fun updateOrderItem(id: Long, orderItem: OrderItem): Response<OrderItem> {
        return apiService.updateOrderItem(id, orderItem)
    }
    
    /**
     * Eliminar item de orden
     */
    suspend fun deleteOrderItem(id: Long): Response<Void> {
        return apiService.deleteOrderItem(id)
    }
}
