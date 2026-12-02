package uz.cyber.alu4bit.engine

enum class Literal {
    ZERO,     // complemented variable (e.g. A')
    ONE,      // uncomplemented variable (e.g. A)
    DONT_CARE // omitted from product term
}

data class PrimeImplicantTerm(
    val a: Literal,
    val b: Literal,
    val c: Literal,
    val d: Literal,
    val formula: String,
    val colorIndex: Int
) {
    fun matches(word: Word4): Boolean {
        val mA = a == Literal.DONT_CARE || (a == Literal.ONE) == word.b3.isHigh()
        val mB = b == Literal.DONT_CARE || (b == Literal.ONE) == word.b2.isHigh()
        val mC = c == Literal.DONT_CARE || (c == Literal.ONE) == word.b1.isHigh()
        val mD = d == Literal.DONT_CARE || (d == Literal.ONE) == word.b0.isHigh()
        return mA && mB && mC && mD
    }

    /** Evaluates this product term purely via [LogicGates.not] and [LogicGates.and]. */
    fun evaluateWithGates(
        aBit: Bit, aBar: Bit,
        bBit: Bit, bBar: Bit,
        cBit: Bit, cBar: Bit,
        dBit: Bit, dBar: Bit,
        counter: GateCounter?
    ): Bit {
        val factors = ArrayList<Bit>(4)
        when (a) {
            Literal.ONE -> factors.add(aBit)
            Literal.ZERO -> factors.add(aBar)
            Literal.DONT_CARE -> Unit
        }
        when (b) {
            Literal.ONE -> factors.add(bBit)
            Literal.ZERO -> factors.add(bBar)
            Literal.DONT_CARE -> Unit
        }
        when (c) {
            Literal.ONE -> factors.add(cBit)
            Literal.ZERO -> factors.add(cBar)
            Literal.DONT_CARE -> Unit
        }
        when (d) {
            Literal.ONE -> factors.add(dBit)
            Literal.ZERO -> factors.add(dBar)
            Literal.DONT_CARE -> Unit
        }
        return LogicGates.andAll(*factors.toTypedArray(), counter = counter)
    }
}

data class SegmentKMapSpec(
    val segmentName: Char,
    val sopFormula: String,
    val implicants: List<PrimeImplicantTerm>,
    val naiveSopGateCount: Int,
    val minimizedGateCount: Int
)

data class SevenSegmentOutput(
    val a: Bit,
    val b: Bit,
    val c: Bit,
    val d: Bit,
    val e: Bit,
    val f: Bit,
    val g: Bit
) {
    fun toDisplayString(): String =
        "a=${a.toChar()}, b=${b.toChar()}, c=${c.toChar()}, d=${d.toChar()}, e=${e.toChar()}, f=${f.toChar()}, g=${g.toChar()}"

    fun bitForSegment(seg: Char): Bit = when (seg) {
        'a' -> a
        'b' -> b
        'c' -> c
        'd' -> d
        'e' -> e
        'f' -> f
        'g' -> g
        else -> throw IllegalArgumentException("Unknown segment: $seg")
    }
}


object SevenSegmentDecoder {

