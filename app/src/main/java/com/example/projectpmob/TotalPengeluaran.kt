package com.example.projectpmob

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.projectpmob.databinding.TotalBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class SummaryActivity : AppCompatActivity() {
    private lateinit var binding: TotalBinding
    private lateinit var viewModel: ExpenseViewModel
    private var selectedDate: Date = Date() // Default to today

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TotalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.getDatabase(this)
        viewModel = ViewModelProvider(this, ExpenseViewModelFactory(database.expenseDao()))[ExpenseViewModel::class.java]

        val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        val dailyFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())

        // Initial setup for today
        updateUI(rupiahFormat, dailyFormat)

        // Observe LiveData (using property access syntax)
        viewModel.dailyTotal.observe(this) { total ->
            val amount = total ?: 0.0
            binding.dailyTotalTextView.text = rupiahFormat.format(amount)
        }
        
        viewModel.getMonthlyTotal().observe(this) { total ->
             val amount = total ?: 0.0
             binding.monthlyTotalTextView.text = rupiahFormat.format(amount)
        }

        binding.datePickerButton.setOnClickListener {
            showDatePicker(dailyFormat, rupiahFormat)
        }
    }

    private fun showDatePicker(dateFormat: SimpleDateFormat, currencyFormat: NumberFormat) {
        val calendar = Calendar.getInstance()
        calendar.time = selectedDate
        
        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val newCalendar = Calendar.getInstance()
                newCalendar.set(year, month, dayOfMonth)
                selectedDate = newCalendar.time
                
                // Update ViewModel filter
                viewModel.setFilterDate(selectedDate)
                
                // Update UI text
                updateUI(currencyFormat, dateFormat)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun updateUI(currencyFormat: NumberFormat, dateFormat: SimpleDateFormat) {
        binding.dailyDateTextView.text = "DAILY EXPENSES (${dateFormat.format(selectedDate)})"
    }
}