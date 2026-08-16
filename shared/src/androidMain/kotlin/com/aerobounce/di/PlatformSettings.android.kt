package com.aerobounce.di

import com.russhwolf.settings.SharedPreferencesSettings
import com.russhwolf.settings.Settings
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

actual fun createSettings(): Settings {
    val context: android.content.Context = object : KoinComponent {
        val ctx: android.content.Context = get()
    }.ctx
    val prefs = context.getSharedPreferences("aerobounce_prefs", android.content.Context.MODE_PRIVATE)
    return SharedPreferencesSettings(prefs)
}
