package com.nozcodex.growgreen.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "plants",
    foreignKeys = [
        androidx.room.ForeignKey(
            entity = EnvironmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["environmentId"],
            onDelete = androidx.room.ForeignKey.SET_NULL
        )
    ]
)
data class PlantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val strain: String,
    val plantingDate: Long,
    val stage: String, // e.g., Seedling, Vegetative, Flowering
    val notes: String? = null,
    val environmentId: Long? = null,
    val harvestDate: Long? = null,
    val finalYieldGrams: Double? = null,
    val flavorRating: Int? = null, // 1-5
    val effectRating: Int? = null, // 1-5
    val harvestNotes: String? = null,
    val flowerWeeks: Int? = 8, // Tempo estimado de floração da strain
    val isAuto: Boolean = false, // Se é automática ou fotoperíodo
    val coverImagePath: String? = null // Caminho para a imagem de capa (no cofre)
)
