package com.example.tiendaderopa

import com.example.tiendaderopa.data.model.Product
import org.junit.Assert.*
import org.junit.Test
import java.util.Locale

/**
 * Pruebas unitarias para validaciones y cálculos de productos
 * 
 * Estas pruebas validan:
 * - Validación de RUT chileno
 * - Validación de stock disponible
 * - Cálculos de descuentos
 * - Formateo de precios
 */
class ValidationTest {

    /**
     * Test 1: Validar formato de RUT chileno
     * 
     * Validaciones:
     * - RUT válido debe retornar true
     * - RUT inválido debe retornar false
     * - RUT vacío debe retornar false
     */
    @Test
    fun `validar formato de RUT chileno`() {
        // RUTs válidos
        assertTrue("RUT 12345678-9 debería ser válido", isValidRutFormat("12345678-9"))
        assertTrue("RUT 11111111-1 debería ser válido", isValidRutFormat("11111111-1"))
        
        // RUTs inválidos
        assertFalse("RUT sin guión debería ser inválido", isValidRutFormat("123456789"))
        assertFalse("RUT con letras debería ser inválido", isValidRutFormat("1234567a-9"))
        assertFalse("RUT vacío debería ser inválido", isValidRutFormat(""))
        assertFalse("RUT muy corto debería ser inválido", isValidRutFormat("123-4"))
    }

    /**
     * Test 2: Validar stock disponible
     * 
     * Validaciones:
     * - Producto con stock suficiente debe permitir compra
     * - Producto sin stock debe rechazar compra
     * - Cantidad solicitada mayor al stock debe rechazar
     */
    @Test
    fun `validar stock disponible para compra`() {
        // Given: Producto con stock de 10 unidades
        val product = Product(
            id = 1,
            name = "Camiseta",
            description = "Test",
            price = 10.0,
            stock = 10,
            category = "Camisetas",
            imageUrl = ""
        )
        
        // When/Then: Validamos diferentes cantidades
        assertTrue("Debería permitir comprar 5 unidades", hasAvailableStock(product, 5))
        assertTrue("Debería permitir comprar 10 unidades", hasAvailableStock(product, 10))
        assertFalse("No debería permitir comprar 11 unidades", hasAvailableStock(product, 11))
        assertFalse("No debería permitir comprar cantidad negativa", hasAvailableStock(product, -1))
    }

    /**
     * Test 3: Calcular descuento correctamente
     * 
     * Validaciones:
     * - Descuento del 10% debe calcularse correctamente
     * - Precio final debe ser el esperado
     */
    @Test
    fun `calcular descuento de producto`() {
        val originalPrice = 100.0
        val discountPercentage = 10.0
        
        val discountedPrice = calculateDiscountedPrice(originalPrice, discountPercentage)
        
        assertEquals("Precio con 10% de descuento debería ser 90.0", 
            90.0, discountedPrice, 0.01)
    }

    /**
     * Test 4: Formatear precio correctamente
     * 
     * Validaciones:
     * - Precio debe formatearse con símbolo de moneda
     * - Decimales deben ser 2 dígitos
     */
    @Test
    fun `formatear precio con símbolo de moneda`() {
        assertEquals("$10.00", formatPrice(10.0))
        assertEquals("$25.50", formatPrice(25.50))
        assertEquals("$100.99", formatPrice(100.99))
        assertEquals("$0.00", formatPrice(0.0))
    }

    // Funciones auxiliares para testing
    
    private fun isValidRutFormat(rut: String): Boolean {
        if (rut.isEmpty()) return false
        val rutPattern = Regex("^\\d{7,8}-[0-9Kk]$")
        return rutPattern.matches(rut)
    }
    
    private fun hasAvailableStock(product: Product, requestedQuantity: Int): Boolean {
        return requestedQuantity > 0 && product.stock >= requestedQuantity
    }
    
    private fun calculateDiscountedPrice(price: Double, discountPercentage: Double): Double {
        return price * (1 - discountPercentage / 100)
    }
    
    private fun formatPrice(price: Double): String {
        return String.format(Locale.US, "$%.2f", price)
    }
}
