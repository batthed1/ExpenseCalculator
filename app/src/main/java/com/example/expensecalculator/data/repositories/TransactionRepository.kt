package com.example.expensecalculator.data.repositories

import android.util.Log
import com.example.expensecalculator.data.dao.TransactionDao
import com.example.expensecalculator.data.entities.CategoryTotal
import com.example.expensecalculator.data.entities.DayTotal
import com.example.expensecalculator.data.entities.Transaction
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val transactionDao: TransactionDao) {
    private val TAG = "TransactionRepository"

    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()
    val totalIncome: Flow<Double> = transactionDao.getTotalIncome()
    val totalExpenses: Flow<Double> = transactionDao.getTotalExpenses()
    val expensesByCategory: Flow<List<CategoryTotal>> = transactionDao.getExpensesByCategory()
    val expensesByDay: Flow<List<DayTotal>> = transactionDao.getExpensesByDay()

    suspend fun insert(transaction: Transaction) {
        try {
            transactionDao.insert(transaction)
            Log.d(TAG, "Успешно сохранена операция: $transaction")
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка сохранения операции: ${e.message}", e)
        }
    }

    suspend fun delete(transaction: Transaction) {
        try {
            transactionDao.delete(transaction)
            Log.d(TAG, "Успешно удалена операция: $transaction")
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка удаления операции: ${e.message}", e)
        }
    }
}