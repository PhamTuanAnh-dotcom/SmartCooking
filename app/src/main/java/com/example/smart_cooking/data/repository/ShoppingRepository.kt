package com.example.smart_cooking.data.repository

import com.example.smart_cooking.data.local.dao.ShoppingDao
import com.example.smart_cooking.data.local.entity.ShoppingItemEntity
import kotlinx.coroutines.flow.Flow

class ShoppingRepository(private val shoppingDao: ShoppingDao) {

    val allShoppingItems: Flow<List<ShoppingItemEntity>> = shoppingDao.getAllShoppingItems()

    suspend fun insertItem(item: ShoppingItemEntity): Long {
        return shoppingDao.insertItem(item)
    }

    suspend fun insertAll(items: List<ShoppingItemEntity>) {
        shoppingDao.insertAll(items)
    }

    suspend fun updateItem(item: ShoppingItemEntity) {
        shoppingDao.updateItem(item)
    }

    suspend fun toggleChecked(id: Int, currentChecked: Boolean) {
        shoppingDao.updateChecked(id, !currentChecked)
    }

    suspend fun deleteItem(item: ShoppingItemEntity) {
        shoppingDao.deleteItem(item)
    }

    suspend fun deleteCheckedItems() {
        shoppingDao.deleteCheckedItems()
    }

    suspend fun deleteAllItems() {
        shoppingDao.deleteAllItems()
    }
}
