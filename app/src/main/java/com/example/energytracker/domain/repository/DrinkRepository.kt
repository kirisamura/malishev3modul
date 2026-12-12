package com.example.energytracker.domain.repository

import com.example.energytracker.domain.model.DrinkItem

interface DrinkRepository {
    suspend fun getDrinks(): List<DrinkItem>
    suspend fun toggleDrink(id: Int)
}
