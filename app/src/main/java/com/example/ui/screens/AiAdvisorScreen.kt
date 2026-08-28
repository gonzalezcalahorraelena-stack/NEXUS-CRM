package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AiMessage
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBadgeAlert
import com.example.ui.theme.BentoBadgeAlertText
import com.example.ui.theme.BentoBadgeMint
import com.example.ui.theme.BentoBadgeMintText
import com.example.ui.theme.BentoBadgeSky
import com.example.ui.theme.BentoBadgeSkyText
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoBorderLight
import com.example.ui.theme.BentoHeroContainer
import com.example.ui.theme.BentoHeroOnContainer
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoSurfaceVariant
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.StatusLost
import com.example.ui.theme.StatusPurple
import com.example.ui.theme.StatusWon
import com.example.ui.viewmodel.CrmViewModel

@Composable
fun AiAdvisorScreen(
    viewModel: CrmViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isAiGenerating.collectAsStateWithLifecycle()
    val draftedText by viewModel.draftedFollowUpText.collectAsStateWithLifecycle()
    val meetingSummary by viewModel.meetingSummaryText.collectAsStateWithLifecycle()

    var selectedSubTab by remember { mutableStateOf(0) }
    var chatInput by remember { mutableStateOf("") }

    // Drafter tool state
    var drafterClient by remember { mutableStateOf("Carlos Mendoza") }
    var drafterCompany by remember { mutableStateOf("Logística & Retail Mediterráneo") }
    var drafterContext by remember { mutableStateOf("Negociación avanzada del despliegue de agentes IA y sincronía con su ERP.") }
    var drafterLang by remember { mutableStateOf("Español") }

    // Meeting summarizer state
    var rawMeetingNotes by remember {
        mutableStateOf("El cliente Carlos estuvo muy receptivo pero preocupado por el tiempo de implementación. Solicitó que la integración Front/Back no interfiera en la campaña de Navidad. Pidió demo de cotejo documental el próximo martes a las 10:00.")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BentoBackground)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Bento Sub Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedSubTab,
            edgePadding = 0.dp,
            containerColor = BentoBackground,
            contentColor = BentoHeroOnContainer,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                    color = BentoHeroOnContainer
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("Chat Agente", fontWeight = if (selectedSubTab == 0) FontWeight.Bold else FontWeight.Normal, color = if (selectedSubTab == 0) BentoHeroOnContainer else BentoTextSecondary) }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("Redactor", fontWeight = if (selectedSubTab == 1) FontWeight.Bold else FontWeight.Normal, color = if (selectedSubTab == 1) BentoHeroOnContainer else BentoTextSecondary) }
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                text = { Text("Resumen Reunión", fontWeight = if (selectedSubTab == 2) FontWeight.Bold else FontWeight.Normal, color = if (selectedSubTab == 2) BentoHeroOnContainer else BentoTextSecondary) }
            )
            Tab(
                selected = selectedSubTab == 3,
                onClick = { selectedSubTab = 3 },
                text = { Text("Estrategia 2026", fontWeight = if (selectedSubTab == 3) FontWeight.Bold else FontWeight.Normal, color = if (selectedSubTab == 3) BentoHeroOnContainer else BentoTextSecondary) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedSubTab) {
            0 -> {
                // Interactive Agentic Chat
                Column(modifier = Modifier.fillMaxSize()) {
                    // Quick Action Bento Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        item {
                            ChipPrompt(
                                text = "💡 Diagnosticar sincronía Front/Back",
                                onClick = {
                                    viewModel.sendAiUserMessage("Realiza un diagnóstico de la sincronía entre mi CRM (Front Office) y el ERP (Back Office), identificando puntos de riesgo.")
                                }
                            )
                        }
                        item {
                            ChipPrompt(
                                text = "🎯 Reglas para evitar el 63% de fracaso",
                                onClick = {
                                    viewModel.sendAiUserMessage("Explícame las 10 reglas de oro metodológicas para que la adopción de este CRM sea un éxito y evitar el fracaso del 63% de proyectos.")
                                }
                            )
                        }
                        item {
                            ChipPrompt(
                                text = "📈 Predicción de ingresos mes",
                                onClick = {
                                    viewModel.sendAiUserMessage("Analiza mi pipeline de ventas y genera una recomendación para acelerar las oportunidades en etapa de Negociación.")
                                }
                            )
                        }
                    }

                    // Messages List
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(aiMessages, key = { it.id }) { msg ->
                            ChatMessageBubble(msg = msg)
                        }
                        if (isGenerating) {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = BentoHeroOnContainer
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "El Agente IA está analizando...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BentoHeroOnContainer,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Input Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = chatInput,
                            onValueChange = { chatInput = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_chat_input"),
                            placeholder = { Text("Pregunta a tu Agente CRM...") },
                            shape = RoundedCornerShape(100.dp),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BentoHeroOnContainer,
                                unfocusedBorderColor = BentoBorderLight,
                                focusedContainerColor = BentoSurface,
                                unfocusedContainerColor = BentoSurface
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (chatInput.isNotBlank()) {
                                    val text = chatInput
                                    chatInput = ""
                                    viewModel.sendAiUserMessage(text)
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(BentoHeroOnContainer)
                                .testTag("btn_send_ai")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Enviar", tint = Color.White)
                        }
                    }
                }
            }
            1 -> {
                // Follow-up Drafter
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 40.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = BentoSurface),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BentoBorderLight, RoundedCornerShape(24.dp))
                                    .padding(18.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(BentoHeroContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Translate,
                                                contentDescription = null,
                                                tint = BentoHeroOnContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Redactor Agéntico de Seguimiento",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = BentoTextPrimary
                                            )
                                            Text(
                                                text = "Genera mensajes de cortesía comercial (Módulo MF0977_2).",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = BentoTextSecondary
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = drafterClient,
                                        onValueChange = { drafterClient = it },
                                        label = { Text("Nombre del Contacto") },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BentoHeroOnContainer,
                                            unfocusedBorderColor = BentoBorderLight
                                        )
                                    )

                                    OutlinedTextField(
                                        value = drafterCompany,
                                        onValueChange = { drafterCompany = it },
                                        label = { Text("Empresa") },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BentoHeroOnContainer,
                                            unfocusedBorderColor = BentoBorderLight
                                        )
                                    )

                                    OutlinedTextField(
                                        value = drafterContext,
                                        onValueChange = { drafterContext = it },
                                        label = { Text("Contexto de la negociación / Objetivo") },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        maxLines = 3,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BentoHeroOnContainer,
                                            unfocusedBorderColor = BentoBorderLight
                                        )
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { drafterLang = "Español" },
                                            shape = RoundedCornerShape(100.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (drafterLang == "Español") BentoHeroOnContainer else BentoSurfaceVariant
                                            )
                                        ) {
                                            Text("Español 🇪🇸", color = if (drafterLang == "Español") Color.White else BentoTextPrimary)
                                        }

                                        Button(
                                            onClick = { drafterLang = "English" },
                                            shape = RoundedCornerShape(100.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (drafterLang == "English") BentoHeroOnContainer else BentoSurfaceVariant
                                            )
                                        ) {
                                            Text("English 🇬🇧", color = if (drafterLang == "English") Color.White else BentoTextPrimary)
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.requestAiFollowUp(drafterClient, drafterCompany, drafterContext, drafterLang)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BentoHeroOnContainer)
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Generar Borrador de Seguimiento", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    if (draftedText != null) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = BentoHeroContainer),
                                elevation = CardDefaults.cardElevation(0.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Borrador Generado:",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = BentoHeroOnContainer
                                        )
                                        IconButton(onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("CRM Follow-up", draftedText)
                                            clipboard.setPrimaryClip(clip)
                                        }) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Copiar", tint = BentoHeroOnContainer)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = draftedText ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BentoHeroOnContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // Meeting / Call Summarizer
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 40.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = BentoSurface),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BentoBorderLight, RoundedCornerShape(24.dp))
                                    .padding(18.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(BentoHeroContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.HistoryEdu,
                                                contentDescription = null,
                                                tint = BentoHeroOnContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Resumidor de Llamadas y Reuniones",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = BentoTextPrimary
                                            )
                                            Text(
                                                text = "Pega transcripciones o notas. La IA extrae acuerdos y tareas.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = BentoTextSecondary
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = rawMeetingNotes,
                                        onValueChange = { rawMeetingNotes = it },
                                        label = { Text("Notas de la reunión") },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = 4,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BentoHeroOnContainer,
                                            unfocusedBorderColor = BentoBorderLight
                                        )
                                    )

                                    Button(
                                        onClick = {
                                            viewModel.requestMeetingSummary(rawMeetingNotes)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BentoHeroOnContainer)
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Estructurar Resumen Ejecutivo", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    if (meetingSummary != null) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = BentoHeroContainer),
                                elevation = CardDefaults.cardElevation(0.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Resumen Estructurado (Universal Context):",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = BentoHeroOnContainer
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = meetingSummary ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BentoHeroOnContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                // Strategic Guide 2026
                StrategicGuideSection()
            }
        }
    }
}

