package com.eyther.lumbridge.games.upstairs.domain.number

private const val BASE = 1_000_000_000
private const val DIGITS = 9
private const val LEADING = 3

/**
 * A whole number from 0 up, of any size and always exact. Scores multiply on and on, and would
 * soon be too big for a Long and wrong as a Double.
 */
class WholeNumber private constructor(private val parts: IntArray) : Comparable<WholeNumber> {

    operator fun plus(other: WholeNumber): WholeNumber {
        val sum = IntArray(maxOf(parts.size, other.parts.size) + 1)
        var carry = 0L
        for (place in sum.indices) {
            carry += part(place) + other.part(place)
            sum[place] = (carry % BASE).toInt()
            carry /= BASE
        }
        return of(sum)
    }

    operator fun plus(other: Int): WholeNumber = this + wholeNumber(other)

    /** Never less than nothing. */
    operator fun minus(other: WholeNumber): WholeNumber {
        if (other >= this) return Zero
        val rest = parts.copyOf()
        for (place in rest.indices) {
            rest[place] -= other.part(place)
            if (rest[place] < 0) {
                rest[place] += BASE
                rest[place + 1]--
            }
        }
        return of(rest)
    }

    operator fun times(other: WholeNumber): WholeNumber {
        val product = IntArray(parts.size + other.parts.size)
        for (place in parts.indices) {
            var carry = 0L
            for (otherPlace in other.parts.indices) {
                carry += product[place + otherPlace] +
                    parts[place].toLong() * other.parts[otherPlace]
                product[place + otherPlace] = (carry % BASE).toInt()
                carry /= BASE
            }
            product[place + other.parts.size] = carry.toInt()
        }
        return of(product)
    }

    operator fun times(other: Int): WholeNumber = this * wholeNumber(other)

    /** Rounds down. */
    operator fun div(by: Int): WholeNumber {
        val result = IntArray(parts.size)
        var rest = 0L
        for (place in parts.indices.reversed()) {
            rest = rest * BASE + parts[place]
            result[place] = (rest / by).toInt()
            rest %= by
        }
        return of(result)
    }

    /** How much of [whole] this is, for a bar. */
    fun partOf(whole: WholeNumber): Float {
        val skipped = (maxOf(parts.size, whole.parts.size) - LEADING).coerceAtLeast(0)
        return (leading(skipped) / whole.leading(skipped)).toFloat()
    }

    override fun compareTo(other: WholeNumber): Int {
        if (parts.size != other.parts.size) return parts.size.compareTo(other.parts.size)
        for (place in parts.indices.reversed()) {
            if (parts[place] != other.parts[place]) {
                return parts[place].compareTo(other.parts[place])
            }
        }
        return 0
    }

    override fun equals(other: Any?): Boolean =
        other is WholeNumber && parts.contentEquals(other.parts)

    override fun hashCode(): Int = parts.contentHashCode()

    /** Every digit, with nothing between them. */
    override fun toString(): String {
        if (parts.isEmpty()) return "0"
        val rest = parts.dropLast(1).reversed()
        return parts.last().toString() +
            rest.joinToString(separator = "") { it.toString().padStart(DIGITS, '0') }
    }

    private fun part(place: Int): Int = if (place < parts.size) parts[place] else 0

    private fun leading(skipped: Int): Double {
        var value = 0.0
        for (place in parts.lastIndex downTo skipped) value = value * BASE + parts[place]
        return value
    }

    companion object {
        val Zero = WholeNumber(IntArray(0))

        /** Null unless [text] is only digits. */
        fun read(text: String): WholeNumber? {
            if (text.isEmpty() || text.any { it !in '0'..'9' }) return null
            val parts = text.reversed().chunked(DIGITS) { it.reversed().toString().toInt() }
            return of(parts.toIntArray())
        }

        // The highest part is never 0, so that equal numbers are equal.
        private fun of(parts: IntArray): WholeNumber {
            var size = parts.size
            while (size > 0 && parts[size - 1] == 0) size--
            return WholeNumber(if (size == parts.size) parts else parts.copyOf(size))
        }

        internal fun from(value: Int): WholeNumber = of(intArrayOf(value % BASE, value / BASE))
    }
}

/** @param value from 0 up. */
fun wholeNumber(value: Int): WholeNumber = WholeNumber.from(value)
