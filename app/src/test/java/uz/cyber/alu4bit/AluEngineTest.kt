package uz.cyber.alu4bit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.cyber.alu4bit.engine.AluEngine
import uz.cyber.alu4bit.engine.AluOpCode
import uz.cyber.alu4bit.engine.AluVerificationSuite
import uz.cyber.alu4bit.engine.Bit
import uz.cyber.alu4bit.engine.Word4

class AluEngineTest {

    @Test
    fun exhaustive1280AluCasesPass() {
        val report = AluVerificationSuite.runExhaustiveVerification()
        assertTrue("Failures: ${report.failedDetails}", report.allPassed)
        assertEquals(1280, report.passedAluCases)
        assertEquals(16, report.passedSevenSegCases)
    }

    @Test
    fun manualFigure4ExampleFivePlusThreeEqualsEight() {
        val result = AluEngine.execute(
            a = Word4.fromUnsignedInt(5),
            b = Word4.fromUnsignedInt(3),
            opCode = AluOpCode.ADD
        )
        assertEquals("1000", result.result.toBinaryString())
        assertEquals(8, result.result.toUnsignedInt())
        assertEquals(Bit.ZERO, result.flags.carryOut)
        assertEquals(Bit.ZERO, result.flags.zero)
        // Signed 4-bit 5 + 3 = +8 overflows +7 max: C3=1, C4=0 -> Ovfl=1
        assertEquals(Bit.ONE, result.flags.overflow)
        assertEquals("a=1, b=1, c=1, d=1, e=1, f=1, g=1", result.sevenSegment.toDisplayString())
    }
}
