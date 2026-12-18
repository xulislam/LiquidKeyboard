package com.liquidkeyboard

import android.content.Context
import android.content.SharedPreferences

object ThemeManager {
    private const val PREFS_NAME = "liquid_keyboard_prefs"
    private const val KEY_THEME = "selected_theme"

    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getCurrentTheme(context: Context): KeyboardTheme {
        val id = prefs(context).getString(KEY_THEME, KeyboardTheme.LIQUID_GLASS.id)
            ?: KeyboardTheme.LIQUID_GLASS.id
        return KeyboardTheme.fromId(id)
    }

    fun setTheme(context: Context, theme: KeyboardTheme) {
        prefs(context).edit().putString(KEY_THEME, theme.id).apply()
    }
}
