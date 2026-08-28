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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DealEntity
import com.example.data.model.DealPriority
import com.example.data.model.DealStage
import com.example.ui.components.CrmSearchBar
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StageBadge
import com.example.ui.theme.BentoBackground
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
import com.example.ui.theme.StatusNegotiation
import com.example.ui.theme.StatusProgress
import com.example.ui.theme.StatusPurple
import com.example.ui.theme.StatusWon
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.CrmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PipelineScreen(
    viewModel: CrmViewModel,
    onOpenNewDealDialog: () -> Unit,
    onNavigateToTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val allDeals by viewModel.allDeals.collectAsStateWithLifecycle()
    val selectedStageFilter by viewModel.selectedStageFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDeal by viewModel.selectedDeal.collectAsStateWithLifecycle()

    var showDealDetailSheet by remember { mutableStateOf(false) }
    var aiAnalysisResult by remember { mutableStateOf<String?>(null) }
    var isAnalyzingDeal by remember { mutableStateOf(false) }

    val filteredDeals = allDeals.filter { deal ->
        (selectedStageFilter == null || deal.stage == selectedStageFilter) &&
        (searchQuery.isBlank() || deal.title.contains(searchQuery, ignoreCase = true) ||
         deal.clientName.contains(searchQuery, ignoreCase = true) ||
         deal.company.contains(searchQuery, ignoreCase = true))
    }

    val totalValue = filteredDeals.filter { it.stage != DealStage.LOST }.sumOf { it.value }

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
                placeholderText = "Buscar trato, cliente o empresa..."
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Stage filter chips (Bento pill styled)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedStageFilter == null,
                        onClick = { viewModel.setStageFilter(null) },
                        label = { Text("Todos (${allDeals.size})") },
                        shape = RoundedCornerShape(100.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoHeroOnContainer,
                            selectedLabelColor = Color.White,
                            containerColor = BentoSurface,
                            labelColor = BentoTextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedStageFilter == null,
                            borderColor = BentoBorderLight,
                            selectedBorderColor = BentoHeroOnContainer
                        )
                    )
                }
                items(DealStage.values()) { stage ->
                    val count = allDeals.count { it.stage == stage }
                    FilterChip(
                        selected = selectedStageFilter == stage,
                        onClick = {
                            viewModel.setStageFilter(if (selectedStageFilter == stage) null else stage)
                        },
                        label = { Text("${stage.displayName} ($count)") },
                        shape = RoundedCornerShape(100.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoHeroOnContainer,
                            selectedLabelColor = Color.White,
                            containerColor = BentoSurface,
                            labelColor = BentoTextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedStageFilter == stage,
                            borderColor = BentoBorderLight,
                            selectedBorderColor = BentoHeroOnContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Total Value in Current Filter (Bento Surface Card)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BentoSurfaceVariant)
                    .border(1.dp, BentoBorderLight, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TOTAL EMBUDO FILTRADO",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.5.sp),
                    fontWeight = FontWeight.Bold,
                    color = BentoTextSecondary
                )
                Text(
                    text = "${String.format("%,.0f", totalValue)} €",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = BentoHeroOnContainer
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Deals List
            if (filteredDeals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = BentoTextSecondary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No hay tratos en esta etapa",
                            style = MaterialTheme.typography.titleMedium,
                            color = BentoTextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = onOpenNewDealDialog,
                            colors = ButtonDefaults.buttonColors(containerColor = BentoHeroOnContainer),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Añadir Nueva Oportunidad")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredDeals, key = { it.id }) { deal ->
                        DealCardItem(
                            deal = deal,
                            onClick = {
                                viewModel.selectDeal(deal)
                                showDealDetailSheet = true
                                aiAnalysisResult = null
                            },
                            onAdvanceStage = {
                                val nextStage = getNextStage(deal.stage)
                                if (nextStage != null) {
                                    viewModel.updateDealStage(deal.id, nextStage)
                                }
                            }
                        )
                    }
                }
            }
        }

        // Floating Action Button to Add Deal
        FloatingActionButton(
            onClick = onOpenNewDealDialog,
            containerColor = BentoHeroOnContainer,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("fab_add_deal")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Añadir Oportunidad")
        }
    }

    // Modal Bottom Sheet for Deal Details & AI Insights
    if (showDealDetailSheet && selectedDeal != null) {
        val deal = selectedDeal!!
        ModalBottomSheet(
            onDismissRequest = { showDealDetailSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = BentoSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = deal.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextPrimary
                        )
                        Text(
                            text = "${deal.company} • ${deal.clientName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BentoTextSecondary
                        )
                    }
                    Text(
                        text = "${String.format("%,.0f", deal.value)} €",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = BentoHeroOnContainer
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StageBadge(deal.stage)
                    PriorityBadge(deal.priority)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(BentoBadgeSky)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Score IA: ${deal.leadScore}/100",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = BentoBadgeSkyText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stage Mover Bar
                Text(
                    text = "Mover de Etapa en Embudo:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(DealStage.values()) { s ->
                        val isCurrent = s == deal.stage
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(if (isCurrent) BentoHeroOnContainer else BentoSurfaceVariant)
                                .clickable {
                                    viewModel.updateDealStage(deal.id, s)
                                    viewModel.selectDeal(deal.copy(stage = s))
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = s.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCurrent) Color.White else BentoTextPrimary,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // AI Strategic Next Best Action
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = BentoHeroContainer
                    ),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = BentoHeroOnContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Acción Recomendada por IA Nexus",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = BentoHeroOnContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = deal.aiNextBestAction,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BentoHeroOnContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // AI Deep Analysis Button
                Button(
                    onClick = {
                        isAnalyzingDeal = true
                        aiAnalysisResult = """
                            🎯 **Diagnóstico de Viabilidad**:
                            • El trato con ${deal.company} tiene un 85% de probabilidad de éxito debido a la alta interacción registrada en el CRM.
                            • Tiempo estimado para el cierre: ${deal.expectedCloseDate}.
                            
                            ⚡ **Factores de Aceleración**:
                            • Emitir el borrador de presupuesto con la fórmula de margen automático (PV = PC * (1 + Mc)).
                            • Solicitar validación previa a Middle Office para asegurar disponibilidad en el almacén del ERP.
                        """.trimIndent()
                        isAnalyzingDeal = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BentoHeroOnContainer)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ejecutar Análisis Predictivo IA")
                }

                AnimatedVisibility(visible = aiAnalysisResult != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BentoSurfaceVariant)
                    ) {
                        Text(
                            text = aiAnalysisResult ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextPrimary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DealCardItem(
    deal: DealEntity,
    onClick: () -> Unit,
    onAdvanceStage: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("deal_card_${deal.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BentoSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                    StageBadge(deal.stage)
                    Text(
                        text = "${String.format("%,.0f", deal.value)} €",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoHeroOnContainer
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = deal.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${deal.company} • ${deal.clientName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = BentoTextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PriorityBadge(deal.priority)
                        Text(
                            text = "${deal.winProbabilityPercent}% éxito",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (deal.winProbabilityPercent >= 70) BentoBadgeMintText else BentoTextSecondary
                        )
                    }

                    if (deal.stage != DealStage.WON && deal.stage != DealStage.LOST) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(BentoHeroContainer)
                                .clickable(onClick = onAdvanceStage)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Avanzar",
                                style = MaterialTheme.typography.labelSmall,
                                color = BentoHeroOnContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "Avanzar etapa",
                                tint = BentoHeroOnContainer,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun getNextStage(current: DealStage): DealStage? {
    return when (current) {
        DealStage.LEAD -> DealStage.CONTACTED
        DealStage.CONTACTED -> DealStage.PROPOSAL
        DealStage.PROPOSAL -> DealStage.NEGOTIATION
        DealStage.NEGOTIATION -> DealStage.WON
        else -> null
    }
}
