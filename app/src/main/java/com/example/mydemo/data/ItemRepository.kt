package com.example.mydemo.data

import kotlinx.coroutines.flow.Flow

class ItemRepository(private val dao: ItemDao) {
    fun observeAll(): Flow<List<Item>> = dao.observeAll()
    suspend fun getById(id: Long): Item? = dao.getById(id)
    suspend fun getAll(): List<Item> = dao.getAll()
    suspend fun upsert(item: Item): Long =
        if (item.id == 0L) dao.insert(item) else { dao.update(item); item.id }
    suspend fun delete(item: Item) = dao.delete(item)
}
