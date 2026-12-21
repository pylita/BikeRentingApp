package com.example.bikerentingapp.model

import kotlinx.serialization.Serializable

@Serializable
data class BikeSizeAdult(
    override val id: String,
    override val label: String,
    override val heightFrom: Int,
    override val heightTo: Int,
    val frameSizeFrom: Double,
    val frameSizeTo: Double,
    override val isKidSize: Boolean = false
) : BikeSize
