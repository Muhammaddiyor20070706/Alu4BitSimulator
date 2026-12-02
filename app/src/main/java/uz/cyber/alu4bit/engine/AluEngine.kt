package uz.cyber.alu4bit.engine


enum class AluOpCode(
    val op2: Bit,
    val op1: Bit,
    val op0: Bit,
    val code: String,
    val symbol: String,
    val title: String
) {
    ADD(Bit.ZERO, Bit.ZERO, Bit.ZERO, "000", "+", "ADD"),
    SUB(Bit.ZERO, Bit.ZERO, Bit.ONE, "001", "-", "SUB"),
    AND(Bit.ZERO, Bit.ONE, Bit.ZERO, "010", "∧", "AND"),
    OR(Bit.ZERO, Bit.ONE, Bit.ONE, "011", "∨", "OR"),
    XOR(Bit.ONE, Bit.ZERO, Bit.ZERO, "100", "⊕", "XOR");

    fun isArithmetic(): Boolean = this == ADD || this == SUB
}

data class AluFlags(
    val carryOut: Bit,
    val borrow: Bit,
    val zero: Bit,
    val overflow: Bit,
    val negative: Bit
)

data class AluResult(
    val inputA: Word4,
    val inputB: Word4,
    val opCode: AluOpCode,
    val result: Word4,
    val rippleTrace: RippleCarryResult,
    val andWord: Word4,
    val orWord: Word4,
    val xorWord: Word4,
    val flags: AluFlags,
    val sevenSegment: SevenSegmentOutput,
    val aluGateStats: GateStats,
    val decoderGateStats: GateStats
)


object AluEngine {

    fun execute(a: Word4, b: Word4, opCode: AluOpCode): AluResult {
        val aluCounter = GateCounter()

        // Arithmetic unit (ADD when op0=0, SUB via 2's complement when op0=1)
        val ripple = AdderCircuit.rippleCarry4Bit(a, b, opCode.op0, aluCounter)

        // Parallel bitwise logic units
        val andWord = Word4(
            b3 = LogicGates.and(a.b3, b.b3, aluCounter),
            b2 = LogicGates.and(a.b2, b.b2, aluCounter),
            b1 = LogicGates.and(a.b1, b.b1, aluCounter),
            b0 = LogicGates.and(a.b0, b.b0, aluCounter)
        )
        val orWord = Word4(
            b3 = LogicGates.or(a.b3, b.b3, aluCounter),
            b2 = LogicGates.or(a.b2, b.b2, aluCounter),
            b1 = LogicGates.or(a.b1, b.b1, aluCounter),
            b0 = LogicGates.or(a.b0, b.b0, aluCounter)
        )
        val xorWord = Word4(
            b3 = LogicGates.xor(a.b3, b.b3, aluCounter),
            b2 = LogicGates.xor(a.b2, b.b2, aluCounter),
            b1 = LogicGates.xor(a.b1, b.b1, aluCounter),
            b0 = LogicGates.xor(a.b0, b.b0, aluCounter)
        )

        // Gate-level Result MUX:
        // lower4 = mux4to1(op1, op0, arith, arith, and, or)
        // final  = mux2to1(op2, lower4, xor)
        fun selectBit(idx: Int): Bit {
            val lower = LogicGates.mux4to1(
                sel1 = opCode.op1,
                sel0 = opCode.op0,
                d0 = ripple.sumWord[idx],
                d1 = ripple.sumWord[idx],
                d2 = andWord[idx],
                d3 = orWord[idx],
                counter = aluCounter
            )
            return LogicGates.mux2to1(
                sel = opCode.op2,
                d0 = lower,
                d1 = xorWord[idx],
                counter = aluCounter
            )
        }

        val result = Word4(
            b3 = selectBit(3),
            b2 = selectBit(2),
            b1 = selectBit(1),
            b0 = selectBit(0)
        )

        // Flag generation using pure logic gates:
        // isArithmetic = ~op2 · ~op1
        val isArithmetic = LogicGates.and(
            LogicGates.not(opCode.op2, aluCounter),
            LogicGates.not(opCode.op1, aluCounter),
            aluCounter
        )
        val carryOut = LogicGates.and(isArithmetic, ripple.cOut, aluCounter)
        val isSub = LogicGates.and(isArithmetic, opCode.op0, aluCounter)
        val borrow = LogicGates.and(isSub, LogicGates.not(ripple.cOut, aluCounter), aluCounter)
        val rawOverflow = LogicGates.xor(ripple.cInMsb, ripple.cOut, aluCounter)
        val overflow = LogicGates.and(isArithmetic, rawOverflow, aluCounter)
        val zero = LogicGates.nor4(result.b3, result.b2, result.b1, result.b0, aluCounter)
        val negative = result.b3

        val decoderCounter = GateCounter()
        val sevenSeg = SevenSegmentDecoder.decode(result, decoderCounter)

        return AluResult(
            inputA = a,
            inputB = b,
            opCode = opCode,
            result = result,
            rippleTrace = ripple,
            andWord = andWord,
            orWord = orWord,
            xorWord = xorWord,
            flags = AluFlags(
                carryOut = carryOut,
                borrow = borrow,
                zero = zero,
                overflow = overflow,
                negative = negative
            ),
            sevenSegment = sevenSeg,
            aluGateStats = aluCounter.snapshot(),
            decoderGateStats = decoderCounter.snapshot()
        )
    }
}
