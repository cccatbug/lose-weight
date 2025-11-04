package com.loseweight.util

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "lose_weight_prefs"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_HEIGHT = "height"
        private const val KEY_PARTNER_ID = "partner_id"
    }

    fun saveUserId(userId: String) {
        prefs.edit().putString(KEY_USER_ID, userId).apply()
    }

    fun getUserId(): String? {
        return prefs.getString(KEY_USER_ID, null)
    }

    fun saveUsername(username: String) {
        prefs.edit().putString(KEY_USERNAME, username).apply()
    }

    fun getUsername(): String? {
        return prefs.getString(KEY_USERNAME, null)
    }

    fun saveHeight(height: Double) {
        prefs.edit().putFloat(KEY_HEIGHT, height.toFloat()).apply()
    }

    fun getHeight(): Double? {
        val height = prefs.getFloat(KEY_HEIGHT, -1f)
        return if (height > 0) height.toDouble() else null
    }

    fun savePartnerId(partnerId: String) {
        prefs.edit().putString(KEY_PARTNER_ID, partnerId).apply()
    }

    fun getPartnerId(): String? {
        return prefs.getString(KEY_PARTNER_ID, null)
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}

