package com.nozcodex.growgreen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nozcodex.growgreen.data.AppDatabase

class ViewModelFactory(private val database: AppDatabase) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(EnvironmentViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                EnvironmentViewModel(database.environmentDao(), database.strainDao()) as T
            }
            modelClass.isAssignableFrom(PlantViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                PlantViewModel(database.plantDao()) as T
            }
            modelClass.isAssignableFrom(LogViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                LogViewModel(database.logDao()) as T
            }
            modelClass.isAssignableFrom(SeedViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                SeedViewModel(database.seedDao()) as T
            }
            modelClass.isAssignableFrom(InventoryViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                InventoryViewModel(database.inventoryDao()) as T
            }
            modelClass.isAssignableFrom(ShadowViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                ShadowViewModel(database.shadowNoteDao()) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
