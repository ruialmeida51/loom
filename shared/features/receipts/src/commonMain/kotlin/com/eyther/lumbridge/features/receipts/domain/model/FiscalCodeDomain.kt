package com.eyther.lumbridge.features.receipts.domain.model

import kotlinx.datetime.LocalDate

/**
 * The QR code Portuguese receipts must carry: fields such as "F:20261227" between asterisks. F is
 * the day and O the total with tax. D is the kind of paper, NC being money given back.
 */
internal data class FiscalCodeDomain(
    val totalMinor: Long?,
    val day: LocalDate?,
    val refund: Boolean,
) {
    companion object {
        private val Total = Regex("""(\d{1,9})\.(\d{2})""")
        private val Day = Regex("""(\d{4})(\d{2})(\d{2})""")
        private const val REFUND = "NC"

        fun parse(text: String): FiscalCodeDomain? {
            val fields = text
                .split('*')
                .associate { it.substringBefore(':').trim() to it.substringAfter(':', "").trim() }
            val isReceipt = listOf("A", "F", "O").all { fields[it].orEmpty().isNotEmpty() }
            if (!isReceipt) return null
            return FiscalCodeDomain(
                totalMinor = fields["O"]?.let { Total.matchEntire(it) }?.minorUnits(),
                day = fields["F"]?.let { Day.matchEntire(it) }?.day(),
                refund = fields["D"] == REFUND,
            )
        }

        private fun MatchResult.minorUnits(): Long {
            val (whole, cents) = destructured
            return whole.toLong() * 100 + cents.toLong()
        }

        private fun MatchResult.day(): LocalDate? {
            val (year, month, day) = destructured
            return LocalDate.orNull(year = year.toInt(), month = month.toInt(), day = day.toInt())
        }
    }
}
