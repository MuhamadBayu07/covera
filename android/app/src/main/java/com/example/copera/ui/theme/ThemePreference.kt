
package com.example.copera.ui.theme

import android.content.Context
import android.content.SharedPreferences

enum class CoperaThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

class ThemePreference(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(
            PREFERENCE_NAME,
            Context.MODE_PRIVATE
        )

    fun getThemeMode(): CoperaThemeMode {
        val savedMode = preferences.getString(
            KEY_THEME_MODE,
            CoperaThemeMode.SYSTEM.name
        )

        return try {
            CoperaThemeMode.valueOf(
                savedMode ?: CoperaThemeMode.SYSTEM.name
            )
        } catch (exception: IllegalArgumentException) {
            CoperaThemeMode.SYSTEM
        }
    }

    fun saveThemeMode(mode: CoperaThemeMode) {
        preferences.edit()
            .putString(KEY_THEME_MODE, mode.name)
            .apply()
    }

    companion object {
        private const val PREFERENCE_NAME =
            "copera_theme_preferences"

        private const val KEY_THEME_MODE =
            "theme_mode"
    }
}