package com.nozcodex.growgreen.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shadow_notes")
data class ShadowNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSensitive: Boolean = false // Diferencia notas fakes de notas reais camufladas
)
