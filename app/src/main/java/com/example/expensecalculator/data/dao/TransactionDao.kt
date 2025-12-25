package com.example.expensecalculator.data.dao

import androidx.room.*
import com.example.expensecalculator.data.entities.CategoryTotal
import com.example.expensecalculator.data.entities.DayTotal
import com.example.expensecalculator.data.entities.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE type = 'income'")
    fun getTotalIncome(): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE type = 'expense'")
    fun getTotalExpenses(): Flow<Double>

    // Статистика по категориям
    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE type = 'expense' GROUP BY category")
    fun getExpensesByCategory(): Flow<List<CategoryTotal>>

    // Статистика по дням недели
    @Query("SELECT strftime('%w', timestamp/1000, 'unixepoch') as day, SUM(amount) as total FROM transactions WHERE type = 'expense' GROUP BY day")
    fun getExpensesByDay(): Flow<List<DayTotal>>
}