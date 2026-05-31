package com.example.m_hikeapplication.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.m_hikeapplication.adapters.HikeAdapter
import com.example.m_hikeapplication.database.HikeDBHelper
import com.example.m_hikeapplication.databinding.ActivityMainBinding
import com.example.m_hikeapplication.models.Hike

class MainActivity : AppCompatActivity() {

    // Variables for main screen
    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: HikeDBHelper
    private lateinit var adapter: HikeAdapter
    private val hikes = mutableListOf<Hike>()

    // Load screen and setup
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = HikeDBHelper(this)

        setupRecyclerView()
        setupSearchBar()
        setupButtons()
    }

    // Refresh hikes list
    override fun onResume() {
        super.onResume()
        loadHikes()
    }

    // Setup hikes list
    private fun setupRecyclerView() {
        adapter = HikeAdapter(
            hikes = hikes,
            onItemClick = { hike ->
                val intent = Intent(this, HikeDetailActivity::class.java)
                intent.putExtra("HIKE_OBJECT", hike)  // ← CHANGED: Send whole Hike object
                startActivity(intent)
            }
        )

        binding.recyclerViewHikes.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewHikes.adapter = adapter
    }

    // Load all hikes
    private fun loadHikes() {
        hikes.clear()
        val cursor = dbHelper.getAllHikes()

        while (cursor.moveToNext()) {
            hikes.add(Hike(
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
            ))
        }
        cursor.close()

        adapter.notifyDataSetChanged()

        // Show empty state
        if (hikes.isEmpty()) {
            binding.tvEmptyState.visibility = android.view.View.VISIBLE
            binding.recyclerViewHikes.visibility = android.view.View.GONE
        } else {
            binding.tvEmptyState.visibility = android.view.View.GONE
            binding.recyclerViewHikes.visibility = android.view.View.VISIBLE
        }
    }

    // Setup search
    private fun setupSearchBar() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                if (query.isEmpty()) {
                    loadHikes()
                } else {
                    searchHikes(query)
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    // Search hikes by query
    private fun searchHikes(query: String) {
        hikes.clear()
        val cursor = dbHelper.searchHikes(query)

        while (cursor.moveToNext()) {
            hikes.add(Hike(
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
            ))
        }
        cursor.close()
        adapter.notifyDataSetChanged()
    }

    // Setup all buttons
    private fun setupButtons() {
        // Advanced search filter
        binding.btnAdvancedSearch.setOnClickListener {
            startActivity(Intent(this, AdvancedSearchActivity::class.java))
        }

        // Add new hike
        binding.fabAddHike.setOnClickListener {
            startActivity(Intent(this, AddHikeActivity::class.java))
        }

        // Delete all hikes
        binding.btnDeleteAll.setOnClickListener {
            showDeleteAllConfirmation()
        }
    }


    // Confirm deleting all
    private fun showDeleteAllConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Delete All Hikes?")
            .setMessage("Delete all hikes and observations permanently?")
            .setPositiveButton("Delete All") { _, _ ->
                dbHelper.deleteAllHikes()
                loadHikes()
                Toast.makeText(this, "All hikes deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}