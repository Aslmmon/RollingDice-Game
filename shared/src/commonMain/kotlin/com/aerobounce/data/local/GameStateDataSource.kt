package com.aerobounce.data.local

import com.russhwolf.settings.Settings

class GameStateDataSource(
    private val settings: Settings
) {
    fun saveHighestAltitude(altitude: Float) {
        val currentHigh = settings.getFloat(KEY_HIGHEST_ALTITUDE, 0f)
        if (altitude > currentHigh) {
            settings.putFloat(KEY_HIGHEST_ALTITUDE, altitude)
        }
    }

    fun getHighestAltitude(): Float {
        return settings.getFloat(KEY_HIGHEST_ALTITUDE, 0f)
    }

    fun saveEnergyShards(shards: Int) {
        settings.putInt(KEY_ENERGY_SHARDS, shards)
    }

    fun getEnergyShards(): Int {
        return settings.getInt(KEY_ENERGY_SHARDS, 0)
    }

    companion object {
        private const val KEY_HIGHEST_ALTITUDE = "key_highest_altitude"
        private const val KEY_ENERGY_SHARDS = "key_energy_shards"
    }
}
