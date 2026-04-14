package com.nozcodex.growgreen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nozcodex.growgreen.data.EnvironmentDao
import com.nozcodex.growgreen.data.EnvironmentEntity
import com.nozcodex.growgreen.data.StrainDao
import com.nozcodex.growgreen.data.StrainEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EnvironmentViewModel(
    private val environmentDao: EnvironmentDao,
    private val strainDao: StrainDao
) : ViewModel() {

    val allEnvironments: StateFlow<List<EnvironmentEntity>> = environmentDao.getAllEnvironments()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allStrains: StateFlow<List<StrainEntity>> = strainDao.getAllStrains()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addEnvironment(
        name: String,
        type: String,
        width: Float,
        length: Float,
        height: Float,
        lightPower: Int,
        exhaustPower: Int
    ) {
        viewModelScope.launch {
            val newEnv = EnvironmentEntity(
                name = name,
                type = type,
                width = width,
                length = length,
                height = height,
                lightPower = lightPower,
                exhaustPower = exhaustPower
            )
            environmentDao.insertEnvironment(newEnv)
        }
    }

    fun deleteEnvironment(environment: EnvironmentEntity) {
        viewModelScope.launch {
            environmentDao.deleteEnvironment(environment)
        }
    }

    fun updateTelemetry(envId: Long, temp: Float, hum: Float, vpd: Float) {
        viewModelScope.launch {
            environmentDao.updateTelemetry(envId, temp, hum, vpd, System.currentTimeMillis())
        }
    }
}
