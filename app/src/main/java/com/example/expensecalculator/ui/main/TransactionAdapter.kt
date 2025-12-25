package com.example.expensecalculator.ui.main

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.expensecalculator.data.entities.Transaction
import com.example.expensecalculator.databinding.ItemTransactionBinding
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter(val context: Context) : ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder>(TRANSACTIONS_COMPARATOR) {

    var onItemDeleteListener: ((Transaction) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun getTransactionAt(position: Int): Transaction {
        return getItem(position)
    }

    fun onItemSwiped(position: Int) {
        val transaction = getItem(position)
        onItemDeleteListener?.invoke(transaction)
    }

    class TransactionViewHolder(private val binding: ItemTransactionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(transaction: Transaction) {
            binding.tvDescription.text = transaction.description
            binding.tvCategory.text = transaction.category.capitalize(Locale.getDefault())

            val amountText = if (transaction.type == "income") {
                "+%.2f ₽".format(transaction.amount)
            } else {
                "-%.2f ₽".format(transaction.amount)
            }
            binding.tvAmount.text = amountText
            binding.tvAmount.setTextColor(
                if (transaction.type == "income") 0xFF4CAF50.toInt() else 0xFFE53935.toInt()
            )

            val sdf = SimpleDateFormat("HH:mm dd.MM", Locale.getDefault())
            binding.tvDate.text = sdf.format(Date(transaction.timestamp))
        }
    }

    companion object {
        private val TRANSACTIONS_COMPARATOR = object : DiffUtil.ItemCallback<Transaction>() {
            override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
                return oldItem == newItem
            }
        }
    }
}