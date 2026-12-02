package uz.cyber.alu4bit.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.cyber.alu4bit.engine.AdderCircuit
import uz.cyber.alu4bit.engine.AluResult
import uz.cyber.alu4bit.ui.components.Cascade4BitSchematicCanvas
import uz.cyber.alu4bit.ui.components.FullAdderSchematicCanvas
import uz.cyber.alu4bit.ui.components.HalfAdderSchematicCanvas
import uz.cyber.alu4bit.ui.state.AppStrings
import uz.cyber.alu4bit.ui.state.SchematicMode
import uz.cyber.alu4bit.ui.theme.AluColors

@Composable
fun SchematicScreen(
    aluResult: AluResult,
    mode: SchematicMode,
    stageIndex: Int,
    strings: AppStrings,
    onSelectMode: (SchematicMode) -> Unit,
    onSelectStage: (Int) -> Unit,
    onToggleABit: (Int) -> Unit,
    onToggleBBit: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeStage = aluResult.rippleTrace.stages[stageIndex]
    val haResult = AdderCircuit.halfAdder(activeStage.a, activeStage.bEffective)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard(title = strings.schematicTitle) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    SchematicMode.HALF_ADDER to strings.schematicHalfAdder,
                    SchematicMode.FULL_ADDER to strings.schematicFullAdder,
                    SchematicMode.CASCADE_4BIT to strings.schematicAlu4Bit
                ).forEach { (itemMode, label) ->
                    val selected = itemMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) AluColors.CyanSignal.copy(alpha = 0.2f) else AluColors.SurfaceElevated)
                            .border(
                                1.5.dp,
                                if (selected) AluColors.CyanSignal else AluColors.SurfaceBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectMode(itemMode) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (selected) AluColors.CyanSignal else AluColors.TextPrimary
                        )
                    }
                }
            }

            if (mode != SchematicMode.CASCADE_4BIT) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.activeStageLabel}:",
                        fontSize = 12.sp,
                        color = AluColors.TextSecondary
                    )
                    (0..3).forEach { idx ->
                        val selected = idx == stageIndex
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) AluColors.AmberCarry.copy(alpha = 0.2f) else AluColors.SurfaceElevated)
                                .border(
                                    1.dp,
                                    if (selected) AluColors.AmberCarry else AluColors.SurfaceBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onSelectStage(idx) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "FA$idx",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (selected) AluColors.AmberCarry else AluColors.TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (mode) {
                SchematicMode.HALF_ADDER -> HalfAdderSchematicCanvas(ha = haResult)
                SchematicMode.FULL_ADDER -> FullAdderSchematicCanvas(
                    stage = activeStage,
                    isSubMode = aluResult.opCode.name == "SUB"
                )
                SchematicMode.CASCADE_4BIT -> Cascade4BitSchematicCanvas(aluResult = aluResult)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.manualProbeHint,
                fontSize = 11.sp,
                color = AluColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Quick probe bit toggles for active stage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProbeToggleButton(
                    label = "Toggle A[$stageIndex] = ${activeStage.a.toChar()}",
                    active = activeStage.a.isHigh(),
                    onClick = { onToggleABit(stageIndex) },
                    modifier = Modifier.weight(1f)
                )
                ProbeToggleButton(
                    label = "Toggle B[$stageIndex] = ${activeStage.bOriginal.toChar()}",
                    active = activeStage.bOriginal.isHigh(),
                    onClick = { onToggleBBit(stageIndex) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Boolean Equations Summary Card
        SectionCard(title = "M6 Gate Formulas") {
            Text(
                text = "• Half Adder: S = A ⊕ B   |   C = A · B\n" +
                    "• Full Adder: S_i = A_i ⊕ B'_i ⊕ C_in   |   C_out = A_i·B'_i + C_in·(A_i ⊕ B'_i)\n" +
                    "• 2's Comp SUB: B'_i = B_i ⊕ 1, C_0 = 1\n" +
                    "• Flags: Ovfl = C₃ ⊕ C₄   |   Zero = NOR₄(S₃, S₂, S₁, S₀)",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 18.sp,
                color = AluColors.TextPrimary
            )
        }
    }
}

@Composable
private fun ProbeToggleButton(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) AluColors.CyanSignal.copy(alpha = 0.2f) else AluColors.SurfaceElevated)
            .border(
                1.dp,
                if (active) AluColors.CyanSignal else AluColors.SurfaceBorder,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = if (active) AluColors.CyanSignal else AluColors.TextPrimary
        )
    }
}
