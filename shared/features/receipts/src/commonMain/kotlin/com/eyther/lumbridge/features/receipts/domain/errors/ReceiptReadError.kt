package com.eyther.lumbridge.features.receipts.domain.errors

import com.eyther.lumbridge.core.domain.errors.AppError

/** The phone could not read the photo at all, as opposed to finding nothing on it. */
class ReceiptReadError(cause: Throwable? = null) : AppError(cause)
