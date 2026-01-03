package com.example.projectpmob

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

class ExpenseViewModel(private val dao: ExpenseDao) : ViewModel() {

    private val _filterDate = MutableLiveData<Date>(Date())

    val dailyTotal: LiveData<Double> = _filterDate.switchMap { date ->
        val calendar = Calendar.getInstance()
        calendar.time = date
        
        val startOfDay = calendar.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
        
        val endOfDay = calendar.apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.time
        
        dao.getExpensesForDay(startOfDay, endOfDay).map { expenses ->
            expenses.sumOf { it.amount }
        }
    }

    val allExpenses: LiveData<List<Expense>> = dao.getAllExpenses()

    fun setFilterDate(date: Date) {
        _filterDate.value = date
    }

    fun addExpense(
        amount: Double, 
        category: String, 
        date: Date, 
        latitude: Double? = null, 
        longitude: Double? = null,
        imageUrl: String? = null
    ) {
        viewModelScope.launch {
            dao.insertExpense(Expense(
                amount = amount, 
                category = category, 
                date = date, 
                latitude = latitude, 
                longitude = longitude,
                imageUrl = imageUrl
            ))
        }
    }

    fun getMonthlyTotal(): LiveData<Double> {
        val calendar = Calendar.getInstance()
        val startOfMonth = calendar.apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.time
        val endOfMonth = calendar.apply {
            add(Calendar.MONTH, 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.time
        return dao.getExpensesForMonth(startOfMonth, endOfMonth).map { expenses ->
            expenses.sumOf { it.amount }
        }
    }
}