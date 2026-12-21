package com.example.bikerentingapp.model

import kotlinx.serialization.Serializable

@Serializable
data class Brand(
    val id: String,
    val name: String,
    val country: String
)