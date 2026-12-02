package uz.cyber.alu4bit

import org.junit.Assert.assertEquals
import org.junit.Test
import uz.cyber.alu4bit.engine.AdderCircuit
import uz.cyber.alu4bit.engine.Bit
import uz.cyber.alu4bit.engine.LogicGates

class LogicGatesTest {

    @Test
    fun primitiveGatesMatchTruthTables() {
        assertEquals(Bit.ONE, LogicGates.not(Bit.ZERO))
        assertEquals(Bit.ZERO, LogicGates.not(Bit.ONE))

        val pairs = listOf(
            Bit.ZERO to Bit.ZERO,
            Bit.ZERO to Bit.ONE,
            Bit.ONE to Bit.ZERO,
            Bit.ONE to Bit.ONE
        )
        val expectedAnd = listOf(Bit.ZERO, Bit.ZERO, Bit.ZERO, Bit.ONE)
        val expectedOr = listOf(Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ONE)
        val expectedXor = listOf(Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ZERO)
        val expectedNand = listOf(Bit.ONE, Bit.ONE, Bit.ONE, Bit.ZERO)
        val expectedNor = listOf(Bit.ONE, Bit.ZERO, Bit.ZERO, Bit.ZERO)
        val expectedXnor = listOf(Bit.ONE, Bit.ZERO, Bit.ZERO, Bit.ONE)

        pairs.forEachIndexed { idx, (a, b) ->
            assertEquals("AND($a,$b)", expectedAnd[idx], LogicGates.and(a, b))
            assertEquals("OR($a,$b)", expectedOr[idx], LogicGates.or(a, b))
            assertEquals("XOR($a,$b)", expectedXor[idx], LogicGates.xor(a, b))
            assertEquals("NAND($a,$b)", expectedNand[idx], LogicGates.nand(a, b))
            assertEquals("NOR($a,$b)", expectedNor[idx], LogicGates.nor(a, b))
            assertEquals("XNOR($a,$b)", expectedXnor[idx], LogicGates.xnor(a, b))
        }
    }

    @Test
    fun halfAdderAndFullAdderMatchAllCombinations() {
        // Half Adder: 4 combinations
        for (a in 0..1) {
            for (b in 0..1) {
                val ha = AdderCircuit.halfAdder(Bit.fromIntBit(a), Bit.fromIntBit(b))
                assertEquals(a xor b, ha.sum.toIntBit())
                assertEquals(a and b, ha.carry.toIntBit())
            }
        }

        // Full Adder: 8 combinations
        for (a in 0..1) {
            for (b in 0..1) {
                for (cin in 0..1) {
                    val fa = AdderCircuit.fullAdder(
                        stageIndex = 0,
                        a = Bit.fromIntBit(a),
                        bOriginal = Bit.fromIntBit(b),
                        bEffective = Bit.fromIntBit(b),
                        cIn = Bit.fromIntBit(cin)
                    )
                    val total = a + b + cin
                    assertEquals(total and 1, fa.sum.toIntBit())
                    assertEquals((total ushr 1) and 1, fa.cOut.toIntBit())
                }
            }
        }
    }
}
