package com.nozcodex.growgreen.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class AppPreferences(context: Context) {
    
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "growgreen_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val publicPrefs: SharedPreferences = context.getSharedPreferences("growgreen_public", Context.MODE_PRIVATE)

    var hasSeenDisclaimer: Boolean
        get() = publicPrefs.getBoolean("has_seen_disclaimer", false)
        set(value) = publicPrefs.edit().putBoolean("has_seen_disclaimer", value).apply()

    var hasCompletedSetup: Boolean
        get() = publicPrefs.getBoolean("has_completed_setup", false)
        set(value) = publicPrefs.edit().putBoolean("has_completed_setup", value).apply()

    var userPin: String?
        get() = prefs.getString("user_pin", null)
        set(value) = prefs.edit().putString("user_pin", value).apply()
}
