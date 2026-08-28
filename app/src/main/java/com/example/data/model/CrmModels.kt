package com.example.data.model

data class LineItem(
    val productId: Long,
    val sku: String,
    val name: String,
    val quantity: Int,
    val unitCost: Double,
    val unitPrice: Double,
    val discountPercent: Double = 0.0,
    val subtotal: Double
)

data class CotejoVerificationResult(
    val docNumber: String,
    val clientName: String,
    val isBalanced: Boolean,
    val priceDiscrepancy: Double = 0.0,
    val quantityDiscrepancy: Int = 0,
    val taxDiscrepancy: Double = 0.0,
    val message: String,
    val details: List<String>
)

data class KpiDashboardSummary(
    val totalPipelineValue: Double,
    val wonRevenueMonth: Double,
    val activeDealsCount: Int,
    val winRatePercent: Int,
    val averageCsat: Float,
    val churnRiskAlertsCount: Int,
    val pendingCotejosCount: Int,
    val middleOfficeComplianceRate: Int,
    val backOfficeFulfillmentRate: Int
)

data class AiMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "user" or "agent"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val actionType: String? = null,
    val actionPayload: String? = null
)

data class MarketCrmPlatformInfo(
    val name: String,
    val idealProfile: String,
    val aiPillar2026: String,
    val ecosystem: String,
    val costComplexity: String,
    val startingPrice: String,
    val pros: List<String>,
    val cons: List<String>
)
