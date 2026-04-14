package com.nozcodex.growgreen.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nozcodex.growgreen.data.LogDao
import com.nozcodex.growgreen.data.LogEntity
import com.nozcodex.growgreen.data.LogType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class LogViewModel(private val logDao: LogDao) : ViewModel() {

    fun getLogsForPlant(plantId: Long): Flow<List<LogEntity>> {
        return logDao.getLogsForPlant(plantId)
    }

    fun addLog(
        plantId: Long,
        type: LogType,
        value1: Double? = null,
        value2: Double? = null,
        notes: String? = null
    ) {
        viewModelScope.launch {
            val log = LogEntity(
                plantId = plantId,
                type = type,
                value1 = value1,
                value2 = value2,
                notes = notes
            )
            logDao.insertLog(log)
        }
    }

    fun deleteLog(log: LogEntity) {
        viewModelScope.launch {
            logDao.deleteLog(log)
        }
    }
}
