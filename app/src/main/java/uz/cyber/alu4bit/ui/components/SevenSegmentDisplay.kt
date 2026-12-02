package uz.cyber.alu4bit.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.cyber.alu4bit.engine.Bit
import uz.cyber.alu4bit.engine.SevenSegmentOutput
import uz.cyber.alu4bit.ui.theme.AluColors

@Composable
fun SevenSegmentDisplay(
    segments: SevenSegmentOutput,
    hexChar: Char,
    modifier: Modifier = Modifier
) {
    val segAColor by animateColorAsState(if (segments.a.isHigh()) AluColors.LedRed else AluColors.LedRedDim, label = "segA")
    val segBColor by animateColorAsState(if (segments.b.isHigh()) AluColors.LedRed else AluColors.LedRedDim, label = "segB")
    val segCColor by animateColorAsState(if (segments.c.isHigh()) AluColors.LedRed else AluColors.LedRedDim, label = "segC")
    val segDColor by animateColorAsState(if (segments.d.isHigh()) AluColors.LedRed else AluColors.LedRedDim, label = "segD")
    val segEColor by animateColorAsState(if (segments.e.isHigh()) AluColors.LedRed else AluColors.LedRedDim, label = "segE")
    val segFColor by animateColorAsState(if (segments.f.isHigh()) AluColors.LedRed else AluColors.LedRedDim, label = "segF")
    val segGColor by animateColorAsState(if (segments.g.isHigh()) AluColors.LedRed else AluColors.LedRedDim, label = "segG")

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF060911))
            .border(1.dp, AluColors.SurfaceBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .width(86.dp)
                .height(132.dp)
        ) {
            val w = size.width
            val h = size.height
            val t = w * 0.16f // segment thickness
            val pad = t * 0.65f
            val midY = h / 2f

            // Horizontal segments: a (top), g (middle), d (bottom)
            drawHorizontalSegment(pad, w - pad, t * 0.55f, t, segAColor, segments.a.isHigh())
            drawHorizontalSegment(pad, w - pad, midY, t, segGColor, segments.g.isHigh())
            drawHorizontalSegment(pad, w - pad, h - t * 0.55f, t, segDColor, segments.d.isHigh())

            // Vertical segments: f (top-left), b (top-right), e (bottom-left), c (bottom-right)
            drawVerticalSegment(t * 0.55f, pad, midY - pad * 0.35f, t, segFColor, segments.f.isHigh())
            drawVerticalSegment(w - t * 0.55f, pad, midY - pad * 0.35f, t, segBColor, segments.b.isHigh())
            drawVerticalSegment(t * 0.55f, midY + pad * 0.35f, h - pad, t, segEColor, segments.e.isHigh())
            drawVerticalSegment(w - t * 0.55f, midY + pad * 0.35f, h - pad, t, segCColor, segments.c.isHigh())
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "HEX: $hexChar",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = AluColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)
        ) {
            listOf(
                'a' to segments.a,
                'b' to segments.b,
                'c' to segments.c,
                'd' to segments.d,
                'e' to segments.e,
                'f' to segments.f,
                'g' to segments.g
            ).forEach { (label, bit) ->
                SegmentMiniPill(label = label, bit = bit)
            }
        }
    }
}

@Composable
private fun SegmentMiniPill(label: Char, bit: Bit) {
    val active = bit.isHigh()
    Box(
        modifier = Modifier
            .size(width = 20.dp, height = 24.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(if (active) AluColors.LedRed.copy(alpha = 0.22f) else AluColors.Surface)
            .border(
                1.dp,
                if (active) AluColors.LedRed else AluColors.SurfaceBorder,
                RoundedCornerShape(5.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$label",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) AluColors.LedRed else AluColors.TextSecondary
        )
    }
}

private fun DrawScope.drawHorizontalSegment(
    leftX: Float,
    rightX: Float,
    centerY: Float,
    thickness: Float,
    color: Color,
    glow: Boolean
) {
    val halfT = thickness / 2f
    val tip = halfT * 0.9f
    val path = Path().apply {
        moveTo(leftX, centerY)
        lineTo(leftX + tip, centerY - halfT)
        lineTo(rightX - tip, centerY - halfT)
        lineTo(rightX, centerY)
        lineTo(rightX - tip, centerY + halfT)
        lineTo(leftX + tip, centerY + halfT)
        close()
    }
    if (glow) {
        drawLine(
            color = color.copy(alpha = 0.25f),
            start = Offset(leftX + tip, centerY),
            end = Offset(rightX - tip, centerY),
            strokeWidth = thickness * 1.9f
        )
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawVerticalSegment(
    centerX: Float,
    topY: Float,
    bottomY: Float,
    thickness: Float,
    color: Color,
    glow: Boolean
) {
    val halfT = thickness / 2f
    val tip = halfT * 0.9f
    val path = Path().apply {
        moveTo(centerX, topY)
        lineTo(centerX + halfT, topY + tip)
        lineTo(centerX + halfT, bottomY - tip)
        lineTo(centerX, bottomY)
        lineTo(centerX - halfT, bottomY - tip)
        lineTo(centerX - halfT, topY + tip)
        close()
    }
    if (glow) {
        drawLine(
            color = color.copy(alpha = 0.25f),
            start = Offset(centerX, topY + tip),
            end = Offset(centerX, bottomY - tip),
            strokeWidth = thickness * 1.9f
        )
    }
    drawPath(path = path, color = color)
}
