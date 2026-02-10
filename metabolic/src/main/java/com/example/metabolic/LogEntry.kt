package com.example.metabolic

data class CsvEntry (
    val timestamp: String,
    val glucose: Int,
    val ketones: Double,
    val ratio: Double,
    val feedback: String
)