package com.example.energytracker.presentation.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.energytracker.domain.model.DrinkItem
import com.example.energytracker.presentation.ui.component.DrinkCard

@Composable
fun DrinkListScreen(drinks: List<DrinkItem>, onOpen: (Int) -> Unit, onToggle: (Int) -> Unit,
                   modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.testTag("drink_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(drinks, key = { it.id }) { drink ->
            DrinkCard(drink, onOpen = { onOpen(drink.id) }, onToggle = { onToggle(drink.id) })
        }
    }
}
