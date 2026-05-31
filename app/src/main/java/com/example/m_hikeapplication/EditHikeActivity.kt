package com.example.m_hikeapplication.activities

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.m_hikeapplication.database.HikeDBHelper
import com.example.m_hikeapplication.databinding.ActivityEditHikeBinding
import com.example.m_hikeapplication.models.Hike
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.*

class EditHikeActivity : AppCompatActivity() {

    // Variables for editing hike
    private lateinit var binding: ActivityEditHikeBinding
    private lateinit var dbHelper: HikeDBHelper
    private var selectedDate: Long = 0
    private var originalHike: Hike? = null  // ← CHANGED: Store full Hike object instead of just ID
    private var hasUnsavedChanges = false

    // Load screen and data
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditHikeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = HikeDBHelper(this)

        // ← CHANGED: Receive full Hike object from Parcelize
        originalHike = intent.getParcelableExtra<Hike>("HIKE_OBJECT")

        if (originalHike != null) {
            setupDifficultySpinner()
            setupEquipmentChips()
            setupDatePicker()
            loadHikeData()
            setupButtons()
            setupChangeDetection()
        } else {
            Toast.makeText(this, "Error loading hike", Toast.LENGTH_SHORT).show()
            finish()
        }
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

    // Load existing hike data
    private fun loadHikeData() {
        // ← CHANGED: Use originalHike object directly instead of querying DB
        originalHike?.let { hike ->
            // Fill form with data
            binding.etHikeName.setText(hike.name)
            binding.etLocation.setText(hike.location)

            selectedDate = hike.date
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            binding.btnSelectDate.text = dateFormat.format(Date(selectedDate))

            if (hike.parkingAvailable) {
                binding.rbParkingYes.isChecked = true
            } else {
                binding.rbParkingNo.isChecked = true
            }

            binding.etLength.setText(hike.length.toString())

            val difficulties = arrayOf("Easy", "Moderate", "Hard")
            val difficultyIndex = difficulties.indexOf(hike.difficulty)
            if (difficultyIndex >= 0) {
                binding.spinnerDifficulty.setSelection(difficultyIndex)
            }

            binding.etDescription.setText(hike.description ?: "")
            binding.etDuration.setText(hike.duration.toString())

            if (hike.waterAvailable) {
                binding.rbWaterYes.isChecked = true
            } else {
                binding.rbWaterNo.isChecked = true
            }

            // Check equipment chips
            val selectedEquipment = hike.equipment.split(", ")
            for (i in 0 until binding.chipGroupEquipment.childCount) {
                val chip = binding.chipGroupEquipment.getChildAt(i) as Chip
                if (selectedEquipment.contains(chip.text.toString())) {
                    chip.isChecked = true
                }
            }
        }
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

        binding.etLength.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                hasUnsavedChanges = true
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        binding.etDescription.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                hasUnsavedChanges = true
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        binding.etDuration.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                hasUnsavedChanges = true
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    // Create date picker dialog
    private fun setupDatePicker() {
        binding.btnSelectDate.setOnClickListener {
            hasUnsavedChanges = true
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = selectedDate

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

    // Handle button clicks
    private fun setupButtons() {
        binding.btnBack.setOnClickListener {
            if (hasUnsavedChanges) {
                showUnsavedChangesDialog()
            } else {
                finish()
            }
        }

        binding.btnUpdate.setOnClickListener {
            if (validateForm()) {
                updateHike()
            }
        }

        binding.btnClear.setOnClickListener {
            showClearConfirmationDialog()
        }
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

    // Confirm before clearing fields
    private fun showClearConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Clear All Fields?")
            .setMessage("This will clear all the fields. Are you sure?")
            .setPositiveButton("Clear") { _, _ ->
                clearAllFields()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // Reset all form fields
    private fun clearAllFields() {
        binding.etHikeName.text?.clear()
        binding.etLocation.text?.clear()
        binding.btnSelectDate.text = "Select Date *"
        selectedDate = 0
        binding.rgParking.clearCheck()
        binding.etLength.text?.clear()
        binding.spinnerDifficulty.setSelection(0)
        binding.etDescription.text?.clear()
        binding.etDuration.text?.clear()
        binding.rgWater.clearCheck()

        for (i in 0 until binding.chipGroupEquipment.childCount) {
            val chip = binding.chipGroupEquipment.getChildAt(i) as Chip
            chip.isChecked = false
        }

        hasUnsavedChanges = true
        Toast.makeText(this, "All fields cleared", Toast.LENGTH_SHORT).show()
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

    // Save updated hike
    private fun updateHike() {
        originalHike?.let { hike ->
            val name = binding.etHikeName.text.toString()
            val location = binding.etLocation.text.toString()
            val parkingAvailable = binding.rbParkingYes.isChecked
            val length = binding.etLength.text.toString().toDouble()
            val difficulty = binding.spinnerDifficulty.selectedItem.toString()
            val description = binding.etDescription.text.toString().ifEmpty { null }
            val duration = binding.etDuration.text.toString().toDouble()
            val waterAvailable = binding.rbWaterYes.isChecked
            val equipment = getSelectedEquipment()

            val success = dbHelper.updateHike(
                hike.id, name, location, selectedDate, parkingAvailable,
                length, difficulty, description, duration,
                waterAvailable, equipment
            )

            if (success > 0) {
                // ← CHANGED: Create updated Hike object and send back as result
                val updatedHike = hike.copy(
                    name = name,
                    location = location,
                    date = selectedDate,
                    parkingAvailable = parkingAvailable,
                    length = length,
                    difficulty = difficulty,
                    description = description,
                    duration = duration,
                    waterAvailable = waterAvailable,
                    equipment = equipment
                )

                val intent = Intent()
                intent.putExtra("UPDATED_HIKE", updatedHike)
                setResult(RESULT_OK, intent)

                Toast.makeText(this, "Hike updated successfully!", Toast.LENGTH_SHORT).show()
                hasUnsavedChanges = false
                finish()
            } else {
                Toast.makeText(this, "Error updating hike", Toast.LENGTH_SHORT).show()
            }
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