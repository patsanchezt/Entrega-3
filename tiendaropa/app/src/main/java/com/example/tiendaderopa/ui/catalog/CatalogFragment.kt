package com.example.tiendaderopa.ui.catalog

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tiendaderopa.R
import com.example.tiendaderopa.ServiceLocator
import com.example.tiendaderopa.ViewModelFactory
import com.example.tiendaderopa.databinding.FragmentCatalogBinding
import com.example.tiendaderopa.utils.SessionManager
import com.example.tiendaderopa.viewmodel.ProductViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CatalogFragment : Fragment() {
    private var _binding: FragmentCatalogBinding? = null
    private val binding get() = _binding!!
    private val productViewModel: ProductViewModel by viewModels {
        ViewModelFactory(requireContext())
    }
    private lateinit var adapter: ProductAdapter
    private lateinit var sessionManager: SessionManager
    
    companion object {
        private const val TAG = "CatalogFragment"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        adapter = ProductAdapter { product ->
            val bundle = Bundle().apply {
                putLong("productId", product.id)
            }
            findNavController().navigate(R.id.action_catalogFragment_to_productDetailFragment, bundle)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        productViewModel.allProducts.observe(viewLifecycleOwner) { products ->
            adapter.submitList(products)
        }

        binding.btnCart.setOnClickListener {
            findNavController().navigate(R.id.action_catalogFragment_to_cartFragment)
        }

        binding.btnOrderHistory.setOnClickListener {
            findNavController().navigate(R.id.action_catalogFragment_to_orderHistoryFragment)
        }

        // Show/hide order history button based on login status
        lifecycleScope.launch {
            val userRut = sessionManager.userRut.first()
            binding.btnOrderHistory.visibility = if (userRut.isNullOrEmpty()) View.GONE else View.VISIBLE
        }
        
        // Sync products from API when catalog loads
        syncProductsFromApi()
    }
    
    private fun syncProductsFromApi() {
        lifecycleScope.launch {
            try {
                Log.d(TAG, "Requesting product sync from API...")
                val productRepository = ServiceLocator.provideProductRepository(requireContext())
                val success = productRepository.syncProductsFromApi()
                if (success) {
                    Log.d(TAG, "✅ Products synced from API")
                    // Los productos se actualizarán automáticamente vía LiveData
                } else {
                    Log.w(TAG, "⚠️ Using cached products (offline mode or API unavailable)")
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error syncing products: ${e.message}")
                // Continuar con productos en caché
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
