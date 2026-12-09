package com.rifat.shadowmodmenu

import android.content.Context
import android.content.SharedPreferences

object SettingsManager {
    private const val PREFS_NAME = "rifat_shadow_prefs"
    private const val KEY_FLOATING_X = "floating_x"
    private const val KEY_FLOATING_Y = "floating_y"

    private fun getPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveFloatingPosition(context: Context, x: Int, y: Int) {
        getPrefs(context).edit().putInt(KEY_FLOATING_X, x).putInt(KEY_FLOATING_Y, y).apply()
    }

    fun getFloatingX(context: Context): Int = getPrefs(context).getInt(KEY_FLOATING_X, 100)
    fun getFloatingY(context: Context): Int = getPrefs(context).getInt(KEY_FLOATING_Y, 300)
}
