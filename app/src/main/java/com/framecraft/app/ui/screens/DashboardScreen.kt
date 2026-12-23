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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.framecraft.app.calc.CostCalculator
import com.framecraft.app.model.Project
import com.framecraft.app.model.WindowDesign
import com.framecraft.app.ui.components.EmptyStateCard
import com.framecraft.app.ui.components.KpiCard
import com.framecraft.app.ui.components.SectionHeader
import com.framecraft.app.ui.components.StatusPill
import com.framecraft.app.ui.components.WindowCanvas
import com.framecraft.app.ui.components.formatArea
import com.framecraft.app.ui.components.formatCurrency
import com.framecraft.app.ui.components.formatDimension
import com.framecraft.app.ui.theme.BlueprintNavy
import com.framecraft.app.ui.theme.BlueprintSteel
import com.framecraft.app.ui.theme.DraftingAmber
import com.framecraft.app.ui.theme.DraftingCanvasBg
import com.framecraft.app.ui.theme.EmeraldAccent
import com.framecraft.app.ui.viewmodel.AppUiState

@Composable
fun DashboardScreen(
    state: AppUiState,
    onOpenProject: (Long) -> Unit,
    onNewProject: () -> Unit,
    onQuickDesigner: () -> Unit,
    onEditDesign: (WindowDesign) -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenCatalog: () -> Unit,
    onSeeAllProjects: () -> Unit,
) {
    val totals = remember(state.projects, state.designs, state.catalog) {
        var revenue = 0.0
        var profit = 0.0
        var units = 0
        var area = 0.0
        for (p in state.projects) {
            val t = CostCalculator.calculateProjectTakeoff(p, state.designsFor(p.id), state.catalog)
            revenue += t.grandTotal
            profit += t.estimatedProfit
            units += t.totalUnits
            area += t.totalAreaSqm
        }
        DashboardStats(revenue, profit, units, area)
    }

    val sym = state.company.currencySymbol

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Architectural hero card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(BlueprintNavy, BlueprintSteel),
                        )
                    )
                    .padding(20.dp),
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.company.companyName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${state.company.tagline} • Offline Ready",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFBFDBFE),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Architecture,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onQuickDesigner,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DraftingAmber,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Draw Unit")
                        }
                        Button(
                            onClick = onNewProject,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.16f),
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Project")
                        }
                    }
                }
            }
        }

        // KPI grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        title = "Total Quoted",
                        value = formatCurrency(totals.revenue, sym),
                        subtitle = "${state.projects.size} projects",
                        icon = Icons.Rounded.Description,
                        accentColor = BlueprintSteel,
                        modifier = Modifier.weight(1f),
                    )
                    KpiCard(
                        title = "Est. Profit",
                        value = formatCurrency(totals.profit, sym),
                        subtitle = if (totals.revenue > 0) {
                            "${((totals.profit / totals.revenue) * 100).toInt()}% net margin"
                        } else "0% margin",
                        icon = Icons.Rounded.TrendingUp,
                        accentColor = EmeraldAccent,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        title = "Units Designed",
                        value = "${totals.units}",
                        subtitle = "${formatArea(totals.area)} glazing",
                        icon = Icons.Rounded.GridView,
                        accentColor = DraftingAmber,
                        modifier = Modifier.weight(1f),
                    )
                    KpiCard(
                        title = "Active Clients",
                        value = "${state.customers.size}",
                        subtitle = "Offline SQLite CRM",
                        icon = Icons.Rounded.People,
                        accentColor = BlueprintNavy,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Quick tools strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickTile(Icons.Rounded.FolderOpen, "Projects", onSeeAllProjects, Modifier.weight(1f))
                QuickTile(Icons.Rounded.People, "Customers", onOpenCustomers, Modifier.weight(1f))
                QuickTile(Icons.Rounded.Tune, "Pricing", onOpenCatalog, Modifier.weight(1f))
            }
        }

        // Recent CAD blueprints strip
        if (state.designs.isNotEmpty()) {
            item {
                SectionHeader(title = "Recent Blueprints")
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.designs.take(8), key = { it.id }) { design ->
                        val unitCost = remember(design, state.catalog) {
                            CostCalculator.calculateUnit(design, state.catalog)
                        }
                        Surface(
                            modifier = Modifier
                                .width(156.dp)
                                .clickable { onEditDesign(design) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(DraftingCanvasBg),
                                ) {
                                    WindowCanvas(
                                        design = design,
                                        showDimensions = false,
                                        technicalMode = true,
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = design.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${formatDimension(design.widthMm, state.company.measurementUnit)} × ${formatDimension(design.heightMm, state.company.measurementUnit)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatCurrency(unitCost.unitSellingPrice, sym),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent projects
        item {
            SectionHeader(
                title = "Recent Projects",
                trailing = {
                    TextButton(onClick = onSeeAllProjects) { Text("View all") }
                },
            )
        }

        if (state.projects.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.FolderOpen,
                    title = "No projects yet",
                    description = "Create a project to draw windows & doors, compute material takeoffs, and export PDF quotes.",
                    action = {
                        Button(onClick = onNewProject) { Text("Create First Project") }
                    },
                )
            }
        } else {
            items(state.projects.take(5), key = { it.id }) { project ->
                DashboardProjectCard(
                    project = project,
                    state = state,
                    onClick = { onOpenProject(project.id) },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

private data class DashboardStats(
    val revenue: Double,
    val profit: Double,
    val units: Int,
    val area: Double,
)

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun DashboardProjectCard(
    project: Project,
    state: AppUiState,
    onClick: () -> Unit,
) {
    val designs = state.designsFor(project.id)
    val takeoff = remember(project, designs, state.catalog) {
        CostCalculator.calculateProjectTakeoff(project, designs, state.catalog)
    }
    val customer = state.customerFor(project)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val previewDesign = designs.firstOrNull()
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DraftingCanvasBg),
                contentAlignment = Alignment.Center,
            ) {
                if (previewDesign != null) {
                    WindowCanvas(
                        design = previewDesign,
                        showDimensions = false,
                        technicalMode = false,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Architecture,
                        contentDescription = null,
                        tint = BlueprintSteel.copy(alpha = 0.6f),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${customer?.name ?: "Walk-in"} • ${project.referenceCode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusPill(project.status)
                    Text(
                        text = "${takeoff.totalUnits} units • ${formatArea(takeoff.totalAreaSqm)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCurrency(takeoff.grandTotal, state.company.currencySymbol),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "+${formatCurrency(takeoff.estimatedProfit, state.company.currencySymbol)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = EmeraldAccent,
                )
            }
        }
    }
}
