package com.framecraft.app.data

import com.framecraft.app.model.CompanyProfile
import com.framecraft.app.model.Customer
import com.framecraft.app.model.PricingCatalog
import com.framecraft.app.model.Project
import com.framecraft.app.model.WindowDesign
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FrameCraftRepository(private val db: FrameCraftDatabase) {
    private val customerDao = db.customerDao()
    private val projectDao = db.projectDao()
    private val designDao = db.designDao()
    private val settingsDao = db.settingsDao()

    val customersFlow: Flow<List<Customer>> = customerDao.observeAll().map { list -> list.map { it.toDomain() } }
    val projectsFlow: Flow<List<Project>> = projectDao.observeAll().map { list -> list.map { it.toDomain() } }
    val designsFlow: Flow<List<WindowDesign>> = designDao.observeAll().map { list -> list.map { it.toDomain() } }

    val pricingCatalogFlow: Flow<PricingCatalog> = settingsDao.observe(KEY_CATALOG).map { entity ->
        entity?.let { runCatching { AppJson.decodeFromString<PricingCatalog>(it.jsonValue) }.getOrNull() }
            ?: PricingCatalog()
    }

    val companyProfileFlow: Flow<CompanyProfile> = settingsDao.observe(KEY_COMPANY).map { entity ->
        entity?.let { runCatching { AppJson.decodeFromString<CompanyProfile>(it.jsonValue) }.getOrNull() }
            ?: CompanyProfile()
    }

    suspend fun hasCustomers(): Boolean = customerDao.count() > 0

    suspend fun saveCustomer(customer: Customer): Long = customerDao.upsert(customer.toEntity())
    suspend fun deleteCustomer(customer: Customer) = customerDao.delete(customer.toEntity())

    suspend fun saveProject(project: Project): Long = projectDao.upsert(
        project.copy(updatedAtEpochMs = System.currentTimeMillis()).toEntity()
    )

    suspend fun deleteProject(project: Project) = projectDao.delete(project.toEntity())

    suspend fun saveDesign(design: WindowDesign): Long {
        val id = designDao.upsert(design.copy(updatedAtEpochMs = System.currentTimeMillis()).toEntity())
        projectDao.getById(design.projectId)?.let { project ->
            projectDao.upsert(project.copy(updatedAtEpochMs = System.currentTimeMillis()))
        }
        return id
    }

    suspend fun deleteDesign(design: WindowDesign) = designDao.delete(design.toEntity())

    suspend fun savePricingCatalog(catalog: PricingCatalog) {
        settingsDao.put(KeyValueEntity(KEY_CATALOG, AppJson.encodeToString(catalog)))
    }

    suspend fun saveCompanyProfile(profile: CompanyProfile) {
        settingsDao.put(KeyValueEntity(KEY_COMPANY, AppJson.encodeToString(profile)))
    }

    suspend fun getPricingCatalog(): PricingCatalog =
        settingsDao.get(KEY_CATALOG)?.let {
            runCatching { AppJson.decodeFromString<PricingCatalog>(it.jsonValue) }.getOrNull()
        } ?: PricingCatalog()

    suspend fun getCompanyProfile(): CompanyProfile =
        settingsDao.get(KEY_COMPANY)?.let {
            runCatching { AppJson.decodeFromString<CompanyProfile>(it.jsonValue) }.getOrNull()
        } ?: CompanyProfile()

    suspend fun exportBackupJson(): String {
        val payload = BackupPayload(
            companyProfile = getCompanyProfile(),
            pricingCatalog = getPricingCatalog(),
            customers = customerDao.getAll().map { it.toDomain() },
            projects = projectDao.getAll().map { it.toDomain() },
            designs = designDao.getAll().map { it.toDomain() },
        )
        return AppJson.encodeToString(payload)
    }

    suspend fun importBackupJson(json: String): Boolean {
        val payload = runCatching { AppJson.decodeFromString<BackupPayload>(json) }.getOrNull()
            ?: return false
        clearAllData()
        saveCompanyProfile(payload.companyProfile)
        savePricingCatalog(payload.pricingCatalog)
        val customerIdMap = mutableMapOf<Long, Long>()
        for (c in payload.customers) {
            val newId = customerDao.upsert(c.copy(id = 0).toEntity())
            customerIdMap[c.id] = newId
        }
        val projectIdMap = mutableMapOf<Long, Long>()
        for (p in payload.projects) {
            val mappedCust = customerIdMap[p.customerId] ?: continue
            val newId = projectDao.upsert(p.copy(id = 0, customerId = mappedCust).toEntity())
            projectIdMap[p.id] = newId
        }
        for (d in payload.designs) {
            val mappedProj = projectIdMap[d.projectId] ?: continue
            designDao.upsert(d.copy(id = 0, projectId = mappedProj).toEntity())
        }
        return true
    }

    suspend fun clearAllData() {
        designDao.deleteAll()
        projectDao.deleteAll()
        customerDao.deleteAll()
    }

    companion object {
        private const val KEY_CATALOG = "pricing_catalog"
        private const val KEY_COMPANY = "company_profile"
    }
}
