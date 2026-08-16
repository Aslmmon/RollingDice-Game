package com.aerobounce.data.repository

import com.aerobounce.data.local.GameStateDataSource
import com.aerobounce.domain.repository.GameStateRepository
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Implementation of [GameStateRepository] backed by [GameStateDataSource] and Multiplatform [Settings].
 * Live state streams use [MutableStateFlow] for reactive updates across the app.
 */
class GameStateRepositoryImpl(
    private val dataSource: GameStateDataSource,
    private val settings: Settings,
) : GameStateRepository {

    private val _activeSkinFlow = MutableStateFlow(
        settings.getString(KEY_ACTIVE_SKIN, "neon_runner")
    )

    private val _reviveTokensFlow = MutableStateFlow(
        settings.getInt(KEY_REVIVE_TOKENS, 3)
    )

    override suspend fun getHighScore(): Float {
        return dataSource.getHighestAltitude()
    }

    override suspend fun saveHighScore(altitudeMeters: Float) {
        dataSource.saveHighestAltitude(altitudeMeters)
    }

    override fun getActiveSkin(): Flow<String> {
        return _activeSkinFlow.asStateFlow()
    }

    override suspend fun setActiveSkin(skinId: String) {
        settings.putString(KEY_ACTIVE_SKIN, skinId)
        _activeSkinFlow.value = skinId
    }

    override suspend fun getReviveBoostTokens(): Int {
        return _reviveTokensFlow.value
    }

    override suspend fun consumeReviveBoostToken(): Boolean {
        val current = _reviveTokensFlow.value
        if (current <= 0) return false
        val next = current - 1
        settings.putInt(KEY_REVIVE_TOKENS, next)
        _reviveTokensFlow.value = next
        return true
    }

    companion object {
        private const val KEY_ACTIVE_SKIN = "key_active_skin"
        private const val KEY_REVIVE_TOKENS = "key_revive_tokens"
    }
}
