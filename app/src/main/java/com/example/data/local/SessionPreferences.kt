package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "protrack_session_prefs")

enum class AppBackgroundTheme(
    val displayName: String,
    val subtitle: String
) {
    SKY_CLOUDS("Sky & Clouds", "Classic blue sky with white clouds & waves"),
    COOKERY_KITCHEN("Cookery (Pang-Luto)", "Warm kitchen sky with chef hat & cooking utensils"),
    TLE_WORKSHOP("TLE Workshop (Pang-TLE)", "TLE skills studio with tools, needlework & recipe icons"),
    EMERALD_WAVES("JH Green Waves", "Fresh emerald & school green gradient"),
    ROYAL_OCEAN("Royal Ocean", "Deep ocean blue sky & vibrant waves"),
    SUNSET_GLOW("Warm Sunset", "Golden peach sky with warm clouds"),
    LAVENDER_BREEZE("Soft Lavender", "Calm pastel violet sky & waves"),
    CLEAN_WHITE("Minimal White", "Clean bright white with subtle waves");

    companion object {
        fun fromRaw(raw: String?): AppBackgroundTheme =
            entries.firstOrNull { it.name == raw } ?: SKY_CLOUDS
    }
}

data class LocalSession(
    val signedInLocally: Boolean = false,
    val role: UserRole = UserRole.TEACHER,
    val displayName: String = "Ma'am Elena Cruz",
    val emailOrCode: String = "",
    val section: String = "Grade 11 - TechPro",
    val autoSyncEnabled: Boolean = true,
    val oneHourAlertEnabled: Boolean = true,
    val thirtyMinAlertEnabled: Boolean = true,
    val tenMinAlertEnabled: Boolean = true,
    val backgroundTheme: AppBackgroundTheme = AppBackgroundTheme.SKY_CLOUDS,
    val teacherPhotoUri: String = "",
    val studentPhotoUri: String = ""
) {
    val activePhotoUri: String
        get() = if (role == UserRole.TEACHER) teacherPhotoUri else studentPhotoUri
}

class SessionPreferences(private val context: Context) {
    private object Keys {
        val SIGNED_IN = booleanPreferencesKey("signed_in_locally")
        val ROLE = stringPreferencesKey("role")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val EMAIL_OR_CODE = stringPreferencesKey("email_or_code")
        val SECTION = stringPreferencesKey("section")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync")
        val ALERT_1H = booleanPreferencesKey("alert_1h")
        val ALERT_30M = booleanPreferencesKey("alert_30m")
        val ALERT_10M = booleanPreferencesKey("alert_10m")
        val BG_THEME = stringPreferencesKey("background_theme")
        val TEACHER_PHOTO_URI = stringPreferencesKey("teacher_photo_uri")
        val STUDENT_PHOTO_URI = stringPreferencesKey("student_photo_uri")
    }

    val sessionFlow: Flow<LocalSession> = context.sessionDataStore.data.map { prefs ->
        LocalSession(
            signedInLocally = prefs[Keys.SIGNED_IN] ?: false,
            role = UserRole.fromRaw(prefs[Keys.ROLE]),
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Ma'am Elena Cruz",
            emailOrCode = prefs[Keys.EMAIL_OR_CODE] ?: "",
            section = prefs[Keys.SECTION] ?: "Grade 11 - TechPro",
            autoSyncEnabled = prefs[Keys.AUTO_SYNC] ?: true,
            oneHourAlertEnabled = prefs[Keys.ALERT_1H] ?: true,
            thirtyMinAlertEnabled = prefs[Keys.ALERT_30M] ?: true,
            tenMinAlertEnabled = prefs[Keys.ALERT_10M] ?: true,
            backgroundTheme = AppBackgroundTheme.fromRaw(prefs[Keys.BG_THEME]),
            teacherPhotoUri = prefs[Keys.TEACHER_PHOTO_URI] ?: "",
            studentPhotoUri = prefs[Keys.STUDENT_PHOTO_URI] ?: ""
        )
    }

    suspend fun saveSession(
        role: UserRole,
        displayName: String,
        emailOrCode: String,
        section: String
    ) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.SIGNED_IN] = true
            prefs[Keys.ROLE] = role.name
            prefs[Keys.DISPLAY_NAME] = displayName
            prefs[Keys.EMAIL_OR_CODE] = emailOrCode
            prefs[Keys.SECTION] = section
        }
    }

    suspend fun updateProfile(role: UserRole, displayName: String, section: String, photoUri: String? = null) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = displayName
            prefs[Keys.SECTION] = section
            if (photoUri != null) {
                if (role == UserRole.TEACHER) {
                    prefs[Keys.TEACHER_PHOTO_URI] = photoUri
                } else {
                    prefs[Keys.STUDENT_PHOTO_URI] = photoUri
                }
            }
        }
    }

    suspend fun updateLoginIdentifier(emailOrCode: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.EMAIL_OR_CODE] = emailOrCode
        }
    }

    suspend fun updateSettings(
        autoSync: Boolean,
        oneHour: Boolean,
        thirtyMin: Boolean,
        tenMin: Boolean
    ) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.AUTO_SYNC] = autoSync
            prefs[Keys.ALERT_1H] = oneHour
            prefs[Keys.ALERT_30M] = thirtyMin
            prefs[Keys.ALERT_10M] = tenMin
        }
    }

    suspend fun updateBackgroundTheme(theme: AppBackgroundTheme) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.BG_THEME] = theme.name
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.SIGNED_IN] = false
        }
    }
}
