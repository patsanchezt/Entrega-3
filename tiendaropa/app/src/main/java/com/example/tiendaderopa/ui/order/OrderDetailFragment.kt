package com.example.tiendaderopa.ui.order

import android.os.Bundle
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
import com.example.tiendaderopa.databinding.FragmentOrderDetailBinding
import kotlinx.coroutines.launch

class OrderDetailFragment : Fragment() {
    private var _binding: FragmentOrderDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: OrderItemAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = OrderItemAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        val orderId = arguments?.getLong("orderId") ?: 0L

        lifecycleScope.launch {
            try {
                val orderDao = ServiceLocator.getOrderDao(requireContext())
                val order = orderDao.findOrderById(orderId)
                
                order?.let {
                    binding.tvOrderId.text = "Orden #${it.id}"
                    binding.tvOrderStatus.text = "Estado: ${it.status}"
                    binding.tvOrderTotal.text = "Total: $${it.totalAmount}"

                    val orderItems = orderDao.getOrderItems(it.id)
                    adapter.submitList(orderItems)
                } ?: run {
                    Toast.makeText(context, "Orden no encontrada", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error al cargar la orden: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // Button to navigate to order history
        binding.btnViewOrderHistory.setOnClickListener {
            try {
                findNavController().navigate(R.id.action_global_orderHistoryFragment)
            } catch (e: Exception) {
                // Fallback navigation
                try {
                    findNavController().navigate(R.id.orderHistoryFragment)
                } catch (ex: Exception) {
                    Toast.makeText(context, "No se pudo navegar al historial", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
