package com.example.energytracker.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.energytracker.presentation.ui.screen.AdaptiveDrinkScreen
import com.example.energytracker.presentation.viewmodel.DrinkViewModel

@Composable
fun DrinkApp(viewModel: DrinkViewModel, windowSize: WindowWidthSizeClass,
            navController: NavHostController = rememberNavController()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Text("Мои энергетики", style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("Записи: $entries", Modifier.weight(1f).testTag("entry_count"))
                TextButton(onClick = viewModel::incrementEntries,
                    modifier = Modifier.testTag("increment_entries")) { Text("+ Запись") }
            }
            Text("Пробовал: ${state.drinks.count { it.isTried }} из ${state.drinks.size}",
                Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.labelLarge)
            if (state.error != null) {
                Text(state.error!!, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = viewModel::reload) { Text("Повторить загрузку") }
            }
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.drinks.isEmpty() -> Text("Список напитков пуст", Modifier.padding(16.dp))
                else -> NavHost(navController, startDestination = "Home", modifier = Modifier.weight(1f)) {
                    composable("Home") {
                        AdaptiveDrinkScreen(windowSize, state.drinks, null,
                            onOpen = { navController.navigate("Details/$it") { launchSingleTop = true } },
                            onToggle = viewModel::toggle, onBack = { navController.popBackStack() })
                    }
                    composable("Details/{drinkId}", arguments = listOf(navArgument("drinkId") {
                        type = NavType.IntType
                    })) { entry ->
                        AdaptiveDrinkScreen(windowSize, state.drinks, entry.arguments?.getInt("drinkId"),
                            onOpen = { id ->
                                navController.navigate("Details/$id") {
                                    popUpTo("Home")
                                    launchSingleTop = true
                                }
                            }, onToggle = viewModel::toggle, onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
