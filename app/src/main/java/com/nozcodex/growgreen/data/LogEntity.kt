package com.nozcodex.growgreen.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "logs",
    foreignKeys = [
        ForeignKey(
            entity = PlantEntity::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["plantId"])]
)
data class LogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val plantId: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val type: LogType,
    val value1: Double? = null, // e.g., pH, Temp, EC
    val value2: Double? = null, // e.g., Humidity, Water amount
    val notes: String? = null
)

enum class LogType {
    WATERING, PH_LEVEL, NUTRIENTS, ENVIRONMENT, TRAINING, DEFOLIATION, PEST_CONTROL, HARVEST, NOTE
}
