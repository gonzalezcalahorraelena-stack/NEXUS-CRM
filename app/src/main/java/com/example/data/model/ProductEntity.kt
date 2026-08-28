package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sku: String,
    val name: String,
    val description: String,
    val category: String,
    val costPrice: Double,             // Precio de Coste (PC)
    val marginPercent: Double,         // Margen Comercial (Mc) e.g., 0.35 for 35%
    val salePrice: Double,             // PV = PC * (1 + Mc)
    val stockQuantity: Int,
    val safetyStock: Int = 10,         // Stock de seguridad
    val unit: String = "ud",
    val defaultIva: Double = 21.0
) {
    val isLowStock: Boolean
        get() = stockQuantity <= safetyStock
}
