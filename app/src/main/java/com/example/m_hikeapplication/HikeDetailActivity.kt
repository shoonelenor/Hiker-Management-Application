package com.example.m_hikeapplication.activities

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.m_hikeapplication.database.HikeDBHelper
import com.example.m_hikeapplication.databinding.ActivityHikeDetailBinding
import com.example.m_hikeapplication.models.Hike
import java.text.SimpleDateFormat
import java.util.*

class HikeDetailActivity : AppCompatActivity() {

    // Variables for detail screen
    private lateinit var binding: ActivityHikeDetailBinding
    private lateinit var dbHelper: HikeDBHelper
    private var hike: Hike? = null

    // Load screen and data
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHikeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = HikeDBHelper(this)

        // Receive full Hike object from Parcelize
        hike = intent.getParcelableExtra<Hike>("HIKE_OBJECT")

        if (hike != null) {
            displayHike(hike!!)
            showObservationCount()
            setupButtons()
        } else {
            Toast.makeText(this, "Error loading hike", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    // Display hike details on screen
    private fun displayHike(hike: Hike) {
        binding.tvHikeName.text = hike.name
        binding.tvLocation.text = hike.location

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        binding.tvDate.text = dateFormat.format(Date(hike.date))

        binding.tvParking.text = if (hike.parkingAvailable) "Yes" else "No"
        binding.tvLength.text = "${hike.length} km"

        // Color code by difficulty
        binding.tvDifficulty.text = hike.difficulty
        when (hike.difficulty.lowercase().trim()) {
            "easy" -> {
                binding.tvDifficulty.setBackgroundColor(Color.parseColor("#4CAF50"))
            }
            "moderate", "medium" -> {
                binding.tvDifficulty.setBackgroundColor(Color.parseColor("#FF9800"))
            }
            "hard", "difficult" -> {
                binding.tvDifficulty.setBackgroundColor(Color.parseColor("#F44336"))
            }
            else -> {
                binding.tvDifficulty.setBackgroundColor(Color.parseColor("#4CAF50"))
            }
        }

        binding.tvDescription.text = hike.description ?: "No description"
        binding.tvDuration.text = "${hike.duration} hours"
        binding.tvWater.text = if (hike.waterAvailable) "Available" else "Not Available"
        binding.tvEquipment.text = hike.equipment
    }

    // Show observation count
    private fun showObservationCount() {
        hike?.let {
            val count = dbHelper.getObservationCount(it.id)
            binding.tvObservationCount.text = "$count observation(s) recorded"
        }
    }

    // Setup all button listeners
    private fun setupButtons() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        // Open edit screen
        binding.btnEdit.setOnClickListener {
            hike?.let { currentHike ->
                val intent = Intent(this, EditHikeActivity::class.java)
                intent.putExtra("HIKE_OBJECT", currentHike)
                startActivityForResult(intent, 200)
            }
        }

        // Open observations list
        binding.btnViewObservations.setOnClickListener {
            hike?.let { currentHike ->
                val intent = Intent(this, AddObservationActivity::class.java)
                intent.putExtra("HIKE_ID", currentHike.id)
                startActivity(intent)
            }
        }

        // Delete this hike
        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    // Refresh count when returning
    override fun onResume() {
        super.onResume()
        showObservationCount()
    }

    // Handle edit result
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 200 && resultCode == RESULT_OK) {
            // ← CHANGED: Get updated hike from result
            val updatedHike = data?.getParcelableExtra<Hike>("UPDATED_HIKE")
            if (updatedHike != null) {
                hike = updatedHike
                displayHike(hike!!)
                showObservationCount()
                Toast.makeText(this, "Hike details updated", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Confirm before deleting
    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Delete Hike?")
            .setMessage("Delete hike and observations permanently?")
            .setPositiveButton("Delete") { _, _ ->
                hike?.let {
                    dbHelper.deleteHike(it.id)
                    Toast.makeText(this, "Hike deleted successfully", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}