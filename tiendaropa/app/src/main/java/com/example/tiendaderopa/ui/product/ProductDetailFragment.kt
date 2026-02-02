package com.example.tiendaderopa.ui.product

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.tiendaderopa.MainActivity
import com.example.tiendaderopa.ViewModelFactory
import com.example.tiendaderopa.databinding.FragmentProductDetailBinding
import com.example.tiendaderopa.viewmodel.CartViewModel
import com.example.tiendaderopa.viewmodel.ProductViewModel
import kotlinx.coroutines.launch

class ProductDetailFragment : Fragment() {
    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!
    private val productViewModel: ProductViewModel by viewModels {
        ViewModelFactory(requireContext())
    }
    private val cartViewModel: CartViewModel by viewModels {
        ViewModelFactory(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val productId = arguments?.getLong("productId") ?: 0L

        lifecycleScope.launch {
            val product = productViewModel.getProductById(productId)
            product?.let {
                binding.tvProductName.text = it.name
                binding.tvProductDescription.text = it.description
                binding.tvProductPrice.text = "Precio: $${it.price}"
                binding.tvProductStock.text = "Stock disponible: ${it.stock}"
                binding.tvProductCategory.text = "Categoría: ${it.category}"

                binding.btnAddToCart.setOnClickListener { _ ->
                    if (it.stock > 0) {
                        cartViewModel.addToCart(it.id, 1)
                        Toast.makeText(context, "Agregado al carrito", Toast.LENGTH_SHORT).show()
                        // Refresh to update the badge in action bar
                        (activity as? MainActivity)?.let { mainActivity ->
                            // The MainActivity observes cartSize automatically
                        }
                    } else {
                        Toast.makeText(context, "Sin stock disponible", Toast.LENGTH_SHORT).show()
                    }
                }
            } ?: run {
                Toast.makeText(context, "Producto no encontrado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
