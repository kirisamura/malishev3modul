package com.example.energytracker.presentation.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.energytracker.R
import com.example.energytracker.domain.model.DrinkItem

data class DrinkCardModel(
    val title: String,
    val description: String,
    @DrawableRes val imageResource: Int
)

fun DrinkItem.toCardModel() = DrinkCardModel(title, description, when (imageKey) {
    "red_bull" -> R.drawable.drink_red_bull
    "monster" -> R.drawable.drink_monster
    "burn" -> R.drawable.drink_burn
    else -> R.drawable.ic_energy
})

@Composable
fun DrinkCard(drink: DrinkItem, onOpen: () -> Unit, onToggle: () -> Unit) {
    val card = drink.toCardModel()
    Card(modifier = Modifier.fillMaxWidth().testTag("drink_${drink.id}")) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(card.imageResource),
                    contentDescription = card.title,
                    modifier = Modifier.size(width = 72.dp, height = 96.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(card.title, style = MaterialTheme.typography.titleLarge)
                    Text(drink.brand, style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(card.description, style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = drink.isTried,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.testTag("toggle_${drink.id}").semantics {
                        contentDescription = "Отметка пробы: ${drink.title}"
                    }
                )
                Text(if (drink.isTried) "Пробовал" else "Не пробовал",
                    modifier = Modifier.weight(1f).testTag("status_${drink.id}"))
            }
            TextButton(onClick = onOpen, modifier = Modifier.testTag("open_${drink.id}")) {
                Text("Подробнее")
            }
        }
    }
}
