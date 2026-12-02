package uz.cyber.alu4bit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.cyber.alu4bit.ui.screens.KMapScreen
import uz.cyber.alu4bit.ui.screens.SchematicScreen
import uz.cyber.alu4bit.ui.screens.SimulatorScreen
import uz.cyber.alu4bit.ui.screens.VerificationScreen
import uz.cyber.alu4bit.ui.state.AluViewModel
import uz.cyber.alu4bit.ui.state.AppLanguage
import uz.cyber.alu4bit.ui.state.MainTab
import uz.cyber.alu4bit.ui.state.stringsFor
import uz.cyber.alu4bit.ui.theme.Alu4BitTheme
import uz.cyber.alu4bit.ui.theme.AluColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Alu4BitTheme {
                AluStudioRoot()
            }
        }
    }
}

@Composable
fun AluStudioRoot() {
    val viewModel = remember { AluViewModel() }
    val strings = stringsFor(viewModel.language)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(AluColors.Background),
        containerColor = AluColors.Background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AluColors.Surface)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.appTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = AluColors.TextPrimary
                    )
                    Text(
                        text = strings.appSubtitle,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = AluColors.CyanSignal
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AluColors.SurfaceElevated)
                        .border(1.dp, AluColors.SurfaceBorder, RoundedCornerShape(8.dp))
                        .clickable { viewModel.toggleLanguage() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (viewModel.language == AppLanguage.UZ) "UZ / EN" else "EN / UZ",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = AluColors.TextPrimary
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = AluColors.Surface,
                contentColor = AluColors.TextPrimary
            ) {
                val navItems = listOf(
                    Triple(MainTab.SIMULATOR, strings.tabSimulator, Icons.Default.Memory),
                    Triple(MainTab.SCHEMATIC, strings.tabSchematic, Icons.Default.AccountTree),
                    Triple(MainTab.KMAP, strings.tabKMap, Icons.Default.GridOn),
                    Triple(MainTab.TESTER, strings.tabTester, Icons.Default.Verified)
                )
                navItems.forEach { (tab, label, icon) ->
                    val selected = viewModel.activeTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = { Icon(imageVector = icon, contentDescription = label) },
                        label = { Text(text = label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AluColors.CyanSignal,
                            selectedTextColor = AluColors.CyanSignal,
                            indicatorColor = AluColors.CyanSignal.copy(alpha = 0.16f),
                            unselectedIconColor = AluColors.TextSecondary,
                            unselectedTextColor = AluColors.TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (viewModel.activeTab) {
                MainTab.SIMULATOR -> SimulatorScreen(
                    result = viewModel.aluResult,
                    strings = strings,
                    inspectedStageIndex = viewModel.inspectedStageIndex,
                    onToggleABit = viewModel::toggleABit,
                    onToggleBBit = viewModel::toggleBBit,
                    onStepA = viewModel::stepA,
                    onStepB = viewModel::stepB,
                    onSelectOpCode = viewModel::selectOpCode,
                    onInspectStage = viewModel::openStageInspector
                )
                MainTab.SCHEMATIC -> SchematicScreen(
                    aluResult = viewModel.aluResult,
                    mode = viewModel.schematicMode,
                    stageIndex = viewModel.schematicStageIndex,
                    strings = strings,
                    onSelectMode = viewModel::selectSchematicMode,
                    onSelectStage = viewModel::selectSchematicStage,
                    onToggleABit = viewModel::toggleABit,
                    onToggleBBit = viewModel::toggleBBit
                )
                MainTab.KMAP -> KMapScreen(
                    aluResult = viewModel.aluResult,
                    selectedSegment = viewModel.selectedSegment,
                    strings = strings,
                    onSelectSegment = viewModel::selectSegment
                )
                MainTab.TESTER -> VerificationScreen(
                    report = viewModel.verificationReport,
                    language = viewModel.language,
                    strings = strings,
                    onRunExhaustive = viewModel::runExhaustiveTests,
                    onLoadCase = viewModel::loadCase
                )
            }
        }
    }
}
