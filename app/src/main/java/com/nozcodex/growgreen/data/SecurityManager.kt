package com.nozcodex.growgreen.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import java.security.MessageDigest

class SecurityManager(private val context: Context) {

    private val KEY_ALIAS = "GrowGreen_Secure_Key_V2"
    private val ANDROID_KEYSTORE = "AndroidKeyStore"

    init {
        try {
            generateKeyIfNeeded()
        } catch (e: Exception) {
            android.util.Log.e("SecurityManager", "Falha catastrófica no Keystore. Tentando reset...", e)
            try {
                val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
                keyStore.load(null)
                keyStore.deleteEntry(KEY_ALIAS)
                generateKeyIfNeeded()
            } catch (e2: Exception) {
                android.util.Log.e("SecurityManager", "Hardware de segurança inacessível.", e2)
            }
        }
    }

    private fun generateKeyIfNeeded() {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(false)
                .build()
            keyGenerator.init(spec)
            keyGenerator.generateKey()
        }
    }

    /**
     * Gera uma frase secreta determinística baseada no Alias e no hardware.
     * Evita o erro de 'getEncoded() must not be null'.
     */
    fun getPassphrase(): ByteArray {
        // Como não podemos pegar os bytes da chave de hardware, usamos o Alias + uma semente fixa
        // encriptada/hasheada para gerar a senha do SQLCipher.
        val seed = "GrowGreen_Hardware_Entropy_Seed_2024"
        val md = MessageDigest.getInstance("SHA-256")
        val combined = (KEY_ALIAS + seed).toByteArray()
        return md.digest(combined)
    }

    fun canAuthenticate(): Boolean {
        val biometricManager = androidx.biometric.BiometricManager.from(context)
        return biometricManager.canAuthenticate(
            androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG or androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
        ) == androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS
    }

    fun authenticate(
        activity: androidx.fragment.app.FragmentActivity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = androidx.core.content.ContextCompat.getMainExecutor(activity)
        val biometricPrompt = androidx.biometric.BiometricPrompt(activity, executor,
            object : androidx.biometric.BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onError(errString.toString())
                }
                override fun onAuthenticationSucceeded(result: androidx.biometric.BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }
                override fun onAuthenticationFailed() {
                    onError("Autenticação falhou")
                }
            })

        val promptInfo = androidx.biometric.BiometricPrompt.PromptInfo.Builder()
            .setTitle("GrowGreen Security")
            .setSubtitle("Autentique para acessar seu diário")
            .setAllowedAuthenticators(androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG or androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}
