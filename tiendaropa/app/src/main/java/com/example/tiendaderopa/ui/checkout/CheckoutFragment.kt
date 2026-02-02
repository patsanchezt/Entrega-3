package com.example.tiendaderopa.ui.checkout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.tiendaderopa.R
import com.example.tiendaderopa.ViewModelFactory
import com.example.tiendaderopa.databinding.FragmentCheckoutBinding
import com.example.tiendaderopa.utils.SessionManager
import com.example.tiendaderopa.viewmodel.CartViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CheckoutFragment : Fragment() {
    private var _binding: FragmentCheckoutBinding? = null
    private val binding get() = _binding!!
    private val cartViewModel: CartViewModel by viewModels {
        ViewModelFactory(requireContext())
    }
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCheckoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        cartViewModel.refreshCart()

        cartViewModel.totalPrice.observe(viewLifecycleOwner) { total ->
            binding.tvTotalAmount.text = "Total a pagar: $$total"
        }

        binding.btnConfirmOrder.setOnClickListener {
            lifecycleScope.launch {
                val userRut = sessionManager.userRut.first()
                
                if (userRut.isNullOrEmpty()) {
                    Toast.makeText(context, "Debe iniciar sesión para realizar una compra", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                try {
                    val orderId = cartViewModel.checkout(userRut)
                    Toast.makeText(context, "Orden creada exitosamente", Toast.LENGTH_SHORT).show()
                    
                    val bundle = Bundle().apply {
                        putLong("orderId", orderId)
                    }
                    findNavController().navigate(R.id.action_checkoutFragment_to_orderDetailFragment, bundle)
                } catch (e: Exception) {
                    Toast.makeText(context, "Error al procesar la orden: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
