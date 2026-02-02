package com.example.tiendaderopa.ui.orderhistory

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tiendaderopa.R
import com.example.tiendaderopa.ServiceLocator
import com.example.tiendaderopa.databinding.FragmentOrderHistoryBinding
import com.example.tiendaderopa.utils.SessionManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class OrderHistoryFragment : Fragment() {
    private var _binding: FragmentOrderHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: OrderHistoryAdapter
    private lateinit var sessionManager: SessionManager
    
    companion object {
        private const val TAG = "OrderHistoryFragment"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        adapter = OrderHistoryAdapter { order ->
            val bundle = Bundle().apply {
                putLong("orderId", order.id)
            }
            findNavController().navigate(R.id.action_orderHistoryFragment_to_orderDetailFragment, bundle)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        // Sincronizar órdenes desde API antes de mostrar
        syncOrdersFromApi()
        loadOrderHistory()
    }

    /**
     * Sincroniza órdenes desde la API al abrir el historial
     */
    private fun syncOrdersFromApi() {
        lifecycleScope.launch {
            try {
                val userRut = sessionManager.userRut.first()
                if (userRut.isNullOrEmpty()) {
                    Log.w(TAG, "⚠️ No user logged in, cannot sync orders")
                    return@launch
                }

                Log.d(TAG, "Syncing orders from API for user: $userRut")
                
                val apiRepository = ServiceLocator.provideApiRepository()
                val orderDao = ServiceLocator.getOrderDao(requireContext())
                
                // Obtener órdenes de la API
                val response = apiRepository.getOrdersByUserRut(userRut)
                
                if (response.isSuccessful) {
                    val apiOrders = response.body() ?: emptyList()
                    Log.d(TAG, "✅ Received ${apiOrders.size} orders from API")
                    
                    // Sincronizar cada orden a Room
                    apiOrders.forEach { order ->
                        try {
                            // Insertar o actualizar la orden en Room
                            orderDao.insertOrder(order)
                            
                            // Sincronizar los items de la orden
                            val itemsResponse = apiRepository.getOrderItems(order.id)
                            if (itemsResponse.isSuccessful) {
                                val items = itemsResponse.body() ?: emptyList()
                                items.forEach { item ->
                                    orderDao.insertOrderItem(item)
                                }
                                Log.d(TAG, "  ✅ Synced ${items.size} items for order ${order.id}")
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "  ❌ Error syncing order ${order.id}: ${e.message}")
                        }
                    }
                    
                    Log.d(TAG, "✅ Orders sync complete")
                } else {
                    Log.e(TAG, "❌ Failed to sync orders from API: ${response.code()}")
                    Toast.makeText(
                        context,
                        "Error al sincronizar órdenes del servidor",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error syncing orders from API: ${e.message}", e)
                Toast.makeText(
                    context,
                    "Usando órdenes en caché (sin conexión)",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun loadOrderHistory() {
        viewLifecycleOwner.lifecycleScope.launch {
            val userRut = sessionManager.userRut.first()
            if (userRut != null) {
                val orderDao = ServiceLocator.getOrderDao(requireContext())
                orderDao.getOrdersByUser(userRut).collect { orders ->
                    // Check if binding is still available
                    _binding?.let { binding ->
                        if (orders.isEmpty()) {
                            binding.tvEmptyOrders.visibility = View.VISIBLE
                            binding.recyclerView.visibility = View.GONE
                        } else {
                            binding.tvEmptyOrders.visibility = View.GONE
                            binding.recyclerView.visibility = View.VISIBLE
                            adapter.submitList(orders)
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
