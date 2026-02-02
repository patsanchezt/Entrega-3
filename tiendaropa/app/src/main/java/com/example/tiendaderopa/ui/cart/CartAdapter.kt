package com.example.tiendaderopa.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.tiendaderopa.data.model.Product
import com.example.tiendaderopa.databinding.ItemCartBinding

class CartAdapter(
    private val onRemoveClick: (Long) -> Unit,
    private val onQuantityChange: (Long, Int) -> Unit
) : ListAdapter<Pair<Product, Int>, CartAdapter.CartViewHolder>(CartDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CartViewHolder(
        private val binding: ItemCartBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Pair<Product, Int>) {
            val (product, quantity) = item
            binding.tvProductName.text = product.name
            binding.tvProductPrice.text = "$${product.price}"
            binding.tvQuantity.text = quantity.toString()
            binding.tvSubtotal.text = "Subtotal: $${product.price * quantity}"

            binding.btnRemove.setOnClickListener {
                onRemoveClick(product.id)
            }

            binding.btnIncrease.setOnClickListener {
                if (quantity < product.stock) {
                    onQuantityChange(product.id, quantity + 1)
                }
            }

            binding.btnDecrease.setOnClickListener {
                if (quantity > 1) {
                    onQuantityChange(product.id, quantity - 1)
                }
            }
        }
    }

    private class CartDiffCallback : DiffUtil.ItemCallback<Pair<Product, Int>>() {
        override fun areItemsTheSame(
            oldItem: Pair<Product, Int>,
            newItem: Pair<Product, Int>
        ): Boolean {
            return oldItem.first.id == newItem.first.id
        }

        override fun areContentsTheSame(
            oldItem: Pair<Product, Int>,
            newItem: Pair<Product, Int>
        ): Boolean {
            return oldItem == newItem
        }
    }
}
