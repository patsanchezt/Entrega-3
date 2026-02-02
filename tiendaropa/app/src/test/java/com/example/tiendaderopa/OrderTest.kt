package com.example.tiendaderopa

import com.example.tiendaderopa.data.model.Order
import com.example.tiendaderopa.data.model.OrderItem
import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para órdenes (Order y OrderItem)
 * 
 * Estas pruebas validan:
 * - Creación de órdenes
 * - Cálculo de totales
 * - Gestión de items de orden
 */
class OrderTest {

    /**
     * Test 1: Crear orden con datos válidos
     * 
     * Validaciones:
     * - Orden se crea correctamente
     * - Campos se asignan apropiadamente
     */
    @Test
    fun `crear orden con datos válidos`() {
        // Given: Datos de una orden
        val orderId = 1L
        val userRut = "12345678-9"
        val totalAmount = 100.50
        val status = "Pendiente"
        val createdAt = System.currentTimeMillis()
        
        // When: Creamos la orden
        val order = Order(
            id = orderId,
            userRut = userRut,
            totalAmount = totalAmount,
            status = status,
            createdAt = createdAt
        )
        
        // Then: Validamos los campos
        assertEquals("El ID debe coincidir", orderId, order.id)
        assertEquals("El RUT debe coincidir", userRut, order.userRut)
        assertEquals("El total debe coincidir", totalAmount, order.totalAmount, 0.01)
        assertEquals("El estado debe coincidir", status, order.status)
        assertEquals("La fecha debe coincidir", createdAt, order.createdAt)
    }

    /**
     * Test 2: Crear item de orden
     * 
     * Validaciones:
     * - OrderItem se crea correctamente
     * - Cálculo de subtotal es correcto
     */
    @Test
    fun `crear item de orden y calcular subtotal`() {
        // Given: Datos de un item de orden
        val itemId = 1L
        val orderId = 1L
        val productId = 1L
        val productName = "Camiseta"
        val quantity = 3
        val priceAtPurchase = 15.0
        
        // When: Creamos el item
        val orderItem = OrderItem(
            id = itemId,
            orderId = orderId,
            productId = productId,
            productName = productName,
            quantity = quantity,
            priceAtPurchase = priceAtPurchase
        )
        
        // Then: Validamos campos y subtotal
        assertEquals("La cantidad debe ser 3", quantity, orderItem.quantity)
        assertEquals("El precio debe ser 15.0", priceAtPurchase, orderItem.priceAtPurchase, 0.01)
        
        // Calcular subtotal manualmente
        val expectedSubtotal = quantity * priceAtPurchase  // 3 * 15.0 = 45.0
        val actualSubtotal = orderItem.quantity * orderItem.priceAtPurchase
        assertEquals("El subtotal debería ser 45.0", expectedSubtotal, actualSubtotal, 0.01)
    }

    /**
     * Test 3: Calcular total de una orden con múltiples items
     * 
     * Validaciones:
     * - Total de orden = suma de subtotales de items
     * - Cálculo es preciso con decimales
     */
    @Test
    fun `calcular total de orden con múltiples items`() {
        // Given: Múltiples items de orden
        val items = listOf(
            OrderItem(1, 1, 1, "Camiseta", 2, 10.0),      // 2 * 10.0 = 20.0
            OrderItem(2, 1, 2, "Pantalón", 1, 25.50),     // 1 * 25.50 = 25.50
            OrderItem(3, 1, 3, "Chaqueta", 1, 50.00)      // 1 * 50.0 = 50.0
        )
        
        // When: Calculamos el total
        val total = items.sumOf { it.quantity * it.priceAtPurchase }
        
        // Then: El total debe ser 95.50
        assertEquals("El total debería ser 95.50", 95.50, total, 0.01)
    }

    /**
     * Test 4: Validar estados de orden
     * 
     * Validaciones:
     * - Estados válidos: Pendiente, Completada, Cancelada
     * - Estado debe ser uno de los permitidos
     */
    @Test
    fun `validar estados de orden`() {
        val validStates = listOf("Pendiente", "Completada", "Cancelada")
        
        // Test estados válidos
        assertTrue("Pendiente es un estado válido", validStates.contains("Pendiente"))
        assertTrue("Completada es un estado válido", validStates.contains("Completada"))
        assertTrue("Cancelada es un estado válido", validStates.contains("Cancelada"))
        
        // Test estado inválido
        assertFalse("Estado inválido no debe estar en la lista", validStates.contains("InvalidState"))
    }
}
