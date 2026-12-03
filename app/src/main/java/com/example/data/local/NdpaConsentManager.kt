package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class NdpaConsentState(
    val isConsentAccepted: Boolean = false,
    val outcomeBenchmarkConsent: Boolean = false,
    val acceptedAtEpochMs: Long? = null,
    val policyVersion: String = NdpaConsentManager.CURRENT_POLICY_VERSION
)

/**
 * Hardware-backed Android KeyStore AES-256-GCM cipher helper for protecting sensitive local consent
 * and session preference records, with a deterministic fallback when running under JVM test
 * environments without AndroidKeyStore TEE hardware.
 */
object EncryptedPreferenceCipher {
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "proclarity_ndpa_consent_aes_key"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128

    private fun getOrCreateKey(): SecretKey? = runCatching {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return@runCatching existing

        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER).run {
            init(spec)
            generateKey()
        }
    }.getOrNull()

    fun encrypt(plainText: String): String {
        val key = getOrCreateKey() ?: return "PLAIN:${Base64.encodeToString(plainText.toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP)}"
        return runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
            val encrypted = Base64.encodeToString(
                cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8)),
                Base64.NO_WRAP
            )
            "GCM:$iv:$encrypted"
        }.getOrElse {
            "PLAIN:${Base64.encodeToString(plainText.toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP)}"
        }
    }

    fun decrypt(encoded: String?): String? {
        if (encoded.isNullOrBlank()) return null
        if (encoded.startsWith("PLAIN:")) {
            return runCatching {
                val raw = Base64.decode(encoded.removePrefix("PLAIN:"), Base64.NO_WRAP)
                String(raw, StandardCharsets.UTF_8)
            }.getOrNull()
        }
        if (encoded.startsWith("GCM:")) {
            val parts = encoded.removePrefix("GCM:").split(":", limit = 2)
            if (parts.size != 2) return null
            val key = getOrCreateKey() ?: return null
            return runCatching {
                val iv = Base64.decode(parts[0], Base64.NO_WRAP)
                val cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP)
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
                String(cipher.doFinal(cipherBytes), StandardCharsets.UTF_8)
            }.getOrNull()
        }
        return null
    }
}

class NdpaConsentManager(
    context: Context,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _consentState = MutableStateFlow(loadPersistedState())
    val consentState: StateFlow<NdpaConsentState> = _consentState.asStateFlow()

    private fun loadPersistedState(): NdpaConsentState {
        val decrypted = EncryptedPreferenceCipher.decrypt(prefs.getString(KEY_CONSENT_RECORD, null))
            ?: return NdpaConsentState()
        val parts = decrypted.split("|")
        if (parts.size < 4) return NdpaConsentState()
        return NdpaConsentState(
            isConsentAccepted = parts[0].toBooleanStrictOrNull() ?: false,
            outcomeBenchmarkConsent = parts[1].toBooleanStrictOrNull() ?: false,
            acceptedAtEpochMs = parts[2].toLongOrNull(),
            policyVersion = parts[3]
        )
    }

    fun acceptConsent(outcomeBenchmarkConsent: Boolean): NdpaConsentState {
        val now = clockMs()
        val updated = NdpaConsentState(
            isConsentAccepted = true,
            outcomeBenchmarkConsent = outcomeBenchmarkConsent,
            acceptedAtEpochMs = now,
            policyVersion = CURRENT_POLICY_VERSION
        )
        val serialized = "${updated.isConsentAccepted}|${updated.outcomeBenchmarkConsent}|${updated.acceptedAtEpochMs}|${updated.policyVersion}"
        prefs.edit()
            .putString(KEY_CONSENT_RECORD, EncryptedPreferenceCipher.encrypt(serialized))
            .apply()
        _consentState.value = updated
        return updated
    }

    fun revokeConsent() {
        prefs.edit().remove(KEY_CONSENT_RECORD).apply()
        _consentState.value = NdpaConsentState()
    }

    companion object {
        const val PREFS_NAME = "proclarity_ndpa_consent_prefs"
        private const val KEY_CONSENT_RECORD = "ndpa_2023_encrypted_record"
        const val CURRENT_POLICY_VERSION = "NDPA-2023-v1.0"
    }
}
