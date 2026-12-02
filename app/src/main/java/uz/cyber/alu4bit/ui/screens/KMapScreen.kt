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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.cyber.alu4bit.engine.AluResult
import uz.cyber.alu4bit.engine.AluVerificationSuite
import uz.cyber.alu4bit.engine.SevenSegmentDecoder
import uz.cyber.alu4bit.engine.Word4
import uz.cyber.alu4bit.ui.state.AppStrings
import uz.cyber.alu4bit.ui.theme.AluColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KMapScreen(
    aluResult: AluResult,
    selectedSegment: Char,
    strings: AppStrings,
    onSelectSegment: (Char) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = SevenSegmentDecoder.specFor(selectedSegment)
    val activeResultWord = aluResult.result
    val grayLabels = listOf("00", "01", "11", "10")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard(title = strings.kMapTitle) {
            Text(
                text = strings.kMapSubtitle,
                fontSize = 12.sp,
                color = AluColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strings.selectSegment,
                fontSize = 11.sp,
                color = AluColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf('a', 'b', 'c', 'd', 'e', 'f', 'g').forEach { seg ->
                    val selected = seg == selectedSegment
                    val bitOn = aluResult.sevenSegment.bitForSegment(seg).isHigh()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) AluColors.CyanSignal.copy(alpha = 0.22f) else AluColors.SurfaceElevated)
                            .border(
                                1.5.dp,
                                if (selected) AluColors.CyanSignal else AluColors.SurfaceBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectSegment(seg) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = seg.toString(),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (selected) AluColors.CyanSignal else AluColors.TextPrimary
                            )
                            Text(
                                text = if (bitOn) "1" else "0",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = if (bitOn) AluColors.LedRed else AluColors.TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4x4 K-Map Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF070C17))
                    .border(1.dp, AluColors.SurfaceBorder, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.width(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AB \\ CD",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = AluColors.CyanSignal
                        )
                    }
                    grayLabels.forEach { colLabel ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = colLabel,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = AluColors.TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 4 Data Rows
                for (row in 0..3) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.width(64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = grayLabels[row],
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = AluColors.TextSecondary
                            )
                        }

                        for (col in 0..3) {
                            val cellWord = SevenSegmentDecoder.wordAtKMapCell(row, col)
                            val mintermIdx = cellWord.toUnsignedInt()
                            val cellVal = AluVerificationSuite.referenceSevenSegTable[mintermIdx]
                                .bitForSegment(selectedSegment)
                            val matchingTerms = spec.implicants.filter { it.matches(cellWord) }
                            val isActiveCell = cellWord == activeResultWord

                            val groupColor = if (matchingTerms.isNotEmpty()) {
                                AluColors.KMapGroupPalette[matchingTerms.first().colorIndex % AluColors.KMapGroupPalette.size]
                            } else {
                                AluColors.SurfaceBorder
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 3.dp)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when {
                                            isActiveCell -> AluColors.AmberCarry.copy(alpha = 0.25f)
                                            cellVal.isHigh() -> groupColor.copy(alpha = 0.16f)
                                            else -> AluColors.Surface
                                        }
                                    )
                                    .border(
                                        width = if (isActiveCell) 2.dp else 1.dp,
                                        color = if (isActiveCell) AluColors.AmberCarry else groupColor,
                                        shape = RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = cellVal.toChar().toString(),
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (cellVal.isHigh()) AluColors.TextPrimary else AluColors.TextSecondary
                                    )
                                    Text(
                                        text = "m$mintermIdx (${cellWord.toHexChar()})",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        color = AluColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${strings.minimalSopLabel} ($selectedSegment): ${spec.sopFormula}",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = AluColors.CyanSignal
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${strings.gateSavingsLabel}: ${spec.naiveSopGateCount} → ${spec.minimizedGateCount} gates  •  ${strings.activeCellLabel}: m${activeResultWord.toUnsignedInt()} (${activeResultWord.toBinaryString()})",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = AluColors.AmberCarry
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Prime Implicant Color Legend
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                spec.implicants.forEach { term ->
                    val col = AluColors.KMapGroupPalette[term.colorIndex % AluColors.KMapGroupPalette.size]
                    val matchesCurrent = term.matches(activeResultWord)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(col.copy(alpha = if (matchesCurrent) 0.28f else 0.12f))
                            .border(1.dp, col, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = term.formula,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = col
                        )
                    }
                }
            }
        }

        // Hex 0..F Truth Table
        SectionCard(title = strings.truthTableTitle) {
            Text(
                text = "Hex | A B C D | a b c d e f g",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = AluColors.CyanSignal
            )
            Spacer(modifier = Modifier.height(4.dp))
            for (d in 0..15) {
                val w = Word4.fromUnsignedInt(d)
                val out = AluVerificationSuite.referenceSevenSegTable[d]
                val isCurrent = w == activeResultWord
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isCurrent) AluColors.AmberCarry.copy(alpha = 0.2f) else Color.Transparent)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = " ${w.toHexChar()}  | ${w.b3.toChar()} ${w.b2.toChar()} ${w.b1.toChar()} ${w.b0.toChar()} | " +
                            "${out.a.toChar()} ${out.b.toChar()} ${out.c.toChar()} ${out.d.toChar()} ${out.e.toChar()} ${out.f.toChar()} ${out.g.toChar()}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                        color = if (isCurrent) AluColors.AmberCarry else AluColors.TextPrimary
                    )
                }
            }
        }

        // Half Adder & Full Adder Reference Truth Tables
        SectionCard(title = strings.haTruthTableTitle) {
            Text(
                text = "A | B || S = A⊕B | C = A·B\n" +
                    "0 | 0 ||    0    |    0\n" +
                    "0 | 1 ||    1    |    0\n" +
                    "1 | 0 ||    1    |    0\n" +
                    "1 | 1 ||    0    |    1",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = AluColors.TextPrimary
            )
        }

        SectionCard(title = strings.faTruthTableTitle) {
            Text(
                text = "A | B | Cin || S | Cout\n" +
                    "0 | 0 |  0  || 0 |  0\n" +
                    "0 | 0 |  1  || 1 |  0\n" +
                    "0 | 1 |  0  || 1 |  0\n" +
                    "0 | 1 |  1  || 0 |  1\n" +
                    "1 | 0 |  0  || 1 |  0\n" +
                    "1 | 0 |  1  || 0 |  1\n" +
                    "1 | 1 |  0  || 0 |  1\n" +
                    "1 | 1 |  1  || 1 |  1",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = AluColors.TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
