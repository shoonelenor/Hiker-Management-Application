package com.example.m_hikeapplication.activities

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.m_hikeapplication.database.HikeDBHelper
import com.example.m_hikeapplication.databinding.ActivityAddHikeBinding
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.*

class AddHikeActivity : AppCompatActivity() {

    // Variables setup and initialization
    private lateinit var binding: ActivityAddHikeBinding
    private lateinit var dbHelper: HikeDBHelper
    private var selectedDate: Long = 0
    private var hasUnsavedChanges = false

    // Load screen and setup
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddHikeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = HikeDBHelper(this)

        setupDifficultySpinner()
        setupEquipmentChips()
        setupDatePicker()
        setupButtons()
        setupChangeDetection()
    }

    // Track user text changes
    private fun setupChangeDetection() {
        binding.etHikeName.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                hasUnsavedChanges = true
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        binding.etLocation.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                hasUnsavedChanges = true
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    // Create difficulty dropdown
    private fun setupDifficultySpinner() {
        val difficulties = arrayOf("Easy", "Moderate", "Hard")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, difficulties)
        binding.spinnerDifficulty.adapter = adapter
    }

    // Create equipment chips
    private fun setupEquipmentChips() {
        val equipment = listOf("Boots", "Water", "Map", "Compass", "First Aid", "Food", "Tent", "Sleeping Bag")

        for (item in equipment) {
            val chip = Chip(this)
            chip.text = item
            chip.isCheckable = true
            binding.chipGroupEquipment.addView(chip)
        }
    }

    // Create date picker
    private fun setupDatePicker() {
        binding.btnSelectDate.setOnClickListener {
            hasUnsavedChanges = true
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    selectedDate = calendar.timeInMillis

                    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    binding.btnSelectDate.text = dateFormat.format(Date(selectedDate))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    // Setup button click listeners
    private fun setupButtons() {
        binding.btnBack.setOnClickListener {
            if (hasUnsavedChanges) {
                showUnsavedChangesDialog()
            } else {
                finish()
            }
        }

        binding.btnSave.setOnClickListener {
            if (validateForm()) {
                showConfirmScreen()
            }
        }

        binding.btnClear.setOnClickListener {
            clearAllFields()
        }
    }

    // Reset all form fields
    private fun clearAllFields() {
        binding.etHikeName.text?.clear()
        binding.etLocation.text?.clear()
        binding.etLength.text?.clear()
        binding.etDuration.text?.clear()
        binding.etDescription.text?.clear()
        binding.btnSelectDate.text = "Select Date *"
        selectedDate = 0
        binding.rgParking.clearCheck()
        binding.rgWater.clearCheck()
        binding.spinnerDifficulty.setSelection(0)

        for (i in 0 until binding.chipGroupEquipment.childCount) {
            val chip = binding.chipGroupEquipment.getChildAt(i) as Chip
            chip.isChecked = false
        }

        hasUnsavedChanges = false
        Toast.makeText(this, "All fields cleared", Toast.LENGTH_SHORT).show()
    }

    // Show unsaved changes alert
    private fun showUnsavedChangesDialog() {
        AlertDialog.Builder(this)
            .setTitle("Unsaved Changes")
            .setMessage("You have unsaved changes. Do you want to discard them?")
            .setPositiveButton("Discard") { _, _ ->
                finish()
            }
            .setNegativeButton("Keep Editing", null)
            .show()
    }

    // Validate all required fields
    private fun validateForm(): Boolean {
        var isValid = true

        if (binding.etHikeName.text.isNullOrEmpty()) {
            binding.tilHikeName.error = "Name is required"
            isValid = false
        } else {
            binding.tilHikeName.error = null
        }

        if (binding.etLocation.text.isNullOrEmpty()) {
            binding.tilLocation.error = "Location is required"
            isValid = false
        } else {
            binding.tilLocation.error = null
        }

        if (selectedDate == 0L) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        if (binding.etLength.text.isNullOrEmpty()) {
            binding.tilLength.error = "Length is required"
            isValid = false
        } else {
            binding.tilLength.error = null
        }

        if (binding.etDuration.text.isNullOrEmpty()) {
            binding.tilDuration.error = "Duration is required"
            isValid = false
        } else {
            binding.tilDuration.error = null
        }

        if (binding.rgParking.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Please select parking availability", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        if (binding.rgWater.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Please select water availability", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        return isValid
    }

    // Send data to confirm screen
    private fun showConfirmScreen() {
        val intent = Intent(this, ConfirmHikeActivity::class.java)

        intent.putExtra("name", binding.etHikeName.text.toString())
        intent.putExtra("location", binding.etLocation.text.toString())
        intent.putExtra("date", selectedDate)
        intent.putExtra("parking", binding.rbParkingYes.isChecked)
        intent.putExtra("length", binding.etLength.text.toString().toDouble())
        intent.putExtra("difficulty", binding.spinnerDifficulty.selectedItem.toString())
        intent.putExtra("description", binding.etDescription.text.toString())
        intent.putExtra("duration", binding.etDuration.text.toString().toDouble())
        intent.putExtra("water", binding.rbWaterYes.isChecked)
        intent.putExtra("equipment", getSelectedEquipment())

        startActivityForResult(intent, 100)
    }

    // Check if save successful
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            hasUnsavedChanges = false
            finish()
        }
    }

    // Get selected equipment
    private fun getSelectedEquipment(): String {
        val selected = mutableListOf<String>()
        for (i in 0 until binding.chipGroupEquipment.childCount) {
            val chip = binding.chipGroupEquipment.getChildAt(i) as Chip
            if (chip.isChecked) {
                selected.add(chip.text.toString())
            }
        }
        return selected.joinToString(", ")
    }

    // Handle device back button
    override fun onBackPressed() {
        if (hasUnsavedChanges) {
            showUnsavedChangesDialog()
        } else {
            super.onBackPressed()
        }
    }
}
