package com.nozcodex.growgreen.data

import android.content.Context
import android.content.SharedPreferences

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("growgreen_prefs", Context.MODE_PRIVATE)

    var hasSeenDisclaimer: Boolean
        get() = prefs.getBoolean("has_seen_disclaimer", false)
        set(value) = prefs.edit().putBoolean("has_seen_disclaimer", value).apply()

    var hasCompletedSetup: Boolean
        get() = prefs.getBoolean("has_completed_setup", false)
        set(value) = prefs.edit().putBoolean("has_completed_setup", value).apply()
}
