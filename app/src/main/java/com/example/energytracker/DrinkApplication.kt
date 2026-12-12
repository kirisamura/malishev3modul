package com.example.energytracker

import android.app.Application
import com.example.energytracker.data.local.DrinkJsonDataSource
import com.example.energytracker.data.repository.DrinkRepositoryImpl
import com.example.energytracker.domain.repository.DrinkRepository

class DrinkApplication : Application() {
    val repository: DrinkRepository by lazy {
        DrinkRepositoryImpl(DrinkJsonDataSource(this))
    }
}
