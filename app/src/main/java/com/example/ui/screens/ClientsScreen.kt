package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ActivityEntity
import com.example.data.model.ActivityType
import com.example.data.model.ClientEntity
import com.example.data.model.ClientSegment
import com.example.data.model.ClientStatus
import com.example.ui.components.CrmSearchBar
import androidx.compose.foundation.border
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
import com.example.ui.theme.FrontOfficeColor
import com.example.ui.theme.StatusLost
import com.example.ui.theme.StatusPurple
import com.example.ui.theme.StatusWon
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.CrmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(
    viewModel: CrmViewModel,
    onOpenNewClientDialog: () -> Unit,
    onOpenNewActivityDialog: (ClientEntity) -> Unit,
    onNavigateToTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clients by viewModel.filteredClients.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedClient by viewModel.selectedClient.collectAsStateWithLifecycle()
    val allDeals by viewModel.allDeals.collectAsStateWithLifecycle()
    val allDocs by viewModel.allDocuments.collectAsStateWithLifecycle()
    val allActivities by viewModel.allActivities.collectAsStateWithLifecycle()

    var showDetailSheet by remember { mutableStateOf(false) }
    var selectedSegmentFilter by remember { mutableStateOf<ClientSegment?>(null) }
    var detailTabSelected by remember { mutableStateOf(0) }

    val filteredList = clients.filter { client ->
        selectedSegmentFilter == null || client.segment == selectedSegmentFilter
    }

    Box(modifier = modifier.fillMaxSize().background(BentoBackground)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            CrmSearchBar(
                query = searchQuery,
                onQueryChange = { viewModel.setSearchQuery(it) },
                placeholderText = "Buscar por nombre, empresa o CIF/NIF..."
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Segment Filters (Pill Bento chips)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedSegmentFilter == null,
                        onClick = { selectedSegmentFilter = null },
                        label = { Text("Todos (${clients.size})") },
                        shape = RoundedCornerShape(100.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoHeroOnContainer,
                            selectedLabelColor = Color.White,
                            containerColor = BentoSurface,
                            labelColor = BentoTextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedSegmentFilter == null,
                            borderColor = BentoBorderLight,
                            selectedBorderColor = BentoHeroOnContainer
                        )
                    )
                }
                items(ClientSegment.values()) { seg ->
                    val count = clients.count { it.segment == seg }
                    FilterChip(
                        selected = selectedSegmentFilter == seg,
                        onClick = {
                            selectedSegmentFilter = if (selectedSegmentFilter == seg) null else seg
                        },
                        label = { Text("${seg.name} ($count)") },
                        shape = RoundedCornerShape(100.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoHeroOnContainer,
                            selectedLabelColor = Color.White,
                            containerColor = BentoSurface,
                            labelColor = BentoTextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedSegmentFilter == seg,
                            borderColor = BentoBorderLight,
                            selectedBorderColor = BentoHeroOnContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Client Cards
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = BentoTextSecondary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No se encontraron clientes",
                            style = MaterialTheme.typography.titleMedium,
                            color = BentoTextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredList, key = { it.id }) { client ->
                        ClientListItem(
                            client = client,
                            onClick = {
                                viewModel.selectClient(client)
                                showDetailSheet = true
                            },
                            onCall = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${client.phone}"))
                                context.startActivity(intent)
                            },
                            onEmail = {
                                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${client.email}"))
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }

        // FAB to Add Client
        FloatingActionButton(
            onClick = onOpenNewClientDialog,
            containerColor = BentoHeroOnContainer,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("fab_add_client")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Añadir Cliente")
        }
    }

    // Client 360° Bottom Sheet
    if (showDetailSheet && selectedClient != null) {
        val client = selectedClient!!
        val clientDeals = allDeals.filter { it.clientId == client.id }
        val clientDocs = allDocs.filter { it.clientId == client.id }
        val clientActs = allActivities.filter { it.clientId == client.id }

        ModalBottomSheet(
            onDismissRequest = { showDetailSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = BentoSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(BentoHeroContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = client.company.take(2).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoHeroOnContainer
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = client.company,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextPrimary
                            )
                            Text(
                                text = "${client.name} • ${client.segment.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoTextSecondary
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (client.churnRiskPercent >= 35) BentoBadgeAlert else BentoBadgeMint)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Riesgo: ${client.churnRiskPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Bold,
                            color = if (client.churnRiskPercent >= 35) BentoBadgeAlertText else BentoBadgeMintText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Bar (Call, Email, Draft AI)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${client.phone}"))
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoSurfaceVariant)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = BentoTextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Llamar", color = BentoTextPrimary, style = MaterialTheme.typography.labelSmall)
                    }

                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${client.email}"))
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoHeroOnContainer)
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Correo", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }

                    Button(
                        onClick = {
                            viewModel.requestAiFollowUp(client.name, client.company, client.notes)
                            showDetailSheet = false
                            onNavigateToTab(AppTab.AI_ADVISOR)
                        },
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoHeroContainer)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BentoHeroOnContainer, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Redactar IA", color = BentoHeroOnContainer, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tab Row for Ficha Maestra, Tratos, Documentos, Actividades
                TabRow(
                    selectedTabIndex = detailTabSelected,
                    containerColor = BentoSurface,
                    contentColor = BentoHeroOnContainer
                ) {
                    Tab(selected = detailTabSelected == 0, onClick = { detailTabSelected = 0 }, text = { Text("Ficha", color = if (detailTabSelected == 0) BentoHeroOnContainer else BentoTextSecondary) })
                    Tab(selected = detailTabSelected == 1, onClick = { detailTabSelected = 1 }, text = { Text("Tratos (${clientDeals.size})", color = if (detailTabSelected == 1) BentoHeroOnContainer else BentoTextSecondary) })
                    Tab(selected = detailTabSelected == 2, onClick = { detailTabSelected = 2 }, text = { Text("Docs (${clientDocs.size})", color = if (detailTabSelected == 2) BentoHeroOnContainer else BentoTextSecondary) })
                    Tab(selected = detailTabSelected == 3, onClick = { detailTabSelected = 3 }, text = { Text("Historial", color = if (detailTabSelected == 3) BentoHeroOnContainer else BentoTextSecondary) })
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (detailTabSelected) {
                    0 -> {
                        // Ficha Maestra de Datos (ADGG0208)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                DetailRow(label = "Identificación Fiscal (CIF/NIF):", value = client.cifNif)
                                DetailRow(label = "Dirección Social:", value = client.address)
                                DetailRow(label = "Teléfono Directo:", value = client.phone)
                                DetailRow(label = "Email Contacto:", value = client.email)
                                DetailRow(label = "Agente Asignado:", value = client.assignedAgent)
                                DetailRow(label = "Facturación Acumulada:", value = "${String.format("%,.2f", client.totalRevenue)} €")
                                DetailRow(label = "Satisfacción CSAT:", value = "${client.csatScore} / 5.0 ⭐")
                                if (client.notes.isNotBlank()) {
                                    DetailRow(label = "Notas Estratégicas:", value = client.notes)
                                }
                            }
                        }
                    }
                    1 -> {
                        // Client Deals
                        if (clientDeals.isEmpty()) {
                            Text("No hay tratos asociados a este cliente.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                clientDeals.forEach { deal ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(deal.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text("Etapa: ${deal.stage.displayName}", style = MaterialTheme.typography.bodySmall)
                                            }
                                            Text("${String.format("%,.0f", deal.value)} €", fontWeight = FontWeight.Bold, color = BrandSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        // Client Docs
                        if (clientDocs.isEmpty()) {
                            Text("No hay presupuestos ni facturas emitidas.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                clientDocs.forEach { doc ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(doc.docNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text(doc.itemsSummary, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                            }
                                            Text("${String.format("%,.2f", doc.total)} €", fontWeight = FontWeight.Bold, color = StatusWon)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        // Activity Timeline & Add Note
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    showDetailSheet = false
                                    onOpenNewActivityDialog(client)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Registrar Llamada / Reunión / Tarea")
                            }

                            clientActs.forEach { act ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(8.dp).clip(CircleShape).background(BrandSecondary)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(act.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(act.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ClientListItem(
    client: ClientEntity,
    onClick: () -> Unit,
    onCall: () -> Unit,
    onEmail: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("client_card_${client.id}"),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = client.company,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${client.name} • CIF: ${client.cifNif}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(BentoSurfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${client.csatScore}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Facturado: ${String.format("%,.0f", client.totalRevenue)} €",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoHeroOnContainer
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BentoSurfaceVariant)
                                .clickable(onClick = onCall),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Llamar",
                                tint = BentoHeroOnContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BentoHeroContainer)
                                .clickable(onClick = onEmail),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Correo",
                                tint = BentoHeroOnContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
