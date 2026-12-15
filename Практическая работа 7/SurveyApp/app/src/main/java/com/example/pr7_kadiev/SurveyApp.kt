package com.example.pr7_kadiev

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

/** Применяет сохранённую тему (светлая / тёмная) при запуске процесса. */
class SurveyApp : Application() {

    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val mode = prefs.getInt(KEY_NIGHT, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    companion object {
        const val PREFS = "settings"
        const val KEY_NIGHT = "night_mode"
    }
}
