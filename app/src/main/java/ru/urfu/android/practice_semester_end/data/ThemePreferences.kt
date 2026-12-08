package ru.urfu.android.practice_semester_end.data

import android.content.Context
import androidx.core.content.edit

class ThemePreferences(context: Context) {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun getDarkTheme(): Boolean? =
        if (preferences.contains(DARK_THEME_KEY)) preferences.getBoolean(DARK_THEME_KEY, false) else null

    fun setDarkTheme(enabled: Boolean) {
        preferences.edit { putBoolean(DARK_THEME_KEY, enabled) }
    }

    private companion object {
        const val DARK_THEME_KEY = "dark_theme"
    }
}
