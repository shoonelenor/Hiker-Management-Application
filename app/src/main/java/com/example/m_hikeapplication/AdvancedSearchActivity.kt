package com.example.m_hikeapplication.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.m_hikeapplication.adapters.HikeAdapter
import com.example.m_hikeapplication.database.HikeDBHelper
import com.example.m_hikeapplication.databinding.ActivityAdvancedSearchBinding
import com.example.m_hikeapplication.models.Hike

class AdvancedSearchActivity : AppCompatActivity() {

    // Variables for search functionality
    private lateinit var binding: ActivityAdvancedSearchBinding
    private lateinit var dbHelper: HikeDBHelper
    private lateinit var adapter: HikeAdapter
    private val hikes = mutableListOf<Hike>()

    // Load screen and initialize
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdvancedSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = HikeDBHelper(this)

        setupDifficultySpinner()
        setupRecyclerView()
        setupButtons()
    }

    // Create difficulty dropdown
    private fun setupDifficultySpinner() {
        val difficulties = arrayOf("Any", "Easy", "Moderate", "Hard")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, difficulties)
        binding.spinnerDifficulty.adapter = adapter
    }

    // Setup search results list
    private fun setupRecyclerView() {
        adapter = HikeAdapter(
            hikes = hikes,
            onItemClick = { hike ->
                val intent = Intent(this, HikeDetailActivity::class.java)
                intent.putExtra("HIKE_OBJECT", hike)  // ← CHANGED: Send Hike object with Parcelize
                startActivity(intent)
            }
        )

        binding.recyclerViewSearchResults.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewSearchResults.adapter = adapter
    }

    // Handle button clicks
    private fun setupButtons() {
        binding.btnSearch.setOnClickListener {
            performSearch()
        }

        binding.btnClearSearch.setOnClickListener {
            clearSearch()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    // Search database combining ALL criteria
    private fun performSearch() {
        hikes.clear()

        val name = binding.etSearchName.text.toString().trim()
        val location = binding.etSearchLocation.text.toString().trim()
        val difficulty = binding.spinnerDifficulty.selectedItem.toString()
        val parkingChecked = binding.rgParking.checkedRadioButtonId != -1
        val hasParking = binding.rbParkingYes.isChecked

        // Get ALL hikes first
        val cursor = dbHelper.getAllHikes()

        // Filter results in memory using all criteria
        while (cursor.moveToNext()) {
            val hike = Hike(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(HikeDBHelper.HIKE_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(HikeDBHelper.HIKE_NAME)),
                location = cursor.getString(cursor.getColumnIndexOrThrow(HikeDBHelper.HIKE_LOCATION)),
                date = cursor.getLong(cursor.getColumnIndexOrThrow(HikeDBHelper.HIKE_DATE)),
                parkingAvailable = cursor.getInt(cursor.getColumnIndexOrThrow(HikeDBHelper.HIKE_PARKING)) == 1,
                length = cursor.getDouble(cursor.getColumnIndexOrThrow(HikeDBHelper.HIKE_LENGTH)),
                difficulty = cursor.getString(cursor.getColumnIndexOrThrow(HikeDBHelper.HIKE_DIFFICULTY)),
                description = cursor.getString(cursor.getColumnIndexOrThrow(HikeDBHelper.HIKE_DESCRIPTION)),
                duration = cursor.getDouble(cursor.getColumnIndexOrThrow(HikeDBHelper.HIKE_DURATION)),
                waterAvailable = cursor.getInt(cursor.getColumnIndexOrThrow(HikeDBHelper.HIKE_WATER)) == 1,
                equipment = cursor.getString(cursor.getColumnIndexOrThrow(HikeDBHelper.HIKE_EQUIPMENT))
            )

            // Check ALL filters
            var matchesAllFilters = true

            // Check name filter
            if (name.isNotEmpty() && !hike.name.lowercase().contains(name.lowercase())) {
                matchesAllFilters = false
            }

            // Check location filter
            if (location.isNotEmpty() && !hike.location.lowercase().contains(location.lowercase())) {
                matchesAllFilters = false
            }

            // Check difficulty filter
            if (difficulty != "Any" && !hike.difficulty.equals(difficulty, ignoreCase = true)) {
                matchesAllFilters = false
            }

            // Check parking filter
            if (parkingChecked && hike.parkingAvailable != hasParking) {
                matchesAllFilters = false
            }

            // Add to results if matches all filters
            if (matchesAllFilters) {
                hikes.add(hike)
            }
        }
        cursor.close()

        adapter.notifyDataSetChanged()

        // Display results count
        binding.tvSearchStatus.text = "Found ${hikes.size} hike(s)"
        binding.tvSearchStatus.visibility = View.VISIBLE

        if (hikes.isEmpty()) {
            binding.tvNoResults.visibility = View.VISIBLE
        } else {
            binding.tvNoResults.visibility = View.GONE
        }
    }

    // Reset search form
    private fun clearSearch() {
        binding.etSearchName.text?.clear()
        binding.etSearchLocation.text?.clear()
        binding.spinnerDifficulty.setSelection(0)
        binding.rgParking.clearCheck()

        hikes.clear()
        adapter.notifyDataSetChanged()

        binding.tvSearchStatus.visibility = View.GONE
        binding.tvNoResults.visibility = View.GONE
    }
}