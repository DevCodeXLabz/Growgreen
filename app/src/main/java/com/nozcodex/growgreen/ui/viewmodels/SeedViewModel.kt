package com.nozcodex.growgreen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nozcodex.growgreen.data.SeedDao
import com.nozcodex.growgreen.data.SeedEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SeedViewModel(private val seedDao: SeedDao) : ViewModel() {

    val allSeeds: StateFlow<List<SeedEntity>> = seedDao.getAllSeeds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addSeed(
        strainName: String,
        breeder: String,
        type: String,
        category: String,
        quantity: Int,
        notes: String? = null
    ) {
        viewModelScope.launch {
            val seed = SeedEntity(
                strainName = strainName,
                breeder = breeder,
                type = type,
                category = category,
                quantity = quantity,
                notes = notes
            )
            seedDao.insertSeed(seed)
        }
    }

    fun updateSeed(seed: SeedEntity) {
        viewModelScope.launch {
            seedDao.updateSeed(seed)
        }
    }

    fun deleteSeed(seed: SeedEntity) {
        viewModelScope.launch {
            seedDao.deleteSeed(seed)
        }
    }
}
