package com.aerobounce.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Domain repository contract for persisting and retrieving local game state.
 *
 * Implementations live in data/repository/. This interface is platform-neutral.
 * All async operations return [Result] so callers can handle failures explicitly.
 */
interface GameStateRepository {

    /**
     * Returns the all-time highest altitude reached, in meters.
     */
    suspend fun getHighScore(): Float

    /**
     * Persists [altitudeMeters] only if it exceeds the current stored high score.
     */
    suspend fun saveHighScore(altitudeMeters: Float)

    /**
     * Reactive stream of the currently selected avatar skin ID.
     * Emits the current value immediately on collection.
     */
    fun getActiveSkin(): Flow<String>

    /**
     * Persists the given skin [skinId] as the active avatar selection.
     */
    suspend fun setActiveSkin(skinId: String)

    /**
     * Returns how many Emergency Wing Boost consumable tokens the player has remaining.
     */
    suspend fun getReviveBoostTokens(): Int

    /**
     * Decrements the revive token count by 1 if tokens are available.
     * @return true if a token was successfully consumed, false if no tokens remain.
     */
    suspend fun consumeReviveBoostToken(): Boolean
}
