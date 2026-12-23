package com.framecraft.app.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.framecraft.app.calc.CostCalculator
import com.framecraft.app.model.CompanyProfile
import com.framecraft.app.model.Customer
import com.framecraft.app.model.OpeningType
import com.framecraft.app.model.PricingCatalog
import com.framecraft.app.model.Project
import com.framecraft.app.model.WindowDesign
import com.framecraft.app.model.WindowShape
import com.framecraft.app.ui.components.formatArea
import com.framecraft.app.ui.components.formatCurrency
import com.framecraft.app.ui.components.formatDimension
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

/**
 * Generates multi-page A4 client-ready Quotation or Contract PDF documents
 * with embedded vector architectural window/door drawings, pricing tables,
 * legal/warranty clauses, and signature/stamp boxes.
 */
object QuotePdfGenerator {

    private const val PAGE_WIDTH = 595   // A4 @ 72 dpi
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f
    private const val CONTENT_W = PAGE_WIDTH - 2 * MARGIN

    fun generate(
        context: Context,
        project: Project,
        customer: Customer?,
        designs: List<WindowDesign>,
        catalog: PricingCatalog,
        company: CompanyProfile,
    ): File {
        val doc = PdfDocument()
        val takeoff = CostCalculator.calculateProjectTakeoff(project, designs, catalog)
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())

