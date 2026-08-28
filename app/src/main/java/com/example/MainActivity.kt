package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ClientEntity
import com.example.ui.dialogs.CreateActivityDialog
import com.example.ui.dialogs.CreateClientDialog
import com.example.ui.dialogs.CreateCommercialDocDialog
import com.example.ui.dialogs.CreateDealDialog
import com.example.ui.dialogs.CreateProductDialog
import com.example.ui.screens.AiAdvisorScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.ClientsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DocumentsScreen
import com.example.ui.screens.PipelineScreen
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBadgeMint
import com.example.ui.theme.BentoBadgeMintText
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoBorderLight
import com.example.ui.theme.BentoHeroContainer
import com.example.ui.theme.BentoHeroOnContainer
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoSurfaceVariant
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.CrmNexusTheme
import com.example.ui.theme.StatusWon
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.CrmViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CrmViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CrmNexusTheme {
                CrmMainApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrmMainApp(viewModel: CrmViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val allClients by viewModel.allClients.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    // Dialog controllers
    var showCreateDealDialog by remember { mutableStateOf(false) }
    var showCreateClientDialog by remember { mutableStateOf(false) }
    var showCreateDocDialog by remember { mutableStateOf(false) }
    var showCreateProductDialog by remember { mutableStateOf(false) }
    var clientForActivity by remember { mutableStateOf<ClientEntity?>(null) }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbarMessage()
        }
    }

    val tabTitle = when (currentTab) {
        AppTab.DASHBOARD -> "Dashboard"
        AppTab.PIPELINE -> "Pipeline"
        AppTab.CLIENTS -> "Clientes"
        AppTab.DOCUMENTS -> "Documentos"
        AppTab.AI_ADVISOR -> "IA Nexus"
        AppTab.CATALOG -> "Catálogo"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BentoBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "NEXUS CRM",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.5.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = BentoTextSecondary
                        )
                        Text(
                            text = tabTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextPrimary
                        )
                    }
                },
                navigationIcon = {
                    Row(
                        modifier = Modifier.padding(start = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoHeroContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = "Nexus Logo",
                                tint = BentoHeroOnContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // ERP Sync Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(BentoBadgeMint)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "ERP SYNC",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                fontWeight = FontWeight.Bold,
                                color = BentoBadgeMintText
                            )
                        }

                        // User Avatar JD Pill
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(BentoHeroContainer)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "JD",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoHeroOnContainer
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = BentoBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = BentoSurfaceVariant,
                tonalElevation = 0.dp,
                modifier = Modifier.border(width = 1.dp, color = BentoBorderLight)
            ) {
                NavigationBarItem(
                    selected = currentTab == AppTab.DASHBOARD,
                    onClick = { viewModel.setTab(AppTab.DASHBOARD) },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Panel") },
                    label = { Text("Panel", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BentoHeroOnContainer,
                        selectedTextColor = BentoHeroOnContainer,
                        indicatorColor = BentoHeroContainer,
                        unselectedIconColor = BentoTextSecondary,
                        unselectedTextColor = BentoTextSecondary
                    ),
                    modifier = Modifier.testTag("tab_dashboard")
                )
                NavigationBarItem(
                    selected = currentTab == AppTab.PIPELINE,
                    onClick = { viewModel.setTab(AppTab.PIPELINE) },
                    icon = { Icon(Icons.Default.TrendingUp, contentDescription = "Embudo") },
                    label = { Text("Embudo", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BentoHeroOnContainer,
                        selectedTextColor = BentoHeroOnContainer,
                        indicatorColor = BentoHeroContainer,
                        unselectedIconColor = BentoTextSecondary,
                        unselectedTextColor = BentoTextSecondary
                    ),
                    modifier = Modifier.testTag("tab_pipeline")
                )
                NavigationBarItem(
                    selected = currentTab == AppTab.CLIENTS,
                    onClick = { viewModel.setTab(AppTab.CLIENTS) },
                    icon = { Icon(Icons.Default.Group, contentDescription = "Clientes") },
                    label = { Text("Clientes", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BentoHeroOnContainer,
                        selectedTextColor = BentoHeroOnContainer,
                        indicatorColor = BentoHeroContainer,
                        unselectedIconColor = BentoTextSecondary,
                        unselectedTextColor = BentoTextSecondary
                    ),
                    modifier = Modifier.testTag("tab_clients")
                )
                NavigationBarItem(
                    selected = currentTab == AppTab.DOCUMENTS,
                    onClick = { viewModel.setTab(AppTab.DOCUMENTS) },
                    icon = { Icon(Icons.Default.Description, contentDescription = "Docs & Cotejo") },
                    label = { Text("Docs", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BentoHeroOnContainer,
                        selectedTextColor = BentoHeroOnContainer,
                        indicatorColor = BentoHeroContainer,
                        unselectedIconColor = BentoTextSecondary,
                        unselectedTextColor = BentoTextSecondary
                    ),
                    modifier = Modifier.testTag("tab_documents")
                )
                NavigationBarItem(
                    selected = currentTab == AppTab.AI_ADVISOR,
                    onClick = { viewModel.setTab(AppTab.AI_ADVISOR) },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "IA 2026") },
                    label = { Text("IA Agente", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BentoHeroOnContainer,
                        selectedTextColor = BentoHeroOnContainer,
                        indicatorColor = BentoHeroContainer,
                        unselectedIconColor = BentoTextSecondary,
                        unselectedTextColor = BentoTextSecondary
                    ),
                    modifier = Modifier.testTag("tab_ai_advisor")
                )
                NavigationBarItem(
                    selected = currentTab == AppTab.CATALOG,
                    onClick = { viewModel.setTab(AppTab.CATALOG) },
                    icon = { Icon(Icons.Default.Calculate, contentDescription = "Catálogo") },
                    label = { Text("Catálogo", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BentoHeroOnContainer,
                        selectedTextColor = BentoHeroOnContainer,
                        indicatorColor = BentoHeroContainer,
                        unselectedIconColor = BentoTextSecondary,
                        unselectedTextColor = BentoTextSecondary
                    ),
                    modifier = Modifier.testTag("tab_catalog")
                )
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = BentoBackground
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScreenTransition"
            ) { targetTab ->
                when (targetTab) {
                    AppTab.DASHBOARD -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToTab = { viewModel.setTab(it) },
                        onOpenNewDealDialog = { showCreateDealDialog = true },
                        onOpenNewDocDialog = { showCreateDocDialog = true }
                    )
                    AppTab.PIPELINE -> PipelineScreen(
                        viewModel = viewModel,
                        onOpenNewDealDialog = { showCreateDealDialog = true },
                        onNavigateToTab = { viewModel.setTab(it) }
                    )
                    AppTab.CLIENTS -> ClientsScreen(
                        viewModel = viewModel,
                        onOpenNewClientDialog = { showCreateClientDialog = true },
                        onOpenNewActivityDialog = { clientForActivity = it },
                        onNavigateToTab = { viewModel.setTab(it) }
                    )
                    AppTab.DOCUMENTS -> DocumentsScreen(
                        viewModel = viewModel,
                        onOpenNewDocDialog = { showCreateDocDialog = true }
                    )
                    AppTab.AI_ADVISOR -> AiAdvisorScreen(
                        viewModel = viewModel
                    )
                    AppTab.CATALOG -> CatalogScreen(
                        viewModel = viewModel,
                        onOpenNewProductDialog = { showCreateProductDialog = true }
                    )
                }
            }
        }
    }

    // Modal Dialogs
    if (showCreateDealDialog) {
        CreateDealDialog(
            clients = allClients,
            onDismiss = { showCreateDealDialog = false },
            onConfirm = { clientId, clientName, company, title, value, stage, priority, expectedDate, notes ->
                viewModel.addDeal(clientId, clientName, company, title, value, stage, priority, expectedDate, notes)
            }
        )
    }

    if (showCreateClientDialog) {
        CreateClientDialog(
            onDismiss = { showCreateClientDialog = false },
            onConfirm = { name, company, email, phone, cifNif, address, segment, notes ->
                viewModel.addClient(name, company, email, phone, cifNif, address, segment, notes)
            }
        )
    }

    if (showCreateDocDialog) {
        CreateCommercialDocDialog(
            clients = allClients,
            onDismiss = { showCreateDocDialog = false },
            onConfirm = { docType, clientId, clientName, clientCif, clientAddress, subtotal, discount, iva, recargo, itemsSummary, relatedDoc ->
                viewModel.addCommercialDoc(
                    docType, clientId, clientName, clientCif, clientAddress, subtotal, discount, iva, recargo, itemsSummary, relatedDoc
                )
            }
        )
    }

    if (showCreateProductDialog) {
        CreateProductDialog(
            onDismiss = { showCreateProductDialog = false },
            onConfirm = { sku, name, desc, category, cost, margin, stock, safety ->
                viewModel.addProduct(sku, name, desc, category, cost, margin, stock, safety)
            }
        )
    }

    if (clientForActivity != null) {
        CreateActivityDialog(
            client = clientForActivity!!,
            onDismiss = { clientForActivity = null },
            onConfirm = { clientId, clientName, type, title, description ->
                viewModel.addActivity(clientId, clientName, type, title, description)
                clientForActivity = null
            }
        )
    }
}
