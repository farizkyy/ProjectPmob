package com.example.projectpmob

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.projectpmob.databinding.TambahPengeluaranBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TambahPengeluaran : AppCompatActivity() {
    private lateinit var binding: TambahPengeluaranBinding
    private lateinit var viewModel: ExpenseViewModel
    private var selectedDate: Date = Date() // Default to current date/time

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = TambahPengeluaranBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.getDatabase(this)
        viewModel = ViewModelProvider(this, ExpenseViewModelFactory(database.expenseDao()))[ExpenseViewModel::class.java]

        val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
        binding.dateButton.text = "Date: ${dateFormat.format(selectedDate)}"

        binding.dateButton.setOnClickListener {
            showDatePicker(dateFormat)
        }

        binding.saveButton.setOnClickListener {
            val amount = binding.amountEditText.text.toString().toDoubleOrNull() ?: 0.0
            val category = binding.categorySpinner.selectedItem.toString()
            // Pass the selectedDate to the addExpense function
            viewModel.addExpense(amount, category, selectedDate)
            finish()
        }
    }

    private fun showDatePicker(dateFormat: SimpleDateFormat) {
        val calendar = Calendar.getInstance()
        calendar.time = selectedDate

        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val newCalendar = Calendar.getInstance()
                newCalendar.set(year, month, dayOfMonth)
                selectedDate = newCalendar.time
                binding.dateButton.text = "Date: ${dateFormat.format(selectedDate)}"
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }
}