package com.example.metabolic

data class MetabolicValues (
    val glucose: Int,
    val ketones: Double
) {
    fun calculateRatio(): Double {
        return glucose / ketones
    }

    fun results(ratio: Double): String {

        return when {
            ratio > 80 -> "Glucose-burning mode"
            ratio >= 40 -> "Moderate ketosis"
            ratio < 40 -> "Deep ketosis"
            else -> "Invalid ratio"
        }
    }
}