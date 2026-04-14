package com.nozcodex.growgreen.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StrainDao {
    @Query("SELECT * FROM strains")
    fun getAllStrains(): Flow<List<StrainEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(strains: List<StrainEntity>)
}
