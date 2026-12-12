package com.example.energytracker.data.repository

import com.example.energytracker.data.local.DrinkDataSource
import com.example.energytracker.domain.model.DrinkItem
import com.example.energytracker.domain.repository.DrinkRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class DrinkRepositoryImpl(
    private val source: DrinkDataSource,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : DrinkRepository {
    private val mutex = Mutex()
    private var cache: List<DrinkItem>? = null

    private fun loadLocked(): List<DrinkItem> =
        cache ?: source.readDrinks().map { it.toDomain() }.also { cache = it }

    override suspend fun getDrinks(): List<DrinkItem> = withContext(ioDispatcher) {
        mutex.withLock { loadLocked().toList() }
    }

    override suspend fun toggleDrink(id: Int) = withContext(ioDispatcher) {
        mutex.withLock {
            val current = loadLocked()
            require(current.any { it.id == id }) { "Игра с id=$id не найдена" }
            cache = current.map {
                if (it.id == id) it.copy(isTried = !it.isTried) else it
            }
        }
    }
}
