package fri.emp.matchpointmobileapp.data

import android.content.Context
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class TokenStorage (context: Context) {
    private val preferences = context.getSharedPreferences(
        "varna seja",
        Context.MODE_PRIVATE
    )
    private val keyAlias = "matchpoint_token_key"

    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        val existingKey = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existingKey != null) return existingKey

        //ce ne obstaja ga generiramo
        val keyGenerator = KeyGenerator.getInstance(
            "AES",
            "AndroidKeyStore"
        )
        val spec = android.security.keystore.KeyGenParameterSpec.Builder(
            keyAlias,
            android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or
                    android.security.keystore.KeyProperties.PURPOSE_DECRYPT
        )//lahko en/decrpyt
            .setBlockModes(
                android.security.keystore.KeyProperties.BLOCK_MODE_GCM
            )//za gcm
            .setEncryptionPaddings(
                android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE
            )
            .setKeySize(256)
            .build()

        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }


    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())

        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        val combined = cipher.iv + encrypted

        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(value: String): String? {
        return try {
            val combined = Base64.decode(value, Base64.NO_WRAP) //brez \n
            val iv = combined.copyOfRange(0,12) //za iv prebrat
            val encrypted = combined.copyOfRange(12, combined.size)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val spec = GCMParameterSpec(128, iv)
            cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), spec)
            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        } catch (e: Exception) {
            null
        }
    }

    fun saveTokens(access: String, refresh: String) {
        preferences.edit()
            .putString("access", encrypt(access))
            .putString("refresh", encrypt(refresh))
            .apply()
    }

    fun getAccessToken(): String? {
        return preferences.getString("access", null)?.let { decrypt(it) }
    }

    fun getRefreshToken(): String? {
        return preferences.getString("refresh", null)?.let { decrypt(it) }
    }

    fun clearTokens() {
        preferences.edit().clear().apply()
    }
}