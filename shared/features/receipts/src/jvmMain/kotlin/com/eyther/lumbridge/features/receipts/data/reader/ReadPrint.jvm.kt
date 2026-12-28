package com.eyther.lumbridge.features.receipts.data.reader

import com.eyther.lumbridge.features.receipts.domain.model.ReceiptPrintDomain

/** A computer has no reader of its own, so there the form is filled in by hand. */
internal actual suspend fun readPrint(photo: ByteArray): ReceiptPrintDomain = ReceiptPrintDomain()
