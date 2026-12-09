package com.rifat.shadowmodmenu

import android.content.Context
import android.content.SharedPreferences

object FeatureManager {
    private const val PREFS_NAME = "rifat_features"
    private const val KEY_ZOOM = "feature_zoom"
    private const val KEY_FULLBRIGHT = "feature_fullbright"

    private fun getPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isZoomEnabled(context: Context): Boolean = getPrefs(context).getBoolean(KEY_ZOOM, false)
    fun setZoomEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_ZOOM, enabled).apply()
    }

    fun isFullbrightEnabled(context: Context): Boolean = getPrefs(context).getBoolean(KEY_FULLBRIGHT, false)
    fun setFullbrightEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_FULLBRIGHT, enabled).apply()
    }
}
