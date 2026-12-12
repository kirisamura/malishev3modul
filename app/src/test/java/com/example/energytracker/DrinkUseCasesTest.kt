package com.example.energytracker

import com.example.energytracker.data.local.DrinkDataSource
import com.example.energytracker.data.model.DrinkItemDto
import com.example.energytracker.data.repository.DrinkRepositoryImpl
import com.example.energytracker.domain.usecase.GetDrinksUseCase
import com.example.energytracker.domain.usecase.ToggleDrinkUseCase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class DrinkUseCasesTest {
    private fun repository(): DrinkRepositoryImpl {
        val source = DrinkDataSource {
            val json = File("src/main/assets/drinks.json").readText()
            val type = object : TypeToken<List<DrinkItemDto>>() {}.type
            Gson().fromJson<List<DrinkItemDto>>(json, type)
        }
        return DrinkRepositoryImpl(source)
    }

    @Test
    fun getDrinksUseCase_returnsThreeDrinksFromJson() = runBlocking {
        val drinks = GetDrinksUseCase(repository())()
        assertEquals(3, drinks.size)
        assertEquals(listOf("Red Bull Original", "Monster Energy Original", "Burn Original"), drinks.map { it.title })
    }

    @Test
    fun toggleDrink_changesOnlySelectedStatus() = runBlocking {
        val repo = repository()
        val get = GetDrinksUseCase(repo)
        val before = get()
        ToggleDrinkUseCase(repo)(1)
        val after = get()
        assertFalse(before.first().isTried)
        assertTrue(after.first().isTried)
        assertEquals(before.drop(1), after.drop(1))
        assertEquals(before.first().copy(isTried = true), after.first())
    }

    @Test
    fun toggleTwice_restoresInitialState() = runBlocking {
        val repo = repository()
        val before = repo.getDrinks()
        repo.toggleDrink(3)
        repo.toggleDrink(3)
        assertEquals(before, repo.getDrinks())
    }

    @Test
    fun newRepository_startsWithOriginalJson() = runBlocking {
        val repo = repository()
        repo.toggleDrink(1)
        assertFalse(repository().getDrinks().first().isTried)
    }
}
