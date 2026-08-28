package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CommercialDocEntity
import com.example.data.model.CotejoVerificationResult
import com.example.data.model.DocStatus
import com.example.data.model.DocType
import com.example.ui.components.CotejoStatusBadge
import com.example.ui.components.CrmSearchBar
import com.example.ui.components.DocTypeBadge
import com.example.ui.theme.BackOfficeColor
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
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.FrontOfficeColor
import com.example.ui.theme.MiddleOfficeColor
import com.example.ui.theme.StatusLost
import com.example.ui.theme.StatusNegotiation
import com.example.ui.theme.StatusPurple
import com.example.ui.theme.StatusWon
import com.example.ui.viewmodel.CrmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(
    viewModel: CrmViewModel,
    onOpenNewDocDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val documents by viewModel.filteredDocuments.collectAsStateWithLifecycle()
    val selectedDocTypeFilter by viewModel.selectedDocTypeFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDoc by viewModel.selectedDoc.collectAsStateWithLifecycle()
    val lastCotejoResult by viewModel.lastCotejoResult.collectAsStateWithLifecycle()

    var showCotejoDialog by remember { mutableStateOf(false) }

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
                placeholderText = "Buscar por número de documento o cliente..."
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Document Type Filters (Bento pill chips)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedDocTypeFilter == null,
                        onClick = { viewModel.setDocTypeFilter(null) },
                        label = { Text("Todos") },
                        shape = RoundedCornerShape(100.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoHeroOnContainer,
                            selectedLabelColor = Color.White,
                            containerColor = BentoSurface,
                            labelColor = BentoTextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedDocTypeFilter == null,
                            borderColor = BentoBorderLight,
                            selectedBorderColor = BentoHeroOnContainer
                        )
                    )
                }
                items(DocType.values()) { type ->
                    FilterChip(
                        selected = selectedDocTypeFilter == type,
                        onClick = {
                            viewModel.setDocTypeFilter(if (selectedDocTypeFilter == type) null else type)
                        },
                        label = { Text(type.displayName) },
                        shape = RoundedCornerShape(100.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoHeroOnContainer,
                            selectedLabelColor = Color.White,
                            containerColor = BentoSurface,
                            labelColor = BentoTextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedDocTypeFilter == type,
                            borderColor = BentoBorderLight,
                            selectedBorderColor = BentoHeroOnContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Cotejo Documental Banner Explanation (Bento Hero Tile)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = BentoHeroContainer),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BentoHeroOnContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CompareArrows,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ciclo Documental & Cotejo Middle Office",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BentoHeroOnContainer
                        )
                        Text(
                            text = "Valida correspondencia: Presupuesto ➔ Pedido ➔ Albarán ➔ Factura para evitar facturas rectificativas y descuadres fiscales.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoHeroOnContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Documents List
            if (documents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.InsertDriveFile,
                            contentDescription = null,
                            tint = BentoTextSecondary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No hay documentos en este filtro",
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
                    items(documents, key = { it.id }) { doc ->
                        DocumentCardItem(
                            doc = doc,
                            onVerifyCotejo = {
                                viewModel.selectDoc(doc)
                                viewModel.verifyCotejo(doc)
                                showCotejoDialog = true
                            }
                        )
                    }
                }
            }
        }

        // FAB to Add Document
        FloatingActionButton(
            onClick = onOpenNewDocDialog,
            containerColor = BentoHeroOnContainer,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("fab_add_doc")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Crear Documento")
        }
    }

    // Cotejo Verification Result Dialog
    if (showCotejoDialog && lastCotejoResult != null) {
        val result = lastCotejoResult!!
        AlertDialog(
            onDismissRequest = { showCotejoDialog = false },
            containerColor = BentoSurface,
            icon = {
                Icon(
                    imageVector = if (result.isBalanced) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (result.isBalanced) BentoBadgeMintText else BentoBadgeAlertText,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Resultado del Cotejo Documental",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Documento: ${result.docNumber} (${result.clientName})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextPrimary
                    )
                    Text(
                        text = result.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (result.isBalanced) BentoBadgeMintText else BentoBadgeAlertText,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Auditoría de correspondencia:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextSecondary
                    )
                    result.details.forEach { detail ->
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextPrimary
                        )
                    }

                    if (!result.isBalanced) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BentoBadgeAlert),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                        ) {
                            Text(
                                text = "Discrepancia monetaria: +${String.format("%.2f", result.priceDiscrepancy)} € (+${String.format("%.2f", result.taxDiscrepancy)} € IVA). Requiere subsanación.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoBadgeAlertText,
                                modifier = Modifier.padding(10.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showCotejoDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoHeroOnContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Aceptar")
                }
            }
        )
    }
}

@Composable
private fun DocumentCardItem(
    doc: CommercialDocEntity,
    onVerifyCotejo: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("doc_card_${doc.docNumber}"),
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DocTypeBadge(doc.docType)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = doc.docNumber,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextPrimary
                        )
                    }

                    Text(
                        text = "${String.format("%,.2f", doc.total)} €",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoHeroOnContainer
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = doc.clientName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextPrimary
                )
                Text(
                    text = "CIF: ${doc.clientCif} • ${doc.date}",
                    style = MaterialTheme.typography.bodySmall,
                    color = BentoTextSecondary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Detalle: ${doc.itemsSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = BentoTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Tax and Margin Breakdown
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(BentoSurfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Base: ${String.format("%.2f", doc.subtotal)} €", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = BentoTextPrimary)
                    Text("IVA (${doc.ivaPercent.toInt()}%): ${String.format("%.2f", doc.ivaAmount)} €", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = BentoTextPrimary)
                    if (doc.recargoEquivalenciaPercent > 0) {
                        Text("R.Eq: ${String.format("%.2f", doc.recargoAmount)} €", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = BentoTextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CotejoStatusBadge(doc.isCotejoVerified)

                    Button(
                        onClick = onVerifyCotejo,
                        shape = RoundedCornerShape(100.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoHeroOnContainer),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CompareArrows,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ejecutar Cotejo", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
