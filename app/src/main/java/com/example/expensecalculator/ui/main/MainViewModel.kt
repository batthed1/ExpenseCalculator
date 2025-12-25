package com.example.expensecalculator.ui.main

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.expensecalculator.data.AppDatabase
import com.example.expensecalculator.data.entities.CategoryTotal
import com.example.expensecalculator.data.entities.DayTotal
import com.example.expensecalculator.data.entities.Transaction
import com.example.expensecalculator.data.repositories.TransactionRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TransactionRepository
    private val TAG = "MainViewModel"

    val allTransactions: LiveData<List<Transaction>>
    val balance: LiveData<Double>
    val expensesByCategory: LiveData<List<CategoryTotal>>
    val expensesByDay: LiveData<List<DayTotal>>

    init {
        val dao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(dao)

        allTransactions = repository.allTransactions.asLiveData()

        balance = repository.totalIncome.combine(repository.totalExpenses) { income, expenses ->
            Log.d(TAG, "Подсчёт баланса: доход=$income, расходы=$expenses")
            income - expenses
        }.asLiveData()

        // Инициализируем статистику ПОСЛЕ инициализации repository
        expensesByCategory = repository.expensesByCategory.asLiveData()
        expensesByDay = repository.expensesByDay.asLiveData()
    }

    fun insert(transaction: Transaction) {
        viewModelScope.launch {
            repository.insert(transaction)
            Log.d(TAG, "Транзакция добавлена: $transaction")
        }
    }

    fun delete(transaction: Transaction) {
        viewModelScope.launch {
            repository.delete(transaction)
            Log.d(TAG, "Транзакция удалена: $transaction")
        }
    }
}