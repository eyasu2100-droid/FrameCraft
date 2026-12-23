package com.framecraft.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.framecraft.app.calc.CostCalculator
import com.framecraft.app.model.DocumentType
import com.framecraft.app.model.MaterialTakeoffSummary
import com.framecraft.app.model.Project
import com.framecraft.app.model.ProjectStatus
import com.framecraft.app.model.WindowDesign
import com.framecraft.app.ui.components.EmptyStateCard
import com.framecraft.app.ui.components.KeyValueRow
import com.framecraft.app.ui.components.StatusPill
import com.framecraft.app.ui.components.WindowCanvas
import com.framecraft.app.ui.components.formatArea
import com.framecraft.app.ui.components.formatCurrency
import com.framecraft.app.ui.components.formatDimension
import com.framecraft.app.ui.components.formatMeters
import com.framecraft.app.ui.components.formatWeight
import com.framecraft.app.ui.theme.DraftingAmber
import com.framecraft.app.ui.theme.DraftingCanvasBg
import com.framecraft.app.ui.theme.EmeraldAccent
import com.framecraft.app.ui.viewmodel.AppUiState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    projectId: Long,
    state: AppUiState,
    onBack: () -> Unit,
    onAddDesign: (Long) -> Unit,
    onEditDesign: (WindowDesign) -> Unit,
    onDuplicateDesign: (WindowDesign) -> Unit,
    onDeleteDesign: (WindowDesign) -> Unit,
    onUpdateProject: (Project) -> Unit,
    onToggleDocumentType: (Project) -> Unit,
    onDeleteProject: (Project) -> Unit,
    onExportPdf: (Project) -> Unit,
) {
    val project = state.projects.firstOrNull { it.id == projectId }
    if (project == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Project not found")
        }
        return
    }

    val designs = state.designsFor(project.id)
    val customer = state.customerFor(project)
    val takeoff = remember(project, designs, state.catalog) {
        CostCalculator.calculateProjectTakeoff(project, designs, state.catalog)
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(project.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = "${project.referenceCode} • ${customer?.name ?: "Walk-in"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onExportPdf(project) }) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Export PDF")
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete project")
                    }
                },
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(onClick = { onAddDesign(project.id) }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add window or door")
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Summary strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Grand Total (${state.company.currencyCode})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            formatCurrency(takeoff.grandTotal, state.company.currencySymbol),
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        StatusPill(project.status)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Profit ${formatCurrency(takeoff.estimatedProfit, state.company.currencySymbol)} (${String.format(Locale.US, "%.0f", takeoff.effectiveMarginPct)}%)",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = EmeraldAccent,
                        )
                    }
                }
            }

            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Designs (${designs.size})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Takeoff") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Quote / PDF") })
            }

            when (selectedTab) {
                0 -> DesignsTab(
                    designs = designs,
                    project = project,
                    state = state,
                    onAddDesign = { onAddDesign(project.id) },
                    onEdit = onEditDesign,
                    onDuplicate = onDuplicateDesign,
                    onDelete = onDeleteDesign,
                )
                1 -> TakeoffTab(
                    takeoff = takeoff,
                    sym = state.company.currencySymbol,
                    stockBarLen = state.catalog.stockBarLengthMeters,
                )
                2 -> QuoteTab(
                    project = project,
                    takeoff = takeoff,
                    sym = state.company.currencySymbol,
                    onUpdateProject = onUpdateProject,
                    onToggleDocumentType = { onToggleDocumentType(project) },
                    onExportPdf = { onExportPdf(project) },
                )
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Project?") },
            text = { Text("This will remove \"${project.name}\" and all ${designs.size} designs inside it.") },
            confirmButton = {
                Button(onClick = {
                    showDeleteConfirm = false
                    onDeleteProject(project)
                    onBack()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun DesignsTab(
    designs: List<WindowDesign>,
    project: Project,
    state: AppUiState,
    onAddDesign: () -> Unit,
    onEdit: (WindowDesign) -> Unit,
    onDuplicate: (WindowDesign) -> Unit,
    onDelete: (WindowDesign) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (designs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Window,
                    title = "No windows or doors yet",
                    description = "Add custom PVC, uPVC, or aluminum drawings with exact site measurements.",
                    action = { Button(onClick = onAddDesign) { Text("Add First Design") } },
                )
            }
        } else {
            items(designs, key = { it.id }) { design ->
                val b = remember(design, state.catalog, project.profitMarginPct) {
                    CostCalculator.calculateUnit(design, state.catalog, project.profitMarginPct)
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEdit(design) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DraftingCanvasBg),
                        ) {
                            WindowCanvas(design = design, showDimensions = false, technicalMode = true)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(design.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${formatDimension(design.widthMm, state.company.measurementUnit)} × ${formatDimension(design.heightMm, state.company.measurementUnit)} • ${design.shape.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                "${design.profileSystem.shortLabel} • ${design.finish.label} • ${design.glazing.shortLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        "×${design.quantity}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                                Text(
                                    formatCurrency(b.totalSellingPrice, state.company.currencySymbol),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Row {
                                IconButton(onClick = { onDuplicate(design) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate", modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { onDelete(design) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun TakeoffTab(
    takeoff: MaterialTakeoffSummary,
    sym: String,
    stockBarLen: Double,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            TakeoffCard("Profile Lengths & ${String.format(Locale.US, "%.0f", stockBarLen)}m Stock Bars") {
                KeyValueRow("Outer Frame Profile", "${formatMeters(takeoff.totalFrameMeters)} (${takeoff.frameBars6m} bars)")
                KeyValueRow("Mullion & Transom", "${formatMeters(takeoff.totalMullionMeters)} (${takeoff.mullionBars6m} bars)")
                KeyValueRow("Operable Sash Profile", "${formatMeters(takeoff.totalSashMeters)} (${takeoff.sashBars6m} bars)")
                KeyValueRow("Glazing Bead", "${formatMeters(takeoff.totalBeadMeters)} (${takeoff.beadBars6m} bars)")
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                KeyValueRow("Total w/ Cutting Waste", formatMeters(takeoff.totalProfileMetersWithWaste), bold = true)
            }
        }

        item {
            TakeoffCard("Glazing Summary (${formatArea(takeoff.totalAreaSqm)})") {
                if (takeoff.glassLines.isEmpty()) {
                    Text("No glazing calculated yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    takeoff.glassLines.forEach { line ->
                        KeyValueRow(
                            "${line.glazing.label} (${line.paneCount} panes)",
                            "${formatArea(line.totalAreaSqm)}  •  ${formatCurrency(line.totalCost, sym)}",
                        )
                    }
                }
            }
        }

        item {
            TakeoffCard("Hardware & Accessories") {
                KeyValueRow("Hinges", "${takeoff.totalHinges} pcs")
                KeyValueRow("Handles", "${takeoff.totalHandles} pcs")
                KeyValueRow("Espagnolette Lock Sets", "${takeoff.totalEspagnolettes} sets")
                KeyValueRow("Sliding Roller Sets", "${takeoff.totalSlidingSets} sets")
                KeyValueRow("Door Multi-Point Locks", "${takeoff.totalDoorLockSets} sets")
                KeyValueRow("Fly Screens", "${takeoff.totalFlyScreens} pcs")
                KeyValueRow("Roller Shutters", "${takeoff.totalShutters} pcs")
                KeyValueRow("Window Sills", formatMeters(takeoff.totalSillMeters))
                KeyValueRow("Trickle Vents", "${takeoff.totalTrickleVents} pcs")
            }
        }

        item {
            TakeoffCard("Cost & Profitability Breakdown") {
                KeyValueRow("Materials (incl. waste)", formatCurrency(takeoff.netMaterialCost, sym))
                KeyValueRow("Labor & Installation", formatCurrency(takeoff.laborCost, sym))
                KeyValueRow("Net Project Cost", formatCurrency(takeoff.netTotalCost, sym), bold = true)
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                KeyValueRow("Taxable Sales Price", formatCurrency(takeoff.taxableAmount, sym))
                KeyValueRow(
                    "Estimated Net Profit",
                    "${formatCurrency(takeoff.estimatedProfit, sym)} (${String.format(Locale.US, "%.1f", takeoff.effectiveMarginPct)}%)",
                    bold = true,
                    valueColor = EmeraldAccent,
                )
                KeyValueRow("Total Estimated Weight", formatWeight(takeoff.totalWeightKg))
            }
        }
    }
}

@Composable
private fun TakeoffCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun QuoteTab(
    project: Project,
    takeoff: MaterialTakeoffSummary,
    sym: String,
    onUpdateProject: (Project) -> Unit,
    onToggleDocumentType: () -> Unit,
    onExportPdf: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            TakeoffCard("Document Mode & Status") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            project.documentType.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = DraftingAmber,
                        )
                        Text(
                            if (project.documentType == DocumentType.QUOTATION) {
                                "Convert to a binding customer contract in one tap"
                            } else {
                                "Ready for client acceptance signature & stamp"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(onClick = onToggleDocumentType) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (project.documentType == DocumentType.QUOTATION) "To Contract" else "To Quote")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Project Status", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProjectStatus.entries) { st ->
                        FilterChip(
                            selected = project.status == st,
                            onClick = { onUpdateProject(project.copy(status = st)) },
                            label = { Text(st.label) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Show itemized prices in PDF", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = project.showPricesInPdf,
                        onCheckedChange = { onUpdateProject(project.copy(showPricesInPdf = it)) },
                    )
                }
            }
        }

        item {
            TakeoffCard("Pricing Controls") {
                Text(
                    "Profit Margin: ${String.format(Locale.US, "%.0f", project.profitMarginPct)}%",
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                    value = project.profitMarginPct.toFloat(),
                    onValueChange = { onUpdateProject(project.copy(profitMarginPct = it.toDouble())) },
                    valueRange = 5f..60f,
                )
                Text(
                    "Discount: ${String.format(Locale.US, "%.0f", project.discountPct)}%",
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                    value = project.discountPct.toFloat(),
                    onValueChange = { onUpdateProject(project.copy(discountPct = it.toDouble())) },
                    valueRange = 0f..30f,
                )
                Text(
                    "VAT / Tax: ${String.format(Locale.US, "%.0f", project.vatPct)}%",
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                    value = project.vatPct.toFloat(),
                    onValueChange = { onUpdateProject(project.copy(vatPct = it.toDouble())) },
                    valueRange = 0f..25f,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                KeyValueRow("Subtotal", formatCurrency(takeoff.subtotalBeforeDiscount, sym))
                if (takeoff.discountAmount > 0.01) {
                    KeyValueRow("Discount", "-${formatCurrency(takeoff.discountAmount, sym)}")
                }
                KeyValueRow("VAT", formatCurrency(takeoff.vatAmount, sym))
                KeyValueRow("Grand Total", formatCurrency(takeoff.grandTotal, sym), bold = true, valueColor = MaterialTheme.colorScheme.primary)
            }
        }

        item {
            Button(
                onClick = onExportPdf,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate & Share ${project.documentType.label} PDF")
            }
        }
    }
}
