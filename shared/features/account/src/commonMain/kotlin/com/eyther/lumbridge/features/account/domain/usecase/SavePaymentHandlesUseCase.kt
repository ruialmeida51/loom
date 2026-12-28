package com.eyther.lumbridge.features.account.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.account.domain.datasource.PaymentHandlesDataSource
import com.eyther.lumbridge.features.account.domain.errors.AccountError
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain

class SavePaymentHandlesUseCase(private val paymentHandlesDataSource: PaymentHandlesDataSource) {
    suspend operator fun invoke(handles: PaymentHandlesDomain): AppResult<PaymentHandlesDomain> {
        val clean = handles.copy(options = handles.options.map { it.normalized() })
        val wrong = clean.options.firstOrNull { !it.isValid() }
        return when (wrong?.kind) {
            null -> paymentHandlesDataSource.save(handles = clean)
            PaymentOptionKindDomain.IBAN -> AppResult.Failure(AccountError.InvalidIban())
            PaymentOptionKindDomain.MB_WAY -> AppResult.Failure(AccountError.InvalidPhone())
            PaymentOptionKindDomain.REVOLUT,
            PaymentOptionKindDomain.PAYPAL,
            PaymentOptionKindDomain.OTHER,
            -> AppResult.Failure(AccountError.InvalidPaymentHandle())
        }
    }
}
