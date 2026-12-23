package com.framecraft.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.framecraft.app.calc.CostCalculator
import com.framecraft.app.model.FrameFinish
import com.framecraft.app.model.GlazingType
import com.framecraft.app.model.HandleType
import com.framecraft.app.model.OpeningType
import com.framecraft.app.model.ProfileSystem
import com.framecraft.app.model.UnitCategory
import com.framecraft.app.model.WindowDesign
import com.framecraft.app.model.WindowShape
import com.framecraft.app.ui.components.KeyValueRow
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
fun DesignerScreen(
    design: WindowDesign,
    selectedCell: Pair<Int, Int>?,
    state: AppUiState,
    onUpdateDraft: ((WindowDesign) -> WindowDesign) -> Unit,
    onSelectCell: (Int, Int) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    val activeProject = state.projects.firstOrNull { it.id == design.projectId }
    val marginPct = activeProject?.profitMarginPct ?: state.catalog.defaultProfitMarginPct
    val breakdown = remember(design, state.catalog, marginPct) {
        CostCalculator.calculateUnit(design, state.catalog, marginPct)
    }
    var technicalMode by remember { mutableStateOf(true) }
    var activeTab by remember { mutableIntStateOf(0) }
    val sym = state.company.currencySymbol
    val unit = state.company.measurementUnit

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (design.id == 0L) "New Window / Door" else "Edit Design") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FilterChip(
                        selected = technicalMode,
                        onClick = { technicalMode = !technicalMode },
                        label = { Text(if (technicalMode) "CAD" else "Preview") },
                        modifier = Modifier.padding(end = 8.dp),
                    )
                },
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            "Total (×${design.quantity}) • ${formatArea(breakdown.totalAreaSqm * design.quantity)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                formatCurrency(breakdown.totalSellingPrice, sym),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                "+${formatCurrency(breakdown.totalProfit, sym)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = EmeraldAccent,
                                modifier = Modifier.padding(bottom = 2.dp),
                            )
                        }
                    }
                    Button(
                        onClick = onSave,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Unit")
                    }
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Live interactive CAD viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(258.dp)
                    .background(DraftingCanvasBg),
            ) {
                WindowCanvas(
                    design = design,
                    unit = unit,
                    showDimensions = true,
                    showBlueprintGrid = technicalMode,
                    technicalMode = technicalMode,
                    selectedCell = selectedCell,
                    onCellTap = { r, c ->
                        onSelectCell(r, c)
                        if (activeTab != 1) activeTab = 1
                    },
                )
                // Active pane hint pill
                val selLabel = selectedCell?.let { (r, c) ->
                    val cell = design.cellAt(r, c)
                    "Pane R${r + 1}C${c + 1}: ${cell.opening.label}"
                } ?: "Tap a pane to edit opening"
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, DraftingAmber.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                ) {
                    Text(
                        text = selLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                ) {
                    Text(
                        text = formatWeight(breakdown.estimatedWeightKg),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            PrimaryTabRow(selectedTabIndex = activeTab) {
                Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Size") })
                Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Layout") })
                Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Material") })
                Tab(selected = activeTab == 3, onClick = { activeTab = 3 }, text = { Text("Add-ons") })
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                when (activeTab) {
                    0 -> item { SizeAndShapeSection(design, state, onUpdateDraft) }
                    1 -> item { LayoutAndOpeningSection(design, selectedCell, onUpdateDraft) }
                    2 -> item { MaterialAndGlassSection(design, onUpdateDraft) }
                    3 -> item { AddonsAndCostSection(design, breakdown, sym, onUpdateDraft) }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SizeAndShapeSection(
    design: WindowDesign,
    state: AppUiState,
    onUpdateDraft: ((WindowDesign) -> WindowDesign) -> Unit,
) {
    val unit = state.company.measurementUnit
    var projExpanded by remember { mutableStateOf(false) }
    val selectedProj = state.projects.firstOrNull { it.id == design.projectId } ?: state.projects.firstOrNull()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = design.name,
                onValueChange = { v -> onUpdateDraft { it.copy(name = v) } },
                label = { Text("Unit Name") },
                singleLine = true,
                modifier = Modifier.weight(1.3f),
            )
            OutlinedTextField(
                value = design.locationLabel,
                onValueChange = { v -> onUpdateDraft { it.copy(locationLabel = v) } },
                label = { Text("Location") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }

        if (state.projects.isNotEmpty()) {
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedProj?.name ?: "Select project",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Assign to Project") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = projExpanded) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { projExpanded = true },
                )
                DropdownMenu(
                    expanded = projExpanded,
                    onDismissRequest = { projExpanded = false },
                ) {
                    state.projects.forEach { proj ->
                        DropdownMenuItem(
                            text = { Text("${proj.name} (${proj.referenceCode})") },
                            onClick = {
                                onUpdateDraft { it.copy(projectId = proj.id) }
                                projExpanded = false
                            },
                        )
                    }
                }
            }
        }

        // Category
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            UnitCategory.entries.forEach { cat ->
                FilterChip(
                    selected = design.category == cat,
                    onClick = {
                        onUpdateDraft { d ->
                            val newH = if (cat == UnitCategory.DOOR && d.heightMm < 1900) 2150 else d.heightMm
                            val updated = d.copy(category = cat, heightMm = newH)
                            if (cat == UnitCategory.DOOR && d.cells.none { it.opening.isDoor }) {
                                updated.withCellOpening(d.rows - 1, 0, OpeningType.DOOR_SINGLE_LEFT)
                            } else updated
                        }
                    },
                    label = { Text(cat.label) },
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            // Quantity stepper
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onUpdateDraft { it.copy(quantity = (it.quantity - 1).coerceAtLeast(1)) } },
                ) { Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity") }
                Text("Qty ${design.quantity}", style = MaterialTheme.typography.titleSmall)
                IconButton(
                    onClick = { onUpdateDraft { it.copy(quantity = (it.quantity + 1).coerceAtMost(99)) } },
                ) { Icon(Icons.Rounded.Add, contentDescription = "Increase quantity") }
            }
        }

        // Shape chips
        Text("Frame Shape", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WindowShape.entries.forEach { sh ->
                FilterChip(
                    selected = design.shape == sh,
                    onClick = { onUpdateDraft { it.copy(shape = sh) } },
                    label = { Text(sh.label) },
                )
            }
        }

        // Width slider
        Text(
            "Width: ${formatDimension(design.widthMm, unit)}",
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
        )
        Slider(
            value = design.widthMm.toFloat(),
            onValueChange = { v -> onUpdateDraft { it.copy(widthMm = (v / 25).toInt() * 25) } },
            valueRange = 450f..3600f,
        )

        // Height slider
        Text(
            "Height: ${formatDimension(design.heightMm, unit)}",
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
        )
        Slider(
            value = design.heightMm.toFloat(),
            onValueChange = { v ->
                val snapped = (v / 25).toInt() * 25
                onUpdateDraft { d ->
                    d.copy(
                        heightMm = snapped,
                        slopeLeftHeightMm = d.slopeLeftHeightMm.coerceAtMost(snapped),
                    )
                }
            },
            valueRange = 450f..2800f,
        )

        if (design.shape == WindowShape.TRAPEZOID) {
            Text(
                "Left Side Height: ${formatDimension(design.slopeLeftHeightMm, unit)}",
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            )
            Slider(
                value = design.slopeLeftHeightMm.toFloat().coerceAtMost(design.heightMm.toFloat()),
                onValueChange = { v -> onUpdateDraft { it.copy(slopeLeftHeightMm = (v / 25).toInt() * 25) } },
                valueRange = 400f..design.heightMm.toFloat().coerceAtLeast(450f),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LayoutAndOpeningSection(
    design: WindowDesign,
    selectedCell: Pair<Int, Int>?,
    onUpdateDraft: ((WindowDesign) -> WindowDesign) -> Unit,
) {
    val active = selectedCell ?: (0 to 0)
    val currentCell = design.cellAt(active.first, active.second)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Columns (Mullions): ${design.columns}", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..4).forEach { cols ->
                FilterChip(
                    selected = design.columns == cols,
                    onClick = { onUpdateDraft { it.withGrid(cols, it.rows) } },
                    label = { Text("$cols Col") },
                )
            }
        }

        Text("Rows (Transoms): ${design.rows}", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..3).forEach { rows ->
                FilterChip(
                    selected = design.rows == rows,
                    onClick = { onUpdateDraft { it.withGrid(it.columns, rows) } },
                    label = { Text("$rows Row") },
                )
            }
        }

        // First column split slider when 2+ columns
        if (design.columns >= 2) {
            val ratios = design.normalizedColRatios()
            val firstPct = (ratios[0] * 100).toInt()
            Text(
                "Bay 1 Width Split: $firstPct%",
                style = MaterialTheme.typography.labelLarge,
            )
            Slider(
                value = ratios[0],
                onValueChange = { newFirst ->
                    val clamped = newFirst.coerceIn(0.18f, 0.65f)
                    val rest = (1f - clamped) / (design.columns - 1)
                    val next = List(design.columns) { i -> if (i == 0) clamped else rest }
                    onUpdateDraft { it.copy(columnRatios = next) }
                },
                valueRange = 0.18f..0.65f,
            )
        }

        HorizontalDivider()

        Text(
            "Opening Type — Pane R${active.first + 1}C${active.second + 1}",
            style = MaterialTheme.typography.titleSmall,
            color = DraftingAmber,
        )
        Text(
            "Tap any bay on the drawing above to select it.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OpeningType.entries.forEach { op ->
                FilterChip(
                    selected = currentCell.opening == op,
                    onClick = {
                        onUpdateDraft { it.withCellOpening(active.first, active.second, op) }
                    },
                    label = { Text(op.label) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MaterialAndGlassSection(
    design: WindowDesign,
    onUpdateDraft: ((WindowDesign) -> WindowDesign) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Profile System", style = MaterialTheme.typography.titleSmall)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ProfileSystem.entries.forEach { sys ->
                val selected = design.profileSystem == sys
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUpdateDraft { it.copy(profileSystem = sys) } },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(sys.label, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Frame ${sys.frameWidthMm.toInt()}mm • Thermal ${sys.uValue}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        Text("Color & Laminate Finish", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(FrameFinish.entries) { finish ->
                val selected = design.finish == finish
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onUpdateDraft { it.copy(finish = finish) } },
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(finish.hexColor))
                            .border(
                                width = if (selected) 3.dp else 1.5.dp,
                                color = if (selected) DraftingAmber else Color(finish.borderHexColor),
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) {
                            val iconTint = if (finish == FrameFinish.PURE_WHITE || finish == FrameFinish.CREAM_WHITE || finish == FrameFinish.CHAMPAGNE) {
                                Color.Black
                            } else Color.White
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(finish.label, style = MaterialTheme.typography.labelSmall)
                    Text(
                        if (finish.surchargePct > 0) "+${finish.surchargePct.toInt()}%" else "Base",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Text("Glazing Package", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GlazingType.entries.forEach { gl ->
                FilterChip(
                    selected = design.glazing == gl,
                    onClick = { onUpdateDraft { it.copy(glazing = gl) } },
                    label = { Text("${gl.shortLabel} (${gl.thicknessLabel})") },
                )
            }
        }
    }
}

@Composable
private fun AddonsAndCostSection(
    design: WindowDesign,
    b: com.framecraft.app.model.UnitCostBreakdown,
    sym: String,
    onUpdateDraft: ((WindowDesign) -> WindowDesign) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Hardware & Accessories", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HandleType.entries.forEach { h ->
                FilterChip(
                    selected = design.handleType == h,
                    onClick = { onUpdateDraft { it.copy(handleType = h) } },
                    label = { Text(h.label) },
                )
            }
        }
        AddonSwitchRow("Fly Screen (Insect Mesh)", design.hasFlyScreen) { onUpdateDraft { d -> d.copy(hasFlyScreen = it) } }
        AddonSwitchRow("External Roller Shutter", design.hasRollerShutter) { onUpdateDraft { d -> d.copy(hasRollerShutter = it) } }
        AddonSwitchRow("Window Sill Ledge", design.hasSill) { onUpdateDraft { d -> d.copy(hasSill = it) } }
        AddonSwitchRow("Trickle Vent Bar", design.hasTrickleVent) { onUpdateDraft { d -> d.copy(hasTrickleVent = it) } }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        Text("Live Unit Cost & Takeoff", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                KeyValueRow("Frame / Mullion / Sash", formatMeters(b.frameLengthM + b.mullionLengthM + b.sashLengthM))
                KeyValueRow("Glass Area", formatArea(b.glassAreaSqm))
                KeyValueRow("Profile Cost (incl. waste)", formatCurrency(b.profileCost + b.wasteCost, sym))
                KeyValueRow("Glazing Cost", formatCurrency(b.glassCost, sym))
                KeyValueRow("Hardware (${b.hingeCount} hinges)", formatCurrency(b.hardwareCost, sym))
                KeyValueRow("Add-ons & Sill", formatCurrency(b.addonsCost, sym))
                KeyValueRow("Labor & Installation", formatCurrency(b.laborCost, sym))
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                KeyValueRow("Net Cost / Unit", formatCurrency(b.netUnitCost, sym), bold = true)
                KeyValueRow("Sale Price / Unit", formatCurrency(b.unitSellingPrice, sym), bold = true, valueColor = MaterialTheme.colorScheme.primary)
                KeyValueRow("Profit / Unit", formatCurrency(b.unitProfit, sym), valueColor = EmeraldAccent)
            }
        }
    }
}

@Composable
private fun AddonSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
