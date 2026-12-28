package com.eyther.lumbridge.features.account.domain.model

/** How someone likes to be paid back, their favourite first. Shared only with housemates. */
data class PaymentHandlesDomain(
    val userId: String,
    val options: List<PaymentOptionDomain> = emptyList(),
) {
    val isEmpty: Boolean = options.isEmpty()

    companion object {
        const val MAX_OPTIONS = 20
    }
}
