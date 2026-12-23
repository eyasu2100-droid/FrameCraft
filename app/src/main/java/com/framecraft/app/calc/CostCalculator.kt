package com.framecraft.app.calc

import com.framecraft.app.model.GlassSummaryLine
import com.framecraft.app.model.GlazingType
import com.framecraft.app.model.MaterialTakeoffSummary
import com.framecraft.app.model.PricingCatalog
import com.framecraft.app.model.Project
import com.framecraft.app.model.UnitCostBreakdown
import com.framecraft.app.model.WindowDesign
import com.framecraft.app.model.WindowShape
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Deterministic geometry, material takeoff, cutting bar estimate, and pricing calculator.
 * All dimensions inside [WindowDesign] are stored in millimetres (mm).
 */
object CostCalculator {

    fun calculateUnit(
        design: WindowDesign,
        catalog: PricingCatalog,
        profitMarginPct: Double = catalog.defaultProfitMarginPct,
    ): UnitCostBreakdown {
        val wM = design.widthMm.coerceAtLeast(300) / 1000.0
        val hM = design.heightMm.coerceAtLeast(300) / 1000.0
        val slopeLeftM = design.slopeLeftHeightMm.coerceIn(250, design.heightMm) / 1000.0

        val totalAreaSqm = when (design.shape) {
            WindowShape.RECTANGULAR -> wM * hM
            WindowShape.ROUND_ARCH -> {
                val radius = wM / 2.0
                val rectH = max(0.1, hM - radius)
                (wM * rectH) + (0.5 * PI * radius * radius)
            }
            WindowShape.SEGMENTAL_ARCH -> {
                val archRise = minOf(hM * 0.25, wM * 0.2)
                val rectH = max(0.1, hM - archRise)
                (wM * rectH) + (2.0 / 3.0) * wM * archRise
            }
            WindowShape.TRAPEZOID -> {
                wM * (slopeLeftM + hM) / 2.0
            }
        }

        val frameLengthM = when (design.shape) {
            WindowShape.RECTANGULAR -> 2.0 * (wM + hM)
            WindowShape.ROUND_ARCH -> {
                val radius = wM / 2.0
                val rectH = max(0.1, hM - radius)
                wM + 2.0 * rectH + PI * radius
            }
            WindowShape.SEGMENTAL_ARCH -> {
                val archRise = minOf(hM * 0.25, wM * 0.2)
                val rectH = max(0.1, hM - archRise)
                val arcApprox = sqrt(wM * wM + (16.0 / 3.0) * archRise * archRise)
                wM + 2.0 * rectH + arcApprox
            }
            WindowShape.TRAPEZOID -> {
                val topSlope = hypot(wM, hM - slopeLeftM)
                wM + slopeLeftM + hM + topSlope
            }
        }

        val frameDeductionM = (design.profileSystem.frameWidthMm * 2.0) / 1000.0
        val innerW = max(0.15, wM - frameDeductionM)
        val innerH = max(0.15, hM - frameDeductionM)

        val cols = design.columns.coerceIn(1, 4)
        val rows = design.rows.coerceIn(1, 3)
        val colRatios = design.normalizedColRatios()
        val rowRatios = design.normalizedRowRatios()

        val mullionLengthM = (cols - 1) * innerH + (rows - 1) * innerW

        var sashLengthM = 0.0
        var glazingBeadLengthM = 0.0
        var glassAreaSqm = 0.0
        var hingeCount = 0
        var operableSashCount = 0
        var slidingSashCount = 0
        var doorCount = 0

        val mullionDed = design.profileSystem.mullionWidthMm / 1000.0
        val sashDed = design.profileSystem.sashWidthMm / 1000.0

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val bayW = max(0.12, innerW * colRatios[c] - if (cols > 1) mullionDed * 0.5 else 0.0)
                val bayH = max(0.12, innerH * rowRatios[r] - if (rows > 1) mullionDed * 0.5 else 0.0)
                val cell = design.cellAt(r, c)
                val op = cell.opening

                if (op.isOperable) {
                    operableSashCount++
                    val sashFactor = if (op == com.framecraft.app.model.OpeningType.DOOR_FRENCH) 1.5 else 1.0
                    sashLengthM += 2.0 * (bayW + bayH) * sashFactor
                    val paneW = max(0.08, bayW - 2.0 * sashDed)
                    val paneH = max(0.08, bayH - 2.0 * sashDed)
                    glazingBeadLengthM += 2.0 * (paneW + paneH) * sashFactor
                    glassAreaSqm += paneW * paneH
                    hingeCount += op.hingeCount
                    if (op.isSliding) slidingSashCount++
                    if (op.isDoor) doorCount++
                } else {
                    glazingBeadLengthM += 2.0 * (bayW + bayH)
                    glassAreaSqm += bayW * bayH
                }
            }
        }

        // Adjust glass area slightly for arch/trapezoid top cut
        val fillRatio = (totalAreaSqm / max(0.01, wM * hM)).coerceIn(0.4, 1.0)
        glassAreaSqm *= fillRatio

        val profileMult = design.profileSystem.defaultPriceMultiplier
        val finishMult = 1.0 + (design.finish.surchargePct / 100.0)

        val rawProfileCost = (
            frameLengthM * catalog.baseProfilePricePerMeter +
                mullionLengthM * catalog.baseMullionPricePerMeter +
                sashLengthM * catalog.baseSashPricePerMeter +
                glazingBeadLengthM * catalog.baseGlazingBeadPerMeter
            ) * profileMult * finishMult

        val wasteCost = rawProfileCost * (catalog.cuttingWastePct / 100.0)
        val glassCost = glassAreaSqm * catalog.baseGlassPricePerSqm * design.glazing.pricePerSqmMultiplier

        val hardwareCost =
            hingeCount * catalog.hingeUnitPrice +
                operableSashCount * (catalog.handleBasePrice + design.handleType.priceAddon) +
                (operableSashCount - slidingSashCount - doorCount).coerceAtLeast(0) * catalog.espagnoletteSetPrice +
                slidingSashCount * catalog.slidingRollerSetPrice +
                doorCount * catalog.doorLockSetPrice

        val addonsCost =
            (if (design.hasFlyScreen) totalAreaSqm * catalog.flyScreenPricePerSqm else 0.0) +
                (if (design.hasRollerShutter) totalAreaSqm * catalog.shutterPricePerSqm else 0.0) +
                (if (design.hasSill) (wM + 0.08) * catalog.sillPricePerMeter else 0.0) +
                (if (design.hasTrickleVent) catalog.trickleVentPrice else 0.0)

        val laborCost = max(totalAreaSqm, 0.8) * catalog.laborRatePerSqm
        val netUnitCost = rawProfileCost + wasteCost + glassCost + hardwareCost + addonsCost + laborCost

        val marginFraction = (profitMarginPct.coerceIn(0.0, 75.0)) / 100.0
        val unitSellingPrice = netUnitCost / (1.0 - marginFraction)
        val unitProfit = unitSellingPrice - netUnitCost

        val estimatedWeightKg =
            glassAreaSqm * design.glazing.weightKgPerSqm +
                (frameLengthM + mullionLengthM + sashLengthM) * when (design.profileSystem.name.startsWith("ALU")) {
                    true -> 1.85
                    false -> 2.15
                } +
                hingeCount * 0.18 +
                operableSashCount * 0.65

        val qty = design.quantity.coerceAtLeast(1)
        return UnitCostBreakdown(
            frameLengthM = frameLengthM,
            mullionLengthM = mullionLengthM,
            sashLengthM = sashLengthM,
            glazingBeadLengthM = glazingBeadLengthM,
            glassAreaSqm = glassAreaSqm,
            totalAreaSqm = totalAreaSqm,
            estimatedWeightKg = estimatedWeightKg,
            hingeCount = hingeCount,
            operableSashCount = operableSashCount,
            slidingSashCount = slidingSashCount,
            doorCount = doorCount,
            profileCost = rawProfileCost,
            glassCost = glassCost,
            hardwareCost = hardwareCost,
            addonsCost = addonsCost,
            laborCost = laborCost,
            wasteCost = wasteCost,
            netUnitCost = netUnitCost,
            unitSellingPrice = unitSellingPrice,
            unitProfit = unitProfit,
            totalNetCost = netUnitCost * qty,
            totalSellingPrice = unitSellingPrice * qty,
            totalProfit = unitProfit * qty,
        )
    }

    fun calculateProjectTakeoff(
        project: Project,
        designs: List<WindowDesign>,
        catalog: PricingCatalog,
    ): MaterialTakeoffSummary {
        var totalUnits = 0
        var totalArea = 0.0
        var totalWeight = 0.0
        var frameM = 0.0
        var mullionM = 0.0
        var sashM = 0.0
        var beadM = 0.0
        var hinges = 0
        var handles = 0
        var espags = 0
        var sliders = 0
        var doorLocks = 0
        var flyScreens = 0
        var shutters = 0
        var sillM = 0.0
        var vents = 0
        var netMaterial = 0.0
        var labor = 0.0
        var subtotal = 0.0

        val glassAgg = mutableMapOf<GlazingType, Triple<Double, Int, Double>>()
        val wasteFactor = 1.0 + (catalog.cuttingWastePct / 100.0)
        val barLen = catalog.stockBarLengthMeters.coerceAtLeast(3.0)

        for (design in designs) {
            val qty = design.quantity.coerceAtLeast(1)
            val b = calculateUnit(design, catalog, project.profitMarginPct)

            totalUnits += qty
            totalArea += b.totalAreaSqm * qty
            totalWeight += b.estimatedWeightKg * qty
            frameM += b.frameLengthM * qty
            mullionM += b.mullionLengthM * qty
            sashM += b.sashLengthM * qty
            beadM += b.glazingBeadLengthM * qty
            hinges += b.hingeCount * qty
            handles += b.operableSashCount * qty
            espags += (b.operableSashCount - b.slidingSashCount - b.doorCount).coerceAtLeast(0) * qty
            sliders += b.slidingSashCount * qty
            doorLocks += b.doorCount * qty
            if (design.hasFlyScreen) flyScreens += qty
            if (design.hasRollerShutter) shutters += qty
            if (design.hasSill) sillM += ((design.widthMm / 1000.0) + 0.08) * qty
            if (design.hasTrickleVent) vents += qty

            netMaterial += (b.profileCost + b.wasteCost + b.glassCost + b.hardwareCost + b.addonsCost) * qty
            labor += b.laborCost * qty
            subtotal += b.totalSellingPrice

            val panes = design.columns * design.rows * qty
            val existing = glassAgg[design.glazing] ?: Triple(0.0, 0, 0.0)
            glassAgg[design.glazing] = Triple(
                existing.first + b.glassAreaSqm * qty,
                existing.second + panes,
                existing.third + b.glassCost * qty,
            )
        }

        val netTotalCost = netMaterial + labor
        val discountAmount = subtotal * (project.discountPct.coerceIn(0.0, 50.0) / 100.0)
        val taxableAmount = (subtotal - discountAmount).coerceAtLeast(0.0)
        val vatAmount = taxableAmount * (project.vatPct.coerceIn(0.0, 35.0) / 100.0)
        val grandTotal = taxableAmount + vatAmount
        val estimatedProfit = taxableAmount - netTotalCost
        val effectiveMarginPct = if (taxableAmount > 0) (estimatedProfit / taxableAmount) * 100.0 else 0.0

        val totalProfileWithWaste = (frameM + mullionM + sashM + beadM) * wasteFactor

        return MaterialTakeoffSummary(
            totalUnits = totalUnits,
            totalAreaSqm = totalArea,
            totalWeightKg = totalWeight,
            totalFrameMeters = frameM,
            totalMullionMeters = mullionM,
            totalSashMeters = sashM,
            totalBeadMeters = beadM,
            totalProfileMetersWithWaste = totalProfileWithWaste,
            frameBars6m = ceil((frameM * wasteFactor) / barLen).toInt(),
            sashBars6m = ceil((sashM * wasteFactor) / barLen).toInt(),
            mullionBars6m = ceil((mullionM * wasteFactor) / barLen).toInt(),
            beadBars6m = ceil((beadM * wasteFactor) / barLen).toInt(),
            totalHinges = hinges,
            totalHandles = handles,
            totalEspagnolettes = espags,
            totalSlidingSets = sliders,
            totalDoorLockSets = doorLocks,
            totalFlyScreens = flyScreens,
            totalShutters = shutters,
            totalSillMeters = sillM,
            totalTrickleVents = vents,
            glassLines = glassAgg.entries.map { (type, vals) ->
                GlassSummaryLine(type, vals.first, vals.second, vals.third)
            }.sortedByDescending { it.totalAreaSqm },
            netMaterialCost = netMaterial,
            laborCost = labor,
            netTotalCost = netTotalCost,
            subtotalBeforeDiscount = subtotal,
            discountAmount = discountAmount,
            taxableAmount = taxableAmount,
            vatAmount = vatAmount,
            grandTotal = grandTotal,
            estimatedProfit = estimatedProfit,
            effectiveMarginPct = effectiveMarginPct,
        )
    }
}
