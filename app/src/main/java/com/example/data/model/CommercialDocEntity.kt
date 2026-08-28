package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DocType(val displayName: String, val codePrefix: String) {
    PRESUPUESTO("Presupuesto (Quote)", "PRE-2026"),
    PEDIDO("Pedido (Order)", "PED-2026"),
    ALBARAN("Albarán (Delivery Note)", "ALB-2026"),
    FACTURA("Factura (Invoice)", "FAC-2026")
}

enum class DocStatus(val displayName: String) {
    DRAFT("Borrador"),
    CONFIRMED("Confirmado"),
    VALIDATED("Validado Middle Office"),
    DELIVERED("Entregado en Almacén"),
    INVOICED("Facturado"),
    PAID("Cobrado")
}

@Entity(tableName = "commercial_docs")
data class CommercialDocEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val docType: DocType,
    val docNumber: String,
    val clientId: Long,
    val clientName: String,
    val clientCif: String,
    val clientAddress: String,
    val date: String,
    val subtotal: Double,
    val discountPercent: Double = 0.0,
    val discountAmount: Double = 0.0,
    val ivaPercent: Double = 21.0,           // Standard 21%, Reducido 10%, Superreducido 4%
    val ivaAmount: Double = 0.0,
    val recargoEquivalenciaPercent: Double = 0.0, // 5.2%, 1.4%, 0.5%
    val recargoAmount: Double = 0.0,
    val total: Double,
    val status: DocStatus = DocStatus.DRAFT,
    val itemsSummary: String,                // Readable line items summary
    val relatedDocNumber: String = "",       // Reference to preceding doc (e.g. Pedido for Albarán)
    val isCotejoVerified: Boolean = false,   // Cotejo documental status
    val cotejoNotes: String = "Pendiente de cotejo cruzado con albarán y pedido",
    val paymentMethod: String = "Transferencia Bancaria 30 días",
    val createdAt: Long = System.currentTimeMillis()
)
