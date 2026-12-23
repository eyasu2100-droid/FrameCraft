package com.framecraft.app.ui.viewmodel

import android.app.Application
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.framecraft.app.FrameCraftApp
import com.framecraft.app.data.SeedData
import com.framecraft.app.model.CompanyProfile
import com.framecraft.app.model.Customer
import com.framecraft.app.model.DocumentType
import com.framecraft.app.model.PricingCatalog
import com.framecraft.app.model.Project
import com.framecraft.app.model.ProjectStatus
import com.framecraft.app.model.WindowDesign
import com.framecraft.app.pdf.QuotePdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar

data class AppUiState(
    val customers: List<Customer> = emptyList(),
    val projects: List<Project> = emptyList(),
    val designs: List<WindowDesign> = emptyList(),
    val catalog: PricingCatalog = PricingCatalog(),
    val company: CompanyProfile = CompanyProfile(),
) {
    fun customerFor(project: Project): Customer? = customers.firstOrNull { it.id == project.customerId }
    fun designsFor(projectId: Long): List<WindowDesign> = designs.filter { it.projectId == projectId }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as FrameCraftApp).repository

    val uiState: StateFlow<AppUiState> = combine(
        repo.customersFlow,
        repo.projectsFlow,
        repo.designsFlow,
        repo.pricingCatalogFlow,
        repo.companyProfileFlow,
    ) { customers, projects, designs, catalog, company ->
        AppUiState(customers, projects, designs, catalog, company)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState(),
    )

    private val _designerDraft = MutableStateFlow(WindowDesign())
    val designerDraft: StateFlow<WindowDesign> = _designerDraft.asStateFlow()

    private val _selectedCell = MutableStateFlow<Pair<Int, Int>?>(0 to 0)
    val selectedCell: StateFlow<Pair<Int, Int>?> = _selectedCell.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    fun startNewDesign(projectId: Long) {
        _designerDraft.value = WindowDesign(
            id = 0,
            projectId = projectId,
            name = "Window ${uiState.value.designsFor(projectId).size + 1}",
            locationLabel = "Room",
        )
        _selectedCell.value = 0 to 0
    }

    fun editExistingDesign(design: WindowDesign) {
        _designerDraft.value = design
        _selectedCell.value = 0 to 0
    }

    fun updateDraft(transform: (WindowDesign) -> WindowDesign) {
        val next = transform(_designerDraft.value)
        _designerDraft.value = next
        val sel = _selectedCell.value
        if (sel != null && (sel.first >= next.rows || sel.second >= next.columns)) {
            _selectedCell.value = 0 to 0
        }
    }

    fun selectCell(row: Int, col: Int) {
        _selectedCell.value = row to col
    }

    fun saveDraftDesign(onSaved: (Long) -> Unit = {}) {
        val draft = _designerDraft.value
        viewModelScope.launch {
            var targetProjectId = draft.projectId
            if (targetProjectId <= 0L) {
                val firstProject = uiState.value.projects.firstOrNull()
                if (firstProject != null) {
                    targetProjectId = firstProject.id
                } else {
                    val custId = uiState.value.customers.firstOrNull()?.id
                        ?: repo.saveCustomer(Customer(name = "Quick Client"))
                    targetProjectId = repo.saveProject(
                        Project(
                            customerId = custId,
                            name = "Quick Estimate Project",
                            referenceCode = generateRefCode(),
                        )
                    )
                }
            }
            val savedId = repo.saveDesign(draft.copy(projectId = targetProjectId))
            _snackbarEvents.tryEmit("Saved \"${draft.name}\"")
            onSaved(targetProjectId)
            _designerDraft.value = draft.copy(id = savedId, projectId = targetProjectId)
        }
    }

    fun duplicateDesign(design: WindowDesign) {
        viewModelScope.launch {
            repo.saveDesign(design.copy(id = 0, name = "${design.name} (Copy)"))
            _snackbarEvents.tryEmit("Duplicated design")
        }
    }

    fun deleteDesign(design: WindowDesign) {
        viewModelScope.launch {
            repo.deleteDesign(design)
            _snackbarEvents.tryEmit("Removed \"${design.name}\"")
        }
    }

    fun saveCustomer(customer: Customer) {
        viewModelScope.launch {
            repo.saveCustomer(customer)
            _snackbarEvents.tryEmit("Saved customer \"${customer.name}\"")
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            repo.deleteCustomer(customer)
            _snackbarEvents.tryEmit("Deleted \"${customer.name}\"")
        }
    }

    fun createProject(
        name: String,
        customerId: Long,
        buildingInfo: String,
        notes: String,
        onCreated: (Long) -> Unit = {},
    ) {
        val state = uiState.value
        viewModelScope.launch {
            val id = repo.saveProject(
                Project(
                    customerId = customerId,
                    name = name.trim().ifBlank { "Untitled Project" },
                    referenceCode = generateRefCode(),
                    buildingInfo = buildingInfo.trim(),
                    profitMarginPct = state.catalog.defaultProfitMarginPct,
                    vatPct = state.catalog.defaultVatPct,
                    notes = notes.trim(),
                )
            )
            _snackbarEvents.tryEmit("Created project \"$name\"")
            onCreated(id)
        }
    }

    fun updateProject(project: Project) {
        viewModelScope.launch {
            repo.saveProject(project)
        }
    }

    fun toggleDocumentType(project: Project) {
        val nextDoc = if (project.documentType == DocumentType.QUOTATION) {
            DocumentType.CONTRACT
        } else {
            DocumentType.QUOTATION
        }
        val nextStatus = if (nextDoc == DocumentType.CONTRACT &&
            (project.status == ProjectStatus.DRAFT || project.status == ProjectStatus.QUOTED)
        ) {
            ProjectStatus.CONTRACTED
        } else {
            project.status
        }
        viewModelScope.launch {
            repo.saveProject(project.copy(documentType = nextDoc, status = nextStatus))
            _snackbarEvents.tryEmit("Converted to ${nextDoc.label.lowercase().replaceFirstChar { it.uppercase() }}")
        }
    }

    fun deleteProject(project: Project) {
        viewModelScope.launch {
            repo.deleteProject(project)
            _snackbarEvents.tryEmit("Deleted \"${project.name}\"")
        }
    }

    fun savePricingCatalog(catalog: PricingCatalog) {
        viewModelScope.launch {
            repo.savePricingCatalog(catalog)
            _snackbarEvents.tryEmit("Pricing catalog saved")
        }
    }

    fun saveCompanyProfile(profile: CompanyProfile) {
        viewModelScope.launch {
            repo.saveCompanyProfile(profile)
            _snackbarEvents.tryEmit("Company profile saved")
        }
    }

    fun resetSampleData() {
        viewModelScope.launch {
            SeedData.populateIfEmpty(repo, forceReset = true)
            _snackbarEvents.tryEmit("Restored demo projects & customers")
        }
    }

    fun generateAndSharePdf(project: Project) {
        val ctx = getApplication<Application>()
        val state = uiState.value
        val designs = state.designsFor(project.id)
        if (designs.isEmpty()) {
            _snackbarEvents.tryEmit("Add at least one window or door before exporting PDF")
            return
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    QuotePdfGenerator.generate(
                        context = ctx,
                        project = project,
                        customer = state.customerFor(project),
                        designs = designs,
                        catalog = state.catalog,
                        company = state.company,
                    )
                }
            }
            result.onSuccess { pdfFile ->
                val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", pdfFile)
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "${project.documentType.label} — ${project.name} (${project.referenceCode})")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val chooser = Intent.createChooser(share, "Share ${project.documentType.label} PDF").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { ctx.startActivity(chooser) }
                _snackbarEvents.tryEmit("Generated ${pdfFile.name}")
            }.onFailure {
                _snackbarEvents.tryEmit("PDF export failed: ${it.localizedMessage ?: "unknown error"}")
            }
        }
    }

    fun exportBackupAndShare() {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            val fileResult = withContext(Dispatchers.IO) {
                runCatching {
                    val json = repo.exportBackupJson()
                    val dir = File(ctx.cacheDir, "backups").apply { mkdirs() }
                    val file = File(dir, "framecraft_backup.json")
                    file.writeText(json)
                    file
                }
            }
            fileResult.onSuccess { file ->
                val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "FrameCraft Backup")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val chooser = Intent.createChooser(share, "Save or Share Backup JSON").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { ctx.startActivity(chooser) }
                _snackbarEvents.tryEmit("Backup ready: ${file.name}")
            }.onFailure {
                _snackbarEvents.tryEmit("Backup failed: ${it.localizedMessage}")
            }
        }
    }

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) { repo.importBackupJson(json) }
            _snackbarEvents.tryEmit(if (ok) "Backup restored successfully" else "Invalid backup JSON file")
        }
    }

    private fun generateRefCode(): String {
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val num = (100 + uiState.value.projects.size + 1)
        return "FC-$year-$num"
    }
}
