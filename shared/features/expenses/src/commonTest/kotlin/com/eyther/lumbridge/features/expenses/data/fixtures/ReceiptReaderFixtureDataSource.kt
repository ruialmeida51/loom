package com.eyther.lumbridge.features.expenses.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.receipts.domain.datasource.ReceiptReaderDataSource
import com.eyther.lumbridge.features.receipts.domain.errors.ReceiptReadingError
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptLineDomain
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptPrintDomain
import kotlinx.coroutines.CompletableDeferred
import kotlinx.io.bytestring.ByteString

/** Reads [rows] off any photo, or fails when there are none. */
class ReceiptReaderFixtureDataSource : ReceiptReaderDataSource {
    var rows: List<String>? = null
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun read(photo: ByteString): AppResult<ReceiptPrintDomain> {
        gate?.await()
        val printed = rows ?: return AppResult.Failure(ReceiptReadingError.UnreadablePhoto())
        return AppResult.Success(
            ReceiptPrintDomain(
                lines = printed.mapIndexed { index, text ->
                    val y = index * 40.0
                    ReceiptLineDomain(
                        text = text,
                        startX = 0.0,
                        startY = y,
                        endX = 300.0,
                        endY = y,
                        height = 20.0,
                    )
                },
            ),
        )
    }
}
