package com.nozcodex.growgreen.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "seeds")
data class SeedEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val strainName: String,
    val breeder: String, // Banco de Sementes (ex: Royal Queen, Barney's)
    val type: String,    // Automática, Feminizada, Regular
    val category: String, // Sativa, Indica, Híbrida
    val quantity: Int,
    val germinationRate: Float = 0f, // Calculado automaticamente
    val acquisitionDate: Long = System.currentTimeMillis(),
    val notes: String? = null
)

@Entity(tableName = "inventory")
data class InventoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemName: String,
    val category: String, // Fertilizante, Substrato, Vaso, Outros
    val currentAmount: Float, // Litros, Gramas, Unidades
    val unit: String,        // ml, g, L, un
    val minThreshold: Float,  // Para alertas de estoque baixo
    val lastReplenished: Long = System.currentTimeMillis()
)
