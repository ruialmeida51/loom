package com.eyther.lumbridge.core.data.local

import java.io.IOException
import java.security.InvalidAlgorithmParameterException
import java.security.InvalidKeyException
import java.security.KeyStoreException
import java.security.ProviderException
import java.security.UnrecoverableKeyException
import javax.crypto.AEADBadTagException
import javax.crypto.IllegalBlockSizeException
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StoredValueErrorsTest {
    @Test
    fun aKeystoreThatFailsForAMomentKeepsWhatIsStored() {
        val passing = listOf(
            KeyStoreException("busy"),
            ProviderException("busy"),
            UnrecoverableKeyException("busy"),
            InvalidKeyException("busy"),
            IllegalBlockSizeException("busy"),
            IllegalStateException("busy"),
            IOException("busy"),
        )
        for (error in passing) assertFalse(error.meansValueIsLost(), "$error")
    }

    @Test
    fun aValueThatCanNeverBeReadIsForgotten() {
        val lost = listOf(
            AEADBadTagException("another key"),
            InvalidAlgorithmParameterException("no start"),
            IllegalArgumentException("not Base64"),
        )
        for (error in lost) assertTrue(error.meansValueIsLost(), "$error")
    }
}
