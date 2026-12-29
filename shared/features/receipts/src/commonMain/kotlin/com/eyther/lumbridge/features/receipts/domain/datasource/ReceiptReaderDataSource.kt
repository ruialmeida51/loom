package com.eyther.lumbridge.features.receipts.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptPrintDomain
import kotlinx.io.bytestring.ByteString

/** Reads a photo on the phone itself. The photo is not sent anywhere for it. */
interface ReceiptReaderDataSource {
    suspend fun read(photo: ByteString): AppResult<ReceiptPrintDomain>
}
