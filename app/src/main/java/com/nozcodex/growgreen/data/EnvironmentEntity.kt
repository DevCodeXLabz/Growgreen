package com.nozcodex.growgreen.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "environments")
data class EnvironmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // Indoor / Outdoor
    val width: Float, // cm
    val length: Float, // cm
    val height: Float, // cm
    val lightPower: Int, // Watts
    val exhaustPower: Int, // m3/h
    val currentTemp: Float? = null,
    val currentHum: Float? = null,
    val currentVpd: Float? = null,
    val lastUpdate: Long? = null
)
