package com.example.expensecalculator.ui.stats

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.expensecalculator.databinding.ActivityStatisticsBinding
import com.example.expensecalculator.ui.main.MainViewModel
import com.example.expensecalculator.data.entities.CategoryTotal
import com.example.expensecalculator.data.entities.DayTotal
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.components.Legend
import java.util.Locale

class StatisticsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatisticsBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatisticsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupCharts()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupCharts() {
        viewModel.expensesByCategory.observe(this) { data ->
            setupCategoryChart(data)
        }

        viewModel.expensesByDay.observe(this) { data ->
            setupSpendingChart(data)
        }
    }

    private fun setupCategoryChart(data: List<CategoryTotal>) {
        if (data.isEmpty()) {
            binding.pieChart.description.text = "Нет данных для отображения"
            return
        }

        // Полностью отключаем описание диаграммы
        binding.pieChart.description.isEnabled = false

        // Настройка легенды
        binding.pieChart.legend.textColor = Color.WHITE
        binding.pieChart.legend.textSize = 12f
        binding.pieChart.legend.form = Legend.LegendForm.CIRCLE
        binding.pieChart.legend.isEnabled = true

        val entries = convertCategoryData(data)
        val dataSet = PieDataSet(entries, "Категории расходов")
        dataSet.colors = listOf(
            Color.parseColor("#FF6384"),
            Color.parseColor("#36A2EB"),
            Color.parseColor("#FFCE56"),
            Color.parseColor("#4BC0C0"),
            Color.parseColor("#9966FF"),
            Color.parseColor("#FF9F43")
        )
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = 12f

        val pieData = PieData(dataSet)
        binding.pieChart.data = pieData
        binding.pieChart.setHoleColor(Color.TRANSPARENT)
        binding.pieChart.setTransparentCircleColor(Color.TRANSPARENT)
        binding.pieChart.animateY(1000)
        binding.pieChart.invalidate()
    }

    private fun setupSpendingChart(data: List<DayTotal>) {
        if (data.isEmpty()) {
            binding.pieChart2.description.text = "Нет данных для отображения"
            return
        }

        // Полностью отключаем описание диаграммы
        binding.pieChart2.description.isEnabled = false

        // Настройка легенды
        binding.pieChart2.legend.textColor = Color.WHITE
        binding.pieChart2.legend.textSize = 12f
        binding.pieChart2.legend.form = Legend.LegendForm.CIRCLE
        binding.pieChart2.legend.isEnabled = true

        val entries = convertDayData(data)
        val dataSet = PieDataSet(entries, "Расходы по дням")
        dataSet.colors = listOf(
            Color.parseColor("#FF6384"),
            Color.parseColor("#36A2EB"),
            Color.parseColor("#FFCE56"),
            Color.parseColor("#4BC0C0"),
            Color.parseColor("#9966FF"),
            Color.parseColor("#FF9F43")
        )
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = 12f

        val pieData = PieData(dataSet)
        binding.pieChart2.data = pieData
        binding.pieChart2.setHoleColor(Color.TRANSPARENT)
        binding.pieChart2.setTransparentCircleColor(Color.TRANSPARENT)
        binding.pieChart2.animateY(1000)
        binding.pieChart2.invalidate()
    }

    private fun convertCategoryData(data: List<CategoryTotal>): List<PieEntry> {
        return data.map { transaction ->
            val formattedCategory = formatCategoryName(transaction.category)
            PieEntry(transaction.total.toFloat(), formattedCategory)
        }
    }

    private fun convertDayData(data: List<DayTotal>): List<PieEntry> {
        val dayNames = arrayOf("Вс", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб")
        return data.map { transaction ->
            val dayIndex = transaction.day.toIntOrNull() ?: 0
            val dayName = if (dayIndex in dayNames.indices) dayNames[dayIndex] else "Другой"
            PieEntry(transaction.total.toFloat(), dayName)
        }
    }

    private fun formatCategoryName(category: String): String {
        if (category.isEmpty()) return category

        return if (category.length > 0) {
            category[0].uppercase() + category.substring(1)
        } else {
            category
        }
    }
}