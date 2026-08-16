package com.dungeondice.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Die(
    val id: String,
    val value: Int = 1,
    val isLocked: Boolean = false,
    val isAssigned: Boolean = false
) {
    init {
        require(value in 1..6) { "Die value must be between 1 and 6" }
    }
}
