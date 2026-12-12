package com.example.energytracker.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.energytracker.domain.model.DrinkItem
import com.example.energytracker.domain.usecase.GetDrinksUseCase
import com.example.energytracker.domain.usecase.ToggleDrinkUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DrinkUiState(
    val drinks: List<DrinkItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class DrinkViewModel(
    private val getDrinks: GetDrinksUseCase,
    private val toggleDrink: ToggleDrinkUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow(DrinkUiState())
    val uiState = _uiState.asStateFlow()
    val entries = savedStateHandle.getStateFlow("entries", 0)

    init { reload() }

    fun incrementEntries() {
        savedStateHandle["entries"] = entries.value + 1
    }

    fun reload() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                _uiState.value = DrinkUiState(drinks = getDrinks(), isLoading = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Не удалось загрузить список напитков") }
            }
        }
    }

    fun toggle(id: Int) {
        viewModelScope.launch {
            try {
                toggleDrink(id)
                val updated = getDrinks()
                _uiState.update { it.copy(drinks = updated, error = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Не удалось изменить статус напитка") }
            }
        }
    }
}
