package com.example.tiendaderopa.ui.manager

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tiendaderopa.ViewModelFactory
import com.example.tiendaderopa.data.model.Product
import com.example.tiendaderopa.databinding.FragmentManagerBinding
import com.example.tiendaderopa.databinding.FragmentManagerProductFormBinding
import com.example.tiendaderopa.viewmodel.ProductViewModel

class ManagerFragment : Fragment() {
    private var _binding: FragmentManagerBinding? = null
    private val binding get() = _binding!!
    private var _formBinding: FragmentManagerProductFormBinding? = null
    private val formBinding get() = _formBinding!!
    private val productViewModel: ProductViewModel by viewModels {
        ViewModelFactory(requireContext())
    }
    private lateinit var adapter: ManagerProductAdapter
    private var editingProduct: Product? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentManagerBinding.inflate(inflater, container, false)
        _formBinding = FragmentManagerProductFormBinding.bind(binding.productFormContainer.getChildAt(0))
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ManagerProductAdapter(
            onEditClick = { product ->
                showProductForm(product)
            },
            onDeleteClick = { product ->
                productViewModel.deleteProduct(product)
                Toast.makeText(context, "Producto eliminado", Toast.LENGTH_SHORT).show()
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        productViewModel.allProducts.observe(viewLifecycleOwner) { products ->
            adapter.submitList(products)
        }

        binding.btnShowForm.setOnClickListener {
            if (binding.productFormContainer.visibility == View.VISIBLE) {
                hideProductForm()
            } else {
                showProductForm(null)
            }
        }

        formBinding.btnSaveProduct.setOnClickListener {
            saveProduct()
        }
        
        // Check if we should show the form immediately (from action bar button)
        if (arguments?.getBoolean("showForm") == true) {
            showProductForm(null)
            // Clear the argument so it doesn't trigger again
            arguments?.remove("showForm")
        }
    }
    
    // Public method to show form from action bar
    fun showFormFromActionBar() {
        if (binding.productFormContainer.visibility != View.VISIBLE) {
            showProductForm(null)
        }
    }

    private fun showProductForm(product: Product?) {
        editingProduct = product
        binding.productFormContainer.visibility = View.VISIBLE
        binding.btnShowForm.text = "Cancelar"

        if (product != null) {
            // Edit mode
            formBinding.etProductName.setText(product.name)
            formBinding.etProductDescription.setText(product.description)
            formBinding.etProductPrice.setText(product.price.toString())
            formBinding.etProductStock.setText(product.stock.toString())
            formBinding.etProductCategory.setText(product.category)
            formBinding.btnSaveProduct.text = "Actualizar"
        } else {
            // Add mode
            clearForm()
            formBinding.btnSaveProduct.text = "Guardar"
        }
    }

    private fun hideProductForm() {
        binding.productFormContainer.visibility = View.GONE
        binding.btnShowForm.text = "Agregar Producto"
        editingProduct = null
        clearForm()
    }

    private fun clearForm() {
        formBinding.etProductName.setText("")
        formBinding.etProductDescription.setText("")
        formBinding.etProductPrice.setText("")
        formBinding.etProductStock.setText("")
        formBinding.etProductCategory.setText("")
    }

    private fun saveProduct() {
        val name = formBinding.etProductName.text.toString().trim()
        val description = formBinding.etProductDescription.text.toString().trim()
        val priceStr = formBinding.etProductPrice.text.toString().trim()
        val stockStr = formBinding.etProductStock.text.toString().trim()
        val category = formBinding.etProductCategory.text.toString().trim()

        if (name.isEmpty() || description.isEmpty() || priceStr.isEmpty() || 
            stockStr.isEmpty() || category.isEmpty()) {
            Toast.makeText(context, "Complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull()
        val stock = stockStr.toIntOrNull()

        if (price == null || price <= 0) {
            Toast.makeText(context, "Precio inválido", Toast.LENGTH_SHORT).show()
            return
        }

        if (stock == null || stock < 0) {
            Toast.makeText(context, "Stock inválido", Toast.LENGTH_SHORT).show()
            return
        }

        val product = if (editingProduct != null) {
            // Update existing product
            editingProduct!!.copy(
                name = name,
                description = description,
                price = price,
                stock = stock,
                category = category
            )
        } else {
            // Create new product
            Product(
                name = name,
                description = description,
                price = price,
                stock = stock,
                category = category
            )
        }

        if (editingProduct != null) {
            productViewModel.updateProduct(product)
            Toast.makeText(context, "Producto actualizado", Toast.LENGTH_SHORT).show()
        } else {
            productViewModel.insertProduct(product)
            Toast.makeText(context, "Producto agregado", Toast.LENGTH_SHORT).show()
        }

        hideProductForm()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        _formBinding = null
    }
}
