package uz.cyber.alu4bit.ui.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import uz.cyber.alu4bit.engine.AluEngine
import uz.cyber.alu4bit.engine.AluOpCode
import uz.cyber.alu4bit.engine.AluResult
import uz.cyber.alu4bit.engine.AluVerificationSuite
import uz.cyber.alu4bit.engine.Bit
import uz.cyber.alu4bit.engine.CounterexampleCase
import uz.cyber.alu4bit.engine.ExhaustiveTestReport
import uz.cyber.alu4bit.engine.Word4

enum class MainTab {
    SIMULATOR,
    SCHEMATIC,
    KMAP,
    TESTER
}

enum class SchematicMode {
    HALF_ADDER,
    FULL_ADDER,
    CASCADE_4BIT
}

class AluViewModel : ViewModel() {

    var language by mutableStateOf(AppLanguage.UZ)
        private set

    var activeTab by mutableStateOf(MainTab.SIMULATOR)
        private set

    // Default to 4-rasm example: A = 0101 (5), B = 0011 (3), OpCode = ADD
    var inputA by mutableStateOf(Word4.fromUnsignedInt(5))
        private set

    var inputB by mutableStateOf(Word4.fromUnsignedInt(3))
        private set

    var opCode by mutableStateOf(AluOpCode.ADD)
        private set

    var aluResult by mutableStateOf(AluEngine.execute(inputA, inputB, opCode))
        private set

    var inspectedStageIndex by mutableStateOf<Int?>(null)
        private set

    // Schematic screen state
    var schematicMode by mutableStateOf(SchematicMode.FULL_ADDER)
        private set

    var schematicStageIndex by mutableIntStateOf(0)
        private set

    // K-Map screen state
    var selectedSegment by mutableStateOf('a')
        private set

    // Verification screen state
    var verificationReport by mutableStateOf<ExhaustiveTestReport?>(null)
        private set

    private fun recompute() {
        aluResult = AluEngine.execute(inputA, inputB, opCode)
    }

    fun toggleLanguage() {
        language = if (language == AppLanguage.UZ) AppLanguage.EN else AppLanguage.UZ
    }

    fun selectTab(tab: MainTab) {
        activeTab = tab
    }

    fun toggleABit(bitIndex: Int) {
        val current = inputA[bitIndex]
        inputA = inputA.withBit(bitIndex, if (current == Bit.ONE) Bit.ZERO else Bit.ONE)
        recompute()
    }

    fun toggleBBit(bitIndex: Int) {
        val current = inputB[bitIndex]
        inputB = inputB.withBit(bitIndex, if (current == Bit.ONE) Bit.ZERO else Bit.ONE)
        recompute()
    }

    fun stepA(delta: Int) {
        val next = (inputA.toUnsignedInt() + delta + 16) and 0xF
        inputA = Word4.fromUnsignedInt(next)
        recompute()
    }

    fun stepB(delta: Int) {
        val next = (inputB.toUnsignedInt() + delta + 16) and 0xF
        inputB = Word4.fromUnsignedInt(next)
        recompute()
    }

    fun selectOpCode(op: AluOpCode) {
        opCode = op
        recompute()
    }

    fun openStageInspector(stageIndex: Int?) {
        inspectedStageIndex = stageIndex
    }

    fun selectSchematicMode(mode: SchematicMode) {
        schematicMode = mode
    }

    fun selectSchematicStage(stageIndex: Int) {
        schematicStageIndex = stageIndex.coerceIn(0, 3)
    }

    fun selectSegment(segment: Char) {
        selectedSegment = segment
    }

    fun runExhaustiveTests() {
        verificationReport = AluVerificationSuite.runExhaustiveVerification()
    }

    fun loadCase(case: CounterexampleCase) {
        inputA = case.a
        inputB = case.b
        opCode = case.opCode
        recompute()
        activeTab = MainTab.SIMULATOR
    }
}
