package com.aerobounce.data.repository

import app.cash.turbine.test
import com.aerobounce.data.InMemorySettings
import com.aerobounce.data.local.GameStateDataSource
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameStateRepositoryTest {

    private val settings = InMemorySettings()
    private val dataSource = GameStateDataSource(settings)
    private lateinit var repository: GameStateRepositoryImpl

    @BeforeTest
    fun setup() {
        repository = GameStateRepositoryImpl(dataSource, settings)
    }

    @Test
    fun saveHighScore_onlyUpdatesIfGreaterThanCurrent() = runTest {
        assertEquals(0f, repository.getHighScore())

        repository.saveHighScore(100f)
        assertEquals(100f, repository.getHighScore())

        repository.saveHighScore(50f)
        assertEquals(100f, repository.getHighScore())

        repository.saveHighScore(250f)
        assertEquals(250f, repository.getHighScore())
    }

    @Test
    fun getActiveSkin_emitsDefaultAndUpdatesWhenChanged() = runTest {
        repository.getActiveSkin().test {
            assertEquals("neon_runner", awaitItem())

            repository.setActiveSkin("cyber_phoenix")
            assertEquals("cyber_phoenix", awaitItem())
        }
    }

    @Test
    fun consumeReviveBoostToken_decrementsUntilZero() = runTest {
        val initialTokens = repository.getReviveBoostTokens()

        repeat(initialTokens) {
            assertTrue(repository.consumeReviveBoostToken())
        }

        assertEquals(0, repository.getReviveBoostTokens())
        assertFalse(repository.consumeReviveBoostToken())
    }
}
