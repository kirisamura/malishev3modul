package com.example.energytracker.data.local

import android.content.Context
import com.example.energytracker.data.model.DrinkItemDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DrinkJsonDataSource(context: Context) : DrinkDataSource {
    private val appContext = context.applicationContext

    override fun readDrinks(): List<DrinkItemDto> {
        val json = appContext.assets.open("drinks.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<DrinkItemDto>>() {}.type
        val result: List<DrinkItemDto> = requireNotNull(Gson().fromJson(json, type))
        require(result.map { it.id }.distinct().size == result.size) {
            "Идентификаторы игр должны быть уникальными"
        }
        return result
    }
}
