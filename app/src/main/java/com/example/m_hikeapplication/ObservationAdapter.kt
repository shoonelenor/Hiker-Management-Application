package com.example.m_hikeapplication.adapters

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.m_hikeapplication.databinding.ItemObservationBinding
import com.example.m_hikeapplication.models.Observation
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class ObservationAdapter(
    private val observations: List<Observation>,
    private val onEditClick: (Observation) -> Unit,
    private val onDeleteClick: (Observation) -> Unit
) : RecyclerView.Adapter<ObservationAdapter.ObservationViewHolder>() {

    // Create observation card view
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ObservationViewHolder {
        val binding = ItemObservationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ObservationViewHolder(binding)
    }

    // Bind data to card
    override fun onBindViewHolder(holder: ObservationViewHolder, position: Int) {
        holder.bind(observations[position])
    }

    // Return total observation count
    override fun getItemCount() = observations.size

    inner class ObservationViewHolder(private val binding: ItemObservationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        // Display observation data
        fun bind(observation: Observation) {
            // Observation text
            binding.tvObservationText.text = observation.observation

            // Formatted date and time
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            binding.tvObservationTime.text = "📅 ${dateFormat.format(Date(observation.timeOfObservation))}"

            // Location with coordinates
            if (observation.latitude != null && observation.longitude != null) {
                binding.tvLocation.text = "📍 Location: ${String.format("%.4f", observation.latitude)}, ${String.format("%.4f", observation.longitude)}"
                binding.tvLocation.visibility = android.view.View.VISIBLE
            } else {
                binding.tvLocation.visibility = android.view.View.GONE
            }

            // Photo preview display
            if (observation.photoPath != null && File(observation.photoPath).exists()) {
                val bitmap = BitmapFactory.decodeFile(observation.photoPath)
                binding.ivObservationPhoto.setImageBitmap(bitmap)
                binding.ivObservationPhoto.visibility = android.view.View.VISIBLE
            } else {
                binding.ivObservationPhoto.visibility = android.view.View.GONE
            }

            // Additional comments
            binding.tvAdditionalComments.text = observation.comments ?: "No additional comments"

            // Edit button listener
            binding.btnEdit.setOnClickListener {
                onEditClick(observation)
            }

            // Delete button listener
            binding.btnDelete.setOnClickListener {
                onDeleteClick(observation)
            }
        }
    }
}
