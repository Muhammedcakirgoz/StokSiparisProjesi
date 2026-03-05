package com.finans.finansstoktakip.utils

import android.content.Context
import android.content.SharedPreferences

class TokenManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    fun saveAuthData(token: String, username: String, role: String) {
        prefs.edit().apply {
            putString(Constants.KEY_TOKEN, token)
            putString(Constants.KEY_USERNAME, username)
            putString(Constants.KEY_ROLE, role)
            apply()
        }
    }

    fun getToken(): String? = prefs.getString(Constants.KEY_TOKEN, null)

    fun getUsername(): String? = prefs.getString(Constants.KEY_USERNAME, null)

    fun getRole(): String? = prefs.getString(Constants.KEY_ROLE, null)

    fun isLoggedIn(): Boolean = getToken() != null

    fun isAdmin(): Boolean = getRole() == "ROLE_ADMIN"

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
