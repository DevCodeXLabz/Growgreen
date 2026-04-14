package com.nozcodex.growgreen.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ShadowNoteDao {
    @Query("SELECT * FROM shadow_notes WHERE isSensitive = :sensitive ORDER BY timestamp DESC")
    fun getNotes(sensitive: Boolean): Flow<List<ShadowNoteEntity>>

    @Query("SELECT * FROM shadow_notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<ShadowNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: ShadowNoteEntity)

    @Delete
    suspend fun deleteNote(note: ShadowNoteEntity)
}
