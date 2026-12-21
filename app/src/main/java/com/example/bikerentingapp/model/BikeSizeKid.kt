package com.example.bikerentingapp.model

import kotlinx.serialization.Serializable

@Serializable
data class BikeSizeKid(
    override val id : String,
    val wheelSize: Int,
    override val heightFrom: Int,
    override val heightTo: Int,
    val ageFrom: Int,
    val ageTo: Int,
    override val label: String = "Kid",
    override val isKidSize: Boolean = true
) : BikeSize
