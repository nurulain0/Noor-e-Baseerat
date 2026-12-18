package com.noorebaseerat.zainab

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import org.json.JSONObject

/** Device-local credentials protected by Android Keystore AES-256/GCM. */
class GeminiCredentialStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("noor_gemini_credentials_v3", Context.MODE_PRIVATE)
    private val alias = "com.noorebaseerat.zainab.gemini.v3"
    private val entry = "encrypted_config"

    data class RestoreResult(val config: GeminiConfig, val warning: String? = null)

    private fun keyStore(): KeyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private fun secret(create: Boolean): SecretKey {
        val existing = keyStore().getKey(alias, null) as? SecretKey
        if (existing != null) return existing
        check(create) { "Saved credential key is unavailable" }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build())
        }.generateKey()
    }

    @Synchronized fun save(config: GeminiConfig) {
        require(config.key.isNotBlank()) { "Enter an API key first." }
        require(config.model.matches(Regex("[A-Za-z0-9._-]+"))) { "Enter a valid Gemini model ID." }
        val plaintext = JSONObject().put("key", config.key.trim()).put("model", config.model.trim()).put("enabled", config.enabled)
            .toString().toByteArray(Charsets.UTF_8)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secret(true))
        val payload = JSONObject().put("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .put("data", Base64.encodeToString(cipher.doFinal(plaintext), Base64.NO_WRAP))
        check(prefs.edit().putString(entry, payload.toString()).commit()) { "Could not save settings." }
    }

    @Synchronized fun restore(): RestoreResult {
        return try {
            val raw = prefs.getString(entry, null) ?: return RestoreResult(GeminiConfig())
            val payload = JSONObject(raw)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secret(false), GCMParameterSpec(128, Base64.decode(payload.getString("iv"), Base64.NO_WRAP)))
            val data = JSONObject(String(cipher.doFinal(Base64.decode(payload.getString("data"), Base64.NO_WRAP)), Charsets.UTF_8))
            val restored = GeminiConfig(data.getString("key"), data.getString("model"), data.getBoolean("enabled"))
            require(restored.key.isNotBlank() && restored.model.matches(Regex("[A-Za-z0-9._-]+")))
            RestoreResult(restored)
        } catch (_: Exception) {
            RestoreResult(GeminiConfig(), "Saved Gemini settings could not be restored. Remove or save a new key. Offline mode is active.")
        }
    }

    @Synchronized fun clear() {
        check(prefs.edit().remove(entry).commit()) { "Could not remove saved settings." }
        keyStore().deleteEntry(alias)
    }
}
