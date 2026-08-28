package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DealStage(val displayName: String, val stepOrder: Int, val defaultProbability: Int) {
    LEAD("Lead / Prospección", 1, 20),
    CONTACTED("Contactado", 2, 40),
    PROPOSAL("Propuesta / CPQ", 3, 60),
    NEGOTIATION("Negociación", 4, 80),
    WON("Ganado (Cerrado)", 5, 100),
    LOST("Perdido", 6, 0)
}

enum class DealPriority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}

@Entity(tableName = "deals")
data class DealEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val clientId: Long,
    val clientName: String,
    val company: String,
    val title: String,
    val value: Double,
    val stage: DealStage = DealStage.LEAD,
    val winProbabilityPercent: Int = 30,
    val leadScore: Int = 75,             // AI Predictive Score 0-100
    val priority: DealPriority = DealPriority.MEDIUM,
    val expectedCloseDate: String = "2026-09-30",
    val aiNextBestAction: String = "Enviar propuesta personalizada y coordinar demo",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
