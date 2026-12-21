package com.example.bikerentingapp.model

import androidx.annotation.DrawableRes
import kotlinx.serialization.Serializable

@Serializable
data class Bike(
    val id: String,
    val bikeCategoryId: String,
    val electric: Boolean = false,
    val brandId: String,
    val brandModel: String,
    val modelYear: Int,
    val pricePerDay: Double,
)

@Serializable
data class BikeWithBrand(
    val bike: Bike,
    val brand: Brand
)