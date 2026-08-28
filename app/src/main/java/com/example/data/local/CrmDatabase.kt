package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.ActivityEntity
import com.example.data.model.ActivityType
import com.example.data.model.ClientEntity
import com.example.data.model.ClientSegment
import com.example.data.model.ClientStatus
import com.example.data.model.CommercialDocEntity
import com.example.data.model.DealEntity
import com.example.data.model.DealPriority
import com.example.data.model.DealStage
import com.example.data.model.DocStatus
import com.example.data.model.DocType
import com.example.data.model.ProductEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ClientEntity::class,
        DealEntity::class,
        CommercialDocEntity::class,
        ActivityEntity::class,
        ProductEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CrmDatabase : RoomDatabase() {
    abstract fun clientDao(): ClientDao
    abstract fun dealDao(): DealDao
    abstract fun commercialDocDao(): CommercialDocDao
    abstract fun activityDao(): ActivityDao
    abstract fun productDao(): ProductDao

    companion object {
        @Volatile
        private var INSTANCE: CrmDatabase? = null

        fun getInstance(context: Context): CrmDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CrmDatabase::class.java,
                    "crm_nexus_database.db"
                ).addCallback(DatabaseCallback(context.applicationContext))
                 .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                populateInitialData(getInstance(context))
            }
        }

        private suspend fun populateInitialData(database: CrmDatabase) {
            val clientDao = database.clientDao()
            val dealDao = database.dealDao()
            val docDao = database.commercialDocDao()
            val activityDao = database.activityDao()
            val productDao = database.productDao()

            // 1. Initial Products with formula PV = PC * (1 + Mc)
            val products = listOf(
                ProductEntity(
                    sku = "SRV-IA-AGNT",
                    name = "Suscripción Agente IA 2026 (Enterprise)",
                    description = "Motor agéntico con contexto universal y ejecución autónoma de workflows",
                    category = "Software SaaS",
                    costPrice = 120.00,
                    marginPercent = 0.65,
                    salePrice = 198.00, // 120 * 1.65
                    stockQuantity = 999,
                    safetyStock = 50,
                    unit = "licencia/mes"
                ),
                ProductEntity(
                    sku = "SRV-INT-ERP",
                    name = "Módulo Integración CRM-ERP Sync",
                    description = "Conexión bidireccional Front Office y Back Office con cotejo documental",
                    category = "Integración",
                    costPrice = 850.00,
                    marginPercent = 0.50,
                    salePrice = 1275.00, // 850 * 1.50
                    stockQuantity = 50,
                    safetyStock = 10,
                    unit = "instancia"
                ),
                ProductEntity(
                    sku = "CNS-REV-OPS",
                    name = "Consultoría Revenue Operations (RevOps)",
                    description = "Auditoría de procesos de venta y eliminación de silos departamentales",
                    category = "Servicios",
                    costPrice = 450.00,
                    marginPercent = 0.40,
                    salePrice = 630.00,
                    stockQuantity = 15,
                    safetyStock = 5,
                    unit = "jornada"
                ),
                ProductEntity(
                    sku = "HW-SVR-EDGE",
                    name = "Servidor Gateway Edge IoT Middle Office",
                    description = "Hardware local para validación y auditoría de riesgos de compliance",
                    category = "Hardware",
                    costPrice = 1100.00,
                    marginPercent = 0.35,
                    salePrice = 1485.00,
                    stockQuantity = 4, // Low stock alert!
                    safetyStock = 8,
                    unit = "ud"
                )
            )
            productDao.insertAll(products)

            // 2. Initial Clients (Front Office)
            val clients = listOf(
                ClientEntity(
                    name = "Carlos Mendoza",
                    company = "Logística & Retail Mediterráneo S.L.",
                    email = "carlos.mendoza@logimedit.es",
                    phone = "+34 622 341 902",
                    cifNif = "B-88234192",
                    address = "Av. de la Industria 45, Valencia",
                    segment = ClientSegment.ENTERPRISE,
                    status = ClientStatus.ACTIVE,
                    csatScore = 4.8f,
                    churnRiskPercent = 8,
                    totalRevenue = 45200.0,
                    assignedAgent = "Elena González",
                    notes = "Cuenta clave. Prioridad en la sincronización de inventario con su ERP central.",
                    industry = "Logística y Transporte"
                ),
                ClientEntity(
                    name = "Laura Serrano",
                    company = "Innovación Farmacéutica BioNext",
                    email = "lserrano@bionext.com",
                    phone = "+34 671 890 234",
                    cifNif = "A-99381204",
                    address = "Parque Tecnológico Módulo 3, Madrid",
                    segment = ClientSegment.KEY_ACCOUNT,
                    status = ClientStatus.ACTIVE,
                    csatScore = 4.9f,
                    churnRiskPercent = 5,
                    totalRevenue = 68400.0,
                    assignedAgent = "Elena González",
                    notes = "Requiere estricto cumplimiento normativo en Middle Office para contratos clínicos.",
                    industry = "Salud y Farma"
                ),
                ClientEntity(
                    name = "Marc Vidal",
                    company = "Vidal Maquinaria Industrial",
                    email = "mvidal@vidalmaquinaria.cat",
                    phone = "+34 639 123 456",
                    cifNif = "B-77123901",
                    address = "Polígono Can Roses, Barcelona",
                    segment = ClientSegment.B2B_SCALEUP,
                    status = ClientStatus.PROSPECT,
                    csatScore = 3.6f,
                    churnRiskPercent = 48, // Churn risk alert
                    totalRevenue = 14200.0,
                    assignedAgent = "Elena González",
                    notes = "Detectada lentitud en atención de soporte de facturación. Señal de riesgo en CRM analítico.",
                    industry = "Manufactura"
                ),
                ClientEntity(
                    name = "Beatriz Gómez",
                    company = "Consultores Estratégicos Aitana",
                    email = "bgomez@aitanaconsult.es",
                    phone = "+34 612 998 443",
                    cifNif = "B-12893475",
                    address = "C/ Gran Vía 12, Murcia",
                    segment = ClientSegment.PYME,
                    status = ClientStatus.PROSPECT,
                    csatScore = 4.2f,
                    churnRiskPercent = 18,
                    totalRevenue = 8500.0,
                    assignedAgent = "Elena González",
                    notes = "Interesados en automatización de fuerza de ventas (SFA) para su equipo de 15 comerciales.",
                    industry = "Servicios Profesionales"
                )
            )
            clientDao.insertAll(clients)

            // 3. Initial Pipeline Deals (Embudo de Ventas)
            val deals = listOf(
                DealEntity(
                    clientId = 1,
                    clientName = "Carlos Mendoza",
                    company = "Logística & Retail Mediterráneo S.L.",
                    title = "Despliegue Agente IA & Sincronía ERP 2026",
                    value = 24500.0,
                    stage = DealStage.NEGOTIATION,
                    winProbabilityPercent = 85,
                    leadScore = 92,
                    priority = DealPriority.HIGH,
                    expectedCloseDate = "2026-09-15",
                    aiNextBestAction = "Validar borrador de contrato con Middle Office y enviar anexo de SLA."
                ),
                DealEntity(
                    clientId = 2,
                    clientName = "Laura Serrano",
                    company = "Innovación Farmacéutica BioNext",
                    title = "Ampliación Licencias Cloud & Compliance Suite",
                    value = 36800.0,
                    stage = DealStage.PROPOSAL,
                    winProbabilityPercent = 70,
                    leadScore = 88,
                    priority = DealPriority.URGENT,
                    expectedCloseDate = "2026-09-28",
                    aiNextBestAction = "Programar demo técnica de auditoría de trazabilidad documental."
                ),
                DealEntity(
                    clientId = 3,
                    clientName = "Marc Vidal",
                    company = "Vidal Maquinaria Industrial",
                    title = "Integración CPQ & Automatización Presupuestos",
                    value = 12900.0,
                    stage = DealStage.CONTACTED,
                    winProbabilityPercent = 40,
                    leadScore = 65,
                    priority = DealPriority.MEDIUM,
                    expectedCloseDate = "2026-10-10",
                    aiNextBestAction = "Llamada proactiva para revisar incidencias de facturación previas antes de enviar propuesta."
                ),
                DealEntity(
                    clientId = 4,
                    clientName = "Beatriz Gómez",
                    company = "Consultores Estratégicos Aitana",
                    title = "Implantación Fase 1 MVP CRM Nexus",
                    value = 8500.0,
                    stage = DealStage.LEAD,
                    winProbabilityPercent = 25,
                    leadScore = 78,
                    priority = DealPriority.MEDIUM,
                    expectedCloseDate = "2026-10-30",
                    aiNextBestAction = "Enviar caso de estudio de reducción de tiempos de respuesta en un 25%."
                ),
                DealEntity(
                    clientId = 1,
                    clientName = "Carlos Mendoza",
                    company = "Logística & Retail Mediterráneo S.L.",
                    title = "Renovación Anual Mantenimiento Preventivo",
                    value = 9600.0,
                    stage = DealStage.WON,
                    winProbabilityPercent = 100,
                    leadScore = 95,
                    priority = DealPriority.LOW,
                    expectedCloseDate = "2026-08-15",
                    aiNextBestAction = "Cerrado con éxito. Emitir factura y confirmar orden de aprovisionamiento."
                )
            )
            dealDao.insertAll(deals)

            // 4. Commercial Documents (Quote-to-Cash & Cotejo Documental)
            val docs = listOf(
                CommercialDocEntity(
                    docType = DocType.FACTURA,
                    docNumber = "FAC-2026-0089",
                    clientId = 1,
                    clientName = "Logística & Retail Mediterráneo S.L.",
                    clientCif = "B-88234192",
                    clientAddress = "Av. de la Industria 45, Valencia",
                    date = "2026-08-20",
                    subtotal = 9600.0,
                    discountPercent = 5.0,
                    discountAmount = 480.0,
                    ivaPercent = 21.0,
                    ivaAmount = 1915.20,
                    total = 11035.20,
                    status = DocStatus.PAID,
                    itemsSummary = "1x Módulo Integración CRM-ERP Sync + 5x Jornadas Consultoría RevOps",
                    relatedDocNumber = "ALB-2026-0089",
                    isCotejoVerified = true,
                    cotejoNotes = "Cotejo validado 100%: Coincidencia total con Pedido PED-2026-0089 y Albarán ALB-2026-0089"
                ),
                CommercialDocEntity(
                    docType = DocType.ALBARAN,
                    docNumber = "ALB-2026-0104",
                    clientId = 2,
                    clientName = "Innovación Farmacéutica BioNext",
                    clientCif = "A-99381204",
                    clientAddress = "Parque Tecnológico Módulo 3, Madrid",
                    date = "2026-08-25",
                    subtotal = 15400.0,
                    ivaPercent = 21.0,
                    ivaAmount = 3234.00,
                    total = 18634.00,
                    status = DocStatus.DELIVERED,
                    itemsSummary = "10x Licencias Agente IA Enterprise + 1x Gateway IoT Middle Office",
                    relatedDocNumber = "PED-2026-0104",
                    isCotejoVerified = true,
                    cotejoNotes = "Entrega firmada en almacén. Pendiente de emitir Factura final."
                ),
                CommercialDocEntity(
                    docType = DocType.PEDIDO,
                    docNumber = "PED-2026-0112",
                    clientId = 3,
                    clientName = "Vidal Maquinaria Industrial",
                    clientCif = "B-77123901",
                    clientAddress = "Polígono Can Roses, Barcelona",
                    date = "2026-08-27",
                    subtotal = 12900.0,
                    discountPercent = 0.0,
                    discountAmount = 0.0,
                    ivaPercent = 21.0,
                    ivaAmount = 2709.00,
                    total = 15609.00,
                    status = DocStatus.CONFIRMED,
                    itemsSummary = "1x Módulo Integración CRM-ERP + 2x Jornadas RevOps",
                    relatedDocNumber = "PRE-2026-0112",
                    isCotejoVerified = false,
                    cotejoNotes = "ALERTA COTEJO: El albarán provisional contiene 3 jornadas pero el pedido registró 2. Se requiere ajuste previo a facturación."
                ),
                CommercialDocEntity(
                    docType = DocType.PRESUPUESTO,
                    docNumber = "PRE-2026-0125",
                    clientId = 4,
                    clientName = "Consultores Estratégicos Aitana",
                    clientCif = "B-12893475",
                    clientAddress = "C/ Gran Vía 12, Murcia",
                    date = "2026-08-28",
                    subtotal = 8500.0,
                    ivaPercent = 21.0,
                    ivaAmount = 1785.00,
                    total = 10285.00,
                    status = DocStatus.DRAFT,
                    itemsSummary = "Fase 1 Implantación MVP (Mínimo Viable Funcional) + Formación práctica",
                    relatedDocNumber = "",
                    isCotejoVerified = false,
                    cotejoNotes = "Propuesta comercial activa. Vigencia de 30 días."
                )
            )
            docDao.insertAll(docs)

            // 5. Activities & Interactions
            val activities = listOf(
                ActivityEntity(
                    clientId = 1,
                    clientName = "Carlos Mendoza",
                    type = ActivityType.MEETING,
                    title = "Reunión de Sincronización Front/Back Office",
                    description = "Validación de integración de stock en tiempo real con el Director Financiero.",
                    aiSentiment = "Positivo"
                ),
                ActivityEntity(
                    clientId = 3,
                    clientName = "Marc Vidal",
                    type = ActivityType.AI_SIGNAL,
                    title = "Alerta de Riesgo Churn (IA 2026)",
                    description = "El cliente ha realizado 3 consultas sobre facturación sin resolver en 48h. Sugerida llamada prioritaria.",
                    aiSentiment = "En Riesgo"
                ),
                ActivityEntity(
                    clientId = 2,
                    clientName = "Laura Serrano",
                    type = ActivityType.WHATSAPP,
                    title = "Confirmación de Entrega Albarán ALB-2026-0104",
                    description = "Cliente confirma recepción conforme de equipamiento en almacén central.",
                    aiSentiment = "Positivo"
                ),
                ActivityEntity(
                    clientId = 4,
                    clientName = "Beatriz Gómez",
                    type = ActivityType.EMAIL,
                    title = "Envío de Propuesta Comercial PRE-2026-0125",
                    description = "Enviada propuesta para adopción gradual MVP con métricas cuantificables.",
                    aiSentiment = "Neutro"
                )
            )
            activityDao.insertAll(activities)
        }
    }
}
