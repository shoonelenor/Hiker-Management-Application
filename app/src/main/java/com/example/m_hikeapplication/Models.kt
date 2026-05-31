package com.example.m_hikeapplication.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Hike(
    val id: Long = 0,
    val name: String,
    val location: String,
    val date: Long,
    val parkingAvailable: Boolean,
    val length: Double,
    val difficulty: String,
    val description: String?,
    val duration: Double,
    val waterAvailable: Boolean,
    val equipment: String
) : Parcelable

@Parcelize
data class Observation(
    val id: Long = 0,
    val hikeId: Long,
    val observation: String,
    val timeOfObservation: Long,
    val comments: String?,
    val photoPath: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
) : Parcelable
