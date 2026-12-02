package uz.cyber.alu4bit.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.cyber.alu4bit.engine.AluOpCode
import uz.cyber.alu4bit.engine.AluResult
import uz.cyber.alu4bit.engine.Bit
import uz.cyber.alu4bit.engine.FullAdderStageResult
import uz.cyber.alu4bit.ui.components.BitRegisterRow
import uz.cyber.alu4bit.ui.components.RippleCascadeView
import uz.cyber.alu4bit.ui.components.SevenSegmentDisplay
import uz.cyber.alu4bit.ui.state.AppStrings
import uz.cyber.alu4bit.ui.theme.AluColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimulatorScreen(
    result: AluResult,
    strings: AppStrings,
    inspectedStageIndex: Int?,
    onToggleABit: (Int) -> Unit,
    onToggleBBit: (Int) -> Unit,
    onStepA: (Int) -> Unit,
    onStepB: (Int) -> Unit,
    onSelectOpCode: (AluOpCode) -> Unit,
    onInspectStage: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Input Registers Card
        SectionCard(title = strings.inputRegistersTitle) {
            BitRegisterRow(
                label = strings.registerA,
                word = result.inputA,
                unsignedLabel = strings.unsignedLabel,
                signedLabel = strings.signedLabel,
                onToggleBit = onToggleABit,
                onStep = onStepA
            )
            Spacer(modifier = Modifier.height(8.dp))
            BitRegisterRow(
                label = strings.registerB,
                word = result.inputB,
                unsignedLabel = strings.unsignedLabel,
                signedLabel = strings.signedLabel,
                onToggleBit = onToggleBBit,
                onStep = onStepB
            )
        }

        // 2. OpCode Selector Card
        SectionCard(title = strings.opCodeTitle) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AluOpCode.entries.forEach { op ->
                    val selected = op == result.opCode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) AluColors.CyanSignal.copy(alpha = 0.22f) else AluColors.SurfaceElevated)
                            .border(
                                1.5.dp,
                                if (selected) AluColors.CyanSignal else AluColors.SurfaceBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectOpCode(op) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${op.code} · ${op.title} (${op.symbol})",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (selected) AluColors.CyanSignal else AluColors.TextPrimary
                        )
                    }
                }
            }
        }

        // 3. Result & 7-Segment Display Card
        SectionCard(title = strings.resultPanelTitle) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${strings.resultLabel}: ${result.result.toBinaryString()}₂",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = AluColors.CyanSignal
                    )
                    Text(
                        text = "${strings.unsignedLabel}: ${result.result.toUnsignedInt()}₁₀ (0x${result.result.toHexChar()})  •  ${strings.signedLabel}: ${result.result.toSignedInt()}₁₀",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = AluColors.TextPrimary
                    )

                    Text(
                        text = strings.flagsTitle,
                        fontSize = 11.sp,
                        color = AluColors.TextSecondary
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FlagBadge(strings.flagCarry, result.flags.carryOut, AluColors.AmberCarry)
                        if (result.opCode == AluOpCode.SUB) {
                            FlagBadge(strings.flagBorrow, result.flags.borrow, AluColors.AmberCarry)
                        }
                        FlagBadge(strings.flagZero, result.flags.zero, AluColors.EmeraldOk)
                        FlagBadge(strings.flagOverflow, result.flags.overflow, AluColors.LedRed)
                        FlagBadge(strings.flagNegative, result.flags.negative, AluColors.VioletGate)
                    }

                    Text(
                        text = "${strings.sevenSegTitle}: ${result.sevenSegment.toDisplayString()}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = AluColors.TextSecondary
                    )
                }

                SevenSegmentDisplay(
                    segments = result.sevenSegment,
                    hexChar = result.result.toHexChar(),
                    modifier = Modifier.width(164.dp)
                )
            }
        }

        // 4. 4-Stage Ripple Carry Full Adder Cascade
        SectionCard(title = strings.cascadeTitle) {
            Text(
                text = strings.cascadeSubtitle,
                fontSize = 12.sp,
                color = AluColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            RippleCascadeView(
                ripple = result.rippleTrace,
                isArithmeticActive = result.opCode.isArithmetic(),
                isSubMode = result.opCode == AluOpCode.SUB,
                onStageClick = { onInspectStage(it) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "S_i = A_i ⊕ B'_i ⊕ C_in   |   C_out = A_i·B'_i + C_in·(A_i ⊕ B'_i)",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = AluColors.CyanSignal
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings.tapStageHint,
                fontSize = 11.sp,
                color = AluColors.TextSecondary
            )
        }

        // 5. Gate Evaluation Metrics
        SectionCard(title = strings.gateMetricsTitle) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile(
                    label = strings.aluGatesLabel,
                    value = "${result.aluGateStats.totalGates}",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = strings.decoderGatesLabel,
                    value = "${result.decoderGateStats.totalGates}",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = strings.nandEqLabel,
                    value = "${result.aluGateStats.nandEquivalentCount + result.decoderGateStats.nandEquivalentCount}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (inspectedStageIndex != null) {
        val stage = result.rippleTrace.stages[inspectedStageIndex]
        StageInspectorDialog(
            stage = stage,
            isSubMode = result.opCode == AluOpCode.SUB,
            strings = strings,
            onDismiss = { onInspectStage(null) }
        )
    }
}

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AluColors.Surface)
            .border(1.dp, AluColors.SurfaceBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = AluColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun FlagBadge(label: String, bit: Bit, activeColor: Color) {
    val active = bit.isHigh()
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) activeColor.copy(alpha = 0.22f) else AluColors.SurfaceElevated)
            .border(
                1.dp,
                if (active) activeColor else AluColors.SurfaceBorder,
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = "$label=${bit.toChar()}",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = if (active) activeColor else AluColors.TextSecondary
        )
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(AluColors.SurfaceElevated)
            .border(1.dp, AluColors.SurfaceBorder, RoundedCornerShape(10.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = AluColors.EmeraldOk
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = AluColors.TextSecondary
        )
    }
}

@Composable
private fun StageInspectorDialog(
    stage: FullAdderStageResult,
    isSubMode: Boolean,
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AluColors.Surface,
        title = {
            Text(
                text = "${strings.stageInspectTitle}: FA ${stage.stageIndex}",
                fontWeight = FontWeight.Bold,
                color = AluColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Inputs: A${stage.stageIndex}=${stage.a.toChar()}, B_orig=${stage.bOriginal.toChar()}, B_eff=${stage.bEffective.toChar()} ${if (isSubMode) "(B⊕1)" else ""}, Cin=${stage.cIn.toChar()}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = AluColors.TextPrimary
                )
                Text(
                    text = "HA1: p = A ⊕ B' = ${stage.ha1Sum.toChar()}   |   g = A · B' = ${stage.ha1Carry.toChar()}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = AluColors.CyanSignal
                )
                Text(
                    text = "HA2: S${stage.stageIndex} = p ⊕ Cin = ${stage.sum.toChar()}   |   c2 = p · Cin = ${stage.ha2Carry.toChar()}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = AluColors.EmeraldOk
                )
                Text(
                    text = "OR:  C${stage.stageIndex + 1} = g + c2 = ${stage.cOut.toChar()}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = AluColors.AmberCarry
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = strings.close, color = AluColors.CyanSignal)
            }
        }
    )
}
