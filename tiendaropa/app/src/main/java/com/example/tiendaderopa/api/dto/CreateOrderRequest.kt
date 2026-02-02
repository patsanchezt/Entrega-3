package com.example.tiendaderopa.api.dto

/**
 * DTO para crear una orden con sus items
 */
data class CreateOrderRequest(
    val userRut: String,
    val totalAmount: Double,
    val status: String,
    val items: List<OrderItemDto>
) {
    data class OrderItemDto(
        val productId: Long,
        val productName: String,
        val quantity: Int,
        val priceAtPurchase: Double
    )
}
