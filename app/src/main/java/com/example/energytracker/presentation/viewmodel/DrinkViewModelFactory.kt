package com.example.energytracker.presentation.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.energytracker.domain.repository.DrinkRepository
import com.example.energytracker.domain.usecase.GetDrinksUseCase
import com.example.energytracker.domain.usecase.ToggleDrinkUseCase

fun drinkViewModelFactory(repository: DrinkRepository): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        DrinkViewModel(GetDrinksUseCase(repository), ToggleDrinkUseCase(repository), createSavedStateHandle())
    }
}
