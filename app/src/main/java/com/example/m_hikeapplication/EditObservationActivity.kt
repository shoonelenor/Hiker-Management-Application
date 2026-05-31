package com.example.m_hikeapplication.activities

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import com.example.m_hikeapplication.database.HikeDBHelper
import com.example.m_hikeapplication.databinding.ActivityEditObservationBinding
import com.example.m_hikeapplication.models.Observation
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class EditObservationActivity : AppCompatActivity() {

    // Variables for editing observation
    private lateinit var binding: ActivityEditObservationBinding
    private lateinit var dbHelper: HikeDBHelper
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var selectedTime: Long = 0
    private var observationId: Long = 0
    private var hasUnsavedChanges = false
    private var currentPhotoPath: String? = null
    private var currentLatitude: Double? = null
    private var currentLongitude: Double? = null

    private val LOCATION_PERMISSION_CODE = 100
    private val CAMERA_PERMISSION_CODE = 101

    // Handle camera photo result
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            displayPhoto()
            hasUnsavedChanges = true
        }
    }

    // Handle gallery photo selection
    private val selectPictureLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            savePhotoFromUri(it)
            displayPhoto()
            hasUnsavedChanges = true
        }
    }

    // Load screen and data
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditObservationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = HikeDBHelper(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        observationId = intent.getLongExtra("OBSERVATION_ID", 0)

        if (observationId == 0L) {
            Toast.makeText(this, "Error loading observation", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadObservationData()
        setupButtons()
        setupChangeDetection()
    }

    // Load existing observation data
    private fun loadObservationData() {
        val cursor = dbHelper.getObservationById(observationId)

        if (cursor.moveToFirst()) {
            val photoPathIndex = cursor.getColumnIndex(HikeDBHelper.OBS_PHOTO)
            val latitudeIndex = cursor.getColumnIndex(HikeDBHelper.OBS_LATITUDE)
            val longitudeIndex = cursor.getColumnIndex(HikeDBHelper.OBS_LONGITUDE)

            val observation = Observation(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(HikeDBHelper.OBS_ID)),
                hikeId = cursor.getLong(cursor.getColumnIndexOrThrow(HikeDBHelper.OBS_HIKE_ID)),
                observation = cursor.getString(cursor.getColumnIndexOrThrow(HikeDBHelper.OBS_TEXT)),
                timeOfObservation = cursor.getLong(cursor.getColumnIndexOrThrow(HikeDBHelper.OBS_TIME)),
                comments = cursor.getString(cursor.getColumnIndexOrThrow(HikeDBHelper.OBS_COMMENTS)),
                photoPath = if (photoPathIndex >= 0) cursor.getString(photoPathIndex) else null,
                latitude = if (latitudeIndex >= 0 && !cursor.isNull(latitudeIndex)) cursor.getDouble(latitudeIndex) else null,
                longitude = if (longitudeIndex >= 0 && !cursor.isNull(longitudeIndex)) cursor.getDouble(longitudeIndex) else null
            )

            binding.etObservation.setText(observation.observation)
            selectedTime = observation.timeOfObservation
            updateDateTimeDisplay()
            binding.etAdditionalComments.setText(observation.comments ?: "")

            currentPhotoPath = observation.photoPath
            if (currentPhotoPath != null && File(currentPhotoPath!!).exists()) {
                displayPhoto()
            }

            currentLatitude = observation.latitude
            currentLongitude = observation.longitude
            updateLocationDisplay()
        }
        cursor.close()
    }

    // Display photo preview
    private fun displayPhoto() {
        currentPhotoPath?.let { path ->
            if (File(path).exists()) {
                val bitmap = BitmapFactory.decodeFile(path)
                binding.ivPhoto.setImageBitmap(bitmap)
                binding.ivPhoto.visibility = android.view.View.VISIBLE
            }
        }
    }

    // Update location text display
    private fun updateLocationDisplay() {
        if (currentLatitude != null && currentLongitude != null) {
            binding.tvLocation.text = "📍 Location: ${String.format("%.4f", currentLatitude)}, ${String.format("%.4f", currentLongitude)}"
        } else {
            binding.tvLocation.text = "📍 Location: Not available"
        }
    }

    // Get current GPS location
    private fun getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_CODE
            )
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                currentLatitude = location.latitude
                currentLongitude = location.longitude
                updateLocationDisplay()
                hasUnsavedChanges = true
            }
        }
    }

    // Check camera permission granted
    private fun checkCameraPermission(): Boolean {
        return if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_CODE
            )
            false
        } else {
            true
        }
    }

    // Launch camera to take photo
    private fun takePhoto() {
        val photoFile = createImageFile()
        currentPhotoPath = photoFile.absolutePath

        val photoUri = FileProvider.getUriForFile(
            this,
            "com.example.m_hikeapplication.fileprovider",
            photoFile
        )

        takePictureLauncher.launch(photoUri)
    }

    // Open gallery for photo
    private fun selectPhotoFromGallery() {
        selectPictureLauncher.launch("image/*")
    }

    // Create temporary image file
    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("OBSERVATION_${timeStamp}_", ".jpg", storageDir)
    }

    // Save gallery photo to file
    private fun savePhotoFromUri(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)

            val photoFile = createImageFile()
            currentPhotoPath = photoFile.absolutePath

            val outputStream = FileOutputStream(photoFile)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            outputStream.close()
            inputStream?.close()
        } catch (e: Exception) {
            Toast.makeText(this, "Error saving photo", Toast.LENGTH_SHORT).show()
        }
    }

    // Track user text changes
    private fun setupChangeDetection() {
        binding.etObservation.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                hasUnsavedChanges = true
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        binding.etAdditionalComments.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                hasUnsavedChanges = true
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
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

        binding.btnSetDateTime.setOnClickListener {
            hasUnsavedChanges = true
            showDateTimePicker()
        }

        binding.btnUpdateLocation.setOnClickListener {
            getCurrentLocation()
        }

        binding.btnTakePhoto.setOnClickListener {
            if (checkCameraPermission()) {
                takePhoto()
            }
        }

        binding.btnSelectPhoto.setOnClickListener {
            selectPhotoFromGallery()
        }

        binding.btnUpdate.setOnClickListener {
            if (validateObservation()) {
                updateObservation()
            }
        }

        binding.btnCancel.setOnClickListener {
            if (hasUnsavedChanges) {
                showUnsavedChangesDialog()
            } else {
                finish()
            }
        }
    }

    // Show date and time picker
    private fun showDateTimePicker() {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = selectedTime

        DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, day)

                TimePickerDialog(
                    this,
                    { _, hour, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hour)
                        calendar.set(Calendar.MINUTE, minute)
                        selectedTime = calendar.timeInMillis
                        updateDateTimeDisplay()
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // Update date time text
    private fun updateDateTimeDisplay() {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        binding.btnSetDateTime.text = "📅 ${dateFormat.format(Date(selectedTime))}"
    }

    // Check observation text entered
    private fun validateObservation(): Boolean {
        if (binding.etObservation.text.isNullOrEmpty()) {
            binding.tilObservation.error = "Observation is required"
            return false
        }
        binding.tilObservation.error = null
        return true
    }

    // Save updated observation
    private fun updateObservation() {
        val observationText = binding.etObservation.text.toString()
        val comments = binding.etAdditionalComments.text.toString().ifEmpty { null }

        val success = dbHelper.updateObservation(
            observationId,
            observationText,
            selectedTime,
            comments,
            currentPhotoPath,
            currentLatitude,
            currentLongitude
        )

        if (success > 0) {
            Toast.makeText(this, "Observation updated successfully!", Toast.LENGTH_SHORT).show()
            hasUnsavedChanges = false
            setResult(RESULT_OK)
            finish()
        } else {
            Toast.makeText(this, "Error updating observation", Toast.LENGTH_SHORT).show()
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

    // Handle device back button
    override fun onBackPressed() {
        if (hasUnsavedChanges) {
            showUnsavedChangesDialog()
        } else {
            super.onBackPressed()
        }
    }
}
