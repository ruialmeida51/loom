package com.eyther.lumbridge.features.receipts.domain.errors

import com.eyther.lumbridge.core.domain.errors.AppError

sealed class ReceiptReadingError(cause: Throwable? = null) : AppError(cause) {
    /** The phone could not read the photo at all, as opposed to finding nothing on it. */
    class UnreadablePhoto(cause: Throwable? = null) : ReceiptReadingError(cause)
}
