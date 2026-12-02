package uz.cyber.alu4bit.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.cyber.alu4bit.engine.FullAdderStageResult
import uz.cyber.alu4bit.engine.RippleCarryResult
import uz.cyber.alu4bit.ui.theme.AluColors

@Composable
fun RippleCascadeView(
    ripple: RippleCarryResult,
    isArithmeticActive: Boolean,
    isSubMode: Boolean,
    onStageClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Initial Cin pill
        CarryNodePill(
            label = "C0",
            isHigh = ripple.cInInitial.isHigh(),
            dimmed = !isArithmeticActive
        )

        ripple.stages.forEach { stage ->
            CarryArrow(isHigh = stage.cIn.isHigh(), dimmed = !isArithmeticActive)
            FullAdderStageCard(
                stage = stage,
                isArithmeticActive = isArithmeticActive,
                isSubMode = isSubMode,
                onClick = { onStageClick(stage.stageIndex) }
            )
        }

        CarryArrow(isHigh = ripple.cOut.isHigh(), dimmed = !isArithmeticActive)
        CarryNodePill(
            label = "C4",
            isHigh = ripple.cOut.isHigh(),
            dimmed = !isArithmeticActive
        )
    }
}

@Composable
private fun CarryNodePill(label: String, isHigh: Boolean, dimmed: Boolean) {
    val active = isHigh && !dimmed
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) AluColors.AmberCarry.copy(alpha = 0.22f) else AluColors.Surface)
            .border(
                1.dp,
                if (active) AluColors.AmberCarry else AluColors.SurfaceBorder,
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$label=${if (isHigh) 1 else 0}",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) AluColors.AmberCarry else AluColors.TextSecondary
        )
    }
}

@Composable
private fun CarryArrow(isHigh: Boolean, dimmed: Boolean) {
    val color by animateColorAsState(
        when {
            dimmed -> AluColors.LowSignal.copy(alpha = 0.5f)
            isHigh -> AluColors.AmberCarry
            else -> AluColors.LowSignal
        },
        label = "carryArrow"
    )
    Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = color
    )
}

@Composable
private fun FullAdderStageCard(
    stage: FullAdderStageResult,
    isArithmeticActive: Boolean,
    isSubMode: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        !isArithmeticActive -> AluColors.SurfaceBorder
        stage.cOut.isHigh() -> AluColors.AmberCarry
        stage.sum.isHigh() -> AluColors.CyanSignal
        else -> AluColors.SurfaceBorder
    }
    val roleTag = when (stage.stageIndex) {
        0 -> "LSB"
        3 -> "MSB"
        else -> "bit ${stage.stageIndex}"
    }

    Column(
        modifier = Modifier
            .width(114.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AluColors.SurfaceElevated)
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "FA ${stage.stageIndex} ($roleTag)",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (isArithmeticActive) AluColors.TextPrimary else AluColors.TextSecondary
        )

        Spacer(modifier = Modifier.height(6.dp))

        val bLabel = if (isSubMode) {
            "B'=${stage.bEffective.toChar()} (~${stage.bOriginal.toChar()})"
        } else {
            "B=${stage.bEffective.toChar()}"
        }

        Text(
            text = "A=${stage.a.toChar()}  $bLabel",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = AluColors.TextSecondary
        )
        Text(
            text = "Cin=${stage.cIn.toChar()}",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = if (stage.cIn.isHigh() && isArithmeticActive) AluColors.AmberCarry else AluColors.TextSecondary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MiniSignalBadge(
                text = "S${stage.stageIndex}=${stage.sum.toChar()}",
                high = stage.sum.isHigh() && isArithmeticActive,
                highColor = AluColors.CyanSignal
            )
            MiniSignalBadge(
                text = "C${stage.stageIndex + 1}=${stage.cOut.toChar()}",
                high = stage.cOut.isHigh() && isArithmeticActive,
                highColor = AluColors.AmberCarry
            )
        }
    }
}

@Composable
private fun MiniSignalBadge(
    text: String,
    high: Boolean,
    highColor: androidx.compose.ui.graphics.Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (high) highColor.copy(alpha = 0.2f) else AluColors.Surface)
            .padding(horizontal = 5.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = if (high) highColor else AluColors.TextSecondary
        )
    }
}
