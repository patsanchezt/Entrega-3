package com.example.tiendaderopa

import com.example.tiendaderopa.data.model.Product
import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas unitarias para el modelo Product
 * 
 * Estas pruebas validan:
 * - Creación correcta de productos
 * - Validación de datos de productos
 * - Operaciones con productos
 */
class ProductTest {

    /**
     * Test 1: Crear producto con datos válidos
     * 
     * Validaciones:
     * - Producto se crea correctamente
     * - Todos los campos se asignan correctamente
     */
    @Test
    fun `crear producto con datos válidos`() {
        // Given: Datos de un producto válido
        val id = 1L
        val name = "Camiseta Básica"
        val description = "Camiseta de algodón 100%"
        val price = 15.99
        val stock = 50
        val category = "Camisetas"
        val imageUrl = "https://example.com/image.jpg"
        
        // When: Creamos el producto
        val product = Product(
            id = id,
            name = name,
            description = description,
            price = price,
            stock = stock,
            category = category,
            imageUrl = imageUrl
        )
        
        // Then: Todos los campos deben coincidir
        assertEquals("El ID debe ser 1", id, product.id)
        assertEquals("El nombre debe coincidir", name, product.name)
        assertEquals("La descripción debe coincidir", description, product.description)
        assertEquals("El precio debe ser 15.99", price, product.price, 0.01)
        assertEquals("El stock debe ser 50", stock, product.stock)
        assertEquals("La categoría debe coincidir", category, product.category)
        assertEquals("La URL de imagen debe coincidir", imageUrl, product.imageUrl)
    }

    /**
     * Test 2: Validar que el precio no sea negativo
     * 
     * Validaciones:
     * - Precio positivo es válido
     * - Precio cero es válido
     * - Precio negativo no es válido
     */
    @Test
    fun `validar precio de producto`() {
        val validProduct = Product(1, "Test", "Desc", 10.0, 5, "Cat", "")
        val zeroProduct = Product(2, "Test", "Desc", 0.0, 5, "Cat", "")
        
        assertTrue("Precio positivo es válido", isValidPrice(validProduct.price))
        assertTrue("Precio cero es válido", isValidPrice(zeroProduct.price))
        assertFalse("Precio negativo no es válido", isValidPrice(-10.0))
    }

    /**
     * Test 3: Validar stock de producto
     * 
     * Validaciones:
     * - Stock positivo es válido
     * - Stock cero es válido (sin stock)
     * - Stock negativo no es válido
     */
    @Test
    fun `validar stock de producto`() {
        assertTrue("Stock positivo es válido", isValidStock(10))
        assertTrue("Stock cero es válido", isValidStock(0))
        assertFalse("Stock negativo no es válido", isValidStock(-5))
    }

    /**
     * Test 4: Calcular valor total del inventario
     * 
     * Validaciones:
     * - Valor total = precio × stock
     * - Cálculo debe ser preciso
     */
    @Test
    fun `calcular valor total del inventario de un producto`() {
        // Given: Producto con precio 10.0 y stock 5
        val product = Product(
            id = 1,
            name = "Test",
            description = "Test",
            price = 10.0,
            stock = 5,
            category = "Test",
            imageUrl = ""
        )
        
        // When: Calculamos el valor total
        val totalValue = product.price * product.stock
        
        // Then: El valor total debe ser 50.0
        assertEquals("El valor total debería ser 50.0", 50.0, totalValue, 0.01)
    }

    // Funciones auxiliares de validación
    
    private fun isValidPrice(price: Double): Boolean {
        return price >= 0.0
    }
    
    private fun isValidStock(stock: Int): Boolean {
        return stock >= 0
    }
}
