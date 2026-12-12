package com.example.energytracker

import androidx.activity.ComponentActivity
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.energytracker.data.local.DrinkJsonDataSource
import com.example.energytracker.data.repository.DrinkRepositoryImpl
import com.example.energytracker.domain.usecase.GetDrinksUseCase
import com.example.energytracker.domain.usecase.ToggleDrinkUseCase
import com.example.energytracker.navigation.DrinkApp
import com.example.energytracker.presentation.ui.theme.EnergyTrackerTheme
import com.example.energytracker.presentation.viewmodel.DrinkViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DrinkUiTest {
    @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setup() {
        val repo = DrinkRepositoryImpl(DrinkJsonDataSource(composeRule.activity))
        lateinit var vm: DrinkViewModel
        composeRule.runOnUiThread {
            vm = DrinkViewModel(GetDrinksUseCase(repo), ToggleDrinkUseCase(repo), SavedStateHandle())
        }
        composeRule.setContent {
            EnergyTrackerTheme {
                // Фиксированный размер макета делает сценарии независимыми от устройства.
                DrinkApp(vm, WindowWidthSizeClass.Compact)
            }
        }
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("drink_list").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun list_displaysAllThreeDrinksFromJson() {
        listOf(1 to "Red Bull Original", 2 to "Monster Energy Original", 3 to "Burn Original").forEach { (id, title) ->
            composeRule.onNodeWithTag("drink_list").performScrollToNode(hasTestTag("drink_$id"))
            composeRule.onNodeWithText(title).assertIsDisplayed()
        }
    }

    @Test
    fun checkbox_switchesTriedStatus() {
        composeRule.onNodeWithTag("drink_list").performScrollToNode(hasTestTag("toggle_1"))
        composeRule.onNodeWithTag("toggle_1").assertIsOff().performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodes(hasTestTag("toggle_1") and isOn()).fetchSemanticsNodes().size == 1
        }
        composeRule.onNodeWithTag("status_1").assertTextEquals("Пробовал")
        composeRule.onNodeWithTag("toggle_1").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodes(hasTestTag("toggle_1") and isOff()).fetchSemanticsNodes().size == 1
        }
        composeRule.onNodeWithTag("status_1").assertTextEquals("Не пробовал")
    }

    @Test
    fun navigation_listToDetailsAndBack() {
        composeRule.onNodeWithTag("drink_list").performScrollToNode(hasTestTag("open_1"))
        composeRule.onNodeWithTag("open_1").performClick()
        composeRule.onNodeWithTag("detail_title").assertTextEquals("Red Bull Original")
        composeRule.onNodeWithTag("back_to_list").performScrollTo().performClick()
        composeRule.onNodeWithTag("drink_list").assertExists()
        composeRule.onNodeWithTag("detail_screen").assertDoesNotExist()
    }
}
