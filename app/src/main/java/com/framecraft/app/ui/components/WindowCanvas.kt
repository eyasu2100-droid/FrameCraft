package com.framecraft.app.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import com.framecraft.app.model.MeasurementUnit
import com.framecraft.app.model.OpeningType
import com.framecraft.app.model.WindowDesign
import com.framecraft.app.model.WindowShape
import kotlin.math.min

private data class CellBounds(val row: Int, val col: Int, val rect: Rect)

/**
 * High-precision Compose Canvas CAD renderer for PVC/uPVC & Aluminum windows and doors.
 * Supports technical CAD dimensions, client preview mode, European swing dashed indicators,
 * woodgrain laminate strokes, arch/trapezoid outlines, accessories, and interactive sash hit-testing.
 */
@Composable
fun WindowCanvas(
    design: WindowDesign,
    modifier: Modifier = Modifier,
    unit: MeasurementUnit = MeasurementUnit.MM,
    showDimensions: Boolean = true,
    showBlueprintGrid: Boolean = false,
    technicalMode: Boolean = true,
    selectedCell: Pair<Int, Int>? = null,
    onCellTap: ((row: Int, col: Int) -> Unit)? = null,
) {
    var cachedCells by remember { mutableStateOf<List<CellBounds>>(emptyList()) }

    val tapModifier = if (onCellTap != null) {
        modifier.pointerInput(design, unit, showDimensions) {
            detectTapGestures { offset ->
                val hit = cachedCells.firstOrNull { it.rect.contains(offset) }
                if (hit != null) {
                    onCellTap(hit.row, hit.col)
                }
            }
        }
    } else {
        modifier
    }

    Canvas(modifier = tapModifier.fillMaxSize()) {
        if (showBlueprintGrid) {
            drawBlueprintGrid()
        }

        val padLeft = if (showDimensions) 54f else 10f
        val padRight = if (showDimensions) 28f else 10f
        val padTop = if (showDimensions) 34f else 10f
        val padBottom = if (showDimensions) (if (design.columns > 1) 66f else 48f) else 10f

        val availW = (size.width - padLeft - padRight).coerceAtLeast(24f)
        val availH = (size.height - padTop - padBottom).coerceAtLeast(24f)

        val realW = design.widthMm.coerceAtLeast(300).toFloat()
        val realH = design.heightMm.coerceAtLeast(300).toFloat()

        val scale = min(availW / realW, availH / realH)
        val drawW = realW * scale
        val drawH = realH * scale
        val originX = padLeft + (availW - drawW) / 2f
        val originY = padTop + (availH - drawH) / 2f

        val outerRect = Rect(originX, originY, originX + drawW, originY + drawH)
        val framePx = (design.profileSystem.frameWidthMm * scale).coerceIn(5f, drawW * 0.14f)
        val mullionPx = (design.profileSystem.mullionWidthMm * scale).coerceIn(4f, drawW * 0.12f)
        val sashPx = (design.profileSystem.sashWidthMm * scale).coerceIn(4f, drawW * 0.11f)

        val outerPath = buildShapePath(outerRect, design, inset = 0f)
        val innerPath = buildShapePath(outerRect, design, inset = framePx)

        // Subtle architectural elevation shadow
        val shadowPath = buildShapePath(
            outerRect.translate(3f, 5f),
            design,
            inset = 0f,
        )
        drawPath(shadowPath, color = Color(0x220F172A))

        // Optional external roller shutter housing at top (for rectangular windows)
        if (design.hasRollerShutter && design.shape == WindowShape.RECTANGULAR) {
            val boxH = (drawH * 0.11f).coerceIn(10f, 34f)
            val boxRect = Rect(originX - 2f, originY - boxH * 0.45f, originX + drawW + 2f, originY + boxH * 0.55f)
            drawRoundRect(
                color = Color(0xFFCBD5E1),
                topLeft = boxRect.topLeft,
                size = boxRect.size,
                cornerRadius = CornerRadius(3f, 3f),
            )
            drawRoundRect(
                color = Color(0xFF64748B),
                topLeft = boxRect.topLeft,
                size = boxRect.size,
                cornerRadius = CornerRadius(3f, 3f),
                style = Stroke(width = 1.4f),
            )
            var slatY = boxRect.top + 5f
            while (slatY < boxRect.bottom - 2f) {
                drawLine(
                    color = Color(0x55334155),
                    start = Offset(boxRect.left + 3f, slatY),
                    end = Offset(boxRect.right - 3f, slatY),
                    strokeWidth = 1f,
                )
                slatY += 5f
            }
        }

        // Fill outer frame profile
        val frameColor = Color(design.finish.hexColor)
        val frameBorderColor = Color(design.finish.borderHexColor)

        drawPath(outerPath, color = frameColor)
        if (design.finish.isWoodgrain) {
            clipPath(outerPath) {
                drawWoodgrainLines(outerRect, frameBorderColor)
            }
        }
        drawPath(outerPath, color = frameBorderColor, style = Stroke(width = 2.2f, join = StrokeJoin.Round))

        // Inner cavity + bays
        val newCells = mutableListOf<CellBounds>()
        val innerLeft = originX + framePx
        val innerTop = originY + framePx
        val innerW = (drawW - 2f * framePx).coerceAtLeast(10f)
        val innerH = (drawH - 2f * framePx).coerceAtLeast(10f)

        val colRatios = design.normalizedColRatios()
        val rowRatios = design.normalizedRowRatios()
        val cols = colRatios.size
        val rows = rowRatios.size

        // Clip everything inside the inner frame aperture so arch/trapezoid heads cut cleanly!
        clipPath(innerPath) {
            // Fill background cavity with frame color (so mullions show cleanly)
            drawRect(frameColor, topLeft = Offset(innerLeft, innerTop), size = Size(innerW, innerH))
            if (design.finish.isWoodgrain) {
                drawWoodgrainLines(Rect(innerLeft, innerTop, innerLeft + innerW, innerTop + innerH), frameBorderColor)
            }

            val totalMullionW = (cols - 1) * mullionPx
            val totalMullionH = (rows - 1) * mullionPx
            val baysTotalW = (innerW - totalMullionW).coerceAtLeast(10f)
            val baysTotalH = (innerH - totalMullionH).coerceAtLeast(10f)

            var curY = innerTop
            for (r in 0 until rows) {
                val bayH = baysTotalH * rowRatios[r]
                var curX = innerLeft
                for (c in 0 until cols) {
                    val bayW = baysTotalW * colRatios[c]
                    val bayRect = Rect(curX, curY, curX + bayW, curY + bayH)
                    newCells.add(CellBounds(r, c, bayRect))

                    val cell = design.cellAt(r, c)
                    val isSelected = selectedCell != null && selectedCell.first == r && selectedCell.second == c
                    drawBay(
                        bayRect = bayRect,
                        opening = cell.opening,
                        design = design,
                        frameColor = frameColor,
                        frameBorderColor = frameBorderColor,
                        sashPx = sashPx,
                        technicalMode = technicalMode,
                        isSelected = isSelected,
                    )

                    curX += bayW + mullionPx
                }
                curY += bayH + mullionPx
            }
        }

        // Crisp inner bevel stroke around frame aperture
        drawPath(innerPath, color = frameBorderColor, style = Stroke(width = 1.6f, join = StrokeJoin.Round))

        // Corner weld lines on PVC/rectangular frames (classic CAD detail)
        if (technicalMode && design.shape == WindowShape.RECTANGULAR) {
            val weldColor = frameBorderColor.copy(alpha = 0.7f)
            drawLine(weldColor, Offset(originX, originY), Offset(innerLeft, innerTop), 1.1f)
            drawLine(weldColor, Offset(originX + drawW, originY), Offset(innerLeft + innerW, innerTop), 1.1f)
            drawLine(weldColor, Offset(originX, originY + drawH), Offset(innerLeft, innerTop + innerH), 1.1f)
            drawLine(weldColor, Offset(originX + drawW, originY + drawH), Offset(innerLeft + innerW, innerTop + innerH), 1.1f)
        }

        // Highlight outline for currently selected cell on top of clip
        if (selectedCell != null) {
            val sel = newCells.firstOrNull { it.row == selectedCell.first && it.col == selectedCell.second }
            if (sel != null) {
                drawRect(
                    color = Color(0xFFD97706),
                    topLeft = sel.rect.topLeft,
                    size = sel.rect.size,
                    style = Stroke(width = 3.2f),
                )
            }
        }

        // Trickle vent bar along top rail
        if (design.hasTrickleVent && design.shape == WindowShape.RECTANGULAR) {
            val ventW = (drawW * 0.42f).coerceIn(28f, 110f)
            val ventH = (framePx * 0.42f).coerceIn(4f, 9f)
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(originX + (drawW - ventW) / 2f, originY + (framePx - ventH) / 2f),
                size = Size(ventW, ventH),
                cornerRadius = CornerRadius(2f, 2f),
            )
        }

        // Bottom window sill ledge
        if (design.hasSill) {
            val sillOverhang = (drawW * 0.035f).coerceIn(5f, 16f)
            val sillH = (framePx * 0.55f).coerceIn(6f, 14f)
            val sillRect = Rect(
                originX - sillOverhang,
                originY + drawH,
                originX + drawW + sillOverhang,
                originY + drawH + sillH,
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8)),
                    startY = sillRect.top,
                    endY = sillRect.bottom,
                ),
                topLeft = sillRect.topLeft,
                size = sillRect.size,
            )
            drawRect(
                color = Color(0xFF475569),
                topLeft = sillRect.topLeft,
                size = sillRect.size,
                style = Stroke(width = 1.4f),
            )
        }

        if (showDimensions) {
            drawArchitecturalDimensions(
                outerRect = outerRect,
                design = design,
                unit = unit,
                cells = newCells,
            )
        }

        cachedCells = newCells
    }
}

