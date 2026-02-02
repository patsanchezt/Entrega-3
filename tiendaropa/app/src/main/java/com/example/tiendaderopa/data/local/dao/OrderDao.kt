package com.example.tiendaderopa.data.local.dao

import androidx.room.*
import com.example.tiendaderopa.data.model.Order
import com.example.tiendaderopa.data.model.OrderItem
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Insert
    suspend fun insertOrder(order: Order): Long

    @Insert
    suspend fun insertOrderItem(orderItem: OrderItem)

    @Query("SELECT * FROM orders WHERE userRut = :userRut ORDER BY createdAt DESC")
    fun getOrdersByUser(userRut: String): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE id = :orderId")
    suspend fun findOrderById(orderId: Long): Order?

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun getOrderItems(orderId: Long): List<OrderItem>

    @Update
    suspend fun updateOrder(order: Order)
}
