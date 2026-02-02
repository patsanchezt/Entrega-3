package com.example.tiendaderopa

import com.example.tiendaderopa.api.repository.ApiRepository
import com.example.tiendaderopa.data.local.dao.OrderDao
import com.example.tiendaderopa.data.local.dao.ProductDao
import com.example.tiendaderopa.data.model.Product
import com.example.tiendaderopa.data.repository.CartRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Pruebas unitarias para CartRepository
 * 
 * Estas pruebas validan las funcionalidades principales del carrito de compras:
 * - Agregar productos al carrito
 * - Calcular el total del carrito
 * - Actualizar cantidades
 * - Obtener el tamaño del carrito
 */
class CartRepositoryTest {

    private lateinit var cartRepository: CartRepository
    private lateinit var productDao: ProductDao
    private lateinit var orderDao: OrderDao
    private lateinit var apiRepository: ApiRepository

    @Before
    fun setup() {
        // Crear mocks de las dependencias
        productDao = mockk()
        orderDao = mockk()
        apiRepository = mockk()
        
        // Inicializar el repositorio con los mocks
        cartRepository = CartRepository(productDao, orderDao, apiRepository)
    }

    /**
     * Test 1: Verificar que se puede agregar un producto al carrito
     * 
     * Validaciones:
     * - El carrito debe contener el producto agregado
     * - La cantidad debe ser correcta
     * - El tamaño del carrito debe aumentar
     */
    @Test
    fun `agregar producto al carrito incrementa el tamaño correctamente`() {
        // Given: Un carrito vacío
        val initialSize = cartRepository.getCartSize()
        assertEquals("El carrito debería estar vacío al inicio", 0, initialSize)
        
        // When: Agregamos un producto con cantidad 2
        val productId = 1L
        val quantity = 2
        cartRepository.addToCart(productId, quantity)
        
        // Then: El tamaño del carrito debe ser 2
        val newSize = cartRepository.getCartSize()
        assertEquals("El tamaño del carrito debería ser 2", 2, newSize)
    }

    /**
     * Test 2: Verificar que se puede calcular el total del carrito correctamente
     * 
     * Validaciones:
     * - El total debe ser la suma de (precio × cantidad) de cada producto
     * - El cálculo debe ser preciso con decimales
     */
    @Test
    fun `calcular total del carrito suma correctamente precios y cantidades`() = runTest {
        // Given: Productos con precios específicos
        val product1 = Product(
            id = 1,
            name = "Camiseta",
            description = "Camiseta básica",
            price = 10.0,
            stock = 50,
            category = "Camisetas",
            imageUrl = ""
        )
        
        val product2 = Product(
            id = 2,
            name = "Pantalón",
            description = "Pantalón jeans",
            price = 25.50,
            stock = 30,
            category = "Pantalones",
            imageUrl = ""
        )
        
        // Mock del DAO para retornar productos específicos
        coEvery { productDao.getProductById(1) } returns product1
        coEvery { productDao.getProductById(2) } returns product2
        
        // When: Agregamos productos al carrito
        cartRepository.addToCart(1, 2)  // 2 camisetas a 10.0 = 20.0
        cartRepository.addToCart(2, 1)  // 1 pantalón a 25.50 = 25.50
        
        // Then: El total debe ser 45.50
        val total = cartRepository.getTotalPrice()
        assertEquals("El total debería ser 45.50", 45.50, total, 0.01)
    }

    /**
     * Test 3: Verificar que actualizar cantidad a 0 elimina el producto
     * 
     * Validaciones:
     * - Actualizar cantidad a 0 debe eliminar el producto del carrito
     * - El tamaño del carrito debe disminuir
     */
    @Test
    fun `actualizar cantidad a cero elimina el producto del carrito`() {
        // Given: Un producto en el carrito
        val productId = 1L
        cartRepository.addToCart(productId, 5)
        assertEquals("El carrito debería tener 5 items", 5, cartRepository.getCartSize())
        
        // When: Actualizamos la cantidad a 0
        cartRepository.updateQuantity(productId, 0)
        
        // Then: El carrito debería estar vacío
        assertEquals("El carrito debería estar vacío", 0, cartRepository.getCartSize())
    }

    /**
     * Test 4: Verificar que agregar el mismo producto múltiples veces acumula la cantidad
     * 
     * Validaciones:
     * - Agregar el mismo producto varias veces debe sumar las cantidades
     * - No debe duplicar el producto en el carrito
     */
    @Test
    fun `agregar mismo producto múltiples veces acumula la cantidad`() {
        // Given: Un carrito vacío
        val productId = 1L
        
        // When: Agregamos el mismo producto 3 veces
        cartRepository.addToCart(productId, 2)
        cartRepository.addToCart(productId, 3)
        cartRepository.addToCart(productId, 1)
        
        // Then: El total debe ser 6 (2 + 3 + 1)
        assertEquals("La cantidad total debería ser 6", 6, cartRepository.getCartSize())
    }
}
