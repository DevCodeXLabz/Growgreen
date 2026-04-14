package com.nozcodex.growgreen.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EnvironmentDao {
    @Query("SELECT * FROM environments")
    fun getAllEnvironments(): Flow<List<EnvironmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnvironment(environment: EnvironmentEntity)

    @Delete
    suspend fun deleteEnvironment(environment: EnvironmentEntity)

    @Query("SELECT * FROM environments WHERE id = :id")
    suspend fun getEnvironmentById(id: Long): EnvironmentEntity?

    @Query("UPDATE environments SET currentTemp = :temp, currentHum = :hum, currentVpd = :vpd, lastUpdate = :timestamp WHERE id = :id")
    suspend fun updateTelemetry(id: Long, temp: Float, hum: Float, vpd: Float, timestamp: Long)
}
