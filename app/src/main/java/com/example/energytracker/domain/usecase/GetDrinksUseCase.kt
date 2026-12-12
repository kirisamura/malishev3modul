package com.example.energytracker.domain.usecase

import com.example.energytracker.domain.repository.DrinkRepository

class GetDrinksUseCase(private val repository: DrinkRepository) {
    suspend operator fun invoke() = repository.getDrinks()
}
