package uz.cyber.alu4bit.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.cyber.alu4bit.engine.AluResult
import uz.cyber.alu4bit.engine.Bit
import uz.cyber.alu4bit.engine.FullAdderStageResult
import uz.cyber.alu4bit.engine.HalfAdderResult
import uz.cyber.alu4bit.ui.theme.AluColors

private fun wireColor(bit: Bit, isCarry: Boolean = false): Color = when {
    bit == Bit.ZERO -> AluColors.LowSignal
    isCarry -> AluColors.AmberCarry
    else -> AluColors.CyanSignal
}

@Composable
fun HalfAdderSchematicCanvas(
    ha: HalfAdderResult,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF070C17))
            .border(1.dp, AluColors.SurfaceBorder, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        val w = size.width
        val h = size.height

        val inX = w * 0.10f
        val branchX = w * 0.28f
        val gateX = w * 0.48f
        val gateW = w * 0.16f
        val gateH = h * 0.26f
        val outX = w * 0.88f

        val aY = h * 0.28f
        val bY = h * 0.72f
        val xorY = h * 0.30f
        val andY = h * 0.70f

        val aCol = wireColor(ha.a)
        val bCol = wireColor(ha.b)
        val sCol = wireColor(ha.sum)
        val cCol = wireColor(ha.carry, isCarry = true)

        // Input wires & split nodes
        drawWire(Offset(inX, aY), Offset(gateX, xorY - gateH * 0.24f), aCol)
        drawWireOrthogonal(Offset(branchX, aY), Offset(gateX, andY - gateH * 0.24f), aCol)
        drawCircle(aCol, radius = 4.dp.toPx(), center = Offset(branchX, aY))

        drawWireOrthogonal(Offset(inX, bY), Offset(gateX, andY + gateH * 0.24f), bCol)
        drawWireOrthogonal(Offset(branchX + 16.dp.toPx(), bY), Offset(gateX, xorY + gateH * 0.24f), bCol)
        drawCircle(bCol, radius = 4.dp.toPx(), center = Offset(branchX + 16.dp.toPx(), bY))

        // Gates
        drawXorGate(Offset(gateX, xorY), gateW, gateH, textMeasurer)
        drawAndGate(Offset(gateX, andY), gateW, gateH, textMeasurer)

        // Output wires
        drawWire(Offset(gateX + gateW, xorY), Offset(outX, xorY), sCol)
        drawWire(Offset(gateX + gateW, andY), Offset(outX, andY), cCol)

        // Labels
        drawSignalTag(textMeasurer, "A=${ha.a.toChar()}", Offset(4.dp.toPx(), aY - 10.dp.toPx()), aCol)
        drawSignalTag(textMeasurer, "B=${ha.b.toChar()}", Offset(4.dp.toPx(), bY - 10.dp.toPx()), bCol)
        drawSignalTag(textMeasurer, "S=${ha.sum.toChar()}", Offset(outX - 28.dp.toPx(), xorY - 22.dp.toPx()), sCol)
        drawSignalTag(textMeasurer, "C=${ha.carry.toChar()}", Offset(outX - 28.dp.toPx(), andY - 22.dp.toPx()), cCol)
    }
}

/**
 * Draws a complete Full Adder gate schematic (2 XOR + 2 AND + 1 OR) for any stage FA0..FA3.
 */
