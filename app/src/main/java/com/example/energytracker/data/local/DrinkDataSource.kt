package com.example.energytracker.data.local

import com.example.energytracker.data.model.DrinkItemDto

fun interface DrinkDataSource {
    fun readDrinks(): List<DrinkItemDto>
}