    val specs: List<SegmentKMapSpec> = listOf(
        SegmentKMapSpec(
            segmentName = 'a',
            sopFormula = "A'C + B'D' + AD' + AB'C' + BC + A'BD",
            implicants = listOf(
                PrimeImplicantTerm(Literal.ZERO, Literal.DONT_CARE, Literal.ONE, Literal.DONT_CARE, "A'C", 0),
                PrimeImplicantTerm(Literal.DONT_CARE, Literal.ZERO, Literal.DONT_CARE, Literal.ZERO, "B'D'", 1),
                PrimeImplicantTerm(Literal.ONE, Literal.DONT_CARE, Literal.DONT_CARE, Literal.ZERO, "AD'", 2),
                PrimeImplicantTerm(Literal.ONE, Literal.ZERO, Literal.ZERO, Literal.DONT_CARE, "AB'C'", 3),
                PrimeImplicantTerm(Literal.DONT_CARE, Literal.ONE, Literal.ONE, Literal.DONT_CARE, "BC", 4),
                PrimeImplicantTerm(Literal.ZERO, Literal.ONE, Literal.DONT_CARE, Literal.ONE, "A'BD", 5)
            ),
            naiveSopGateCount = 47,
            minimizedGateCount = 13
        ),
        SegmentKMapSpec(
            segmentName = 'b',
            sopFormula = "A'B' + A'C'D' + A'CD + AC'D + AB'D'",
            implicants = listOf(
                PrimeImplicantTerm(Literal.ZERO, Literal.ZERO, Literal.DONT_CARE, Literal.DONT_CARE, "A'B'", 0),
                PrimeImplicantTerm(Literal.ZERO, Literal.DONT_CARE, Literal.ZERO, Literal.ZERO, "A'C'D'", 1),
                PrimeImplicantTerm(Literal.ZERO, Literal.DONT_CARE, Literal.ONE, Literal.ONE, "A'CD", 2),
                PrimeImplicantTerm(Literal.ONE, Literal.DONT_CARE, Literal.ZERO, Literal.ONE, "AC'D", 3),
                PrimeImplicantTerm(Literal.ONE, Literal.ZERO, Literal.DONT_CARE, Literal.ZERO, "AB'D'", 4)
            ),
            naiveSopGateCount = 39,
            minimizedGateCount = 13
        ),
        SegmentKMapSpec(
            segmentName = 'c',
            sopFormula = "AB' + A'B + C'D + A'D + A'C'",
            implicants = listOf(
                PrimeImplicantTerm(Literal.ONE, Literal.ZERO, Literal.DONT_CARE, Literal.DONT_CARE, "AB'", 0),
                PrimeImplicantTerm(Literal.ZERO, Literal.ONE, Literal.DONT_CARE, Literal.DONT_CARE, "A'B", 1),
                PrimeImplicantTerm(Literal.DONT_CARE, Literal.DONT_CARE, Literal.ZERO, Literal.ONE, "C'D", 2),
                PrimeImplicantTerm(Literal.ZERO, Literal.DONT_CARE, Literal.DONT_CARE, Literal.ONE, "A'D", 3),
                PrimeImplicantTerm(Literal.ZERO, Literal.DONT_CARE, Literal.ZERO, Literal.DONT_CARE, "A'C'", 4)
            ),
            naiveSopGateCount = 47,
            minimizedGateCount = 9
        ),
        SegmentKMapSpec(
            segmentName = 'd',
            sopFormula = "BC'D + AC' + B'CD + A'CD' + B'C'D' + ABD'",
            implicants = listOf(
                PrimeImplicantTerm(Literal.DONT_CARE, Literal.ONE, Literal.ZERO, Literal.ONE, "BC'D", 0),
                PrimeImplicantTerm(Literal.ONE, Literal.DONT_CARE, Literal.ZERO, Literal.DONT_CARE, "AC'", 1),
                PrimeImplicantTerm(Literal.DONT_CARE, Literal.ZERO, Literal.ONE, Literal.ONE, "B'CD", 2),
                PrimeImplicantTerm(Literal.ZERO, Literal.DONT_CARE, Literal.ONE, Literal.ZERO, "A'CD'", 3),
                PrimeImplicantTerm(Literal.DONT_CARE, Literal.ZERO, Literal.ZERO, Literal.ZERO, "B'C'D'", 4),
                PrimeImplicantTerm(Literal.ONE, Literal.ONE, Literal.DONT_CARE, Literal.ZERO, "ABD'", 5)
            ),
            naiveSopGateCount = 43,
            minimizedGateCount = 16
        ),
        SegmentKMapSpec(
            segmentName = 'e',
            sopFormula = "CD' + B'D' + AB + AC",
            implicants = listOf(
                PrimeImplicantTerm(Literal.DONT_CARE, Literal.DONT_CARE, Literal.ONE, Literal.ZERO, "CD'", 0),
                PrimeImplicantTerm(Literal.DONT_CARE, Literal.ZERO, Literal.DONT_CARE, Literal.ZERO, "B'D'", 1),
                PrimeImplicantTerm(Literal.ONE, Literal.ONE, Literal.DONT_CARE, Literal.DONT_CARE, "AB", 2),
                PrimeImplicantTerm(Literal.ONE, Literal.DONT_CARE, Literal.ONE, Literal.DONT_CARE, "AC", 3)
            ),
            naiveSopGateCount = 39,
            minimizedGateCount = 7
        ),
        SegmentKMapSpec(
            segmentName = 'f',
            sopFormula = "C'D' + A'BC' + AB' + AC + BCD'",
            implicants = listOf(
                PrimeImplicantTerm(Literal.DONT_CARE, Literal.DONT_CARE, Literal.ZERO, Literal.ZERO, "C'D'", 0),
                PrimeImplicantTerm(Literal.ZERO, Literal.ONE, Literal.ZERO, Literal.DONT_CARE, "A'BC'", 1),
                PrimeImplicantTerm(Literal.ONE, Literal.ZERO, Literal.DONT_CARE, Literal.DONT_CARE, "AB'", 2),
                PrimeImplicantTerm(Literal.ONE, Literal.DONT_CARE, Literal.ONE, Literal.DONT_CARE, "AC", 3),
                PrimeImplicantTerm(Literal.DONT_CARE, Literal.ONE, Literal.ONE, Literal.ZERO, "BCD'", 4)
            ),
            naiveSopGateCount = 43,
            minimizedGateCount = 12
        ),
        SegmentKMapSpec(
            segmentName = 'g',
            sopFormula = "AB' + AD + CD' + B'C + A'BC'",
            implicants = listOf(
                PrimeImplicantTerm(Literal.ONE, Literal.ZERO, Literal.DONT_CARE, Literal.DONT_CARE, "AB'", 0),
                PrimeImplicantTerm(Literal.ONE, Literal.DONT_CARE, Literal.DONT_CARE, Literal.ONE, "AD", 1),
                PrimeImplicantTerm(Literal.DONT_CARE, Literal.DONT_CARE, Literal.ONE, Literal.ZERO, "CD'", 2),
                PrimeImplicantTerm(Literal.DONT_CARE, Literal.ZERO, Literal.ONE, Literal.DONT_CARE, "B'C", 3),
                PrimeImplicantTerm(Literal.ZERO, Literal.ONE, Literal.ZERO, Literal.DONT_CARE, "A'BC'", 4)
            ),
            naiveSopGateCount = 47,
            minimizedGateCount = 11
        )
    )

