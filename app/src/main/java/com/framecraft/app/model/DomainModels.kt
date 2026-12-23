package com.framecraft.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class UnitCategory(val label: String) {
    WINDOW("Window"),
    DOOR("Door"),
}

@Serializable
enum class WindowShape(val label: String, val description: String) {
    RECTANGULAR("Rectangle", "Standard flat top frame"),
    ROUND_ARCH("Round Arch", "Full semicircular arch head"),
    SEGMENTAL_ARCH("Segmental", "Gentle curved arch head"),
    TRAPEZOID("Trapezoid", "Raked / sloped gable top"),
}

@Serializable
enum class ProfileSystem(
    val label: String,
    val shortLabel: String,
    val frameWidthMm: Float,
    val sashWidthMm: Float,
    val mullionWidthMm: Float,
    val defaultPriceMultiplier: Double,
    val uValue: String,
) {
    UPVC_70(
        label = "uPVC 70mm (5-Chamber)",
        shortLabel = "uPVC 70",
        frameWidthMm = 68f,
        sashWidthMm = 54f,
        mullionWidthMm = 60f,
        defaultPriceMultiplier = 1.0,
        uValue = "1.3 W/m²K",
    ),
    UPVC_82(
        label = "uPVC 82mm Thermal",
        shortLabel = "uPVC 82",
        frameWidthMm = 76f,
        sashWidthMm = 60f,
        mullionWidthMm = 66f,
        defaultPriceMultiplier = 1.24,
        uValue = "0.9 W/m²K",
    ),
    ALUMINUM_STD(
        label = "Aluminum Non-Thermal",
        shortLabel = "Alu Std",
        frameWidthMm = 52f,
        sashWidthMm = 44f,
        mullionWidthMm = 48f,
        defaultPriceMultiplier = 1.42,
        uValue = "2.1 W/m²K",
    ),
    ALUMINUM_THERMAL(
        label = "Aluminum Thermal Break",
        shortLabel = "Alu TB",
        frameWidthMm = 60f,
        sashWidthMm = 50f,
        mullionWidthMm = 54f,
        defaultPriceMultiplier = 1.78,
        uValue = "1.4 W/m²K",
    ),
}

@Serializable
enum class FrameFinish(
    val label: String,
    val ralCode: String,
    val hexColor: Long,
    val borderHexColor: Long,
    val isWoodgrain: Boolean = false,
    val surchargePct: Double = 0.0,
) {
    PURE_WHITE("Pure White", "RAL 9016", 0xFFF4F6F9, 0xFFBCC7D4, false, 0.0),
    CREAM_WHITE("Cream", "RAL 9001", 0xFFF0EADB, 0xFFC5B99E, false, 4.0),
    ANTHRACITE("Anthracite", "RAL 7016", 0xFF383E42, 0xFF1F2428, false, 12.0),
    JET_BLACK("Jet Black", "RAL 9005", 0xFF1E2226, 0xFF0E1012, false, 14.0),
    GOLDEN_OAK("Golden Oak", "Laminate", 0xFF9E6B38, 0xFF6B4420, true, 18.0),
    DARK_WALNUT("Dark Walnut", "Laminate", 0xFF4E3422, 0xFF2D1C11, true, 18.0),
    BRONZE_ANOD("Bronze", "Anodized", 0xFF5C4A38, 0xFF3A2E22, false, 15.0),
    CHAMPAGNE("Champagne", "Anodized", 0xFFC2B29A, 0xFF8C7E6A, false, 14.0),
}

