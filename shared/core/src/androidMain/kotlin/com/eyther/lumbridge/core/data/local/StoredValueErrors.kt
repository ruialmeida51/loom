package com.eyther.lumbridge.core.data.local

import android.security.keystore.KeyPermanentlyInvalidatedException
import java.security.InvalidAlgorithmParameterException
import javax.crypto.AEADBadTagException

/**
 * Whether a stored value can never be read again: its key is gone, or it was not written whole. The
 * Keystore also fails for a moment at times, and what it could not read then opens later.
 */
internal fun Exception.meansValueIsLost(): Boolean =
    when (this) {
        is AEADBadTagException,
        is KeyPermanentlyInvalidatedException,
        is InvalidAlgorithmParameterException,
        is IllegalArgumentException,
        -> true
        else -> false
    }
