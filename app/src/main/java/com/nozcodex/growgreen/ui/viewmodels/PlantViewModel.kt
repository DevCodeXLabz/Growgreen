package com.nozcodex.growgreen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nozcodex.growgreen.data.PlantDao
import com.nozcodex.growgreen.data.PlantEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlantViewModel(private val plantDao: PlantDao) : ViewModel() {

    val allPlants: StateFlow<List<PlantEntity>> = plantDao.getAllPlants()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addPlant(
        name: String,
        strain: String,
        plantingDate: Long,
        stage: String,
        notes: String?,
        environmentId: Long?
    ) {
        viewModelScope.launch {
            val newPlant = PlantEntity(
                name = name,
                strain = strain,
                plantingDate = plantingDate,
                stage = stage,
                notes = notes,
                environmentId = environmentId
            )
            plantDao.insertPlant(newPlant)
        }
    }

    fun deletePlant(plant: PlantEntity) {
        viewModelScope.launch {
            plantDao.deletePlant(plant)
        }
    }

    fun updatePlant(plant: PlantEntity) {
        viewModelScope.launch {
            plantDao.updatePlant(plant)
        }
    }
}
