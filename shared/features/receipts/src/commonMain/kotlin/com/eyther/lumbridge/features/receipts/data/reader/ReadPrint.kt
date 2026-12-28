package com.eyther.lumbridge.features.receipts.data.reader

import com.eyther.lumbridge.features.receipts.domain.model.ReceiptPrintDomain

/**
 * Reads the text and the QR codes of an upright JPEG with the phone's own reader. Throws when the
 * picture can't be read; a picture without text gives an empty print.
 */
internal expect suspend fun readPrint(photo: ByteArray): ReceiptPrintDomain

internal const val UNREADABLE_PHOTO = "The photo could not be decoded."