@Composable
fun FullAdderSchematicCanvas(
    stage: FullAdderStageResult,
    isSubMode: Boolean,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(290.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF070C17))
            .border(1.dp, AluColors.SurfaceBorder, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        val w = size.width
        val h = size.height

        val inX = w * 0.08f
        val col1X = w * 0.25f
        val col2X = w * 0.50f
        val col3X = w * 0.72f
        val outX = w * 0.91f

        val gateW = w * 0.13f
        val gateH = h * 0.18f

        val aY = h * 0.16f
        val bY = h * 0.36f
        val cinY = h * 0.78f

        val xor1Y = h * 0.22f
        val and1Y = h * 0.52f
        val xor2Y = h * 0.26f
        val and2Y = h * 0.70f
        val orY = h * 0.62f

        val aCol = wireColor(stage.a)
        val bCol = wireColor(stage.bEffective)
        val cinCol = wireColor(stage.cIn, isCarry = true)
        val pCol = wireColor(stage.ha1Sum)
        val gCol = wireColor(stage.ha1Carry, isCarry = true)
        val c2Col = wireColor(stage.ha2Carry, isCarry = true)
        val sCol = wireColor(stage.sum)
        val coutCol = wireColor(stage.cOut, isCarry = true)

        // Input wires to XOR1 (A ⊕ B') and AND1 (A · B')
        drawWireOrthogonal(Offset(inX, aY), Offset(col1X, xor1Y - gateH * 0.24f), aCol)
        drawWireOrthogonal(Offset(inX + 26.dp.toPx(), aY), Offset(col1X, and1Y - gateH * 0.24f), aCol)
        drawCircle(aCol, radius = 3.5.dp.toPx(), center = Offset(inX + 26.dp.toPx(), aY))

        drawWireOrthogonal(Offset(inX, bY), Offset(col1X, xor1Y + gateH * 0.24f), bCol)
        drawWireOrthogonal(Offset(inX + 16.dp.toPx(), bY), Offset(col1X, and1Y + gateH * 0.24f), bCol)
        drawCircle(bCol, radius = 3.5.dp.toPx(), center = Offset(inX + 16.dp.toPx(), bY))

        // p = A ⊕ B' -> XOR2 top & AND2 top
        val pStart = Offset(col1X + gateW, xor1Y)
        drawWireOrthogonal(pStart, Offset(col2X, xor2Y - gateH * 0.24f), pCol)
        drawWireOrthogonal(Offset(pStart.x + 12.dp.toPx(), xor1Y), Offset(col2X, and2Y - gateH * 0.24f), pCol)
        drawCircle(pCol, radius = 3.5.dp.toPx(), center = Offset(pStart.x + 12.dp.toPx(), xor1Y))

        // Cin -> XOR2 bottom & AND2 bottom
        drawWireOrthogonal(Offset(inX, cinY), Offset(col2X, and2Y + gateH * 0.24f), cinCol)
        drawWireOrthogonal(Offset(col1X + gateW + 24.dp.toPx(), cinY), Offset(col2X, xor2Y + gateH * 0.24f), cinCol)
        drawCircle(cinCol, radius = 3.5.dp.toPx(), center = Offset(col1X + gateW + 24.dp.toPx(), cinY))

        // AND1 (g) & AND2 (c2) -> OR -> Cout
        drawWireOrthogonal(Offset(col1X + gateW, and1Y), Offset(col3X, orY - gateH * 0.24f), gCol)
        drawWireOrthogonal(Offset(col2X + gateW, and2Y), Offset(col3X, orY + gateH * 0.24f), c2Col)

        // Gates
        drawXorGate(Offset(col1X, xor1Y), gateW, gateH, textMeasurer)
        drawAndGate(Offset(col1X, and1Y), gateW, gateH, textMeasurer)
        drawXorGate(Offset(col2X, xor2Y), gateW, gateH, textMeasurer)
        drawAndGate(Offset(col2X, and2Y), gateW, gateH, textMeasurer)
        drawOrGate(Offset(col3X, orY), gateW, gateH, textMeasurer)

        // Outputs S_i and C_out
        drawWire(Offset(col2X + gateW, xor2Y), Offset(outX, xor2Y), sCol)
        drawWire(Offset(col3X + gateW, orY), Offset(outX, orY), coutCol)

        // Labels
        val bTag = if (isSubMode) "B'=${stage.bEffective.toChar()}" else "B=${stage.bEffective.toChar()}"
        drawSignalTag(textMeasurer, "A${stage.stageIndex}=${stage.a.toChar()}", Offset(2.dp.toPx(), aY - 12.dp.toPx()), aCol)
        drawSignalTag(textMeasurer, bTag, Offset(2.dp.toPx(), bY - 12.dp.toPx()), bCol)
        drawSignalTag(textMeasurer, "Cin=${stage.cIn.toChar()}", Offset(2.dp.toPx(), cinY - 12.dp.toPx()), cinCol)

        drawSignalTag(textMeasurer, "p=${stage.ha1Sum.toChar()}", Offset(col1X + gateW + 4.dp.toPx(), xor1Y - 18.dp.toPx()), pCol)
        drawSignalTag(textMeasurer, "S${stage.stageIndex}=${stage.sum.toChar()}", Offset(outX - 24.dp.toPx(), xor2Y - 20.dp.toPx()), sCol)
        drawSignalTag(textMeasurer, "C${stage.stageIndex + 1}=${stage.cOut.toChar()}", Offset(outX - 24.dp.toPx(), orY - 20.dp.toPx()), coutCol)
    }
}

