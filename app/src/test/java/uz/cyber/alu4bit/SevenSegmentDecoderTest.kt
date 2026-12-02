package uz.cyber.alu4bit

import org.junit.Assert.assertEquals
import org.junit.Test
import uz.cyber.alu4bit.engine.AluVerificationSuite
import uz.cyber.alu4bit.engine.SevenSegmentDecoder
import uz.cyber.alu4bit.engine.Word4

class SevenSegmentDecoderTest {

    @Test
    fun allSixteenHexDigitsMatchCanonicalSevenSegmentTable() {
        for (digit in 0..15) {
            val word = Word4.fromUnsignedInt(digit)
            val actual = SevenSegmentDecoder.decode(word)
            val expected = AluVerificationSuite.referenceSevenSegTable[digit]
            assertEquals("Mismatch for hex digit ${word.toHexChar()} ($digit)", expected, actual)
        }
    }

    @Test
    fun kMapImplicantsCoverExactTruthTableForEachSegment() {
        for (spec in SevenSegmentDecoder.specs) {
            for (digit in 0..15) {
                val word = Word4.fromUnsignedInt(digit)
                val coveredByImplicant = spec.implicants.any { it.matches(word) }
                val expectedBit = AluVerificationSuite.referenceSevenSegTable[digit]
                    .bitForSegment(spec.segmentName)
                assertEquals(
                    "K-map implicant mismatch for segment '${spec.segmentName}' on digit $digit",
                    expectedBit.isHigh(),
                    coveredByImplicant
                )
            }
        }
    }
}
