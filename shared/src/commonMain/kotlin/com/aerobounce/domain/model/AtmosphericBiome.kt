package com.aerobounce.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class AtmosphericBiome(
    val title: String,
    val minAltitude: Int,
    val primaryColorHex: String
) {
    CYBER_VOID("Cyber Void", 0, "#0B0B10"),
    SOLAR_FLARE("Solar Flare", 500, "#1A0B1A"),
    GLITCH_STORM("Glitch Storm", 1200, "#051A1F"),
    STRATOSPHERE_REALM("Stratosphere Realm", 2500, "#160520")
}
