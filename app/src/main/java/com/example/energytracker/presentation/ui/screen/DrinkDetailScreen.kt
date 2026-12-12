package com.example.energytracker.presentation.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.energytracker.domain.model.DrinkItem
import com.example.energytracker.presentation.ui.component.toCardModel

@Composable
fun DrinkDetailScreen(drink: DrinkItem?, onToggle: (Int) -> Unit, onBack: (() -> Unit)?,
                     modifier: Modifier = Modifier) {
    Column(modifier.testTag("detail_screen").verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (drink == null) {
            Text("Напиток не найден")
        } else {
            Image(
                painter = painterResource(drink.toCardModel().imageResource),
                contentDescription = drink.title,
                modifier = Modifier.fillMaxWidth().height(180.dp),
                contentScale = ContentScale.Fit
            )
            Text(drink.title, style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.testTag("detail_title"))
            Text(drink.brand, style = MaterialTheme.typography.titleMedium)
            Text(drink.description, style = MaterialTheme.typography.bodyLarge)
            Text("Статус: ${if (drink.isTried) "Пробовал" else "Не пробовал"}",
                modifier = Modifier.testTag("detail_status"))
            Button(onClick = { onToggle(drink.id) }) {
                Text(if (drink.isTried) "Снять отметку" else "Отметить «Пробовал»")
            }
        }
        if (onBack != null) {
            OutlinedButton(onClick = onBack, modifier = Modifier.testTag("back_to_list")) { Text("Назад") }
        }
    }
}
