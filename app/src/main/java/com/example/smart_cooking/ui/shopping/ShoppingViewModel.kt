package com.example.smart_cooking.ui.shopping

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smart_cooking.data.local.database.SmartCookingDatabase
import com.example.smart_cooking.data.local.entity.ShoppingItemEntity
import com.example.smart_cooking.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ShoppingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ShoppingRepository
    val items: StateFlow<List<ShoppingItemEntity>>

    private val _itemsState = MutableStateFlow<List<ShoppingItemEntity>>(emptyList())

    init {
        val db = SmartCookingDatabase.getDatabase(application)
        repository = ShoppingRepository(db.shoppingDao())

        items = _itemsState

        viewModelScope.launch {
            repository.allShoppingItems.collect { list ->
                _itemsState.value = list
            }
        }
    }

    fun addItem(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.insertItem(
                ShoppingItemEntity(
                    name = name.trim(),
                    quantity = "1",
                    isChecked = false
                )
            )
        }
    }

    fun toggleChecked(item: ShoppingItemEntity) {
        viewModelScope.launch {
            repository.toggleChecked(item.id, item.isChecked)
        }
    }

    fun deleteItem(item: ShoppingItemEntity) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }

    fun clearCompleted() {
        viewModelScope.launch {
            repository.deleteCheckedItems()
        }
    }
}
