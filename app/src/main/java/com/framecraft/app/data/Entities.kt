package com.framecraft.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.framecraft.app.model.Customer
import com.framecraft.app.model.DocumentType
import com.framecraft.app.model.FrameFinish
import com.framecraft.app.model.GlazingType
import com.framecraft.app.model.HandleType
import com.framecraft.app.model.ProfileSystem
import com.framecraft.app.model.Project
import com.framecraft.app.model.ProjectStatus
import com.framecraft.app.model.SashCell
import com.framecraft.app.model.UnitCategory
import com.framecraft.app.model.WindowDesign
import com.framecraft.app.model.WindowShape
import kotlinx.serialization.json.Json

internal val AppJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val email: String,
    val address: String,
    val notes: String,
    val createdAtEpochMs: Long,
) {
    fun toDomain() = Customer(id, name, phone, email, address, notes, createdAtEpochMs)
}

fun Customer.toEntity() = CustomerEntity(id, name, phone, email, address, notes, createdAtEpochMs)

@Entity(
    tableName = "projects",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("customerId")],
)
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val name: String,
    val referenceCode: String,
    val buildingInfo: String,
    val status: String,
    val documentType: String,
    val showPricesInPdf: Boolean,
    val discountPct: Double,
    val profitMarginPct: Double,
    val vatPct: Double,
    val notes: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
) {
    fun toDomain() = Project(
        id = id,
        customerId = customerId,
        name = name,
        referenceCode = referenceCode,
        buildingInfo = buildingInfo,
        status = runCatching { ProjectStatus.valueOf(status) }.getOrDefault(ProjectStatus.DRAFT),
        documentType = runCatching { DocumentType.valueOf(documentType) }.getOrDefault(DocumentType.QUOTATION),
        showPricesInPdf = showPricesInPdf,
        discountPct = discountPct,
        profitMarginPct = profitMarginPct,
        vatPct = vatPct,
        notes = notes,
        createdAtEpochMs = createdAtEpochMs,
        updatedAtEpochMs = updatedAtEpochMs,
    )
}

fun Project.toEntity() = ProjectEntity(
    id = id,
    customerId = customerId,
    name = name,
    referenceCode = referenceCode,
    buildingInfo = buildingInfo,
    status = status.name,
    documentType = documentType.name,
    showPricesInPdf = showPricesInPdf,
    discountPct = discountPct,
    profitMarginPct = profitMarginPct,
    vatPct = vatPct,
    notes = notes,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
)

@Entity(
    tableName = "designs",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("projectId")],
)
data class WindowDesignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val locationLabel: String,
    val category: String,
    val shape: String,
    val profileSystem: String,
    val finish: String,
    val glazing: String,
    val widthMm: Int,
    val heightMm: Int,
    val slopeLeftHeightMm: Int,
    val columns: Int,
    val rows: Int,
    val columnRatiosJson: String,
    val rowRatiosJson: String,
    val cellsJson: String,
    val quantity: Int,
    val hasFlyScreen: Boolean,
    val hasRollerShutter: Boolean,
    val hasSill: Boolean,
    val hasTrickleVent: Boolean,
    val handleType: String,
    val notes: String,
    val updatedAtEpochMs: Long,
) {
    fun toDomain() = WindowDesign(
        id = id,
        projectId = projectId,
        name = name,
        locationLabel = locationLabel,
        category = runCatching { UnitCategory.valueOf(category) }.getOrDefault(UnitCategory.WINDOW),
        shape = runCatching { WindowShape.valueOf(shape) }.getOrDefault(WindowShape.RECTANGULAR),
        profileSystem = runCatching { ProfileSystem.valueOf(profileSystem) }.getOrDefault(ProfileSystem.UPVC_70),
        finish = runCatching { FrameFinish.valueOf(finish) }.getOrDefault(FrameFinish.PURE_WHITE),
        glazing = runCatching { GlazingType.valueOf(glazing) }.getOrDefault(GlazingType.DOUBLE_LOW_E),
        widthMm = widthMm,
        heightMm = heightMm,
        slopeLeftHeightMm = slopeLeftHeightMm,
        columns = columns,
        rows = rows,
        columnRatios = runCatching { AppJson.decodeFromString<List<Float>>(columnRatiosJson) }.getOrDefault(List(columns) { 1f / columns }),
        rowRatios = runCatching { AppJson.decodeFromString<List<Float>>(rowRatiosJson) }.getOrDefault(List(rows) { 1f / rows }),
        cells = runCatching { AppJson.decodeFromString<List<SashCell>>(cellsJson) }.getOrDefault(emptyList()),
        quantity = quantity,
        hasFlyScreen = hasFlyScreen,
        hasRollerShutter = hasRollerShutter,
        hasSill = hasSill,
        hasTrickleVent = hasTrickleVent,
        handleType = runCatching { HandleType.valueOf(handleType) }.getOrDefault(HandleType.STANDARD),
        notes = notes,
        updatedAtEpochMs = updatedAtEpochMs,
    )
}

fun WindowDesign.toEntity() = WindowDesignEntity(
    id = id,
    projectId = projectId,
    name = name,
    locationLabel = locationLabel,
    category = category.name,
    shape = shape.name,
    profileSystem = profileSystem.name,
    finish = finish.name,
    glazing = glazing.name,
    widthMm = widthMm,
    heightMm = heightMm,
    slopeLeftHeightMm = slopeLeftHeightMm,
    columns = columns,
    rows = rows,
    columnRatiosJson = AppJson.encodeToString(normalizedColRatios()),
    rowRatiosJson = AppJson.encodeToString(normalizedRowRatios()),
    cellsJson = AppJson.encodeToString(cells),
    quantity = quantity,
    hasFlyScreen = hasFlyScreen,
    hasRollerShutter = hasRollerShutter,
    hasSill = hasSill,
    hasTrickleVent = hasTrickleVent,
    handleType = handleType.name,
    notes = notes,
    updatedAtEpochMs = updatedAtEpochMs,
)

@Entity(tableName = "key_value_settings")
data class KeyValueEntity(
    @PrimaryKey val key: String,
    val jsonValue: String,
)
