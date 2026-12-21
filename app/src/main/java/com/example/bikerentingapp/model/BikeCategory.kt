package com.example.bikerentingapp.model

import kotlinx.serialization.Serializable

/*enum class BikeCategory {
    Road,
    Mountain,
    Hybrid,
    Gravel,
    KidsBike
}*/
@Serializable
data class BikeCategory (
    val id: String,
    val name: String
)