@Composable
private fun StrategicGuideSection() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 60.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BentoSurface),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BentoBorderLight, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = "📜 Evolución Histórica del CRM",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BentoHeroOnContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "• 1956: Rolodex manual de tarjetas giratorias (Hildaur Neilsen).\n" +
                                   "• 1987: Digitalización temprana con ACT! (el primer Rolodex digital).\n" +
                                   "• 1993-1995: Thomas Siebel funda Siebel Systems y acuña el término 'CRM'.\n" +
                                   "• 1999: Marc Benioff lanza Salesforce, democratizando el modelo SaaS en la nube.\n" +
                                   "• 2008-2010: Auge del CRM Social y la omnicanalidad (Radian6, WhatsApp).\n" +
                                   "• 2026: Era Agéntica y Universal Context (sistemas que ejecutan flujos autónomos).",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextPrimary
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BentoSurface),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BentoBorderLight, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = "🛡️ Las 10 Reglas de Oro de Implementación",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BentoBadgeMintText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "1. Establecer objetivos SMART cuantificables (ej. reducir tiempo respuesta 25%).\n" +
                                   "2. Alinear Negocio y TI (el negocio lidera, TI habilita).\n" +
                                   "3. Patrocinio ejecutivo activo desde la dirección corporativa.\n" +
                                   "4. Funcionalidad impulsada por metas (evitar 'feature creep').\n" +
                                   "5. Minimizar personalizaciones: apostar por lo nativo ('Vanilla').\n" +
                                   "6. Consultores e integradores certificados en su última versión.\n" +
                                   "7. Involucrar a los usuarios finales desde el prototipado.\n" +
                                   "8. Formar en procesos de negocio, no solo en tocar botones.\n" +
                                   "9. Implementación por fases: buscar 'ganancias rápidas' (MVP 3-4 meses).\n" +
                                   "10. Auditar y calibrar KPIs constantemente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextPrimary
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BentoSurface),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BentoBorderLight, RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = "🗺️ Comparativa Top Plataformas 2026",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BentoHeroOnContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "• Attio: Startups B2B ágiles | IA nativa, Universal Context sin registro manual.\n" +
                                   "• HubSpot: Enfoque Inbound | Fácil adopción, IA Breeze para redacción y embudo.\n" +
                                   "• Salesforce: Grandes corporaciones | Ecosistema masivo, agentes Agentforce.\n" +
                                   "• Zoho CRM: Pymes conscientes del coste | IA Zia, suite completa integrada.\n" +
                                   "• Odoo CRM: Pymes integradas | Código abierto, CRM y ERP en una sola plataforma.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipPrompt(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(BentoSurface)
            .border(1.dp, BentoBorderLight, RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = BentoTextPrimary
        )
    }
}

@Composable
private fun ChatMessageBubble(msg: AiMessage) {
    val isUser = msg.sender == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(BentoHeroContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = BentoHeroOnContainer,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Box(
            modifier = Modifier
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isUser) 18.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 18.dp
                    )
                )
                .background(if (isUser) BentoHeroOnContainer else BentoSurface)
                .border(
                    width = if (isUser) 0.dp else 1.dp,
                    color = if (isUser) Color.Transparent else BentoBorderLight,
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isUser) 18.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 18.dp
                    )
                )
                .padding(14.dp)
        ) {
            Text(
                text = msg.text,
                style = MaterialTheme.typography.bodySmall,
                color = if (isUser) Color.White else BentoTextPrimary
            )
        }
    }
}
