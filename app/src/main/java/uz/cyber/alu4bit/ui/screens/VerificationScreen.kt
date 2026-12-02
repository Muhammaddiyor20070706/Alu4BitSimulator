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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.cyber.alu4bit.engine.AluVerificationSuite
import uz.cyber.alu4bit.engine.CounterexampleCase
import uz.cyber.alu4bit.engine.ExhaustiveTestReport
import uz.cyber.alu4bit.ui.state.AppLanguage
import uz.cyber.alu4bit.ui.state.AppStrings
import uz.cyber.alu4bit.ui.theme.AluColors

@Composable
fun VerificationScreen(
    report: ExhaustiveTestReport?,
    language: AppLanguage,
    strings: AppStrings,
    onRunExhaustive: () -> Unit,
    onLoadCase: (CounterexampleCase) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Exhaustive Self-Verification Card
        SectionCard(title = strings.testerTitle) {
            Button(
                onClick = onRunExhaustive,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AluColors.CyanSignal,
                    contentColor = AluColors.Background
                )
            ) {
                Text(
                    text = strings.runExhaustiveBtn,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            if (report != null) {
                Spacer(modifier = Modifier.height(10.dp))
                val passColor = if (report.allPassed) AluColors.EmeraldOk else AluColors.LedRed
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(passColor.copy(alpha = 0.14f))
                        .border(1.dp, passColor, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (report.allPassed) strings.testPassedBanner else "FAILED: ${report.failedDetails.size}",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = passColor
                    )
                    Text(
                        text = "${strings.aluCasesLabel}: ${report.passedAluCases} / ${report.totalAluCases}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = AluColors.TextPrimary
                    )
                    Text(
                        text = "${strings.sevenSegCasesLabel}: ${report.passedSevenSegCases} / ${report.totalSevenSegCases}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = AluColors.TextPrimary
                    )
                    Text(
                        text = "${strings.elapsedLabel}: ${report.durationMicros / 1000.0} ms",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = AluColors.TextSecondary
                    )
                }
            }
        }

        // 2. Curated Counterexamples & Edge Cases
        SectionCard(title = strings.edgeCasesTitle) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AluVerificationSuite.edgeCases.forEach { item ->
                    val title = if (language == AppLanguage.UZ) item.titleUz else item.titleEn
                    val desc = if (language == AppLanguage.UZ) item.descriptionUz else item.descriptionEn

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AluColors.SurfaceElevated)
                            .border(1.dp, AluColors.SurfaceBorder, RoundedCornerShape(12.dp))
                            .clickable { onLoadCase(item) }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = AluColors.TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AluColors.CyanSignal.copy(alpha = 0.18f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = strings.loadIntoAlu,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AluColors.CyanSignal
                                )
                            }
                        }
                        Text(
                            text = "A=${item.a.toBinaryString()} (${item.a.toUnsignedInt()})  ${item.opCode.symbol}  B=${item.b.toBinaryString()} (${item.b.toUnsignedInt()})  [${item.opCode.code}]",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = AluColors.AmberCarry
                        )
                        Text(
                            text = desc,
                            fontSize = 12.sp,
                            color = AluColors.TextSecondary
                        )
                    }
                }
            }
        }


        Spacer(modifier = Modifier.height(12.dp))
    }
}