@Serializable
enum class GlazingType(
    val label: String,
    val shortLabel: String,
    val thicknessLabel: String,
    val tintHex: Long,
    val weightKgPerSqm: Double,
    val pricePerSqmMultiplier: Double,
    val isFrosted: Boolean = false,
) {
    SINGLE_4MM("Single Clear 4mm", "Single 4mm", "4mm", 0xFFE3F2FD, 10.0, 0.65),
    DOUBLE_LOW_E("Double Low-E Argon", "Double 20mm", "4-12-4", 0xFFCBE7F9, 20.0, 1.0),
    TRIPLE_THERMAL("Triple Argon 36mm", "Triple 36mm", "4-12-4-12-4", 0xFFB8DEEE, 30.0, 1.55),
    TEMPERED_6MM("Tempered Safety 6mm", "Tempered 6", "6mm ESG", 0xFFD4ECFA, 15.0, 1.28),
    FROSTED_DOUBLE("Frosted / Obscure", "Frosted", "4-12-4 Acid", 0xFFE4ECEF, 20.0, 1.15, true),
}

@Serializable
enum class OpeningType(
    val label: String,
    val shortCode: String,
    val isOperable: Boolean,
    val isSliding: Boolean = false,
    val isDoor: Boolean = false,
    val hingeCount: Int = 0,
) {
    FIXED("Fixed", "F", false),
    TURN_LEFT("Turn Left", "TL", true, hingeCount = 2),
    TURN_RIGHT("Turn Right", "TR", true, hingeCount = 2),
    TILT_TURN_LEFT("Tilt & Turn L", "TTL", true, hingeCount = 3),
    TILT_TURN_RIGHT("Tilt & Turn R", "TTR", true, hingeCount = 3),
    TOP_HUNG("Top Hung", "TH", true, hingeCount = 2),
    SLIDE_LEFT("Slide Left", "SL", true, isSliding = true),
    SLIDE_RIGHT("Slide Right", "SR", true, isSliding = true),
    DOOR_SINGLE_LEFT("Entry Door L", "DL", true, isDoor = true, hingeCount = 3),
    DOOR_SINGLE_RIGHT("Entry Door R", "DR", true, isDoor = true, hingeCount = 3),
    DOOR_FRENCH("Double Door", "DD", true, isDoor = true, hingeCount = 6),
}

@Serializable
enum class HandleType(val label: String, val priceAddon: Double) {
    STANDARD("Standard", 0.0),
    LOCKABLE("Lockable", 9.0),
    KEYED_CYLINDER("Keyed Cylinder", 24.0),
}

@Serializable
enum class ProjectStatus(val label: String, val colorHex: Long) {
    DRAFT("Draft", 0xFF64748B),
    QUOTED("Quoted", 0xFFD97706),
    CONTRACTED("Contracted", 0xFF059669),
    IN_PRODUCTION("In Production", 0xFF2563EB),
    COMPLETED("Completed", 0xFF0F766E),
}

@Serializable
enum class DocumentType(val label: String, val prefix: String) {
    QUOTATION("QUOTATION", "QT"),
    CONTRACT("CONTRACT", "CT"),
}

@Serializable
enum class MeasurementUnit(val suffix: String, val factorFromMm: Double, val decimals: Int) {
    MM("mm", 1.0, 0),
    CM("cm", 0.1, 1),
    INCH("in", 1.0 / 25.4, 2),
}

@Serializable
data class SashCell(
    val row: Int,
    val col: Int,
    val opening: OpeningType = OpeningType.FIXED,
)

