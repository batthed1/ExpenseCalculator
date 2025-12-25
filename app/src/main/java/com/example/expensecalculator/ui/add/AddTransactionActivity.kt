package com.example.expensecalculator.ui.add

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.expensecalculator.data.entities.Transaction
import com.example.expensecalculator.databinding.ActivityAddTransactionBinding
import java.util.*

class AddTransactionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTransactionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Настройка Toolbar
        val toolbar: Toolbar = binding.toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        // Обработчик кнопки "Назад"
        toolbar.setNavigationOnClickListener {
            finish() // Закрываем текущую активити
        }

        binding.btnSave.setOnClickListener {
            val amount = binding.etAmount.text.toString().toDoubleOrNull() ?: 0.0
            val type = if (binding.spinnerType.selectedItemPosition == 0) "income" else "expense"
            val category = binding.spinnerCategory.selectedItem.toString().lowercase()
            val description = binding.etDescription.text.toString()
            val timestamp = System.currentTimeMillis()

            val transaction = Transaction(
                amount = amount,
                type = type,
                category = category,
                description = description,
                timestamp = timestamp
            )

            val resultIntent = Intent().apply {
                putExtra("transaction", transaction)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }
}