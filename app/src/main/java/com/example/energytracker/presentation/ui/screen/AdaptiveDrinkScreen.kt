package com.example.energytracker.presentation.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.energytracker.domain.model.DrinkItem

@Composable
fun AdaptiveDrinkScreen(
    windowSize: WindowWidthSizeClass,
    drinks: List<DrinkItem>,
    selectedId: Int?,
    onOpen: (Int) -> Unit,
    onToggle: (Int) -> Unit,
    onBack: () -> Unit
) {
    val selected = if (selectedId == null) drinks.firstOrNull() else drinks.find { it.id == selectedId }
    when (windowSize) {
        WindowWidthSizeClass.Compact -> {
            if (selectedId == null) {
                DrinkListScreen(drinks, onOpen, onToggle, Modifier.fillMaxSize())
            } else {
                DrinkDetailScreen(selected, onToggle, onBack, Modifier.fillMaxSize())
            }
        }
        WindowWidthSizeClass.Medium, WindowWidthSizeClass.Expanded -> {
            Row(Modifier.fillMaxSize()) {
                DrinkListScreen(drinks, onOpen, onToggle, Modifier.weight(1f).fillMaxHeight())
                DrinkDetailScreen(selected, onToggle, if (selectedId != null) onBack else null,
                    Modifier.weight(1f).fillMaxHeight())
            }
        }
        else -> {
            DrinkListScreen(drinks, onOpen, onToggle, Modifier.fillMaxSize())
        }
    }
}
