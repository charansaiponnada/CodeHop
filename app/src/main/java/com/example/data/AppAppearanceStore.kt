package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppAppearanceMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

/**
 * Device-wide persisted Appearance preference (Light / Dark / System).
 */
class AppAppearanceStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _mode = MutableStateFlow(load())
    val mode: StateFlow<AppAppearanceMode> = _mode.asStateFlow()

    fun setMode(next: AppAppearanceMode) {
        if (_mode.value == next) return
        _mode.value = next
        prefs.edit().putString(KEY_APPEARANCE_MODE, next.name).apply()
    }

    private fun load(): AppAppearanceMode {
        val raw = prefs.getString(KEY_APPEARANCE_MODE, AppAppearanceMode.SYSTEM.name)
        return AppAppearanceMode.entries.firstOrNull { it.name == raw }
            ?: AppAppearanceMode.SYSTEM
    }

    companion object {
        private const val PREFS_NAME = "codehop_appearance_prefs"
        private const val KEY_APPEARANCE_MODE = "appearance_mode"
    }
}