@Serializable
data class WindowDesign(
    val id: Long = 0,
    val projectId: Long = 0,
    val name: String = "Living Room Window",
    val locationLabel: String = "Ground Floor",
    val category: UnitCategory = UnitCategory.WINDOW,
    val shape: WindowShape = WindowShape.RECTANGULAR,
    val profileSystem: ProfileSystem = ProfileSystem.UPVC_70,
    val finish: FrameFinish = FrameFinish.PURE_WHITE,
    val glazing: GlazingType = GlazingType.DOUBLE_LOW_E,
    val widthMm: Int = 1400,
    val heightMm: Int = 1500,
    val slopeLeftHeightMm: Int = 1100,
    val columns: Int = 2,
    val rows: Int = 1,
    val columnRatios: List<Float> = listOf(0.5f, 0.5f),
    val rowRatios: List<Float> = listOf(1.0f),
    val cells: List<SashCell> = listOf(
        SashCell(0, 0, OpeningType.TILT_TURN_LEFT),
        SashCell(0, 1, OpeningType.FIXED),
    ),
    val quantity: Int = 1,
    val hasFlyScreen: Boolean = false,
    val hasRollerShutter: Boolean = false,
    val hasSill: Boolean = true,
    val hasTrickleVent: Boolean = false,
    val handleType: HandleType = HandleType.STANDARD,
    val notes: String = "",
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
) {
    fun normalizedColRatios(): List<Float> = normalizeRatios(columnRatios, columns)
    fun normalizedRowRatios(): List<Float> = normalizeRatios(rowRatios, rows)

    fun cellAt(row: Int, col: Int): SashCell =
        cells.firstOrNull { it.row == row && it.col == col } ?: SashCell(row, col, OpeningType.FIXED)

    fun withGrid(newCols: Int, newRows: Int): WindowDesign {
        val c = newCols.coerceIn(1, 4)
        val r = newRows.coerceIn(1, 3)
        val newCells = buildList {
            for (row in 0 until r) {
                for (col in 0 until c) {
                    val existing = cells.firstOrNull { it.row == row && it.col == col }
                    val fallback = if (category == UnitCategory.DOOR && row == r - 1 && col == 0) {
                        OpeningType.DOOR_SINGLE_LEFT
                    } else {
                        OpeningType.FIXED
                    }
                    add(existing ?: SashCell(row, col, fallback))
                }
            }
        }
        return copy(
            columns = c,
            rows = r,
            columnRatios = List(c) { 1f / c },
            rowRatios = List(r) { 1f / r },
            cells = newCells,
        )
    }

    fun withCellOpening(row: Int, col: Int, opening: OpeningType): WindowDesign {
        val updated = cells.toMutableList()
        val idx = updated.indexOfFirst { it.row == row && it.col == col }
        if (idx >= 0) {
            updated[idx] = SashCell(row, col, opening)
        } else {
            updated.add(SashCell(row, col, opening))
        }
        return copy(cells = updated)
    }

    companion object {
        fun normalizeRatios(ratios: List<Float>, count: Int): List<Float> {
            val safeCount = count.coerceAtLeast(1)
            if (ratios.size != safeCount || ratios.any { it <= 0.05f }) {
                return List(safeCount) { 1f / safeCount }
            }
            val sum = ratios.sum()
            return if (sum <= 0f) List(safeCount) { 1f / safeCount } else ratios.map { it / sum }
        }
    }
}

@Serializable
data class Customer(
    val id: Long = 0,
    val name: String,
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val notes: String = "",
    val createdAtEpochMs: Long = System.currentTimeMillis(),
)

@Serializable
data class Project(
    val id: Long = 0,
    val customerId: Long,
    val name: String,
    val referenceCode: String,
    val buildingInfo: String = "",
    val status: ProjectStatus = ProjectStatus.DRAFT,
    val documentType: DocumentType = DocumentType.QUOTATION,
    val showPricesInPdf: Boolean = true,
    val discountPct: Double = 0.0,
    val profitMarginPct: Double = 28.0,
    val vatPct: Double = 15.0,
    val notes: String = "",
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
)

@Serializable
data class PricingCatalog(
    val baseProfilePricePerMeter: Double = 14.50,
    val baseSashPricePerMeter: Double = 16.00,
    val baseMullionPricePerMeter: Double = 15.20,
    val baseGlazingBeadPerMeter: Double = 3.20,
    val baseGlassPricePerSqm: Double = 46.00,
    val hingeUnitPrice: Double = 6.50,
    val handleBasePrice: Double = 8.50,
    val espagnoletteSetPrice: Double = 22.00,
    val slidingRollerSetPrice: Double = 18.00,
    val doorLockSetPrice: Double = 48.00,
    val flyScreenPricePerSqm: Double = 24.00,
    val shutterPricePerSqm: Double = 68.00,
    val sillPricePerMeter: Double = 19.00,
    val trickleVentPrice: Double = 12.00,
    val laborRatePerSqm: Double = 32.00,
    val cuttingWastePct: Double = 8.0,
    val defaultProfitMarginPct: Double = 28.0,
    val defaultVatPct: Double = 15.0,
    val stockBarLengthMeters: Double = 6.0,
)

