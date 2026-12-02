package uz.cyber.alu4bit.engine


enum class Bit {
    ZERO,
    ONE;

    fun isHigh(): Boolean = this == ONE
    fun toChar(): Char = if (this == ONE) '1' else '0'
    fun toIntBit(): Int = if (this == ONE) 1 else 0

    companion object {
        fun fromIntBit(value: Int): Bit = if ((value and 1) == 1) ONE else ZERO
        fun fromBoolean(value: Boolean): Bit = if (value) ONE else ZERO
    }
}


data class Word4(
    val b3: Bit,
    val b2: Bit,
    val b1: Bit,
    val b0: Bit
) {
    operator fun get(index: Int): Bit = when (index) {
        0 -> b0
        1 -> b1
        2 -> b2
        3 -> b3
        else -> throw IndexOutOfBoundsException("Word4 index must be in 0..3, got $index")
    }

    fun withBit(index: Int, value: Bit): Word4 = when (index) {
        0 -> copy(b0 = value)
        1 -> copy(b1 = value)
        2 -> copy(b2 = value)
        3 -> copy(b3 = value)
        else -> throw IndexOutOfBoundsException("Word4 index must be in 0..3, got $index")
    }

    fun toBinaryString(): String = "${b3.toChar()}${b2.toChar()}${b1.toChar()}${b0.toChar()}"

    fun toBracketString(): String = "[${b3.toChar()}][${b2.toChar()}][${b1.toChar()}][${b0.toChar()}]"

    fun toUnsignedInt(): Int =
        (b3.toIntBit() shl 3) or (b2.toIntBit() shl 2) or (b1.toIntBit() shl 1) or b0.toIntBit()

    fun toSignedInt(): Int {
        val u = toUnsignedInt()
        return if (b3 == Bit.ONE) u - 16 else u
    }

    fun toHexChar(): Char {
        val u = toUnsignedInt()
        return if (u < 10) ('0' + u) else ('A' + (u - 10))
    }

    companion object {
        val ZERO = Word4(Bit.ZERO, Bit.ZERO, Bit.ZERO, Bit.ZERO)

        fun fromUnsignedInt(value: Int): Word4 = Word4(
            b3 = Bit.fromIntBit(value ushr 3),
            b2 = Bit.fromIntBit(value ushr 2),
            b1 = Bit.fromIntBit(value ushr 1),
            b0 = Bit.fromIntBit(value)
        )
    }
}