private fun DrawScope.drawBlueprintGrid() {
    val minorStep = 24f
    val majorStep = 96f
    val minorColor = Color(0x140F2D4A)
    val majorColor = Color(0x240F2D4A)

    var x = 0f
    var i = 0
    while (x <= size.width) {
        drawLine(if (i % 4 == 0) majorColor else minorColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += minorStep
        i++
    }
    var y = 0f
    var j = 0
    while (y <= size.height) {
        drawLine(if (j % 4 == 0) majorColor else minorColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += minorStep
        j++
    }
}

private fun DrawScope.drawWoodgrainLines(rect: Rect, grainColor: Color) {
    val lineColor = grainColor.copy(alpha = 0.28f)
    var y = rect.top + 6f
    while (y < rect.bottom) {
        drawLine(lineColor, Offset(rect.left, y), Offset(rect.right, y + 1.5f), strokeWidth = 1f)
        y += 9f
    }
}

private fun DrawScope.drawBay(
    bayRect: Rect,
    opening: OpeningType,
    design: WindowDesign,
    frameColor: Color,
    frameBorderColor: Color,
    sashPx: Float,
    technicalMode: Boolean,
    isSelected: Boolean,
) {
    val glassRect = if (opening.isOperable) {
        val sp = sashPx.coerceAtMost(min(bayRect.width, bayRect.height) * 0.22f)
        drawRect(frameColor, topLeft = bayRect.topLeft, size = bayRect.size)
        if (design.finish.isWoodgrain) {
            drawWoodgrainLines(bayRect, frameBorderColor)
        }
        drawRect(frameBorderColor, topLeft = bayRect.topLeft, size = bayRect.size, style = Stroke(width = 1.5f))
        Rect(bayRect.left + sp, bayRect.top + sp, bayRect.right - sp, bayRect.bottom - sp)
    } else {
        bayRect
    }

    // Glazing fill gradient
    val tint = Color(design.glazing.tintHex)
    val glassBrush = Brush.linearGradient(
        colors = listOf(
            tint.copy(alpha = 0.92f),
            Color.White.copy(alpha = 0.85f),
            tint.copy(alpha = 0.96f),
        ),
        start = glassRect.topLeft,
        end = glassRect.bottomRight,
    )
    drawRect(glassBrush, topLeft = glassRect.topLeft, size = glassRect.size)

    // Subtle glass sheen diagonal lines
    val sheenColor = if (design.glazing.isFrosted) Color(0x6694A3B8) else Color(0x88FFFFFF)
    val sheenStart = glassRect.left + glassRect.width * 0.14f
    val sheenEnd = glassRect.left + glassRect.width * 0.42f
    drawLine(
        sheenColor,
        Offset(sheenStart, glassRect.top + glassRect.height * 0.08f),
        Offset(sheenStart - glassRect.width * 0.08f, glassRect.top + glassRect.height * 0.28f),
        strokeWidth = if (design.glazing.isFrosted) 2f else 5f,
        cap = StrokeCap.Round,
    )
    drawLine(
        sheenColor.copy(alpha = 0.45f),
        Offset(sheenEnd, glassRect.top + glassRect.height * 0.08f),
        Offset(sheenEnd - glassRect.width * 0.16f, glassRect.top + glassRect.height * 0.42f),
        strokeWidth = if (design.glazing.isFrosted) 2f else 10f,
        cap = StrokeCap.Round,
    )

    // Optional fly screen subtle mesh
    if (design.hasFlyScreen && opening.isOperable && !opening.isDoor) {
        val meshStep = 8f
        val meshColor = Color(0x22334155)
        var mx = glassRect.left + meshStep
        while (mx < glassRect.right) {
            drawLine(meshColor, Offset(mx, glassRect.top), Offset(mx, glassRect.bottom), 0.7f)
            mx += meshStep
        }
        var my = glassRect.top + meshStep
        while (my < glassRect.bottom) {
            drawLine(meshColor, Offset(glassRect.left, my), Offset(glassRect.right, my), 0.7f)
            my += meshStep
        }
    }

    // Glazing bead border
    drawRect(frameBorderColor.copy(alpha = 0.85f), topLeft = glassRect.topLeft, size = glassRect.size, style = Stroke(1.3f))

    // Selected cell tint
    if (isSelected) {
        drawRect(Color(0x1FD97706), topLeft = bayRect.topLeft, size = bayRect.size)
    }

    // Opening direction CAD lines
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)
    val lineColor = if (technicalMode) Color(0xFF0F2D4A) else Color(0x660F2D4A)
    val tiltColor = Color(0xFFD97706)
    val strokeW = if (technicalMode) 2.2f else 1.5f

    val l = glassRect.left
    val r = glassRect.right
    val t = glassRect.top
    val b = glassRect.bottom
    val cx = (l + r) / 2f
    val cy = (t + b) / 2f

    when (opening) {
        OpeningType.FIXED -> Unit
        OpeningType.TURN_LEFT, OpeningType.DOOR_SINGLE_LEFT -> {
            // Hinged on right, handle on left (apex points left)
            drawLine(lineColor, Offset(r, t), Offset(l, cy), strokeW, pathEffect = dash)
            drawLine(lineColor, Offset(l, cy), Offset(r, b), strokeW, pathEffect = dash)
            drawHandle(bayRect, onLeft = true, isDoor = opening.isDoor)
        }
        OpeningType.TURN_RIGHT, OpeningType.DOOR_SINGLE_RIGHT -> {
            drawLine(lineColor, Offset(l, t), Offset(r, cy), strokeW, pathEffect = dash)
            drawLine(lineColor, Offset(r, cy), Offset(l, b), strokeW, pathEffect = dash)
            drawHandle(bayRect, onLeft = false, isDoor = opening.isDoor)
        }
        OpeningType.TILT_TURN_LEFT -> {
            drawLine(lineColor, Offset(r, t), Offset(l, cy), strokeW, pathEffect = dash)
            drawLine(lineColor, Offset(l, cy), Offset(r, b), strokeW, pathEffect = dash)
            drawLine(tiltColor, Offset(l, b), Offset(cx, t), strokeW, pathEffect = dash)
            drawLine(tiltColor, Offset(cx, t), Offset(r, b), strokeW, pathEffect = dash)
            drawHandle(bayRect, onLeft = true, isDoor = false)
        }
        OpeningType.TILT_TURN_RIGHT -> {
            drawLine(lineColor, Offset(l, t), Offset(r, cy), strokeW, pathEffect = dash)
            drawLine(lineColor, Offset(r, cy), Offset(l, b), strokeW, pathEffect = dash)
            drawLine(tiltColor, Offset(l, b), Offset(cx, t), strokeW, pathEffect = dash)
            drawLine(tiltColor, Offset(cx, t), Offset(r, b), strokeW, pathEffect = dash)
            drawHandle(bayRect, onLeft = false, isDoor = false)
        }
        OpeningType.TOP_HUNG -> {
            drawLine(tiltColor, Offset(l, t), Offset(cx, b), strokeW, pathEffect = dash)
            drawLine(tiltColor, Offset(cx, b), Offset(r, t), strokeW, pathEffect = dash)
            drawHandleBottom(bayRect)
        }
        OpeningType.SLIDE_LEFT -> {
            drawSlideArrow(cx, cy, glassRect.width * 0.44f, pointLeft = true, color = lineColor)
            drawHandle(bayRect, onLeft = false, isDoor = false)
        }
        OpeningType.SLIDE_RIGHT -> {
            drawSlideArrow(cx, cy, glassRect.width * 0.44f, pointLeft = false, color = lineColor)
            drawHandle(bayRect, onLeft = true, isDoor = false)
        }
        OpeningType.DOOR_FRENCH -> {
            // Center meeting stile
            drawLine(frameBorderColor, Offset(cx, bayRect.top), Offset(cx, bayRect.bottom), 3.4f)
            drawLine(frameColor, Offset(cx, bayRect.top + 2f), Offset(cx, bayRect.bottom - 2f), 2.0f)
            drawLine(lineColor, Offset(l, t), Offset(cx, cy), strokeW, pathEffect = dash)
            drawLine(lineColor, Offset(cx, cy), Offset(l, b), strokeW, pathEffect = dash)
            drawLine(lineColor, Offset(r, t), Offset(cx, cy), strokeW, pathEffect = dash)
            drawLine(lineColor, Offset(cx, cy), Offset(r, b), strokeW, pathEffect = dash)
            // Center dual handles
            drawRect(Color(0xFF1E293B), Offset(cx - 7f, cy - 8f), Size(3.5f, 16f))
            drawRect(Color(0xFF1E293B), Offset(cx + 3.5f, cy - 8f), Size(3.5f, 16f))
        }
    }

    // Center opening code badge in technical CAD mode when pane is large enough
    if (technicalMode && glassRect.width > 42f && glassRect.height > 34f) {
        val label = if (opening == OpeningType.FIXED) "FIX" else opening.shortCode
        val textPaint = Paint().apply {
            isAntiAlias = true
            color = if (isSelected) 0xFF92400E.toInt() else 0xAA0F2D4A.toInt()
            textSize = min(13f, glassRect.height * 0.16f).coerceAtLeast(9.5f)
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        drawContext.canvas.nativeCanvas.drawText(
            label,
            cx,
            glassRect.bottom - 8f,
            textPaint,
        )
    }
}

private fun DrawScope.drawHandle(bayRect: Rect, onLeft: Boolean, isDoor: Boolean) {
    val hx = if (onLeft) bayRect.left + 4f else bayRect.right - 8f
    val hy = bayRect.center.y - if (isDoor) 6f else 10f
    val hw = 4.2f
    val hh = if (isDoor) 20f else 18f
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(hx, hy),
        size = Size(hw, hh),
        cornerRadius = CornerRadius(2f, 2f),
    )
    if (isDoor) {
        // Horizontal lever
        val lx = if (onLeft) hx else hx - 8f
        drawRoundRect(
            color = Color(0xFF334155),
            topLeft = Offset(lx, hy + 4f),
            size = Size(12f, 3.8f),
            cornerRadius = CornerRadius(2f, 2f),
        )
    }
}

private fun DrawScope.drawHandleBottom(bayRect: Rect) {
    val hw = 16f
    val hh = 4f
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(bayRect.center.x - hw / 2f, bayRect.bottom - 8f),
        size = Size(hw, hh),
        cornerRadius = CornerRadius(2f, 2f),
    )
}