@Serializable
data class CompanyProfile(
    val companyName: String = "FrameCraft Windows & Doors",
    val tagline: String = "Precision uPVC & Aluminum Fabrication",
    val phone: String = "+251 11 555 0194",
    val email: String = "quotes@framecraft.local",
    val address: String = "Industrial Park Ave, Suite 4",
    val taxId: String = "TIN-00482910",
    val currencySymbol: String = "$",
    val currencyCode: String = "USD",
    val measurementUnit: MeasurementUnit = MeasurementUnit.MM,
    val warrantyTerms: String = "10-year profile warranty against warping/UV discoloration; 5-year insulated glazing seal warranty; 2-year hardware & installation workmanship warranty.",
    val paymentTerms: String = "50% deposit upon order confirmation, 40% prior to dispatch, 10% upon completion of installation.",
    val deliveryTerms: String = "Standard production lead time is 14–21 working days from final on-site measurement approval.",
    val installationTerms: String = "Includes removal protection, foam sealing, silicone weatherproofing, and functional hardware alignment.",
    val legalNotes: String = "Prices are valid for 30 days from quote issue date. Structural lintel or masonry repairs are excluded unless itemized.",
)

data class UnitCostBreakdown(
    val frameLengthM: Double,
    val mullionLengthM: Double,
    val sashLengthM: Double,
    val glazingBeadLengthM: Double,
    val glassAreaSqm: Double,
    val totalAreaSqm: Double,
    val estimatedWeightKg: Double,
    val hingeCount: Int,
    val operableSashCount: Int,
    val slidingSashCount: Int,
    val doorCount: Int,
    val profileCost: Double,
    val glassCost: Double,
    val hardwareCost: Double,
    val addonsCost: Double,
    val laborCost: Double,
    val wasteCost: Double,
    val netUnitCost: Double,
    val unitSellingPrice: Double,
    val unitProfit: Double,
    val totalNetCost: Double,
    val totalSellingPrice: Double,
    val totalProfit: Double,
)

data class GlassSummaryLine(
    val glazing: GlazingType,
    val totalAreaSqm: Double,
    val paneCount: Int,
    val totalCost: Double,
)

data class MaterialTakeoffSummary(
    val totalUnits: Int,
    val totalAreaSqm: Double,
    val totalWeightKg: Double,
    val totalFrameMeters: Double,
    val totalMullionMeters: Double,
    val totalSashMeters: Double,
    val totalBeadMeters: Double,
    val totalProfileMetersWithWaste: Double,
    val frameBars6m: Int,
    val sashBars6m: Int,
    val mullionBars6m: Int,
    val beadBars6m: Int,
    val totalHinges: Int,
    val totalHandles: Int,
    val totalEspagnolettes: Int,
    val totalSlidingSets: Int,
    val totalDoorLockSets: Int,
    val totalFlyScreens: Int,
    val totalShutters: Int,
    val totalSillMeters: Double,
    val totalTrickleVents: Int,
    val glassLines: List<GlassSummaryLine>,
    val netMaterialCost: Double,
    val laborCost: Double,
    val netTotalCost: Double,
    val subtotalBeforeDiscount: Double,
    val discountAmount: Double,
    val taxableAmount: Double,
    val vatAmount: Double,
    val grandTotal: Double,
    val estimatedProfit: Double,
    val effectiveMarginPct: Double,
)
