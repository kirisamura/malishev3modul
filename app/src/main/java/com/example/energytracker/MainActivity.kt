package com.example.energytracker

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.example.energytracker.navigation.DrinkApp
import com.example.energytracker.presentation.ui.theme.EnergyTrackerTheme
import com.example.energytracker.presentation.viewmodel.DrinkViewModel
import com.example.energytracker.presentation.viewmodel.drinkViewModelFactory

class MainActivity : ComponentActivity() {
    private val viewModel: DrinkViewModel by viewModels {
        drinkViewModelFactory((application as DrinkApplication).repository)
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        enableEdgeToEdge()
        setContent {
            EnergyTrackerTheme {
                DrinkApp(viewModel, calculateWindowSizeClass(this).widthSizeClass)
            }
        }
    }
    override fun onStart() { super.onStart(); Log.d(TAG, "onStart") }
    override fun onResume() { super.onResume(); Log.d(TAG, "onResume") }
    override fun onPause() { Log.d(TAG, "onPause"); super.onPause() }
    override fun onStop() { Log.d(TAG, "onStop"); super.onStop() }
    override fun onDestroy() { Log.d(TAG, "onDestroy"); super.onDestroy() }

    companion object { const val TAG = "EnergyLifecycle" }
}
