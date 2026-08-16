package com.aerobounce.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Polarity {
    CYAN,
    AMBER;

    fun toggle(): Polarity = if (this == CYAN) AMBER else CYAN
}
