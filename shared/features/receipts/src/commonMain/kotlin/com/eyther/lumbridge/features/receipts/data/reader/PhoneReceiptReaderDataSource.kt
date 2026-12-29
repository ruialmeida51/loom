package com.eyther.lumbridge.features.receipts.data.reader

import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.receipts.domain.datasource.ReceiptReaderDataSource
import com.eyther.lumbridge.features.receipts.domain.errors.ReceiptReadingError
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptPrintDomain
import kotlinx.io.bytestring.ByteString

/** The photo stays on the phone: nothing here has a way to the network. */
class PhoneReceiptReaderDataSource : ReceiptReaderDataSource {
    override suspend fun read(photo: ByteString): AppResult<ReceiptPrintDomain> =
        safeApiCall(mapError = { ReceiptReadingError.UnreadablePhoto(cause = it) }) {
            readPrint(photo = photo.toByteArray())
        }
}
