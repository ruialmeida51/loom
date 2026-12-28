package com.eyther.lumbridge.features.account.domain.model

/**
 * One way somebody likes to be paid back.
 *
 * @param value A phone number in international form (+351…), an IBAN in capitals without spaces, a
 * Revolut or PayPal.me username, or free text, by [kind].
 * @param name What its owner calls it, such as "Joint account".
 */
data class PaymentOptionDomain(
    val id: String,
    val kind: PaymentOptionKindDomain,
    val value: String,
    val name: String? = null,
) {
    /**
     * Cleans what people type or paste: spaces and dashes in phone numbers and IBANs, the word IBAN
     * in front of one, a Portuguese number without its +351, a leading @, or a whole revolut.me or
     * paypal.me link.
     */
    fun normalized(): PaymentOptionDomain =
        copy(
            value = when (kind) {
                PaymentOptionKindDomain.MB_WAY -> cleanPhone()
                PaymentOptionKindDomain.IBAN ->
                    value.filter { it.isLetterOrDigit() }.uppercase().removePrefix("IBAN")
                PaymentOptionKindDomain.REVOLUT ->
                    value
                        .trim()
                        .substringAfter("revolut.me/")
                        .removePrefix("@")
                        .trimEnd('/')
                        .lowercase()
                PaymentOptionKindDomain.PAYPAL ->
                    value
                        .trim()
                        .substringAfter("paypal.me/")
                        .removePrefix("@")
                        .substringBefore('/')
                PaymentOptionKindDomain.OTHER -> value.trim()
            },
            name = name?.trim()?.ifEmpty { null },
        )

    /** Whether it has the shape the server accepts. */
    fun isValid(): Boolean =
        (name == null || name.length in 1..MAX_NAME_LENGTH) &&
            when (kind) {
                PaymentOptionKindDomain.MB_WAY -> PHONE.matches(value)
                PaymentOptionKindDomain.IBAN ->
                    IBAN.matches(value) && ibanRemainder() == IBAN_REMAINDER
                PaymentOptionKindDomain.REVOLUT -> REVOLUT.matches(value)
                PaymentOptionKindDomain.PAYPAL -> PAYPAL.matches(value)
                PaymentOptionKindDomain.OTHER -> value.length in 1..MAX_VALUE_LENGTH
            }

    /** The way it is read aloud and typed: +351 912 345 678, an IBAN in fours, @name. */
    fun formatted(): String =
        when (kind) {
            PaymentOptionKindDomain.MB_WAY ->
                if (value.startsWith(PORTUGAL) && value.length == PORTUGUESE_LENGTH)
                    "$PORTUGAL " + grouped(text = value.drop(PORTUGAL.length), size = PHONE_GROUP)
                else value
            PaymentOptionKindDomain.IBAN -> grouped(text = value, size = IBAN_GROUP)
            PaymentOptionKindDomain.REVOLUT -> "@$value"
            PaymentOptionKindDomain.PAYPAL,
            PaymentOptionKindDomain.OTHER,
            -> value
        }

    /** Their page on Revolut or PayPal, null for the other kinds. */
    fun page(): String? =
        when (kind) {
            PaymentOptionKindDomain.REVOLUT -> "https://revolut.me/$value"
            PaymentOptionKindDomain.PAYPAL -> "https://paypal.me/$value"
            PaymentOptionKindDomain.MB_WAY,
            PaymentOptionKindDomain.IBAN,
            PaymentOptionKindDomain.OTHER,
            -> null
        }

    /** Their [page], where PayPal fills in [amount] (major units, e.g. "12.50"). */
    fun link(amount: String?, currency: String): String? =
        if (kind == PaymentOptionKindDomain.PAYPAL && amount != null) "${page()}/$amount$currency"
        else page()

    private fun grouped(text: String, size: Int): String = text.chunked(size).joinToString(" ")

    private fun cleanPhone(): String {
        val digits = value.filter { it.isDigit() || it == '+' }
        return when {
            digits.startsWith("00") -> "+" + digits.drop(2)
            digits.length == PORTUGUESE_DIGITS && digits.first() == '9' -> "$PORTUGAL$digits"
            else -> digits
        }
    }

    // The country and check digits go last and a letter counts as two digits (A is 10). Taking the
    // remainder at every step keeps the number small.
    private fun ibanRemainder(): Int =
        (value.drop(IBAN_PREFIX) + value.take(IBAN_PREFIX)).fold(0) { remainder, symbol ->
            val shift = if (symbol.isDigit()) 10 else 100

            (remainder * shift + symbol.digitToInt(radix = 36)) % IBAN_MODULUS
        }

    companion object {
        const val MAX_NAME_LENGTH = 40
        const val MAX_VALUE_LENGTH = 200
        private const val PORTUGAL = "+351"
        private const val PORTUGUESE_DIGITS = 9
        private const val PORTUGUESE_LENGTH = 13
        private const val PHONE_GROUP = 3
        private const val IBAN_GROUP = 4
        private const val IBAN_PREFIX = 4 // The country and the check digits.
        private const val IBAN_MODULUS = 97
        private const val IBAN_REMAINDER = 1
        private val PHONE = Regex("^\\+[1-9][0-9]{7,14}$")
        private val REVOLUT = Regex("^[a-z0-9][a-z0-9._-]{2,31}$")
        private val PAYPAL = Regex("^[A-Za-z0-9]{1,20}$")
        private val IBAN = Regex("^[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}$")
    }
}
