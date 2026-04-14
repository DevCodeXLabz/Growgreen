package com.nozcodex.growgreen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nozcodex.growgreen.data.InventoryDao
import com.nozcodex.growgreen.data.InventoryEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InventoryViewModel(private val inventoryDao: InventoryDao) : ViewModel() {

    val allInventory: StateFlow<List<InventoryEntity>> = inventoryDao.getAllInventory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addItem(
        itemName: String,
        category: String,
        currentAmount: Float,
        unit: String,
        minThreshold: Float
    ) {
        viewModelScope.launch {
            val item = InventoryEntity(
                itemName = itemName,
                category = category,
                currentAmount = currentAmount,
                unit = unit,
                minThreshold = minThreshold
            )
            inventoryDao.insertItem(item)
        }
    }

    fun updateItem(item: InventoryEntity) {
        viewModelScope.launch {
            inventoryDao.updateItem(item)
        }
    }

    fun deleteItem(item: InventoryEntity) {
        viewModelScope.launch {
            inventoryDao.deleteItem(item)
        }
    }
}
