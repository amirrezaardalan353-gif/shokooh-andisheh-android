package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.ByteBuffer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

interface SessionTokenStore {
    fun saveSession(token: String, expiresAtMillis: Long = System.currentTimeMillis() + SecureTokenStorage.DEFAULT_TTL_MILLIS)
    fun getValidToken(): String?
    fun clearSession()
}

/**
 * Stores the mobile session Bearer token encrypted with an Android Keystore AES-256-GCM key.
 * Passwords are never stored anywhere in local storage.
 */
class SecureTokenStorage(context: Context) : SessionTokenStore {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Synchronized
    override fun saveSession(token: String, expiresAtMillis: Long) {
        if (token.isBlank()) return
        val payload = ByteBuffer.allocate(8 + token.toByteArray(Charsets.UTF_8).size)
            .putLong(expiresAtMillis)
            .put(token.toByteArray(Charsets.UTF_8))
            .array()

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(payload)

        prefs.edit()
            .putString(KEY_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
            .putString(KEY_CIPHER, Base64.encodeToString(ciphertext, Base64.NO_WRAP))
            .apply()
    }

    @Synchronized
    override fun getValidToken(): String? {
        val ivB64 = prefs.getString(KEY_IV, null) ?: return null
        val cipherB64 = prefs.getString(KEY_CIPHER, null) ?: return null
        return try {
            val iv = Base64.decode(ivB64, Base64.NO_WRAP)
            val ciphertext = Base64.decode(cipherB64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            val plain = cipher.doFinal(ciphertext)
            if (plain.size <= 8) {
                clearSession()
                return null
            }
            val buffer = ByteBuffer.wrap(plain)
            val expiresAt = buffer.long
            if (System.currentTimeMillis() >= expiresAt) {
                clearSession()
                return null
            }
            val tokenBytes = ByteArray(buffer.remaining())
            buffer.get(tokenBytes)
            String(tokenBytes, Charsets.UTF_8).takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            clearSession()
            null
        }
    }

    @Synchronized
    override fun clearSession() {
        prefs.edit()
            .remove(KEY_IV)
            .remove(KEY_CIPHER)
            .apply()
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "shokooh_mobile_token_aes_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
        private const val PREFS_NAME = "shokooh_secure_session"
        private const val KEY_IV = "session_iv"
        private const val KEY_CIPHER = "session_cipher"
        const val DEFAULT_TTL_MILLIS = 12L * 60L * 60L * 1000L // 12 hours
    }
}
