package com.aerobounce.data.local

import com.russhwolf.settings.Settings

class GameStateDataSource(
    private val settings: Settings = InMemorySettings()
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

class InMemorySettings : Settings {
    private val storage = mutableMapOf<String, Any>()

    override val keys: Set<String> get() = storage.keys
    override val size: Int get() = storage.size

    override fun clear() = storage.clear()
    override fun remove(key: String) { storage.remove(key) }
    override fun hasKey(key: String): Boolean = storage.containsKey(key)

    override fun putInt(key: String, value: Int) { storage[key] = value }
    override fun getInt(key: String, defaultValue: Int): Int = (storage[key] as? Int) ?: defaultValue
    override fun getIntOrNull(key: String): Int? = storage[key] as? Int

    override fun putLong(key: String, value: Long) { storage[key] = value }
    override fun getLong(key: String, defaultValue: Long): Long = (storage[key] as? Long) ?: defaultValue
    override fun getLongOrNull(key: String): Long? = storage[key] as? Long

    override fun putString(key: String, value: String) { storage[key] = value }
    override fun getString(key: String, defaultValue: String): String = (storage[key] as? String) ?: defaultValue
    override fun getStringOrNull(key: String): String? = storage[key] as? String

    override fun putFloat(key: String, value: Float) { storage[key] = value }
    override fun getFloat(key: String, defaultValue: Float): Float = (storage[key] as? Float) ?: defaultValue
    override fun getFloatOrNull(key: String): Float? = storage[key] as? Float

    override fun putDouble(key: String, value: Double) { storage[key] = value }
    override fun getDouble(key: String, defaultValue: Double): Double = (storage[key] as? Double) ?: defaultValue
    override fun getDoubleOrNull(key: String): Double? = storage[key] as? Double

    override fun putBoolean(key: String, value: Boolean) { storage[key] = value }
    override fun getBoolean(key: String, defaultValue: Boolean): Boolean = (storage[key] as? Boolean) ?: defaultValue
    override fun getBooleanOrNull(key: String): Boolean? = storage[key] as? Boolean
}
