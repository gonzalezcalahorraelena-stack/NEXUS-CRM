package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CrmDatabase
import com.example.data.model.ActivityEntity
import com.example.data.model.ActivityType
import com.example.data.model.AiMessage
import com.example.data.model.ClientEntity
import com.example.data.model.ClientSegment
import com.example.data.model.ClientStatus
import com.example.data.model.CommercialDocEntity
import com.example.data.model.CotejoVerificationResult
import com.example.data.model.DealEntity
import com.example.data.model.DealPriority
import com.example.data.model.DealStage
import com.example.data.model.DocStatus
import com.example.data.model.DocType
import com.example.data.model.KpiDashboardSummary
import com.example.data.model.ProductEntity
import com.example.data.repository.CrmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val title: String) {
    DASHBOARD("Panel"),
    PIPELINE("Embudo"),
    CLIENTS("Clientes"),
    DOCUMENTS("Documentos"),
    AI_ADVISOR("Asistente IA"),
    CATALOG("Catálogo")
}

class CrmViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CrmRepository

    init {
        val db = CrmDatabase.getInstance(application)
        repository = CrmRepository(
            clientDao = db.clientDao(),
            dealDao = db.dealDao(),
            docDao = db.commercialDocDao(),
            activityDao = db.activityDao(),
            productDao = db.productDao()
        )
    }

    // Navigation State
    private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    // Search and Filter States
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStageFilter = MutableStateFlow<DealStage?>(null)
    val selectedStageFilter: StateFlow<DealStage?> = _selectedStageFilter.asStateFlow()

    private val _selectedDocTypeFilter = MutableStateFlow<DocType?>(null)
    val selectedDocTypeFilter: StateFlow<DocType?> = _selectedDocTypeFilter.asStateFlow()

    // Selected Client for 360° Detail View
    private val _selectedClient = MutableStateFlow<ClientEntity?>(null)
    val selectedClient: StateFlow<ClientEntity?> = _selectedClient.asStateFlow()

    // Selected Deal for Detail View
    private val _selectedDeal = MutableStateFlow<DealEntity?>(null)
    val selectedDeal: StateFlow<DealEntity?> = _selectedDeal.asStateFlow()

    // Selected Doc for Cotejo / Invoice View
    private val _selectedDoc = MutableStateFlow<CommercialDocEntity?>(null)
    val selectedDoc: StateFlow<CommercialDocEntity?> = _selectedDoc.asStateFlow()

    // Cotejo Result State
    private val _lastCotejoResult = MutableStateFlow<CotejoVerificationResult?>(null)
    val lastCotejoResult: StateFlow<CotejoVerificationResult?> = _lastCotejoResult.asStateFlow()

    // AI Chat & Generator States
    private val _aiMessages = MutableStateFlow<List<AiMessage>>(
        listOf(
            AiMessage(
                sender = "agent",
                text = "¡Hola! Soy tu Asistente Agéntico de CRM Nexus 2026. Puedo redactar seguimientos comerciales, analizar la probabilidad de cierre de tus acuerdos, resumir reuniones o verificar la sincronía entre tu Front Office y Back Office. ¿En qué te ayudo hoy?"
            )
        )
    )
    val aiMessages: StateFlow<List<AiMessage>> = _aiMessages.asStateFlow()

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    private val _draftedFollowUpText = MutableStateFlow<String?>(null)
    val draftedFollowUpText: StateFlow<String?> = _draftedFollowUpText.asStateFlow()

    private val _meetingSummaryText = MutableStateFlow<String?>(null)
    val meetingSummaryText: StateFlow<String?> = _meetingSummaryText.asStateFlow()

    // Status / Feedback message
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // Data Streams from Repository
    val allClients: StateFlow<List<ClientEntity>> = repository.allClients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredClients: StateFlow<List<ClientEntity>> = combine(
        repository.allClients,
        _searchQuery
    ) { clients, query ->
        if (query.isBlank()) clients
        else clients.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.company.contains(query, ignoreCase = true) ||
            it.cifNif.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDeals: StateFlow<List<DealEntity>> = repository.allDeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDocuments: StateFlow<List<CommercialDocEntity>> = repository.allDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredDocuments: StateFlow<List<CommercialDocEntity>> = combine(
        repository.allDocuments,
        _selectedDocTypeFilter,
        _searchQuery
    ) { docs, typeFilter, query ->
        docs.filter { doc ->
            (typeFilter == null || doc.docType == typeFilter) &&
            (query.isBlank() || doc.clientName.contains(query, ignoreCase = true) || doc.docNumber.contains(query, ignoreCase = true))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allActivities: StateFlow<List<ActivityEntity>> = repository.allActivities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts: StateFlow<List<ProductEntity>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardKpis: StateFlow<KpiDashboardSummary> = repository.dashboardSummary
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            KpiDashboardSummary(
                totalPipelineValue = 82400.0,
                wonRevenueMonth = 9600.0,
                activeDealsCount = 4,
                winRatePercent = 75,
                averageCsat = 4.6f,
                churnRiskAlertsCount = 1,
                pendingCotejosCount = 2,
                middleOfficeComplianceRate = 96,
                backOfficeFulfillmentRate = 92
            )
        )

    // Actions
    fun setTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setStageFilter(stage: DealStage?) {
        _selectedStageFilter.value = stage
    }

    fun setDocTypeFilter(type: DocType?) {
        _selectedDocTypeFilter.value = type
    }

    fun selectClient(client: ClientEntity?) {
        _selectedClient.value = client
    }

    fun selectDeal(deal: DealEntity?) {
        _selectedDeal.value = deal
    }

    fun selectDoc(doc: CommercialDocEntity?) {
        _selectedDoc.value = doc
    }

    fun clearSnackbarMessage() {
        _snackbarMessage.value = null
    }

    fun updateDealStage(dealId: Long, newStage: DealStage) {
        viewModelScope.launch {
            val prob = newStage.defaultProbability
            repository.updateDealStage(dealId, newStage, prob)
            _snackbarMessage.value = "Oportunidad movida a ${newStage.displayName}"
        }
    }

    fun addDeal(
        clientId: Long,
        clientName: String,
        company: String,
        title: String,
        value: Double,
        stage: DealStage,
        priority: DealPriority,
        expectedDate: String,
        notes: String
    ) {
        viewModelScope.launch {
            val deal = DealEntity(
                clientId = clientId,
                clientName = clientName,
                company = company,
                title = title,
                value = value,
                stage = stage,
                winProbabilityPercent = stage.defaultProbability,
                leadScore = (60..95).random(),
                priority = priority,
                expectedCloseDate = expectedDate,
                notes = notes
            )
            repository.insertDeal(deal)
            // Auto-record interaction activity
            repository.insertActivity(
                ActivityEntity(
                    clientId = clientId,
                    clientName = clientName,
                    type = ActivityType.TASK,
                    title = "Nueva Oportunidad creada: $title",
                    description = "Importe: $value € | Etapa: ${stage.displayName}"
                )
            )
            _snackbarMessage.value = "Oportunidad creada con éxito."
        }
    }

    fun addClient(
        name: String,
        company: String,
        email: String,
        phone: String,
        cifNif: String,
        address: String,
        segment: ClientSegment,
        notes: String
    ) {
        viewModelScope.launch {
            val client = ClientEntity(
                name = name,
                company = company,
                email = email,
                phone = phone,
                cifNif = cifNif,
                address = address,
                segment = segment,
                status = ClientStatus.PROSPECT,
                notes = notes
            )
            val newId = repository.insertClient(client)
            repository.insertActivity(
                ActivityEntity(
                    clientId = newId,
                    clientName = name,
                    type = ActivityType.NOTE,
                    title = "Cliente registrado en CRM",
                    description = "Fichero maestro de clientes actualizado con CIF: $cifNif"
                )
            )
            _snackbarMessage.value = "Cliente añadido correctamente."
        }
    }

    fun addCommercialDoc(
        docType: DocType,
        clientId: Long,
        clientName: String,
        clientCif: String,
        clientAddress: String,
        subtotal: Double,
        discountPercent: Double,
        ivaPercent: Double,
        recargoPercent: Double,
        itemsSummary: String,
        relatedDoc: String
    ) {
        viewModelScope.launch {
            val discountAmount = subtotal * (discountPercent / 100.0)
            val baseImponible = subtotal - discountAmount
            val ivaAmount = baseImponible * (ivaPercent / 100.0)
            val recargoAmount = baseImponible * (recargoPercent / 100.0)
            val total = baseImponible + ivaAmount + recargoAmount

            val count = (100..999).random()
            val docNumber = "${docType.codePrefix}-$count"

            val doc = CommercialDocEntity(
                docType = docType,
                docNumber = docNumber,
                clientId = clientId,
                clientName = clientName,
                clientCif = clientCif,
                clientAddress = clientAddress,
                date = "2026-08-28",
                subtotal = subtotal,
                discountPercent = discountPercent,
                discountAmount = discountAmount,
                ivaPercent = ivaPercent,
                ivaAmount = ivaAmount,
                recargoEquivalenciaPercent = recargoPercent,
                recargoAmount = recargoAmount,
                total = total,
                status = if (docType == DocType.PRESUPUESTO) DocStatus.DRAFT else DocStatus.CONFIRMED,
                itemsSummary = itemsSummary,
                relatedDocNumber = relatedDoc,
                isCotejoVerified = false
            )
            repository.insertDocument(doc)
            _snackbarMessage.value = "${docType.displayName} creado: $docNumber"
        }
    }

    fun addProduct(
        sku: String,
        name: String,
        description: String,
        category: String,
        costPrice: Double,
        marginPercent: Double,
        stock: Int,
        safetyStock: Int
    ) {
        viewModelScope.launch {
            val salePrice = costPrice * (1.0 + marginPercent)
            val product = ProductEntity(
                sku = sku,
                name = name,
                description = description,
                category = category,
                costPrice = costPrice,
                marginPercent = marginPercent,
                salePrice = salePrice,
                stockQuantity = stock,
                safetyStock = safetyStock
            )
            repository.insertProduct(product)
            _snackbarMessage.value = "Producto añadido: $name (PV: ${String.format("%.2f", salePrice)} €)"
        }
    }

    fun addActivity(
        clientId: Long,
        clientName: String,
        type: ActivityType,
        title: String,
        description: String
    ) {
        viewModelScope.launch {
            val activity = ActivityEntity(
                clientId = clientId,
                clientName = clientName,
                type = type,
                title = title,
                description = description
            )
            repository.insertActivity(activity)
            _snackbarMessage.value = "Actividad registrada."
        }
    }

    fun toggleActivityDone(activity: ActivityEntity) {
        viewModelScope.launch {
            repository.toggleActivityDone(activity.id, !activity.isCompleted)
        }
    }

    // Execute Cotejo Documental
    fun verifyCotejo(doc: CommercialDocEntity) {
        viewModelScope.launch {
            val result = repository.performCotejoVerification(doc)
            _lastCotejoResult.value = result
            _selectedDoc.value = doc.copy(isCotejoVerified = result.isBalanced)
            _snackbarMessage.value = if (result.isBalanced) "✅ Cotejo validado sin descuadres." else "⚠️ Alerta de descuadre en Cotejo."
        }
    }

    // AI Actions
    fun requestAiFollowUp(clientName: String, company: String, context: String, lang: String = "Español") {
        viewModelScope.launch {
            _isAiGenerating.value = true
            val text = repository.draftAiFollowUp(clientName, company, context, lang)
            _draftedFollowUpText.value = text
            _isAiGenerating.value = false
        }
    }

    fun requestMeetingSummary(rawNotes: String) {
        viewModelScope.launch {
            _isAiGenerating.value = true
            val text = repository.summarizeMeetingNotes(rawNotes)
            _meetingSummaryText.value = text
            _isAiGenerating.value = false
        }
    }

    fun sendAiUserMessage(userText: String) {
        if (userText.isBlank()) return
        val userMsg = AiMessage(sender = "user", text = userText)
        _aiMessages.value = _aiMessages.value + userMsg

        viewModelScope.launch {
            _isAiGenerating.value = true
            val contextInfo = "Resumen del CRM actual: ${_allDealsCount()} oportunidades en pipeline, ${_allClientsCount()} clientes registrados, ${_pendingCotejoCount()} documentos pendientes de cotejo documental."
            val replyText = repository.askAiAgent(userText, contextInfo)
            val agentMsg = AiMessage(sender = "agent", text = replyText)
            _aiMessages.value = _aiMessages.value + agentMsg
            _isAiGenerating.value = false
        }
    }

    private fun _allDealsCount() = allDeals.value.size
    private fun _allClientsCount() = allClients.value.size
    private fun _pendingCotejoCount() = allDocuments.value.count { !it.isCotejoVerified }
}
