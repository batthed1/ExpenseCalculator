package com.example.expensecalculator

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.expensecalculator.data.entities.Transaction
import com.example.expensecalculator.databinding.ActivityMainBinding
import com.example.expensecalculator.ui.add.AddTransactionActivity
import com.example.expensecalculator.ui.main.MainViewModel
import com.example.expensecalculator.ui.main.SwipeToDeleteCallback
import com.example.expensecalculator.ui.main.TransactionAdapter
import com.example.expensecalculator.ui.stats.StatisticsActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var sharedPreferences: SharedPreferences
    private var isDarkMode = false

    private val addTransactionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.getParcelableExtra<Transaction>("transaction")?.let {
                viewModel.insert(it)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("app_settings", MODE_PRIVATE)

        // Проверяем текущую тему
        isDarkMode = getThemeMode() == AppCompatDelegate.MODE_NIGHT_YES

        // Настройка RecyclerView
        setupRecyclerView()

        // Настройка кнопки переключения темы
        setupThemeToggle()

        // Настройка кнопки статистики
        setupStatisticsButton()

        // Привязываем ViewModel к UI
        viewModel.balance.observe(this) { balance ->
            binding.tvBalance.text = "Баланс: %.2f ₽".format(balance)
        }

        // Кнопка для перехода к экрану добавления операции
        binding.btnAddTransaction.setOnClickListener {
            val intent = Intent(this, AddTransactionActivity::class.java)
            addTransactionLauncher.launch(intent)
        }

        // Наблюдаем за списком операций
        viewModel.allTransactions.observe(this) { transactions ->
            transactionAdapter.submitList(transactions)
        }
    }

    private fun setupRecyclerView() {
        transactionAdapter = TransactionAdapter(this)
        transactionAdapter.onItemDeleteListener = { transaction ->
            viewModel.delete(transaction)
            Toast.makeText(this, "Операция удалена", Toast.LENGTH_SHORT).show()
        }

        binding.rvTransactions.layoutManager = LinearLayoutManager(this)
        binding.rvTransactions.adapter = transactionAdapter

        // Настройка свайпа для удаления
        val swipeHandler = SwipeToDeleteCallback(transactionAdapter)
        val itemTouchHelper = ItemTouchHelper(swipeHandler)
        itemTouchHelper.attachToRecyclerView(binding.rvTransactions)
    }

    private fun setupThemeToggle() {
        // Устанавливаем начальную иконку
        updateThemeIcon()

        // Обработчик нажатия на кнопку
        binding.btnThemeToggle.setOnClickListener {
            // Переключаем режим
            isDarkMode = !isDarkMode

            // Сохраняем новое состояние
            val newMode = if (isDarkMode) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }

            setThemeMode(newMode)

            // Обновляем иконку
            updateThemeIcon()

            // Перезагружаем активити для применения изменений темы
            recreate()
        }
    }

    private fun setupStatisticsButton() {
        binding.btnStatistics.setOnClickListener {
            val intent = Intent(this, StatisticsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun updateThemeIcon() {
        if (isDarkMode) {
            binding.btnThemeToggle.setImageDrawable(resources.getDrawable(R.drawable.ic_light_mode))
        } else {
            binding.btnThemeToggle.setImageDrawable(resources.getDrawable(R.drawable.ic_dark_mode))
        }
    }

    // Получение текущего режима темы
    private fun getThemeMode(): Int {
        return sharedPreferences.getInt("theme_mode", AppCompatDelegate.getDefaultNightMode())
    }

    // Сохранение режима темы
    private fun setThemeMode(mode: Int) {
        sharedPreferences.edit()
            .putInt("theme_mode", mode)
            .apply()

        AppCompatDelegate.setDefaultNightMode(mode)
    }

    override fun onResume() {
        super.onResume()
        // Принудительно устанавливаем тему при возобновлении активности
        AppCompatDelegate.setDefaultNightMode(getThemeMode())

        // Обновляем состояние переключателя
        isDarkMode = getThemeMode() == AppCompatDelegate.MODE_NIGHT_YES
        updateThemeIcon()
    }
}