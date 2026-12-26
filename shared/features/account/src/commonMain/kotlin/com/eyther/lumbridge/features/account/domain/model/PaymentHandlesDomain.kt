package com.eyther.lumbridge.features.account.domain.model

/**
 * How someone likes to be paid back, each optional: an MB Way phone number in international
 * form (+351…), a Revolut username, a PayPal.me username and an IBAN in capitals without spaces.
 * Shared only with housemates.
 */
data class PaymentHandlesDomain(
    val userId: String,
    val mbwayPhone: String? = null,
    val revolutUsername: String? = null,
    val paypalUsername: String? = null,
    val iban: String? = null,
) {
    val isEmpty: Boolean = mbwayPhone == null &&
        revolutUsername == null &&
        paypalUsername == null &&
        iban == null

    /**
     * Cleans what people type or paste: spaces and dashes in phone numbers and IBANs, the word IBAN
     * in front of one, a Portuguese number without its +351, a leading @, or a whole revolut.me or
     * paypal.me link.
     */
    fun normalized(): PaymentHandlesDomain =
        copy(
            mbwayPhone = mbwayPhone
                ?.filter { it.isDigit() || it == '+' }
                ?.let { digits ->
                    when {
                        digits.isEmpty() -> null
                        digits.startsWith("00") -> "+" + digits.drop(2)
                        digits.startsWith("+") -> digits
                        digits.length == PORTUGUESE_DIGITS && digits.first() == '9' ->
                            "+351$digits"
                        else -> digits
                    }
                },
            revolutUsername = revolutUsername
                ?.trim()
                ?.substringAfter("revolut.me/")
                ?.removePrefix("@")
                ?.trimEnd('/')
                ?.lowercase()
                ?.ifEmpty { null },
            paypalUsername = paypalUsername
                ?.trim()
                ?.substringAfter("paypal.me/")
                ?.removePrefix("@")
                ?.substringBefore('/')
                ?.ifEmpty { null },
            iban = iban
                ?.filter { it.isLetterOrDigit() }
                ?.uppercase()
                ?.removePrefix("IBAN")
                ?.ifEmpty { null },
        )

    /** Whether each set value has the shape the server accepts. */
    fun isValid(): Boolean =
        (mbwayPhone == null || PHONE.matches(mbwayPhone)) &&
            (revolutUsername == null || REVOLUT.matches(revolutUsername)) &&
            (paypalUsername == null || PAYPAL.matches(paypalUsername)) &&
            hasValidIban()

    /** Whether the IBAN, when set, has the right shape and check digits that add up. */
    fun hasValidIban(): Boolean =
        iban == null || (IBAN.matches(iban) && ibanRemainder(iban) == IBAN_REMAINDER)

    /** A PayPal.me link that opens with [amount] (major units, e.g. "12.50") filled in. */
    fun paypalLink(amount: String, currency: String): String? =
        paypalUsername?.let { "https://paypal.me/$it/$amount$currency" }

    /** Their PayPal.me page, where the person paying types the amount. */
    fun paypalProfileLink(): String? = paypalUsername?.let { "https://paypal.me/$it" }

    fun revolutLink(): String? = revolutUsername?.let { "https://revolut.me/$it" }

    /** The IBAN in groups of four, the way it is printed and read aloud. */
    fun formattedIban(): String? = iban?.chunked(IBAN_GROUP)?.joinToString(separator = " ")

    // The country and check digits go last and a letter counts as two digits (A is 10). Taking the
    // remainder at every step keeps the number small.
    private fun ibanRemainder(iban: String): Int =
        (iban.drop(IBAN_PREFIX) + iban.take(IBAN_PREFIX)).fold(0) { remainder, symbol ->
            val value = symbol.digitToInt(radix = 36)
            val shift = if (symbol.isDigit()) 10 else 100

            (remainder * shift + value) % IBAN_MODULUS
        }

    private companion object {
        const val PORTUGUESE_DIGITS = 9
        const val IBAN_GROUP = 4
        const val IBAN_PREFIX = 4 // The country and the check digits.
        const val IBAN_MODULUS = 97
        const val IBAN_REMAINDER = 1
        val PHONE = Regex("^\\+[1-9][0-9]{7,14}$")
        val REVOLUT = Regex("^[a-z0-9][a-z0-9._-]{2,31}$")
        val PAYPAL = Regex("^[A-Za-z0-9]{1,20}$")
        val IBAN = Regex("^[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}$")
    }
}