private fun DrawScope.drawSlideArrow(cx: Float, cy: Float, length: Float, pointLeft: Boolean, color: Color) {
    val half = length / 2f
    val x1 = if (pointLeft) cx + half else cx - half
    val x2 = if (pointLeft) cx - half else cx + half
    val dir = if (pointLeft) 1f else -1f
    drawLine(color, Offset(x1, cy), Offset(x2, cy), 3.0f, cap = StrokeCap.Round)
    drawLine(color, Offset(x2, cy), Offset(x2 + dir * 10f, cy - 8f), 3.0f, cap = StrokeCap.Round)
    drawLine(color, Offset(x2, cy), Offset(x2 + dir * 10f, cy + 8f), 3.0f, cap = StrokeCap.Round)
}

private fun DrawScope.drawArchitecturalDimensions(
    outerRect: Rect,
    design: WindowDesign,
    unit: MeasurementUnit,
    cells: List<CellBounds>,
) {
    val dimColor = Color(0xFF334155)
    val extColor = Color(0x8864748B)
    val paint = Paint().apply {
        isAntiAlias = true
        color = 0xFF0F2D4A.toInt()
        textSize = 21f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val smallPaint = Paint(paint).apply {
        color = 0xFF475569.toInt()
        textSize = 18f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }

    // Bottom overall width dimension line
    val sillOffset = if (design.hasSill) 14f else 0f
    val yMain = outerRect.bottom + sillOffset + (if (design.columns > 1) 42f else 26f)
    drawLine(extColor, Offset(outerRect.left, outerRect.bottom + sillOffset + 4f), Offset(outerRect.left, yMain + 6f), 1.2f)
    drawLine(extColor, Offset(outerRect.right, outerRect.bottom + sillOffset + 4f), Offset(outerRect.right, yMain + 6f), 1.2f)
    drawLine(dimColor, Offset(outerRect.left, yMain), Offset(outerRect.right, yMain), 1.8f)
    // End ticks
    drawLine(dimColor, Offset(outerRect.left - 4f, yMain + 4f), Offset(outerRect.left + 4f, yMain - 4f), 2.2f)
    drawLine(dimColor, Offset(outerRect.right - 4f, yMain + 4f), Offset(outerRect.right + 4f, yMain - 4f), 2.2f)
    drawContext.canvas.nativeCanvas.drawText(
        formatDimension(design.widthMm, unit),
        outerRect.center.x,
        yMain - 6f,
        paint,
    )

    // Individual column widths when multiple columns
    if (design.columns > 1 && cells.isNotEmpty()) {
        val ySub = outerRect.bottom + sillOffset + 20f
        val colRatios = design.normalizedColRatios()
        val firstRowCells = cells.filter { it.row == 0 }.sortedBy { it.col }
        firstRowCells.forEachIndexed { idx, cell ->
            val bayMm = (design.widthMm * colRatios[idx]).toInt()
            drawLine(dimColor.copy(alpha = 0.65f), Offset(cell.rect.left, ySub), Offset(cell.rect.right, ySub), 1.2f)
            drawLine(extColor, Offset(cell.rect.left, ySub - 4f), Offset(cell.rect.left, ySub + 4f), 1.1f)
            drawLine(extColor, Offset(cell.rect.right, ySub - 4f), Offset(cell.rect.right, ySub + 4f), 1.1f)
            drawContext.canvas.nativeCanvas.drawText(
                formatDimShort(bayMm, unit),
                cell.rect.center.x,
                ySub - 4f,
                smallPaint,
            )
        }
    }

    // Left vertical height dimension line
    val xLeft = outerRect.left - 24f
    val leftH = if (design.shape == WindowShape.TRAPEZOID) design.slopeLeftHeightMm else design.heightMm
    val leftTopY = if (design.shape == WindowShape.TRAPEZOID) {
        val ratio = (design.slopeLeftHeightMm.toFloat() / design.heightMm.coerceAtLeast(1)).coerceIn(0.25f, 1f)
        outerRect.bottom - outerRect.height * ratio
    } else {
        outerRect.top
    }
    drawLine(extColor, Offset(outerRect.left - 4f, leftTopY), Offset(xLeft - 6f, leftTopY), 1.2f)
    drawLine(extColor, Offset(outerRect.left - 4f, outerRect.bottom), Offset(xLeft - 6f, outerRect.bottom), 1.2f)
    drawLine(dimColor, Offset(xLeft, leftTopY), Offset(xLeft, outerRect.bottom), 1.8f)
    drawLine(dimColor, Offset(xLeft - 4f, leftTopY + 4f), Offset(xLeft + 4f, leftTopY - 4f), 2.2f)
    drawLine(dimColor, Offset(xLeft - 4f, outerRect.bottom + 4f), Offset(xLeft + 4f, outerRect.bottom - 4f), 2.2f)

    val nc = drawContext.canvas.nativeCanvas
    nc.save()
    nc.rotate(-90f, xLeft - 8f, (leftTopY + outerRect.bottom) / 2f)
    nc.drawText(
        formatDimension(leftH, unit),
        xLeft - 8f,
        (leftTopY + outerRect.bottom) / 2f,
        paint,
    )
    nc.restore()

    // For trapezoid, also label right total height
    if (design.shape == WindowShape.TRAPEZOID) {
        val xRight = outerRect.right + 16f
        nc.save()
        nc.rotate(90f, xRight, outerRect.center.y)
        nc.drawText(
            formatDimension(design.heightMm, unit),
            xRight,
            outerRect.center.y,
            smallPaint,
        )
        nc.restore()
    }
}

private fun buildShapePath(rect: Rect, design: WindowDesign, inset: Float): Path {
    val l = rect.left + inset
    val t = rect.top + inset
    val r = rect.right - inset
    val b = rect.bottom - inset
    val w = (r - l).coerceAtLeast(4f)
    val h = (b - t).coerceAtLeast(4f)

    return Path().apply {
        when (design.shape) {
            WindowShape.RECTANGULAR -> {
                addRect(Rect(l, t, r, b))
            }
            WindowShape.ROUND_ARCH -> {
                val archR = min(w / 2f, h * 0.6f)
                moveTo(l, b)
                lineTo(l, t + archR)
                arcTo(
                    rect = Rect(l, t, r, t + archR * 2f),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false,
                )
                lineTo(r, b)
                close()
            }
            WindowShape.SEGMENTAL_ARCH -> {
                val rise = min(h * 0.22f, w * 0.22f)
                moveTo(l, b)
                lineTo(l, t + rise)
                quadraticTo(l + w / 2f, t - rise * 0.65f, r, t + rise)
                lineTo(r, b)
                close()
            }
            WindowShape.TRAPEZOID -> {
                val ratio = (design.slopeLeftHeightMm.toFloat() / design.heightMm.coerceAtLeast(1)).coerceIn(0.3f, 1f)
                val leftTop = (b - h * ratio).coerceAtLeast(t)
                moveTo(l, b)
                lineTo(l, leftTop)
                lineTo(r, t)
                lineTo(r, b)
                close()
            }
        }
    }
}
