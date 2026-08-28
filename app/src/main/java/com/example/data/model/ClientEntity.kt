package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ClientSegment {
    ENTERPRISE,
    B2B_SCALEUP,
    PYME,
    KEY_ACCOUNT
}

enum class ClientStatus {
    ACTIVE,
    PROSPECT,
    AT_RISK,
    INACTIVE
}

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val company: String,
    val email: String,
    val phone: String,
    val cifNif: String,
    val address: String,
    val segment: ClientSegment = ClientSegment.PYME,
    val status: ClientStatus = ClientStatus.PROSPECT,
    val csatScore: Float = 4.5f,        // 1.0 to 5.0
    val churnRiskPercent: Int = 15,     // 0 to 100%
    val totalRevenue: Double = 0.0,
    val assignedAgent: String = "Elena González",
    val notes: String = "",
    val industry: String = "Tecnología",
    val lastContactDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)
