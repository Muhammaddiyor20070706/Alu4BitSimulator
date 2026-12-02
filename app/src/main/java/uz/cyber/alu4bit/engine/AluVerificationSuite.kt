package uz.cyber.alu4bit.engine

data class CounterexampleCase(
    val id: String,
    val titleUz: String,
    val titleEn: String,
    val descriptionUz: String,
    val descriptionEn: String,
    val a: Word4,
    val b: Word4,
    val opCode: AluOpCode
)

data class ExhaustiveTestReport(
    val totalAluCases: Int,
    val passedAluCases: Int,
    val totalSevenSegCases: Int,
    val passedSevenSegCases: Int,
    val failedDetails: List<String>,
    val durationMicros: Long
) {
    val allPassed: Boolean
        get() = passedAluCases == totalAluCases && passedSevenSegCases == totalSevenSegCases
}


object AluVerificationSuite {

    val referenceSevenSegTable: List<SevenSegmentOutput> = listOf(
        // 0
        SevenSegmentOutput(Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ZERO),
        // 1
        SevenSegmentOutput(Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ZERO, Bit.ZERO, Bit.ZERO, Bit.ZERO),
        // 2
        SevenSegmentOutput(Bit.ONE, Bit.ONE, Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ZERO, Bit.ONE),
        // 3
        SevenSegmentOutput(Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ZERO, Bit.ZERO, Bit.ONE),
        // 4
        SevenSegmentOutput(Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ZERO, Bit.ZERO, Bit.ONE, Bit.ONE),
        // 5
        SevenSegmentOutput(Bit.ONE, Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ZERO, Bit.ONE, Bit.ONE),
        // 6
        SevenSegmentOutput(Bit.ONE, Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE),
        // 7
        SevenSegmentOutput(Bit.ONE, Bit.ONE, Bit.ONE, Bit.ZERO, Bit.ZERO, Bit.ZERO, Bit.ZERO),
        // 8
        SevenSegmentOutput(Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE),
        // 9
        SevenSegmentOutput(Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ZERO, Bit.ONE, Bit.ONE),
        // A
        SevenSegmentOutput(Bit.ONE, Bit.ONE, Bit.ONE, Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ONE),
        // b
        SevenSegmentOutput(Bit.ZERO, Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE),
        // C
        SevenSegmentOutput(Bit.ONE, Bit.ZERO, Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ZERO),
        // d
        SevenSegmentOutput(Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ZERO, Bit.ONE),
        // E
        SevenSegmentOutput(Bit.ONE, Bit.ZERO, Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ONE, Bit.ONE),
        // F
        SevenSegmentOutput(Bit.ONE, Bit.ZERO, Bit.ZERO, Bit.ZERO, Bit.ONE, Bit.ONE, Bit.ONE)
    )