        val navy = Color.rgb(15, 45, 74)
        val steel = Color.rgb(30, 96, 145)
        val amber = Color.rgb(217, 119, 6)
        val darkText = Color.rgb(17, 24, 39)
        val mutedText = Color.rgb(75, 85, 99)
        val borderColor = Color.rgb(203, 213, 225)
        val lightBg = Color.rgb(244, 247, 251)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = darkText }

        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        var page = doc.startPage(pageInfo)
        var canvas = page.canvas
        var y = MARGIN

        fun finishPageAndStartNext() {
            drawFooter(canvas, company, project, pageNum, textPaint, strokePaint, borderColor, mutedText)
            doc.finishPage(page)
            pageNum++
            pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
            page = doc.startPage(pageInfo)
            canvas = page.canvas
            y = MARGIN
            // Slim running header on continuation pages
            fillPaint.color = navy
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 28f, fillPaint)
            textPaint.apply {
                color = Color.WHITE
                textSize = 9f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText("${company.companyName}  •  ${project.documentType.label} ${project.referenceCode}", MARGIN, 18f, textPaint)
            y = 46f
        }

        // --- Page 1 Hero Banner ---
        fillPaint.color = navy
        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 74f), 8f, 8f, fillPaint)

        // Small architectural mark
        strokePaint.color = Color.WHITE
        strokePaint.strokeWidth = 2f
        canvas.drawRect(MARGIN + 14f, y + 18f, MARGIN + 50f, y + 54f, strokePaint)
        canvas.drawLine(MARGIN + 32f, y + 18f, MARGIN + 32f, y + 54f, strokePaint)
        canvas.drawLine(MARGIN + 32f, y + 36f, MARGIN + 50f, y + 36f, strokePaint)

        textPaint.apply {
            color = Color.WHITE
            textSize = 17f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(company.companyName, MARGIN + 62f, y + 33f, textPaint)

        textPaint.apply {
            color = Color.rgb(191, 219, 254)
            textSize = 9f
            typeface = Typeface.DEFAULT
        }
        canvas.drawText("${company.tagline}  •  ${company.phone}", MARGIN + 62f, y + 48f, textPaint)
        canvas.drawText("${company.email}  •  Tax ID: ${company.taxId}", MARGIN + 62f, y + 60f, textPaint)

        // Right document type pill
        fillPaint.color = amber
        val badgeW = 112f
        canvas.drawRoundRect(RectF(PAGE_WIDTH - MARGIN - badgeW - 14f, y + 18f, PAGE_WIDTH - MARGIN - 14f, y + 42f), 4f, 4f, fillPaint)
        textPaint.apply {
            color = Color.WHITE
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(project.documentType.label, PAGE_WIDTH - MARGIN - 14f - badgeW / 2f, y + 34f, textPaint)
        textPaint.apply {
            color = Color.WHITE
            textSize = 8.5f
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("Ref: ${project.referenceCode}", PAGE_WIDTH - MARGIN - 14f, y + 54f, textPaint)
        canvas.drawText("Date: $dateStr", PAGE_WIDTH - MARGIN - 14f, y + 65f, textPaint)
        textPaint.textAlign = Paint.Align.LEFT

        y += 88f

        // --- Customer & Project Box ---
        val colW = (CONTENT_W - 12f) / 2f
        fillPaint.color = lightBg
        strokePaint.color = borderColor
        strokePaint.strokeWidth = 0.8f

        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + colW, y + 66f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + colW, y + 66f), 6f, 6f, strokePaint)

        canvas.drawRoundRect(RectF(MARGIN + colW + 12f, y, PAGE_WIDTH - MARGIN, y + 66f), 6f, 6f, fillPaint)
        canvas.drawRoundRect(RectF(MARGIN + colW + 12f, y, PAGE_WIDTH - MARGIN, y + 66f), 6f, 6f, strokePaint)

        textPaint.apply { color = steel; textSize = 8f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        canvas.drawText("CLIENT DETAILS", MARGIN + 10f, y + 14f, textPaint)
        canvas.drawText("PROJECT DETAILS", MARGIN + colW + 22f, y + 14f, textPaint)

        textPaint.apply { color = darkText; textSize = 10f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        canvas.drawText(customer?.name ?: "Walk-in Client", MARGIN + 10f, y + 29f, textPaint)
        canvas.drawText(project.name, MARGIN + colW + 22f, y + 29f, textPaint)

        textPaint.apply { color = mutedText; textSize = 8.5f; typeface = Typeface.DEFAULT }
        canvas.drawText(customer?.address?.ifBlank { "—" } ?: "—", MARGIN + 10f, y + 42f, textPaint)
        canvas.drawText("${customer?.phone.orEmpty()}  ${customer?.email.orEmpty()}".trim().ifBlank { "—" }, MARGIN + 10f, y + 54f, textPaint)

        canvas.drawText(project.buildingInfo.ifBlank { "Standard site installation" }, MARGIN + colW + 22f, y + 42f, textPaint)
        canvas.drawText(
            "Total Units: ${takeoff.totalUnits}  •  Area: ${formatArea(takeoff.totalAreaSqm)}  •  Status: ${project.status.label}",
            MARGIN + colW + 22f,
            y + 54f,
            textPaint,
        )

        y += 80f

        // --- Section title: Window & Door Schedule ---
        textPaint.apply { color = navy; textSize = 11f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        canvas.drawText("WINDOW & DOOR SCHEDULE", MARGIN, y + 10f, textPaint)
        strokePaint.color = navy
        strokePaint.strokeWidth = 1.4f
        canvas.drawLine(MARGIN, y + 14f, PAGE_WIDTH - MARGIN, y + 14f, strokePaint)
        y += 24f

        // --- Each design row card with embedded vector blueprint ---
        designs.forEachIndexed { idx, design ->
            val cardH = 104f
            if (y + cardH > PAGE_HEIGHT - 70f) {
                finishPageAndStartNext()
            }

            val b = CostCalculator.calculateUnit(design, catalog, project.profitMarginPct)
            fillPaint.color = Color.WHITE
            strokePaint.color = borderColor
            strokePaint.strokeWidth = 0.8f
            val cardRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + cardH)
            canvas.drawRoundRect(cardRect, 6f, 6f, fillPaint)
            canvas.drawRoundRect(cardRect, 6f, 6f, strokePaint)

            // Left drawing slot
            val drawBox = RectF(MARGIN + 8f, y + 8f, MARGIN + 102f, y + cardH - 8f)
            fillPaint.color = lightBg
            canvas.drawRoundRect(drawBox, 4f, 4f, fillPaint)
            drawPdfWindow(canvas, design, drawBox)

            // Spec text column
            val sx = MARGIN + 114f
            textPaint.apply { color = navy; textSize = 10.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
            canvas.drawText("${idx + 1}. ${design.name}", sx, y + 20f, textPaint)

            textPaint.apply { color = mutedText; textSize = 8.2f; typeface = Typeface.DEFAULT }
            val dimText = "${formatDimension(design.widthMm, company.measurementUnit)} × ${formatDimension(design.heightMm, company.measurementUnit)}  (${design.shape.label})"
            canvas.drawText("Location: ${design.locationLabel}  •  Size: $dimText", sx, y + 34f, textPaint)
            canvas.drawText("Profile: ${design.profileSystem.label}  •  Finish: ${design.finish.label} (${design.finish.ralCode})", sx, y + 46f, textPaint)
            canvas.drawText("Glazing: ${design.glazing.label}  •  Area/unit: ${formatArea(b.totalAreaSqm)}", sx, y + 58f, textPaint)

            val addons = buildList {
                if (design.hasFlyScreen) add("Fly Screen")
                if (design.hasRollerShutter) add("Roller Shutter")
                if (design.hasSill) add("Sill")
                if (design.hasTrickleVent) add("Trickle Vent")
                add("${design.handleType.label} Handle")
            }.joinToString(", ")
            canvas.drawText("Hardware & Add-ons: $addons", sx, y + 70f, textPaint)

            val ops = design.cells.sortedWith(compareBy({ it.row }, { it.col }))
                .joinToString(" | ") { it.opening.label }
            canvas.drawText("Opening (${design.columns}×${design.rows}): $ops", sx, y + 82f, textPaint)

            // Right qty & price column
            val rx = PAGE_WIDTH - MARGIN - 12f
            textPaint.textAlign = Paint.Align.RIGHT
            textPaint.apply { color = mutedText; textSize = 8f; typeface = Typeface.DEFAULT }
            canvas.drawText("QTY", rx, y + 22f, textPaint)
            textPaint.apply { color = darkText; textSize = 11f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
            canvas.drawText("×${design.quantity}", rx, y + 36f, textPaint)

            if (project.showPricesInPdf) {
                textPaint.apply { color = mutedText; textSize = 7.8f; typeface = Typeface.DEFAULT }
                canvas.drawText("Unit: ${formatCurrency(b.unitSellingPrice, company.currencySymbol)}", rx, y + 58f, textPaint)
                textPaint.apply { color = navy; textSize = 11.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
                canvas.drawText(formatCurrency(b.totalSellingPrice, company.currencySymbol), rx, y + 74f, textPaint)
            }
            textPaint.textAlign = Paint.Align.LEFT

            y += cardH + 8f
        }

        // --- Financial Summary & Terms ---
        val summaryNeeded = if (project.showPricesInPdf) 235f else 155f
        if (y + summaryNeeded > PAGE_HEIGHT - 55f) {
            finishPageAndStartNext()
        }

        y += 8f
        if (project.showPricesInPdf) {
            val boxLeft = PAGE_WIDTH - MARGIN - 230f
            val boxRect = RectF(boxLeft, y, PAGE_WIDTH - MARGIN, y + 98f)
            fillPaint.color = lightBg
            strokePaint.color = navy
            strokePaint.strokeWidth = 1f
            canvas.drawRoundRect(boxRect, 6f, 6f, fillPaint)
            canvas.drawRoundRect(boxRect, 6f, 6f, strokePaint)

            var ty = y + 18f
            fun summaryRow(label: String, value: String, bold: Boolean = false, color: Int = darkText) {
                textPaint.color = if (bold) navy else mutedText
                textPaint.textSize = if (bold) 11f else 9f
                textPaint.typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
                textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(label, boxLeft + 12f, ty, textPaint)

                textPaint.color = color
                textPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText(value, PAGE_WIDTH - MARGIN - 12f, ty, textPaint)
                textPaint.textAlign = Paint.Align.LEFT
                ty += 16f
            }

            summaryRow("Subtotal (${takeoff.totalUnits} units)", formatCurrency(takeoff.subtotalBeforeDiscount, company.currencySymbol))
            if (takeoff.discountAmount > 0.01) {
                summaryRow("Discount (${String.format(Locale.US, "%.1f", project.discountPct)}%)", "-${formatCurrency(takeoff.discountAmount, company.currencySymbol)}")
            }
            summaryRow("VAT / Tax (${String.format(Locale.US, "%.1f", project.vatPct)}%)", formatCurrency(takeoff.vatAmount, company.currencySymbol))
            strokePaint.color = borderColor
            strokePaint.strokeWidth = 1f
            canvas.drawLine(boxLeft + 10f, ty - 9f, PAGE_WIDTH - MARGIN - 10f, ty - 9f, strokePaint)
            summaryRow("GRAND TOTAL (${company.currencyCode})", formatCurrency(takeoff.grandTotal, company.currencySymbol), bold = true, color = navy)

            // Left compact technical summary box
            val techRect = RectF(MARGIN, y, boxLeft - 14f, y + 98f)
            fillPaint.color = Color.WHITE
            strokePaint.color = borderColor
            canvas.drawRoundRect(techRect, 6f, 6f, fillPaint)
            canvas.drawRoundRect(techRect, 6f, 6f, strokePaint)

            textPaint.apply { color = navy; textSize = 9f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
            canvas.drawText("SPECIFICATION SUMMARY", MARGIN + 10f, y + 17f, textPaint)
            textPaint.apply { color = mutedText; textSize = 8.4f; typeface = Typeface.DEFAULT }
            canvas.drawText("Total Opening Area: ${formatArea(takeoff.totalAreaSqm)}", MARGIN + 10f, y + 34f, textPaint)
            canvas.drawText("Total Est. Weight: ${String.format(Locale.US, "%.1f kg", takeoff.totalWeightKg)}", MARGIN + 10f, y + 48f, textPaint)
            canvas.drawText("Profile Bars (6m stock): ${takeoff.frameBars6m + takeoff.sashBars6m + takeoff.mullionBars6m}", MARGIN + 10f, y + 62f, textPaint)
            canvas.drawText("Fly Screens: ${takeoff.totalFlyScreens}  •  Shutters: ${takeoff.totalShutters}", MARGIN + 10f, y + 76f, textPaint)

            y += 114f
        }

        // --- Terms & Conditions ---
        textPaint.apply { color = navy; textSize = 9.5f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        canvas.drawText("TERMS, WARRANTY & INSTALLATION CONDITIONS", MARGIN, y + 8f, textPaint)
        strokePaint.color = borderColor
        strokePaint.strokeWidth = 0.8f
        canvas.drawLine(MARGIN, y + 12f, PAGE_WIDTH - MARGIN, y + 12f, strokePaint)
        y += 22f

        val terms = listOf(
            "Warranty" to company.warrantyTerms,
            "Payment" to company.paymentTerms,
            "Delivery" to company.deliveryTerms,
            "Installation" to company.installationTerms,
            "Notes" to company.legalNotes,
        )
        textPaint.textSize = 7.7f
        for ((title, body) in terms) {
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textPaint.color = darkText
            canvas.drawText("$title: ", MARGIN, y, textPaint)
            val labelW = textPaint.measureText("$title: ")
            textPaint.typeface = Typeface.DEFAULT
            textPaint.color = mutedText
            val line = body.take(120)
            canvas.drawText(line, MARGIN + labelW, y, textPaint)
            y += 12f
        }

        // --- Signature & Company Stamp Blocks ---
        y += 18f
        val sigW = (CONTENT_W - 24f) / 2f
        strokePaint.color = borderColor
        strokePaint.strokeWidth = 0.9f
        canvas.drawRoundRect(RectF(MARGIN, y, MARGIN + sigW, y + 54f), 6f, 6f, strokePaint)
        canvas.drawRoundRect(RectF(MARGIN + sigW + 24f, y, PAGE_WIDTH - MARGIN, y + 54f), 6f, 6f, strokePaint)

        textPaint.apply { color = mutedText; textSize = 7.8f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        canvas.drawText("CLIENT ACCEPTANCE SIGNATURE", MARGIN + 10f, y + 14f, textPaint)
        canvas.drawText("AUTHORIZED SIGNATURE & COMPANY STAMP", MARGIN + sigW + 34f, y + 14f, textPaint)

        strokePaint.color = Color.rgb(148, 163, 184)
        canvas.drawLine(MARGIN + 12f, y + 40f, MARGIN + sigW - 12f, y + 40f, strokePaint)
        canvas.drawLine(MARGIN + sigW + 36f, y + 40f, PAGE_WIDTH - MARGIN - 12f, y + 40f, strokePaint)

        drawFooter(canvas, company, project, pageNum, textPaint, strokePaint, borderColor, mutedText)
        doc.finishPage(page)

        val dir = File(context.cacheDir, "quotes").apply { mkdirs() }
        val safeRef = project.referenceCode.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(dir, "${project.documentType.prefix}_${safeRef}.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
        return file
    }

    private fun drawFooter(
        canvas: Canvas,
        company: CompanyProfile,
        project: Project,
        pageNum: Int,
        textPaint: Paint,
        strokePaint: Paint,
        borderColor: Int,
        mutedText: Int,
    ) {
        strokePaint.color = borderColor
        strokePaint.strokeWidth = 0.6f
        canvas.drawLine(MARGIN, PAGE_HEIGHT - 30f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 30f, strokePaint)
        textPaint.apply {
            color = mutedText
            textSize = 7.5f
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText("${company.companyName}  •  ${company.address}", MARGIN, PAGE_HEIGHT - 17f, textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("${project.referenceCode}  •  Page $pageNum", PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 17f, textPaint)
        textPaint.textAlign = Paint.Align.LEFT
    }

    private fun drawPdfWindow(canvas: Canvas, design: WindowDesign, box: RectF) {
        val pad = 8f
        val aw = box.width() - pad * 2
        val ah = box.height() - pad * 2
        val scale = min(aw / design.widthMm.coerceAtLeast(300), ah / design.heightMm.coerceAtLeast(300))
        val w = design.widthMm * scale
        val h = design.heightMm * scale
        val left = box.centerX() - w / 2f
        val top = box.centerY() - h / 2f
        val rect = RectF(left, top, left + w, top + h)

        val framePx = (design.profileSystem.frameWidthMm * scale).coerceIn(2.5f, 7f)
        val sashPx = (design.profileSystem.sashWidthMm * scale).coerceIn(2f, 5f)
        val mullionPx = (design.profileSystem.mullionWidthMm * scale).coerceIn(2f, 5f)

        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        val frameColor = design.finish.hexColor.toInt()
        val borderColor = design.finish.borderHexColor.toInt()

        val outerPath = Path().apply {
            when (design.shape) {
                WindowShape.RECTANGULAR -> addRect(rect, Path.Direction.CW)
                WindowShape.ROUND_ARCH -> {
                    val r = min(w / 2f, h * 0.6f)
                    moveTo(rect.left, rect.bottom)
                    lineTo(rect.left, rect.top + r)
                    arcTo(RectF(rect.left, rect.top, rect.right, rect.top + r * 2f), 180f, 180f, false)
                    lineTo(rect.right, rect.bottom)
                    close()
                }
                WindowShape.SEGMENTAL_ARCH -> {
                    val rise = min(h * 0.22f, w * 0.22f)
                    moveTo(rect.left, rect.bottom)
                    lineTo(rect.left, rect.top + rise)
                    quadTo(rect.centerX(), rect.top - rise * 0.6f, rect.right, rect.top + rise)
                    lineTo(rect.right, rect.bottom)
                    close()
                }
                WindowShape.TRAPEZOID -> {
                    val ratio = (design.slopeLeftHeightMm.toFloat() / design.heightMm.coerceAtLeast(1)).coerceIn(0.3f, 1f)
                    val lt = (rect.bottom - h * ratio).coerceAtLeast(rect.top)
                    moveTo(rect.left, rect.bottom)
                    lineTo(rect.left, lt)
                    lineTo(rect.right, rect.top)
                    lineTo(rect.right, rect.bottom)
                    close()
                }
            }
        }

        fill.color = frameColor
        canvas.drawPath(outerPath, fill)
        stroke.color = borderColor
        stroke.strokeWidth = 1.2f
        canvas.drawPath(outerPath, stroke)

        val colRatios = design.normalizedColRatios()
        val rowRatios = design.normalizedRowRatios()
        val innerL = rect.left + framePx
        val innerT = rect.top + framePx
        val innerW = (rect.width() - 2 * framePx).coerceAtLeast(6f)
        val innerH = (rect.height() - 2 * framePx).coerceAtLeast(6f)
        val baysW = (innerW - (colRatios.size - 1) * mullionPx).coerceAtLeast(6f)
        val baysH = (innerH - (rowRatios.size - 1) * mullionPx).coerceAtLeast(6f)

        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.rgb(15, 45, 74)
            strokeWidth = 0.8f
            pathEffect = DashPathEffect(floatArrayOf(3f, 2f), 0f)
        }
        val tiltPaint = Paint(dashPaint).apply { color = Color.rgb(217, 119, 6) }

        canvas.save()
        canvas.clipPath(outerPath)
        var cy = innerT
        rowRatios.forEachIndexed { r, rr ->
            val bh = baysH * rr
            var cx = innerL
            colRatios.forEachIndexed { c, cr ->
                val bw = baysW * cr
                val cell = design.cellAt(r, c)
                val gL = if (cell.opening.isOperable) cx + sashPx else cx
                val gT = if (cell.opening.isOperable) cy + sashPx else cy
                val gR = if (cell.opening.isOperable) cx + bw - sashPx else cx + bw
                val gB = if (cell.opening.isOperable) cy + bh - sashPx else cy + bh

                fill.color = design.glazing.tintHex.toInt()
                canvas.drawRect(gL, gT, gR, gB, fill)
                stroke.color = borderColor
                stroke.strokeWidth = 0.7f
                canvas.drawRect(gL, gT, gR, gB, stroke)

                val mx = (gL + gR) / 2f
                val my = (gT + gB) / 2f
                when (cell.opening) {
                    OpeningType.TURN_LEFT, OpeningType.DOOR_SINGLE_LEFT -> {
                        canvas.drawLine(gR, gT, gL, my, dashPaint)
                        canvas.drawLine(gL, my, gR, gB, dashPaint)
                    }
                    OpeningType.TURN_RIGHT, OpeningType.DOOR_SINGLE_RIGHT -> {
                        canvas.drawLine(gL, gT, gR, my, dashPaint)
                        canvas.drawLine(gR, my, gL, gB, dashPaint)
                    }
                    OpeningType.TILT_TURN_LEFT -> {
                        canvas.drawLine(gR, gT, gL, my, dashPaint)
                        canvas.drawLine(gL, my, gR, gB, dashPaint)
                        canvas.drawLine(gL, gB, mx, gT, tiltPaint)
                        canvas.drawLine(mx, gT, gR, gB, tiltPaint)
                    }
                    OpeningType.TILT_TURN_RIGHT -> {
                        canvas.drawLine(gL, gT, gR, my, dashPaint)
                        canvas.drawLine(gR, my, gL, gB, dashPaint)
                        canvas.drawLine(gL, gB, mx, gT, tiltPaint)
                        canvas.drawLine(mx, gT, gR, gB, tiltPaint)
                    }
                    OpeningType.TOP_HUNG -> {
                        canvas.drawLine(gL, gT, mx, gB, tiltPaint)
                        canvas.drawLine(mx, gB, gR, gT, tiltPaint)
                    }
                    OpeningType.SLIDE_LEFT -> canvas.drawLine(gR - 4f, my, gL + 4f, my, dashPaint)
                    OpeningType.SLIDE_RIGHT -> canvas.drawLine(gL + 4f, my, gR - 4f, my, dashPaint)
                    OpeningType.DOOR_FRENCH -> {
                        canvas.drawLine(mx, cy, mx, cy + bh, stroke)
                        canvas.drawLine(gL, gT, mx, my, dashPaint)
                        canvas.drawLine(mx, my, gL, gB, dashPaint)
                        canvas.drawLine(gR, gT, mx, my, dashPaint)
                        canvas.drawLine(mx, my, gR, gB, dashPaint)
                    }
                    OpeningType.FIXED -> Unit
                }

                cx += bw + mullionPx
            }
            cy += bh + mullionPx
        }
        canvas.restore()
    }
}