    fun specFor(segment: Char): SegmentKMapSpec =
        specs.first { it.segmentName == segment }


    fun decode(word: Word4, counter: GateCounter? = null): SevenSegmentOutput {
        val a = word.b3
        val b = word.b2
        val c = word.b1
        val d = word.b0

        val aBar = LogicGates.not(a, counter)
        val bBar = LogicGates.not(b, counter)
        val cBar = LogicGates.not(c, counter)
        val dBar = LogicGates.not(d, counter)

        fun evalSpec(spec: SegmentKMapSpec): Bit {
            val termBits = spec.implicants.map { term ->
                term.evaluateWithGates(a, aBar, b, bBar, c, cBar, d, dBar, counter)
            }
            return LogicGates.orAll(*termBits.toTypedArray(), counter = counter)
        }

        return SevenSegmentOutput(
            a = evalSpec(specs[0]),
            b = evalSpec(specs[1]),
            c = evalSpec(specs[2]),
            d = evalSpec(specs[3]),
            e = evalSpec(specs[4]),
            f = evalSpec(specs[5]),
            g = evalSpec(specs[6])
        )
    }

    val grayOrder: List<Pair<Bit, Bit>> = listOf(
        Bit.ZERO to Bit.ZERO,
        Bit.ZERO to Bit.ONE,
        Bit.ONE to Bit.ONE,
        Bit.ONE to Bit.ZERO
    )

    fun wordAtKMapCell(row: Int, col: Int): Word4 {
        val (a, b) = grayOrder[row]
        val (c, d) = grayOrder[col]
        return Word4(a, b, c, d)
    }
}