    val edgeCases: List<CounterexampleCase> = listOf(
        CounterexampleCase(
            id = "manual_demo",
            titleUz = "4-rasm namunasi: 5 + 3 = 8",
            titleEn = "Manual Fig. 4 Demo: 5 + 3 = 8",
            descriptionUz = "Qo'llanmadagi asosiy misol. C1=1, C2=1, C3=1 zanjirli ko'chirish (ripple) orqali 1000₂ (8₁₀) va 7-segmentda '8' hosil bo'ladi.",
            descriptionEn = "Reference example from the manual. Carry ripples through C1=1, C2=1, C3=1 producing 1000₂ (8₁₀) and '8' on the 7-segment LED.",
            a = Word4.fromUnsignedInt(5),
            b = Word4.fromUnsignedInt(3),
            opCode = AluOpCode.ADD
        ),
        CounterexampleCase(
            id = "carry_zero",
            titleUz = "Carry + Zero to'qnashuvi: 15 + 1 = 0",
            titleEn = "Carry + Zero Wrap: 15 + 1 = 0",
            descriptionUz = "Barcha 4 bit orqali ko'chirish o'tib S=0000 bo'ladi: Cout=1, Zero=1, Ovfl=0 (-1 + 1 = 0).",
            descriptionEn = "Carry ripples across all 4 stages resulting in S=0000: Cout=1, Zero=1, Ovfl=0 (-1 + 1 = 0 in signed).",
            a = Word4.fromUnsignedInt(15),
            b = Word4.fromUnsignedInt(1),
            opCode = AluOpCode.ADD
        ),
        CounterexampleCase(
            id = "signed_pos_ovfl",
            titleUz = "Musbat Overflow (7 + 1 = -8)",
            titleEn = "Signed Positive Overflow (7 + 1 = -8)",
            descriptionUz = "4-bitli ishorali diapazon [+7..-8] dan oshadi: C3=1, C4=0 bo'lgani uchun Ovfl = C3 ⊕ C4 = 1!",
            descriptionEn = "Exceeds 4-bit signed max (+7): C3=1 and C4=0 yields Ovfl = C3 ⊕ C4 = 1.",
            a = Word4.fromUnsignedInt(7),
            b = Word4.fromUnsignedInt(1),
            opCode = AluOpCode.ADD
        ),
        CounterexampleCase(
            id = "signed_neg_ovfl",
            titleUz = "Manfiy Overflow (-8 + -8 = 0)",
            titleEn = "Signed Negative Overflow (-8 + -8 = 0)",
            descriptionUz = "Ikkita eng kichik manfiy son qo'shiladi (8+8=16): Cout=1, Zero=1 va Ovfl=1 (C3=0 ⊕ C4=1).",
            descriptionEn = "Adding two minimum signed numbers (-8 + -8): Cout=1, Zero=1, and Ovfl=1 (C3=0 ⊕ C4=1).",
            a = Word4.fromUnsignedInt(8),
            b = Word4.fromUnsignedInt(8),
            opCode = AluOpCode.ADD
        ),
        CounterexampleCase(
            id = "sub_zero",
            titleUz = "Ayirishda nol: 5 - 5 = 0",
            titleEn = "Subtraction Zero: 5 - 5 = 0",
            descriptionUz = "Ikki to'ldiruvchi: 5 + (~5) + 1 = 0101 + 1010 + 1 = 10000₂ → S=0000, Cout=1 (Qarz yo'q), Zero=1.",
            descriptionEn = "Two's complement: 5 + (~5) + 1 = 10000₂ → S=0000, Cout=1 (No borrow), Zero=1.",
            a = Word4.fromUnsignedInt(5),
            b = Word4.fromUnsignedInt(5),
            opCode = AluOpCode.SUB
        ),
        CounterexampleCase(
            id = "sub_borrow",
            titleUz = "Ayirishda qarz (Borrow): 3 - 5 = -2 (E)",
            titleEn = "Subtraction Borrow: 3 - 5 = -2 (E)",
            descriptionUz = "3 < 5 bo'lgani uchun C4=0 (Borrow=1), natija 1110₂ (-2 ishorali / E hex) chiqadi.",
            descriptionEn = "Since 3 < 5, C4=0 (Borrow=1) and result is 1110₂ (-2 signed / hex 'E').",
            a = Word4.fromUnsignedInt(3),
            b = Word4.fromUnsignedInt(5),
            opCode = AluOpCode.SUB
        ),
        CounterexampleCase(
            id = "sub_ovfl",
            titleUz = "Ayirishda Overflow: 0 - (-8)",
            titleEn = "Subtraction Signed Overflow: 0 - (-8)",
            descriptionUz = "0 - (-8) = +8, bu 4-bitli ishorali songa sig'maydi: C3=1, C4=0 → Ovfl=1.",
            descriptionEn = "0 - (-8) = +8, which overflows 4-bit signed range: C3=1, C4=0 → Ovfl=1.",
            a = Word4.fromUnsignedInt(0),
            b = Word4.fromUnsignedInt(8),
            opCode = AluOpCode.SUB
        ),
        CounterexampleCase(
            id = "xor_zero",
            titleUz = "XOR tenglik testi: A ⊕ A = 0",
            titleEn = "XOR Equality Test: A ⊕ A = 0",
            descriptionUz = "Mantiqiy XOR amali bir xil operandlarda doimo 0000 (Zero=1) qaytaradi, Cout=0, Ovfl=0.",
            descriptionEn = "Bitwise XOR on identical operands yields 0000 (Zero=1) with Cout=0 and Ovfl=0.",
            a = Word4.fromUnsignedInt(10),
            b = Word4.fromUnsignedInt(10),
            opCode = AluOpCode.XOR
        )
    )

