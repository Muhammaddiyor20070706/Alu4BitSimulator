package uz.cyber.alu4bit.engine


data class GateStats(
    val notCount: Int = 0,
    val andCount: Int = 0,
    val orCount: Int = 0,
    val xorCount: Int = 0,
    val nandCount: Int = 0,
    val norCount: Int = 0,
    val xnorCount: Int = 0
) {
    val totalGates: Int
        get() = notCount + andCount + orCount + xorCount + nandCount + norCount + xnorCount


    val nandEquivalentCount: Int
        get() = notCount + nandCount + (andCount * 2) + (orCount * 3) + (norCount * 4) + (xorCount * 4) + (xnorCount * 5)
}

class GateCounter {
    var notCount = 0; private set
    var andCount = 0; private set
    var orCount = 0; private set
    var xorCount = 0; private set
    var nandCount = 0; private set
    var norCount = 0; private set
    var xnorCount = 0; private set

    fun recordNot() { notCount++ }
    fun recordAnd() { andCount++ }
    fun recordOr() { orCount++ }
    fun recordXor() { xorCount++ }
    fun recordNand() { nandCount++ }
    fun recordNor() { norCount++ }
    fun recordXnor() { xnorCount++ }

    fun snapshot(): GateStats = GateStats(
        notCount = notCount,
        andCount = andCount,
        orCount = orCount,
        xorCount = xorCount,
        nandCount = nandCount,
        norCount = norCount,
        xnorCount = xnorCount
    )
}

/**
 * Pure primitive logic gates operating solely on [Bit] values.
 */
object LogicGates {

    fun not(a: Bit, counter: GateCounter? = null): Bit {
        counter?.recordNot()
        return if (a == Bit.ONE) Bit.ZERO else Bit.ONE
    }

    fun nand(a: Bit, b: Bit, counter: GateCounter? = null): Bit {
        counter?.recordNand()
        return if (a == Bit.ONE && b == Bit.ONE) Bit.ZERO else Bit.ONE
    }

    fun and(a: Bit, b: Bit, counter: GateCounter? = null): Bit {
        counter?.recordAnd()
        return if (a == Bit.ONE && b == Bit.ONE) Bit.ONE else Bit.ZERO
    }

    fun or(a: Bit, b: Bit, counter: GateCounter? = null): Bit {
        counter?.recordOr()
        return if (a == Bit.ONE || b == Bit.ONE) Bit.ONE else Bit.ZERO
    }

    fun nor(a: Bit, b: Bit, counter: GateCounter? = null): Bit {
        counter?.recordNor()
        return if (a == Bit.ONE || b == Bit.ONE) Bit.ZERO else Bit.ONE
    }

    fun xor(a: Bit, b: Bit, counter: GateCounter? = null): Bit {
        counter?.recordXor()
        return if (a != b) Bit.ONE else Bit.ZERO
    }

    fun xnor(a: Bit, b: Bit, counter: GateCounter? = null): Bit {
        counter?.recordXnor()
        return if (a == b) Bit.ONE else Bit.ZERO
    }

    /** Multi-input AND tree built exclusively from 2-input [and] gates. */
    fun andAll(vararg inputs: Bit, counter: GateCounter? = null): Bit {
        require(inputs.isNotEmpty())
        var acc = inputs[0]
        for (i in 1 until inputs.size) {
            acc = and(acc, inputs[i], counter)
        }
        return acc
    }

    /** Multi-input OR tree built exclusively from 2-input [or] gates. */
    fun orAll(vararg inputs: Bit, counter: GateCounter? = null): Bit {
        require(inputs.isNotEmpty())
        var acc = inputs[0]
        for (i in 1 until inputs.size) {
            acc = or(acc, inputs[i], counter)
        }
        return acc
    }

    /** 4-input NOR built from 2-input OR tree + NOT. */
    fun nor4(a: Bit, b: Bit, c: Bit, d: Bit, counter: GateCounter? = null): Bit {
        val anyHigh = or(or(a, b, counter), or(c, d, counter), counter)
        return not(anyHigh, counter)
    }

    /** 2-to-1 Multiplexer: out = (~sel · d0) + (sel · d1). */
    fun mux2to1(sel: Bit, d0: Bit, d1: Bit, counter: GateCounter? = null): Bit {
        val nSel = not(sel, counter)
        val path0 = and(nSel, d0, counter)
        val path1 = and(sel, d1, counter)
        return or(path0, path1, counter)
    }

    /** 4-to-1 Multiplexer built from three 2-to-1 MUXes. */
    fun mux4to1(
        sel1: Bit,
        sel0: Bit,
        d0: Bit,
        d1: Bit,
        d2: Bit,
        d3: Bit,
        counter: GateCounter? = null
    ): Bit {
        val low = mux2to1(sel0, d0, d1, counter)
        val high = mux2to1(sel0, d2, d3, counter)
        return mux2to1(sel1, low, high, counter)
    }
}
