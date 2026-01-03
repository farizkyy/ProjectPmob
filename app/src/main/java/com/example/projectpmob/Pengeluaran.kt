package com.example.projectpmob

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "Pengeluaran")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val category: String,
    val date: Date = Date(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val imageUrl: String? = null // Added field for Cloudinary Image URL
)