package uz.cyber.alu4bit.engine


data class HalfAdderResult(
    val a: Bit,
    val b: Bit,
    val sum: Bit,
    val carry: Bit
)


data class FullAdderStageResult(
    val stageIndex: Int,
    val a: Bit,
    val bOriginal: Bit,
    val bEffective: Bit,
    val cIn: Bit,
    val ha1Sum: Bit,
    val ha1Carry: Bit,
    val ha2Carry: Bit,
    val sum: Bit,
    val cOut: Bit
)

data class RippleCarryResult(
    val stages: List<FullAdderStageResult>,
    val sumWord: Word4,
    val cInInitial: Bit,
    val cInMsb: Bit,
    val cOut: Bit
)

object AdderCircuit {

    fun halfAdder(a: Bit, b: Bit, counter: GateCounter? = null): HalfAdderResult {
        val sum = LogicGates.xor(a, b, counter)
        val carry = LogicGates.and(a, b, counter)
        return HalfAdderResult(a = a, b = b, sum = sum, carry = carry)
    }

    fun fullAdder(
        stageIndex: Int,
        a: Bit,
        bOriginal: Bit,
        bEffective: Bit,
        cIn: Bit,
        counter: GateCounter? = null
    ): FullAdderStageResult {
        val ha1 = halfAdder(a, bEffective, counter)
        val ha2 = halfAdder(ha1.sum, cIn, counter)
        val cOut = LogicGates.or(ha1.carry, ha2.carry, counter)

        return FullAdderStageResult(
            stageIndex = stageIndex,
            a = a,
            bOriginal = bOriginal,
            bEffective = bEffective,
            cIn = cIn,
            ha1Sum = ha1.sum,
            ha1Carry = ha1.carry,
            ha2Carry = ha2.carry,
            sum = ha2.sum,
            cOut = cOut
        )
    }

    fun rippleCarry4Bit(
        a: Word4,
        b: Word4,
        subtractMode: Bit,
        counter: GateCounter? = null
    ): RippleCarryResult {
        val bEff0 = LogicGates.xor(b.b0, subtractMode, counter)
        val bEff1 = LogicGates.xor(b.b1, subtractMode, counter)
        val bEff2 = LogicGates.xor(b.b2, subtractMode, counter)
        val bEff3 = LogicGates.xor(b.b3, subtractMode, counter)

        val fa0 = fullAdder(0, a.b0, b.b0, bEff0, subtractMode, counter)
        val fa1 = fullAdder(1, a.b1, b.b1, bEff1, fa0.cOut, counter)
        val fa2 = fullAdder(2, a.b2, b.b2, bEff2, fa1.cOut, counter)
        val fa3 = fullAdder(3, a.b3, b.b3, bEff3, fa2.cOut, counter)

        return RippleCarryResult(
            stages = listOf(fa0, fa1, fa2, fa3),
            sumWord = Word4(b3 = fa3.sum, b2 = fa2.sum, b1 = fa1.sum, b0 = fa0.sum),
            cInInitial = subtractMode,
            cInMsb = fa3.cIn,
            cOut = fa3.cOut
        )
    }
}
