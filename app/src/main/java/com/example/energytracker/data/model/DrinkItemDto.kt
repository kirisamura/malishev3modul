package com.example.energytracker.data.model

import com.example.energytracker.domain.model.DrinkItem

data class DrinkItemDto(
    val id: Int,
    val title: String,
    val description: String,
    val brand: String,
    val imageKey: String,
    val isTried: Boolean
) {
    fun toDomain() = DrinkItem(id, title, description, brand, imageKey, isTried)
}
