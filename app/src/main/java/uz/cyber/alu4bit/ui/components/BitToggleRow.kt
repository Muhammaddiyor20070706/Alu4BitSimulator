package uz.cyber.alu4bit.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.cyber.alu4bit.engine.Bit
import uz.cyber.alu4bit.engine.Word4
import uz.cyber.alu4bit.ui.theme.AluColors


@Composable
fun BitRegisterRow(
    label: String,
    word: Word4,
    unsignedLabel: String,
    signedLabel: String,
    onToggleBit: (Int) -> Unit,
    onStep: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AluColors.SurfaceElevated)
            .border(1.dp, AluColors.SurfaceBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = AluColors.CyanSignal
            )
            Text(
                text = "$unsignedLabel: ${word.toUnsignedInt()} (0x${word.toHexChar()})  •  $signedLabel: ${word.toSignedInt()}",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = AluColors.TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StepperButton(text = "−", onClick = { onStep(-1) })

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (bitIdx in 3 downTo 0) {
                    BitSwitchTile(
                        bitName = "b$bitIdx",
                        bit = word[bitIdx],
                        onClick = { onToggleBit(bitIdx) }
                    )
                }
            }

            StepperButton(text = "+", onClick = { onStep(1) })
        }
    }
}

@Composable
private fun BitSwitchTile(
    bitName: String,
    bit: Bit,
    onClick: () -> Unit
) {
    val active = bit.isHigh()
    val bg by animateColorAsState(
        if (active) AluColors.CyanSignal.copy(alpha = 0.2f) else AluColors.Surface,
        label = "bitBg"
    )
    val border by animateColorAsState(
        if (active) AluColors.CyanSignal else AluColors.SurfaceBorder,
        label = "bitBorder"
    )
    Column(
        modifier = Modifier
            .width(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = bitName,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = AluColors.TextSecondary
        )
        Text(
            text = bit.toChar().toString(),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = if (active) AluColors.CyanSignal else AluColors.TextPrimary
        )
    }
}

@Composable
private fun StepperButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(AluColors.Surface)
            .border(1.dp, AluColors.SurfaceBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = AluColors.TextPrimary
        )
    }
}
