package com.eyther.lumbridge.features.account.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.account.domain.datasource.PaymentHandlesDataSource
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import kotlinx.coroutines.CompletableDeferred

/** Keeps one person's payment details, as the server does. */
internal class FakePaymentHandlesDataSource(
    var stored: PaymentHandlesDomain?,
) : PaymentHandlesDataSource {
    var loadFailure: AppResult.Failure? = null
    var saveFailure: AppResult.Failure? = null
    var saveCalls = 0

    // Holds back the answer to a read that has already looked at what was stored.
    var readGate: CompletableDeferred<Unit>? = null

    override suspend fun get(
        userIds: Collection<String>,
    ): AppResult<List<PaymentHandlesDomain>> =
        (loadFailure ?: AppResult.Success(listOfNotNull(stored).filter { it.userId in userIds }))
            .also { readGate?.await() }

    override suspend fun save(handles: PaymentHandlesDomain): AppResult<PaymentHandlesDomain> {
        saveCalls++
        saveFailure?.let { return it }
        stored = if (handles.isEmpty) null else handles
        return AppResult.Success(handles)
    }
}
