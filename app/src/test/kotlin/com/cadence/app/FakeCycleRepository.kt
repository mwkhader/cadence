package com.cadence.app

import com.cadence.core.model.CycleEntry
import com.cadence.core.repository.CycleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeCycleRepository(initial: List<CycleEntry> = emptyList()) : CycleRepository {

    private val store = MutableStateFlow(initial.toMutableList())
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1

    override fun observeAll(): Flow<List<CycleEntry>> = store.map { it.toList() }

    override suspend fun getAll(): List<CycleEntry> = store.value.toList()

    override suspend fun getById(id: Long): CycleEntry? = store.value.find { it.id == id }

    override suspend fun insert(entry: CycleEntry): Long {
        val id = nextId++
        store.value = (store.value + entry.copy(id = id)).toMutableList()
        return id
    }

    override suspend fun update(entry: CycleEntry) {
        store.value = store.value.map { if (it.id == entry.id) entry else it }.toMutableList()
    }

    override suspend fun delete(id: Long) {
        store.value = store.value.filter { it.id != id }.toMutableList()
    }

    override suspend fun deleteAll() {
        store.value = mutableListOf()
    }
}
