package com.example.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ActivityType
import com.example.data.model.ClientEntity
import com.example.data.model.ClientSegment
import com.example.data.model.DealPriority
import com.example.data.model.DealStage
import com.example.data.model.DocType
import com.example.ui.theme.BentoBackground
import com.example.ui.theme.BentoBorderLight
import com.example.ui.theme.BentoHeroContainer
import com.example.ui.theme.BentoHeroOnContainer
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoSurfaceVariant
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateDealDialog(
    clients: List<ClientEntity>,
    onDismiss: () -> Unit,
    onConfirm: (clientId: Long, clientName: String, company: String, title: String, value: Double, stage: DealStage, priority: DealPriority, expectedDate: String, notes: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var valueStr by remember { mutableStateOf("") }
    var selectedClient by remember { mutableStateOf(clients.firstOrNull()) }
    var selectedStage by remember { mutableStateOf(DealStage.LEAD) }
    var selectedPriority by remember { mutableStateOf(DealPriority.MEDIUM) }
    var expectedDate by remember { mutableStateOf("2026-09-30") }
    var notes by remember { mutableStateOf("") }

    var clientDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BentoSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text("Nueva Oportunidad Comercial", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BentoTextPrimary)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título del Trato / Proyecto *") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = valueStr,
                    onValueChange = { valueStr = it },
                    label = { Text("Valor Estimado (€) *") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Client Selector
                ExposedDropdownMenuBox(
                    expanded = clientDropdownExpanded,
                    onExpandedChange = { clientDropdownExpanded = !clientDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedClient?.company ?: "Seleccionar Cliente",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Cliente / Empresa *") },
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clientDropdownExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoHeroOnContainer,
                            unfocusedBorderColor = BentoBorderLight
                        ),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = clientDropdownExpanded,
                        onDismissRequest = { clientDropdownExpanded = false }
                    ) {
                        clients.forEach { client ->
                            DropdownMenuItem(
                                text = { Text("${client.company} (${client.name})", color = BentoTextPrimary) },
                                onClick = {
                                    selectedClient = client
                                    clientDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = expectedDate,
                    onValueChange = { expectedDate = it },
                    label = { Text("Fecha Estimada de Cierre") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas y Requerimientos") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = valueStr.toDoubleOrNull() ?: 0.0
                    val client = selectedClient
                    if (title.isNotBlank() && client != null && value > 0) {
                        onConfirm(
                            client.id,
                            client.name,
                            client.company,
                            title,
                            value,
                            selectedStage,
                            selectedPriority,
                            expectedDate,
                            notes
                        )
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(100.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BentoHeroOnContainer)
            ) {
                Text("Guardar Trato", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = BentoTextSecondary)
            }
        }
    )
}

@Composable
fun CreateClientDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, company: String, email: String, phone: String, cifNif: String, address: String, segment: ClientSegment, notes: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var cifNif by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var segment by remember { mutableStateOf(ClientSegment.B2B_SCALEUP) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BentoSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text("Alta de Nuevo Cliente (Front Office)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BentoTextPrimary)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("Razón Social / Empresa *") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Persona de Contacto *") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = cifNif,
                    onValueChange = { cifNif = it },
                    label = { Text("CIF / NIF Fiscal *") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo Electrónico") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Teléfono de Contacto") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Dirección Fiscal") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas iniciales") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (company.isNotBlank() && name.isNotBlank()) {
                        onConfirm(name, company, email, phone, cifNif, address, segment, notes)
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(100.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BentoHeroOnContainer)
            ) {
                Text("Registrar Cliente", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = BentoTextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCommercialDocDialog(
    clients: List<ClientEntity>,
    onDismiss: () -> Unit,
    onConfirm: (docType: DocType, clientId: Long, clientName: String, clientCif: String, clientAddress: String, subtotal: Double, discount: Double, iva: Double, recargo: Double, itemsSummary: String, relatedDoc: String) -> Unit
) {
    var docType by remember { mutableStateOf(DocType.PRESUPUESTO) }
    var selectedClient by remember { mutableStateOf(clients.firstOrNull()) }
    var subtotalStr by remember { mutableStateOf("1250.00") }
    var discountStr by remember { mutableStateOf("0.0") }
    var ivaStr by remember { mutableStateOf("21.0") }
    var recargoStr by remember { mutableStateOf("0.0") }
    var itemsSummary by remember { mutableStateOf("1x Módulo Integración CRM-ERP + 2x Jornadas Consultoría") }
    var relatedDoc by remember { mutableStateOf("") }

    var clientDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BentoSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text("Emisión de Documento Comercial", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BentoTextPrimary)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Type selector
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DocType.values().forEach { t ->
                        Button(
                            onClick = { docType = t },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (docType == t) BentoHeroOnContainer else BentoSurfaceVariant
                            ),
                            shape = RoundedCornerShape(100.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(t.codePrefix, style = MaterialTheme.typography.labelSmall, color = if (docType == t) Color.White else BentoTextPrimary)
                        }
                    }
                }

                // Client
                ExposedDropdownMenuBox(
                    expanded = clientDropdownExpanded,
                    onExpandedChange = { clientDropdownExpanded = !clientDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedClient?.company ?: "Seleccionar Cliente",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Cliente Destinatario *") },
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clientDropdownExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoHeroOnContainer,
                            unfocusedBorderColor = BentoBorderLight
                        ),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = clientDropdownExpanded,
                        onDismissRequest = { clientDropdownExpanded = false }
                    ) {
                        clients.forEach { client ->
                            DropdownMenuItem(
                                text = { Text("${client.company} (${client.cifNif})", color = BentoTextPrimary) },
                                onClick = {
                                    selectedClient = client
                                    clientDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = itemsSummary,
                    onValueChange = { itemsSummary = it },
                    label = { Text("Concepto / Líneas del Documento *") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = subtotalStr,
                    onValueChange = { subtotalStr = it },
                    label = { Text("Base Imponible (€) *") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = ivaStr,
                        onValueChange = { ivaStr = it },
                        label = { Text("IVA (%)") },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoHeroOnContainer,
                            unfocusedBorderColor = BentoBorderLight
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = discountStr,
                        onValueChange = { discountStr = it },
                        label = { Text("Dto. (%)") },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoHeroOnContainer,
                            unfocusedBorderColor = BentoBorderLight
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = relatedDoc,
                    onValueChange = { relatedDoc = it },
                    label = { Text("Nº Documento Relacionado (Cotejo)") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val client = selectedClient
                    val subtotal = subtotalStr.toDoubleOrNull() ?: 0.0
                    val discount = discountStr.toDoubleOrNull() ?: 0.0
                    val iva = ivaStr.toDoubleOrNull() ?: 21.0
                    val recargo = recargoStr.toDoubleOrNull() ?: 0.0

                    if (client != null && subtotal > 0) {
                        onConfirm(
                            docType,
                            client.id,
                            client.company,
                            client.cifNif,
                            client.address,
                            subtotal,
                            discount,
                            iva,
                            recargo,
                            itemsSummary,
                            relatedDoc
                        )
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(100.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BentoHeroOnContainer)
            ) {
                Text("Emitir ${docType.displayName}", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = BentoTextSecondary)
            }
        }
    )
}

@Composable
fun CreateProductDialog(
    onDismiss: () -> Unit,
    onConfirm: (sku: String, name: String, desc: String, category: String, costPrice: Double, marginPercent: Double, stock: Int, safetyStock: Int) -> Unit
) {
    var sku by remember { mutableStateOf("SRV-NEW-01") }
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Software") }
    var costPriceStr by remember { mutableStateOf("100.00") }
    var marginPercentStr by remember { mutableStateOf("50") }
    var stockStr by remember { mutableStateOf("25") }
    var safetyStockStr by remember { mutableStateOf("5") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BentoSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text("Añadir Producto / Servicio al Catálogo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BentoTextPrimary)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del Producto / Servicio *") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = sku,
                    onValueChange = { sku = it },
                    label = { Text("Código SKU / Referencia *") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Descripción") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = costPriceStr,
                        onValueChange = { costPriceStr = it },
                        label = { Text("Coste Base (€)") },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoHeroOnContainer,
                            unfocusedBorderColor = BentoBorderLight
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = marginPercentStr,
                        onValueChange = { marginPercentStr = it },
                        label = { Text("Margen (%)") },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoHeroOnContainer,
                            unfocusedBorderColor = BentoBorderLight
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = stockStr,
                        onValueChange = { stockStr = it },
                        label = { Text("Stock Actual") },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoHeroOnContainer,
                            unfocusedBorderColor = BentoBorderLight
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = safetyStockStr,
                        onValueChange = { safetyStockStr = it },
                        label = { Text("Stock Seguridad") },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoHeroOnContainer,
                            unfocusedBorderColor = BentoBorderLight
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cost = costPriceStr.toDoubleOrNull() ?: 0.0
                    val margin = (marginPercentStr.toDoubleOrNull() ?: 50.0) / 100.0
                    val stock = stockStr.toIntOrNull() ?: 0
                    val safety = safetyStockStr.toIntOrNull() ?: 0
                    if (name.isNotBlank()) {
                        onConfirm(sku, name, desc, category, cost, margin, stock, safety)
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(100.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BentoHeroOnContainer)
            ) {
                Text("Guardar Producto", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = BentoTextSecondary)
            }
        }
    )
}

@Composable
fun CreateActivityDialog(
    client: ClientEntity,
    onDismiss: () -> Unit,
    onConfirm: (clientId: Long, clientName: String, type: ActivityType, title: String, description: String) -> Unit
) {
    var type by remember { mutableStateOf(ActivityType.CALL) }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BentoSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text("Registrar Interacción con ${client.company}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BentoTextPrimary)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ActivityType.values().take(4).forEach { t ->
                        Button(
                            onClick = { type = t },
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (type == t) BentoHeroOnContainer else BentoSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(t.name.take(4), style = MaterialTheme.typography.labelSmall, color = if (type == t) Color.White else BentoTextPrimary)
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título de la actividad *") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Notas y acuerdos alcanzados") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoHeroOnContainer,
                        unfocusedBorderColor = BentoBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(client.id, client.name, type, title, desc)
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(100.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BentoHeroOnContainer)
            ) {
                Text("Registrar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = BentoTextSecondary)
            }
        }
    )
}
