package com.example.m_hikeapplication.activities

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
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
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.m_hikeapplication.adapters.ObservationAdapter
import com.example.m_hikeapplication.database.HikeDBHelper
import com.example.m_hikeapplication.databinding.ActivityAddObservationBinding
import com.example.m_hikeapplication.models.Observation
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class AddObservationActivity : AppCompatActivity() {

    // Variables
    private lateinit var binding: ActivityAddObservationBinding
    private lateinit var dbHelper: HikeDBHelper
    private lateinit var adapter: ObservationAdapter
    private val observations = mutableListOf<Observation>()

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var hikeId: Long = 0
    private var selectedTime: Long = System.currentTimeMillis()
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
        }
    }

    // Handle gallery photo selection
    private val selectPictureLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            savePhotoFromUri(it)
            displayPhoto()
        }
    }

    // Load screen and initialize
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddObservationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = HikeDBHelper(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        hikeId = intent.getLongExtra("HIKE_ID", 0)

        if (hikeId == 0L) {
            finish()
            return
        }

        setupRecyclerView()
        setupButtons()
        updateDateTimeDisplay()
        loadObservations()
        getCurrentLocation()
    }

    // Setup observation list
    private fun setupRecyclerView() {
        adapter = ObservationAdapter(
            observations = observations,
            onEditClick = { observation ->
                val intent = Intent(this, EditObservationActivity::class.java)
                intent.putExtra("OBSERVATION_ID", observation.id)
                startActivityForResult(intent, 300)
            },
            onDeleteClick = { observation ->
                showDeleteConfirmation(observation)
            }
        )

        binding.recyclerViewObservations.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewObservations.adapter = adapter
    }

    // Auto-detect GPS location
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
                binding.tvLocation.text = "📍 Location: ${location.latitude}, ${location.longitude}"
            } else {
                binding.tvLocation.text = "📍 Location: Unable to detect"
            }
        }.addOnFailureListener {
            binding.tvLocation.text = "📍 Location: Error detecting"
        }
    }

    // Handle all button clicks
    private fun setupButtons() {
        binding.btnSetDateTime.setOnClickListener {
            showDateTimePicker()
        }

        binding.btnTakePhoto.setOnClickListener {
            if (checkCameraPermission()) {
                takePhoto()
            }
        }

        binding.btnSelectPhoto.setOnClickListener {
            selectPhotoFromGallery()
        }

        binding.btnAddObservation.setOnClickListener {
            if (validateObservation()) {
                saveObservation()
            }
        }

        binding.btnBack.setOnClickListener {
            finish()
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

    // Display photo preview
    private fun displayPhoto() {
        currentPhotoPath?.let { path ->
            val bitmap = BitmapFactory.decodeFile(path)
            binding.ivPhoto.setImageBitmap(bitmap)
            binding.ivPhoto.visibility = android.view.View.VISIBLE
        }
    }

    // Load observations from database
    private fun loadObservations() {
        observations.clear()
        val cursor = dbHelper.getObservationsByHikeId(hikeId)

        while (cursor.moveToNext()) {
            val photoPathIndex = cursor.getColumnIndex(HikeDBHelper.OBS_PHOTO)
            val latitudeIndex = cursor.getColumnIndex(HikeDBHelper.OBS_LATITUDE)
            val longitudeIndex = cursor.getColumnIndex(HikeDBHelper.OBS_LONGITUDE)

            observations.add(
                Observation(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(HikeDBHelper.OBS_ID)),
                    hikeId = cursor.getLong(cursor.getColumnIndexOrThrow(HikeDBHelper.OBS_HIKE_ID)),
                    observation = cursor.getString(cursor.getColumnIndexOrThrow(HikeDBHelper.OBS_TEXT)),
                    timeOfObservation = cursor.getLong(cursor.getColumnIndexOrThrow(HikeDBHelper.OBS_TIME)),
                    comments = cursor.getString(cursor.getColumnIndexOrThrow(HikeDBHelper.OBS_COMMENTS)),
                    photoPath = if (photoPathIndex >= 0) cursor.getString(photoPathIndex) else null,
                    latitude = if (latitudeIndex >= 0 && !cursor.isNull(latitudeIndex)) cursor.getDouble(latitudeIndex) else null,
                    longitude = if (longitudeIndex >= 0 && !cursor.isNull(longitudeIndex)) cursor.getDouble(longitudeIndex) else null
                )
            )
        }
        cursor.close()

        adapter.notifyDataSetChanged()

        if (observations.isEmpty()) {
            binding.tvNoObservations.visibility = android.view.View.VISIBLE
        } else {
            binding.tvNoObservations.visibility = android.view.View.GONE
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

    // Save observation to database
    private fun saveObservation() {
        val observationText = binding.etObservation.text.toString()
        val comments = binding.etAdditionalComments.text.toString().ifEmpty { null }

        val id = dbHelper.insertObservation(
            hikeId,
            observationText,
            selectedTime,
            comments,
            currentPhotoPath,
            currentLatitude,
            currentLongitude
        )

        if (id > 0) {
            Toast.makeText(this, "Observation added!", Toast.LENGTH_SHORT).show()

            // Clear input fields
            binding.etObservation.text?.clear()
            binding.etAdditionalComments.text?.clear()
            selectedTime = System.currentTimeMillis()
            updateDateTimeDisplay()

            // Clear photo preview
            currentPhotoPath = null
            binding.ivPhoto.visibility = android.view.View.GONE
            binding.ivPhoto.setImageBitmap(null)

            // Refresh location
            getCurrentLocation()

            // Refresh list
            loadObservations()
        } else {
            Toast.makeText(this, "Error adding observation", Toast.LENGTH_SHORT).show()
        }
    }

    // Ask before deleting observation
    private fun showDeleteConfirmation(observation: Observation) {
        AlertDialog.Builder(this)
            .setTitle("Delete Observation?")
            .setMessage("Delete this observation?")
            .setPositiveButton("Delete") { _, _ ->
                dbHelper.deleteObservation(observation.id)
                loadObservations()
                Toast.makeText(this, "Observation deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // Handle permission request results
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            LOCATION_PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    getCurrentLocation()
                } else {
                    binding.tvLocation.text = "📍 Location: Permission denied"
                }
            }
            CAMERA_PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    takePhoto()
                } else {
                    Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Handle edit observation result
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 300 && resultCode == RESULT_OK) {
            loadObservations()
            Toast.makeText(this, "Observation updated", Toast.LENGTH_SHORT).show()
        }
    }
}