    fun runExhaustiveVerification(): ExhaustiveTestReport {
        val startNs = System.nanoTime()
        var passedAlu = 0
        var passedSeg = 0
        val failures = ArrayList<String>()

        // 1. Exhaustive 16 x 16 x 5 = 1,280 ALU combinations
        for (aVal in 0..15) {
            for (bVal in 0..15) {
                val aWord = Word4.fromUnsignedInt(aVal)
                val bWord = Word4.fromUnsignedInt(bVal)
                val aSigned = aWord.toSignedInt()
                val bSigned = bWord.toSignedInt()

                for (op in AluOpCode.entries) {
                    val res = AluEngine.execute(aWord, bWord, op)
                    val expectedResult: Int
                    val expectedCout: Bit
                    val expectedOvfl: Bit

                    when (op) {
                        AluOpCode.ADD -> {
                            val sum = aVal + bVal
                            expectedResult = sum and 0xF
                            expectedCout = Bit.fromBoolean(sum > 15)
                            val signedSum = aSigned + bSigned
                            expectedOvfl = Bit.fromBoolean(signedSum < -8 || signedSum > 7)
                        }
                        AluOpCode.SUB -> {
                            val diff2s = aVal + ((bVal xor 0xF) + 1)
                            expectedResult = diff2s and 0xF
                            expectedCout = Bit.fromBoolean(diff2s > 15)
                            val signedDiff = aSigned - bSigned
                            expectedOvfl = Bit.fromBoolean(signedDiff < -8 || signedDiff > 7)
                        }
                        AluOpCode.AND -> {
                            expectedResult = aVal and bVal
                            expectedCout = Bit.ZERO
                            expectedOvfl = Bit.ZERO
                        }
                        AluOpCode.OR -> {
                            expectedResult = aVal or bVal
                            expectedCout = Bit.ZERO
                            expectedOvfl = Bit.ZERO
                        }
                        AluOpCode.XOR -> {
                            expectedResult = aVal xor bVal
                            expectedCout = Bit.ZERO
                            expectedOvfl = Bit.ZERO
                        }
                    }

                    val expectedZero = Bit.fromBoolean(expectedResult == 0)
                    val expectedNeg = Bit.fromBoolean((expectedResult and 0x8) != 0)

                    val ok = res.result.toUnsignedInt() == expectedResult &&
                        res.flags.carryOut == expectedCout &&
                        res.flags.overflow == expectedOvfl &&
                        res.flags.zero == expectedZero &&
                        res.flags.negative == expectedNeg

                    if (ok) {
                        passedAlu++
                    } else if (failures.size < 10) {
                        failures.add(
                            "${op.title} A=$aVal B=$bVal -> got S=${res.result.toUnsignedInt()} " +
                                "(C=${res.flags.carryOut.toChar()}, Z=${res.flags.zero.toChar()}, V=${res.flags.overflow.toChar()})"
                        )
                    }
                }
            }
        }

        for (v in 0..15) {
            val decoded = SevenSegmentDecoder.decode(Word4.fromUnsignedInt(v))
            val expected = referenceSevenSegTable[v]
            if (decoded == expected) {
                passedSeg++
            } else if (failures.size < 10) {
                failures.add("7-Seg($v): got $decoded, expected $expected")
            }
        }

        val elapsedMicros = (System.nanoTime() - startNs) / 1_000L
        return ExhaustiveTestReport(
            totalAluCases = 16 * 16 * AluOpCode.entries.size,
            passedAluCases = passedAlu,
            totalSevenSegCases = 16,
            passedSevenSegCases = passedSeg,
            failedDetails = failures,
            durationMicros = elapsedMicros
        )
    }
}
