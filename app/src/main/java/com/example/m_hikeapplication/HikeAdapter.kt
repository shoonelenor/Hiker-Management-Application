package com.example.m_hikeapplication.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.m_hikeapplication.databinding.ItemHikeBinding
import com.example.m_hikeapplication.models.Hike
import java.text.SimpleDateFormat
import java.util.*

class HikeAdapter(
    private val hikes: MutableList<Hike>,
    private val onItemClick: (Hike) -> Unit,
) : RecyclerView.Adapter<HikeAdapter.HikeViewHolder>() {

    inner class HikeViewHolder(private val binding: ItemHikeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        // Display hike data in card
        fun bind(hike: Hike) {
            binding.tvHikeName.text = hike.name
            binding.tvLocation.text = hike.location

            // Format date
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            binding.tvDate.text = dateFormat.format(Date(hike.date))

            binding.tvLength.text = "${hike.length} km"
            binding.tvParking.text = if (hike.parkingAvailable) "Yes" else "No"
            binding.tvDuration.text = "${hike.duration} hours"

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

            binding.tvWater.text = if (hike.waterAvailable) "Available" else "Not Available"

            // Handle card click
            binding.root.setOnClickListener {
                onItemClick(hike)
            }
        }
    }

    // Create card view holder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HikeViewHolder {
        val binding = ItemHikeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HikeViewHolder(binding)
    }

    // Bind data to card
    override fun onBindViewHolder(holder: HikeViewHolder, position: Int) {
        holder.bind(hikes[position])
    }

    // Return total hike count
    override fun getItemCount(): Int = hikes.size
}