/**
 * Draws the 4-bit Ripple-Carry Adder/Subtractor architecture with XOR B-inverters and flag logic.
 */
@Composable
fun Cascade4BitSchematicCanvas(
    aluResult: AluResult,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF070C17))
            .border(1.dp, AluColors.SurfaceBorder, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        val w = size.width
        val h = size.height
        val stages = aluResult.rippleTrace.stages
        val subBit = aluResult.opCode.op0
        val subCol = wireColor(subBit, isCarry = true)

        // Sub control bus across top
        val busY = h * 0.12f
        drawWire(Offset(w * 0.05f, busY), Offset(w * 0.90f, busY), subCol)
        drawSignalTag(textMeasurer, "SUB/C0=${subBit.toChar()}", Offset(w * 0.05f, busY - 18.dp.toPx()), subCol)

        val stageSpacing = w * 0.21f
        val startX = w * 0.13f
        val boxW = w * 0.15f
        val boxH = h * 0.34f
        val boxY = h * 0.42f

        // Right-to-left or Left-to-right FA0 -> FA3
        for (i in 0..3) {
            val st = stages[i]
            val cx = startX + i * stageSpacing
            val left = cx
            val right = cx + boxW
            val midX = cx + boxW / 2f

            // A_i & B_i inputs down from bus area
            val aCol = wireColor(st.a)
            val bCol = wireColor(st.bEffective)
            drawWire(Offset(midX - 14.dp.toPx(), boxY - 26.dp.toPx()), Offset(midX - 14.dp.toPx(), boxY), aCol)
            drawWire(Offset(midX + 14.dp.toPx(), boxY - 26.dp.toPx()), Offset(midX + 14.dp.toPx(), boxY), bCol)
            drawSignalTag(textMeasurer, "A$i=${st.a.toChar()}", Offset(midX - 24.dp.toPx(), boxY - 44.dp.toPx()), aCol)
            drawSignalTag(textMeasurer, "B'=${st.bEffective.toChar()}", Offset(midX + 4.dp.toPx(), boxY - 44.dp.toPx()), bCol)

            // Carry-in wire
            val cinCol = wireColor(st.cIn, isCarry = true)
            if (i == 0) {
                drawWireOrthogonal(Offset(w * 0.07f, busY), Offset(left, boxY + boxH / 2f), cinCol)
                drawCircle(cinCol, radius = 3.dp.toPx(), center = Offset(w * 0.07f, busY))
            }

            // Stage box
            drawRoundRect(
                color = AluColors.SurfaceElevated,
                topLeft = Offset(left, boxY),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
            drawRoundRect(
                color = if (st.cOut.isHigh()) AluColors.AmberCarry else AluColors.CyanSignal,
                topLeft = Offset(left, boxY),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawSignalTag(textMeasurer, "FA$i", Offset(midX - 10.dp.toPx(), boxY + 8.dp.toPx()), AluColors.TextPrimary)
            drawSignalTag(textMeasurer, "C${i + 1}=${st.cOut.toChar()}", Offset(midX - 14.dp.toPx(), boxY + boxH * 0.56f), wireColor(st.cOut, true))

            // Carry-out wire to next stage
            val coutCol = wireColor(st.cOut, isCarry = true)
            if (i < 3) {
                drawWire(Offset(right, boxY + boxH / 2f), Offset(startX + (i + 1) * stageSpacing, boxY + boxH / 2f), coutCol)
            } else {
                drawWire(Offset(right, boxY + boxH / 2f), Offset(w * 0.96f, boxY + boxH / 2f), coutCol)
                drawSignalTag(textMeasurer, "C4=${st.cOut.toChar()}", Offset(right + 4.dp.toPx(), boxY + boxH / 2f - 18.dp.toPx()), coutCol)
            }

            // Sum output wire down
            val sCol = wireColor(st.sum)
            drawWire(Offset(midX, boxY + boxH), Offset(midX, h * 0.88f), sCol)
            drawSignalTag(textMeasurer, "S$i=${st.sum.toChar()}", Offset(midX - 13.dp.toPx(), h * 0.89f), sCol)
        }
    }
}

private fun DrawScope.drawWire(start: Offset, end: Offset, color: Color) {
    drawLine(color = color, start = start, end = end, strokeWidth = 2.4.dp.toPx())
}

private fun DrawScope.drawWireOrthogonal(start: Offset, end: Offset, color: Color) {
    val midX = (start.x + end.x) / 2f
    val path = Path().apply {
        moveTo(start.x, start.y)
        lineTo(midX, start.y)
        lineTo(midX, end.y)
        lineTo(end.x, end.y)
    }
    drawPath(path = path, color = color, style = Stroke(width = 2.2.dp.toPx()))
}

private fun DrawScope.drawAndGate(
    topLeftCenterY: Offset,
    width: Float,
    height: Float,
    textMeasurer: TextMeasurer
) {
    val x = topLeftCenterY.x
    val y = topLeftCenterY.y - height / 2f
    val path = Path().apply {
        moveTo(x, y)
        lineTo(x + width * 0.5f, y)
        arcTo(
            rect = Rect(x + width * 0.05f, y, x + width, y + height),
            startAngleDegrees = -90f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false
        )
        lineTo(x, y + height)
        close()
    }
    drawPath(path, color = AluColors.SurfaceElevated)
    drawPath(path, color = AluColors.CyanSignal, style = Stroke(width = 1.8.dp.toPx()))
    drawSignalTag(textMeasurer, "AND", Offset(x + width * 0.18f, topLeftCenterY.y - 7.dp.toPx()), AluColors.TextPrimary)
}

private fun DrawScope.drawOrGate(
    topLeftCenterY: Offset,
    width: Float,
    height: Float,
    textMeasurer: TextMeasurer
) {
    val x = topLeftCenterY.x
    val y = topLeftCenterY.y - height / 2f
    val path = Path().apply {
        moveTo(x, y)
        quadraticTo(x + width * 0.65f, y, x + width, y + height / 2f)
        quadraticTo(x + width * 0.65f, y + height, x, y + height)
        quadraticTo(x + width * 0.25f, y + height / 2f, x, y)
        close()
    }
    drawPath(path, color = AluColors.SurfaceElevated)
    drawPath(path, color = AluColors.AmberCarry, style = Stroke(width = 1.8.dp.toPx()))
    drawSignalTag(textMeasurer, "OR", Offset(x + width * 0.30f, topLeftCenterY.y - 7.dp.toPx()), AluColors.TextPrimary)
}

private fun DrawScope.drawXorGate(
    topLeftCenterY: Offset,
    width: Float,
    height: Float,
    textMeasurer: TextMeasurer
) {
    val x = topLeftCenterY.x
    val y = topLeftCenterY.y - height / 2f
    val shift = width * 0.14f

    // Back extra curved arc for XOR
    val backArc = Path().apply {
        moveTo(x - shift * 0.4f, y)
        quadraticTo(x + shift * 1.1f, y + height / 2f, x - shift * 0.4f, y + height)
    }
    drawPath(backArc, color = AluColors.VioletGate, style = Stroke(width = 1.8.dp.toPx()))

    val body = Path().apply {
        moveTo(x + shift * 0.4f, y)
        quadraticTo(x + width * 0.68f, y, x + width, y + height / 2f)
        quadraticTo(x + width * 0.68f, y + height, x + shift * 0.4f, y + height)
        quadraticTo(x + width * 0.28f, y + height / 2f, x + shift * 0.4f, y)
        close()
    }
    drawPath(body, color = AluColors.SurfaceElevated)
    drawPath(body, color = AluColors.VioletGate, style = Stroke(width = 1.8.dp.toPx()))
    drawSignalTag(textMeasurer, "XOR", Offset(x + width * 0.28f, topLeftCenterY.y - 7.dp.toPx()), AluColors.TextPrimary)
}

private fun DrawScope.drawSignalTag(
    textMeasurer: TextMeasurer,
    text: String,
    topLeft: Offset,
    color: Color
) {
    drawText(
        textMeasurer = textMeasurer,
        text = text,
        topLeft = topLeft,
        style = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = color
        )
    )
}
