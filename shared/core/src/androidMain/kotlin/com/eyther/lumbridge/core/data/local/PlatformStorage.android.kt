package com.eyther.lumbridge.core.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

actual object PlatformStorage {
    private lateinit var context: Context
    val applicationContext: Context
        get() = context

    fun initialize(context: Context) {
        this.context = context.applicationContext
    }

    private val preferences
        get() = context.getSharedPreferences("loom.secure", Context.MODE_PRIVATE)

    // Two first writes at once would each make a key, and only the last one stays.
    @Synchronized
    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val storedKey = keyStore.getKey("loom.storage", null)
        if (storedKey is SecretKey) return storedKey

        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(
                KeyGenParameterSpec.Builder(
                        "loom.storage",
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                    )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build(),
            )
            generateKey()
        }
    }

    actual fun get(key: String): String? {
        val value = preferences.getString(key, null) ?: return null
        return try {
            val parts = value.split(':')
            require(parts.size == 2) { "Not a stored value" }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                key(),
                GCMParameterSpec(128, Base64.decode(parts[0], Base64.NO_WRAP)),
            )
            cipher.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)).decodeToString()
        } catch (error: Exception) {
            if (error.meansValueIsLost()) preferences.edit().remove(key).apply()
            null
        }
    }

    actual fun put(key: String, value: String?) {
        if (value == null) {
            preferences.edit().remove(key).apply()
            return
        }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encoded = Base64.encodeToString(cipher.iv, Base64.NO_WRAP) +
            ":" +
            Base64.encodeToString(cipher.doFinal(value.encodeToByteArray()), Base64.NO_WRAP)
        preferences.edit().putString(key, encoded).apply()
    }
}
