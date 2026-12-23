package com.framecraft.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.framecraft.app.model.CompanyProfile
import com.framecraft.app.model.MeasurementUnit
import com.framecraft.app.model.PricingCatalog
import com.framecraft.app.ui.viewmodel.AppUiState

@Composable
fun SettingsScreen(
    state: AppUiState,
    onSaveCatalog: (PricingCatalog) -> Unit,
    onSaveCompany: (CompanyProfile) -> Unit,
    onExportBackup: () -> Unit,
    onResetDemoData: () -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text("Catalog & Settings", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Configure material rates, company branding, units, and offline backup.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        PrimaryTabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Pricing") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Company") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Backup") })
        }

        when (tab) {
            0 -> PricingCatalogTab(state.catalog, state.company.currencySymbol, onSaveCatalog)
            1 -> CompanyProfileTab(state.company, onSaveCompany)
            2 -> BackupTab(onExportBackup, onResetDemoData)
        }
    }
}

@Composable
private fun PricingCatalogTab(
    initial: PricingCatalog,
    sym: String,
    onSave: (PricingCatalog) -> Unit,
) {
    var profileM by remember(initial) { mutableStateOf(initial.baseProfilePricePerMeter.toString()) }
    var sashM by remember(initial) { mutableStateOf(initial.baseSashPricePerMeter.toString()) }
    var mullionM by remember(initial) { mutableStateOf(initial.baseMullionPricePerMeter.toString()) }
    var glassSqm by remember(initial) { mutableStateOf(initial.baseGlassPricePerSqm.toString()) }
    var hinge by remember(initial) { mutableStateOf(initial.hingeUnitPrice.toString()) }
    var handle by remember(initial) { mutableStateOf(initial.handleBasePrice.toString()) }
    var flyScreen by remember(initial) { mutableStateOf(initial.flyScreenPricePerSqm.toString()) }
    var shutter by remember(initial) { mutableStateOf(initial.shutterPricePerSqm.toString()) }
    var sill by remember(initial) { mutableStateOf(initial.sillPricePerMeter.toString()) }
    var labor by remember(initial) { mutableStateOf(initial.laborRatePerSqm.toString()) }
    var waste by remember(initial) { mutableStateOf(initial.cuttingWastePct.toString()) }
    var margin by remember(initial) { mutableStateOf(initial.defaultProfitMarginPct.toString()) }
    var vat by remember(initial) { mutableStateOf(initial.defaultVatPct.toString()) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            SettingsCard("Base Rates ($sym)") {
                NumberField("Frame Profile / m", profileM) { profileM = it }
                NumberField("Sash Profile / m", sashM) { sashM = it }
                NumberField("Mullion / Transom / m", mullionM) { mullionM = it }
                NumberField("Base Double Glass / m²", glassSqm) { glassSqm = it }
                NumberField("Hinge Unit Price", hinge) { hinge = it }
                NumberField("Standard Handle Price", handle) { handle = it }
                NumberField("Fly Screen / m²", flyScreen) { flyScreen = it }
                NumberField("Roller Shutter / m²", shutter) { shutter = it }
                NumberField("Sill / m", sill) { sill = it }
                NumberField("Labor & Install / m²", labor) { labor = it }
            }
        }
        item {
            SettingsCard("Defaults (%)") {
                NumberField("Cutting Waste %", waste) { waste = it }
                NumberField("Default Profit Margin %", margin) { margin = it }
                NumberField("Default VAT / Tax %", vat) { vat = it }
            }
        }
        item {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            baseProfilePricePerMeter = profileM.toDoubleOrNull() ?: initial.baseProfilePricePerMeter,
                            baseSashPricePerMeter = sashM.toDoubleOrNull() ?: initial.baseSashPricePerMeter,
                            baseMullionPricePerMeter = mullionM.toDoubleOrNull() ?: initial.baseMullionPricePerMeter,
                            baseGlassPricePerSqm = glassSqm.toDoubleOrNull() ?: initial.baseGlassPricePerSqm,
                            hingeUnitPrice = hinge.toDoubleOrNull() ?: initial.hingeUnitPrice,
                            handleBasePrice = handle.toDoubleOrNull() ?: initial.handleBasePrice,
                            flyScreenPricePerSqm = flyScreen.toDoubleOrNull() ?: initial.flyScreenPricePerSqm,
                            shutterPricePerSqm = shutter.toDoubleOrNull() ?: initial.shutterPricePerSqm,
                            sillPricePerMeter = sill.toDoubleOrNull() ?: initial.sillPricePerMeter,
                            laborRatePerSqm = labor.toDoubleOrNull() ?: initial.laborRatePerSqm,
                            cuttingWastePct = waste.toDoubleOrNull() ?: initial.cuttingWastePct,
                            defaultProfitMarginPct = margin.toDoubleOrNull() ?: initial.defaultProfitMarginPct,
                            defaultVatPct = vat.toDoubleOrNull() ?: initial.defaultVatPct,
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Pricing Catalog")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompanyProfileTab(
    initial: CompanyProfile,
    onSave: (CompanyProfile) -> Unit,
) {
    var name by remember(initial) { mutableStateOf(initial.companyName) }
    var tagline by remember(initial) { mutableStateOf(initial.tagline) }
    var phone by remember(initial) { mutableStateOf(initial.phone) }
    var email by remember(initial) { mutableStateOf(initial.email) }
    var address by remember(initial) { mutableStateOf(initial.address) }
    var taxId by remember(initial) { mutableStateOf(initial.taxId) }
    var currencyCode by remember(initial) { mutableStateOf(initial.currencyCode) }
    var currencySym by remember(initial) { mutableStateOf(initial.currencySymbol) }
    var unit by remember(initial) { mutableStateOf(initial.measurementUnit) }
    var warranty by remember(initial) { mutableStateOf(initial.warrantyTerms) }
    var payment by remember(initial) { mutableStateOf(initial.paymentTerms) }
    var delivery by remember(initial) { mutableStateOf(initial.deliveryTerms) }

    val currencies = listOf(
        "USD" to "$",
        "ETB" to "Br ",
        "EUR" to "€",
        "GBP" to "£",
        "TRY" to "₺",
        "AED" to "د.إ ",
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            SettingsCard("Branding & Contact") {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Company Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = taxId, onValueChange = { taxId = it }, label = { Text("Tax / License ID") }, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            SettingsCard("Currency & Measurement Units") {
                Text("Currency", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    currencies.forEach { (code, sym) ->
                        FilterChip(
                            selected = currencyCode == code,
                            onClick = {
                                currencyCode = code
                                currencySym = sym
                            },
                            label = { Text("$code (${sym.trim()})") },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Dimension Unit", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasurementUnit.entries.forEach { u ->
                        FilterChip(
                            selected = unit == u,
                            onClick = { unit = u },
                            label = { Text(u.suffix.uppercase()) },
                        )
                    }
                }
            }
        }
        item {
            SettingsCard("Default Quotation & Contract Terms") {
                OutlinedTextField(value = warranty, onValueChange = { warranty = it }, label = { Text("Warranty Clause") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = payment, onValueChange = { payment = it }, label = { Text("Payment Terms") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = delivery, onValueChange = { delivery = it }, label = { Text("Delivery Lead Time") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            companyName = name.trim(),
                            tagline = tagline.trim(),
                            phone = phone.trim(),
                            email = email.trim(),
                            address = address.trim(),
                            taxId = taxId.trim(),
                            currencyCode = currencyCode,
                            currencySymbol = currencySym,
                            measurementUnit = unit,
                            warrantyTerms = warranty.trim(),
                            paymentTerms = payment.trim(),
                            deliveryTerms = delivery.trim(),
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Company Profile")
            }
        }
    }
}

@Composable
private fun BackupTab(
    onExportBackup: () -> Unit,
    onResetDemoData: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            SettingsCard("Offline Data & Backup") {
                Text(
                    "All customers, projects, window/door designs, and pricing rates are stored locally in an encrypted-safe on-device SQLite (Room) database. No internet connection is required.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = onExportBackup, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export JSON Backup")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onResetDemoData, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Restore Sample Demo Data")
                }
            }
        }
        item {
            SettingsCard("About FrameCraft") {
                Text("FrameCraft v1.0.0", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Built with Kotlin 2.5.0, Jetpack Compose, Material 3, Room 2.8.5, and native vector PDF export.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
    )
}
