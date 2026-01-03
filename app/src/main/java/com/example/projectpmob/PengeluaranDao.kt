package com.example.projectpmob

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.lifecycle.LiveData
import java.util.Date

@Dao
interface ExpenseDao {
    @Insert
    suspend fun insertExpense(expense: Expense)

    @Query("SELECT * FROM Pengeluaran WHERE date >= :startOfDay AND date < :endOfDay")
    fun getExpensesForDay(startOfDay: Date, endOfDay: Date): LiveData<List<Expense>>

    @Query("SELECT * FROM Pengeluaran WHERE date >= :startOfMonth AND date < :endOfMonth")
    fun getExpensesForMonth(startOfMonth: Date, endOfMonth: Date): LiveData<List<Expense>>

    @Query("SELECT * FROM Pengeluaran")
    fun getAllExpenses(): LiveData<List<Expense>>
}