package com.example.projectpmob

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import com.example.projectpmob.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Updated ID based on the new layout design (MaterialCardView)
        binding.addExpenseCard.setOnClickListener {
            startActivity(Intent(this, TambahPengeluaran::class.java))
        }

        // Updated ID based on the new layout design (MaterialCardView)
        binding.viewSummaryCard.setOnClickListener {
            startActivity(Intent(this, SummaryActivity::class.java))
        }

        binding.viewMapCard.setOnClickListener {
            startActivity(Intent(this, MapActivity::class.java))
        }
    }
}