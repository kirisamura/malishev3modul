package com.example.energytracker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ConfigurationTest {
    @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun entryCounter_survivesActivityRecreation() {
        composeRule.onNodeWithTag("increment_entries").performClick()
        composeRule.onNodeWithTag("entry_count").assertTextEquals("Записи: 1")
        composeRule.activityRule.scenario.recreate()
        composeRule.onNodeWithTag("entry_count").assertTextEquals("Записи: 1")
    }
}
