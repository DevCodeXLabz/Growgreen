package com.nozcodex.growgreen.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "strains")
data class StrainEntity(
    @PrimaryKey val name: String,
    val type: String, // Indica, Sativa, Híbrida
    val avgHeightCm: Float,
    val avgFloweringWeeks: Int,
    val preferredClimate: String // Indoor, Outdoor, Ambos
)
