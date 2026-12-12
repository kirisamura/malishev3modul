package com.example.energytracker.domain.usecase

import com.example.energytracker.domain.repository.DrinkRepository

class ToggleDrinkUseCase(private val repository: DrinkRepository) {
    suspend operator fun invoke(id: Int) = repository.toggleDrink(id)
}
