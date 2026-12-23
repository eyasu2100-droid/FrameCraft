package com.framecraft.app

import com.framecraft.app.calc.CostCalculator
import com.framecraft.app.model.FrameFinish
import com.framecraft.app.model.GlazingType
import com.framecraft.app.model.HandleType
import com.framecraft.app.model.OpeningType
import com.framecraft.app.model.PricingCatalog
import com.framecraft.app.model.ProfileSystem
import com.framecraft.app.model.Project
import com.framecraft.app.model.SashCell
import com.framecraft.app.model.UnitCategory
import com.framecraft.app.model.WindowDesign
import com.framecraft.app.model.WindowShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CostCalculatorTest {
    private val catalog = PricingCatalog()

    @Test
    fun rectangularFixedWindowHasExactFrameAndArea() {
        val design = WindowDesign(
            widthMm = 1000,
            heightMm = 2000,
            shape = WindowShape.RECTANGULAR,
            columns = 1,
            rows = 1,
            columnRatios = listOf(1f),
            rowRatios = listOf(1f),
            cells = listOf(SashCell(0, 0, OpeningType.FIXED)),
            hasFlyScreen = false,
            hasRollerShutter = false,
            hasSill = false,
            hasTrickleVent = false,
        )
        val b = CostCalculator.calculateUnit(design, catalog, profitMarginPct = 25.0)
        assertEquals(2.0, b.totalAreaSqm, 0.001)
        assertEquals(6.0, b.frameLengthM, 0.001)
        assertEquals(0.0, b.mullionLengthM, 0.001)
        assertEquals(0.0, b.sashLengthM, 0.001)
        assertEquals(0, b.hingeCount)
        assertEquals(b.unitSellingPrice * 0.25, b.unitProfit, 0.01)
    }

    @Test
    fun roundArchWindowHasSmallerAreaThanBoundingRectangle() {
        val rect = WindowDesign(widthMm = 1200, heightMm = 2000, shape = WindowShape.RECTANGULAR)
        val arch = rect.copy(shape = WindowShape.ROUND_ARCH)
        val bRect = CostCalculator.calculateUnit(rect, catalog)
        val bArch = CostCalculator.calculateUnit(arch, catalog)
        assertTrue(bArch.totalAreaSqm < bRect.totalAreaSqm)
        assertTrue(bArch.glassAreaSqm < bRect.glassAreaSqm)
    }

    @Test
    fun aluminumThermalBreakCostsMoreThanStandardUpvc() {
        val upvc = WindowDesign(profileSystem = ProfileSystem.UPVC_70, finish = FrameFinish.PURE_WHITE)
        val alu = upvc.copy(profileSystem = ProfileSystem.ALUMINUM_THERMAL, finish = FrameFinish.ANTHRACITE)
        val bUpvc = CostCalculator.calculateUnit(upvc, catalog)
        val bAlu = CostCalculator.calculateUnit(alu, catalog)
        assertTrue(bAlu.profileCost > bUpvc.profileCost)
        assertTrue(bAlu.netUnitCost > bUpvc.netUnitCost)
    }

    @Test
    fun slidingAndFrenchDoorsCountHardwareCorrectly() {
        val design = WindowDesign(
            category = UnitCategory.DOOR,
            widthMm = 2200,
            heightMm = 2200,
            columns = 2,
            rows = 1,
            columnRatios = listOf(0.5f, 0.5f),
            rowRatios = listOf(1f),
            cells = listOf(
                SashCell(0, 0, OpeningType.SLIDE_RIGHT),
                SashCell(0, 1, OpeningType.DOOR_FRENCH),
            ),
            handleType = HandleType.KEYED_CYLINDER,
            glazing = GlazingType.TEMPERED_6MM,
            quantity = 2,
        )
        val project = Project(customerId = 1, name = "Test", referenceCode = "FC-T-1", profitMarginPct = 30.0, vatPct = 15.0)
        val takeoff = CostCalculator.calculateProjectTakeoff(project, listOf(design), catalog)
        assertEquals(2, takeoff.totalUnits)
        assertEquals(2, takeoff.totalSlidingSets)
        assertEquals(2, takeoff.totalDoorLockSets)
        assertEquals(12, takeoff.totalHinges)
        assertTrue(takeoff.frameBars6m >= 3)
        assertTrue(takeoff.vatAmount > 0.0)
        assertEquals(takeoff.taxableAmount + takeoff.vatAmount, takeoff.grandTotal, 0.01)
    }

    @Test
    fun withGridPreservesExistingCellOpeningsAndNormalizesRatios() {
        val base = WindowDesign(columns = 2, rows = 1).withCellOpening(0, 0, OpeningType.TILT_TURN_LEFT)
        val expanded = base.withGrid(3, 2)
        assertEquals(3, expanded.columns)
        assertEquals(2, expanded.rows)
        assertEquals(6, expanded.cells.size)
        assertEquals(OpeningType.TILT_TURN_LEFT, expanded.cellAt(0, 0).opening)
        assertEquals(1.0f, expanded.normalizedColRatios().sum(), 0.001f)
        assertEquals(1.0f, expanded.normalizedRowRatios().sum(), 0.001f)
    }

    @Test
    fun projectTakeoffAppliesDiscountBeforeVat() {
        val project = Project(
            customerId = 1,
            name = "Discount Test",
            referenceCode = "FC-T-2",
            discountPct = 10.0,
            profitMarginPct = 28.0,
            vatPct = 15.0,
        )
        val d = WindowDesign(quantity = 3, hasRollerShutter = true, hasFlyScreen = true)
        val t = CostCalculator.calculateProjectTakeoff(project, listOf(d), catalog)
        assertEquals(t.subtotalBeforeDiscount * 0.10, t.discountAmount, 0.01)
        assertEquals(t.subtotalBeforeDiscount - t.discountAmount, t.taxableAmount, 0.01)
        assertEquals(t.taxableAmount * 0.15, t.vatAmount, 0.01)
    }
}
