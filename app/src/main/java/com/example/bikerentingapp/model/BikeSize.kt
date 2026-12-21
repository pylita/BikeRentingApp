package com.example.bikerentingapp.model

import kotlinx.serialization.Serializable

/**
 *  Verdien til **label** varierer med kategori:
 *  Mountain bikes: S, M, L, XL, XXL
 *  Hybrid bikes: S, M, L, XL, XXL
 *  Gravel bikes: XS/S, S/M, M/L, L/XL, XL/XXL
 *  Road bikes: XXS, XS, S, S/M, M, M/L, L, XL, XXL
 *  Kids bikes: Ikke relevant, størrelsen er basert hjulstørrelse (wheelSize).
 */

interface BikeSize {
    val id: String
    val heightFrom: Int
    val heightTo: Int
    val label: String
    // Common fields for UI logic
    val isKidSize: Boolean
}