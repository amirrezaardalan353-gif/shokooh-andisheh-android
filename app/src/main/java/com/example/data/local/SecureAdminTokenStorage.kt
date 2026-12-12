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

/** Admin credentials are stored separately from student sessions. */
class SecureAdminTokenStorage(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Synchronized
    fun save(token: String, expiresAtMillis: Long) {
        if (token.isBlank()) return
        val bytes = token.toByteArray(Charsets.UTF_8)
        val payload = ByteBuffer.allocate(8 + bytes.size).putLong(expiresAtMillis).put(bytes).array()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key())
        prefs.edit()
            .putString(IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString(DATA, Base64.encodeToString(cipher.doFinal(payload), Base64.NO_WRAP))
            .apply()
    }

    @Synchronized
    fun getValidToken(): String? {
        val ivText = prefs.getString(IV, null) ?: return null
        val dataText = prefs.getString(DATA, null) ?: return null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, Base64.decode(ivText, Base64.NO_WRAP)))
            val plain = cipher.doFinal(Base64.decode(dataText, Base64.NO_WRAP))
            if (plain.size <= 8) return clearAndNull()
            val buffer = ByteBuffer.wrap(plain)
            if (System.currentTimeMillis() >= buffer.long) return clearAndNull()
            val token = ByteArray(buffer.remaining()).also(buffer::get)
            String(token, Charsets.UTF_8).takeIf { it.isNotBlank() } ?: clearAndNull()
        } catch (_: Exception) {
            clearAndNull()
        }
    }

    @Synchronized
    fun clear() {
        prefs.edit().remove(IV).remove(DATA).apply()
    }

    private fun clearAndNull(): String? {
        clear()
        return null
    }

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    companion object {
        private const val PREFS = "shokooh_secure_admin_session"
        private const val KEY_ALIAS = "shokooh_admin_token_aes_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV = "admin_iv"
        private const val DATA = "admin_cipher"
    }
}