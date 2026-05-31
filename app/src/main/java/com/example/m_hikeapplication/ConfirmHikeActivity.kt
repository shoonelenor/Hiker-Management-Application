package com.example.m_hikeapplication.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.m_hikeapplication.database.HikeDBHelper
import com.example.m_hikeapplication.databinding.ActivityConfirmHikeBinding
import java.text.SimpleDateFormat
import java.util.*

class ConfirmHikeActivity : AppCompatActivity() {

    // Variables for confirmation screen
    private lateinit var binding: ActivityConfirmHikeBinding
    private lateinit var dbHelper: HikeDBHelper

    // Load screen and display
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConfirmHikeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = HikeDBHelper(this)

        displayHikeDetails()
        setupButtons()
    }

    // Show all hike data
    private fun displayHikeDetails() {
        // Get data from AddHikeActivity
        binding.tvConfirmName.text = intent.getStringExtra("name")
        binding.tvConfirmLocation.text = intent.getStringExtra("location")

        // date
        val date = intent.getLongExtra("date", 0)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        binding.tvConfirmDate.text = dateFormat.format(Date(date))

        binding.tvConfirmParking.text = if (intent.getBooleanExtra("parking", false)) "Yes" else "No"
        binding.tvConfirmLength.text = "${intent.getDoubleExtra("length", 0.0)} km"
        binding.tvConfirmDifficulty.text = intent.getStringExtra("difficulty")
        binding.tvConfirmEquipment.text = intent.getStringExtra("equipment")
        binding.tvConfirmDuration.text = "${intent.getDoubleExtra("duration", 0.0)} hours"
        binding.tvConfirmWater.text = if (intent.getBooleanExtra("water", false)) "Available" else "Not Available"

        val description = intent.getStringExtra("description")
        binding.tvConfirmDescription.text = if (description.isNullOrEmpty()) "No description" else description
    }

    // Handle button clicks
    private fun setupButtons() {
        // Go back to edit
        binding.btnBackToEdit.setOnClickListener {
            finish()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        // Save to database
        binding.btnConfirmSave.setOnClickListener {
            saveHike()
        }
    }

    // Save hike to database
    private fun saveHike() {
        val name = intent.getStringExtra("name") ?: ""
        val location = intent.getStringExtra("location") ?: ""
        val date = intent.getLongExtra("date", 0)
        val parking = intent.getBooleanExtra("parking", false)
        val length = intent.getDoubleExtra("length", 0.0)
        val difficulty = intent.getStringExtra("difficulty") ?: ""
        val description = intent.getStringExtra("description")
        val duration = intent.getDoubleExtra("duration", 0.0)
        val water = intent.getBooleanExtra("water", false)
        val equipment = intent.getStringExtra("equipment") ?: ""

        val id = dbHelper.insertHike(
            name, location, date, parking,
            length, difficulty, description, duration,
            water, equipment
        )

        if (id > 0) {
            Toast.makeText(this, "Hike saved successfully!", Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finish()
        } else {
            Toast.makeText(this, "Error saving hike", Toast.LENGTH_SHORT).show()
        }
    }
}
