package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ActivityType(val displayName: String) {
    CALL("Llamada Telefónica"),
    EMAIL("Correo Electrónico"),
    MEETING("Reunión Comercial"),
    WHATSAPP("Mensajería WhatsApp"),
    AI_SIGNAL("Señal AI Universal Context"),
    NOTE("Nota Administrativa"),
    TASK("Tarea de Seguimiento")
}

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val clientId: Long,
    val clientName: String,
    val dealId: Long? = null,
    val type: ActivityType = ActivityType.NOTE,
    val title: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false,
    val aiSentiment: String = "Positivo",   // Positivo, Neutro, En Riesgo, Urgente
    val createdBy: String = "Elena González"
)
