package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "apna_movers_prefs")

enum class AppLanguage(val code: String, val displayName: String) {
    EN("EN", "English"),
    HI("HI", "हिन्दी")
}

class SessionPreferences(private val context: Context) {
    private val keyLoggedInUserId = longPreferencesKey("logged_in_user_id")
    private val keyLoggedInAdminId = longPreferencesKey("logged_in_admin_id")
    private val keyAppLanguage = stringPreferencesKey("app_language")

    val loggedInUserId: Flow<Long?> = context.sessionDataStore.data.map { prefs ->
        val id = prefs[keyLoggedInUserId] ?: -1L
        if (id > 0L) id else null
    }

    val loggedInAdminId: Flow<Long?> = context.sessionDataStore.data.map { prefs ->
        val id = prefs[keyLoggedInAdminId] ?: -1L
        if (id > 0L) id else null
    }

    val appLanguage: Flow<AppLanguage> = context.sessionDataStore.data.map { prefs ->
        when (prefs[keyAppLanguage]) {
            AppLanguage.HI.code -> AppLanguage.HI
            else -> AppLanguage.EN
        }
    }

    suspend fun setLoggedInUser(userId: Long?) {
        context.sessionDataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(keyLoggedInUserId)
            } else {
                prefs[keyLoggedInUserId] = userId
            }
        }
    }

    suspend fun setLoggedInAdmin(adminId: Long?) {
        context.sessionDataStore.edit { prefs ->
            if (adminId == null) {
                prefs.remove(keyLoggedInAdminId)
            } else {
                prefs[keyLoggedInAdminId] = adminId
            }
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.sessionDataStore.edit { prefs ->
            prefs[keyAppLanguage] = language.code
        }
    }
}
