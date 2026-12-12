package com.example.energytracker.domain.model

data class DrinkItem(
    val id: Int,
    val title: String,
    val description: String,
    val brand: String,
    val imageKey: String,
    val isTried: Boolean
)
