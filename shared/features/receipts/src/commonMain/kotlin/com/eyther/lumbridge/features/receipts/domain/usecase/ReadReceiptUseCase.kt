package com.eyther.lumbridge.features.receipts.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.mapToResult
import com.eyther.lumbridge.features.receipts.domain.datasource.ReceiptReaderDataSource
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptDomain
import kotlinx.datetime.LocalDate
import kotlinx.io.bytestring.ByteString

class ReadReceiptUseCase(private val receiptReaderDataSource: ReceiptReaderDataSource) {
    suspend operator fun invoke(photo: ByteString, today: LocalDate): AppResult<ReceiptDomain> =
        receiptReaderDataSource.read(photo = photo).mapToResult { print ->
            ReceiptDomain.from(print = print, today = today)
        }
}
