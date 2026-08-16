package com.aerobounce.presentation.game

import app.cash.turbine.test
import com.aerobounce.data.FakePurchasesRepository
import com.aerobounce.data.InMemorySettings
import com.aerobounce.data.local.GameStateDataSource
import com.aerobounce.data.repository.GameStateRepositoryImpl
import com.aerobounce.domain.model.Polarity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakePurchasesRepo = FakePurchasesRepository()
    private val fakeSettings = InMemorySettings()
    private val fakeDataSource = GameStateDataSource(fakeSettings)
    private val gameStateRepo = GameStateRepositoryImpl(fakeDataSource, fakeSettings)

    private lateinit var viewModel: GameViewModel

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = GameViewModel(fakePurchasesRepo, gameStateRepo)
        viewModel.initScreen(360f, 640f, "neon_runner")
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun gameViewModel_initialState_hasValidDefaults() = runTest {
        val current = viewModel.uiState.value
        assertEquals(Polarity.CYAN, current.gameState.player.polarity)
        assertEquals(0f, current.gameState.altitudeScore)
    }

    @Test
    fun gameViewModel_onTap_togglesPlayerPolarityAndEmitsHapticEffect() = runTest {
        viewModel.uiState.test {
            val initial = awaitItem()
            assertEquals(Polarity.CYAN, initial.gameState.player.polarity)

            viewModel.onTap()
            val updated = awaitItem()
            assertEquals(Polarity.AMBER, updated.gameState.player.polarity)
        }

        viewModel.effect.test {
            viewModel.onTap()
            val effect = awaitItem()
            assertIs<GameUiEffect.TriggerHaptic>(effect)
        }
    }

    @Test
    fun gameViewModel_onRestart_resetsGameState() = runTest {
        viewModel.onTap()
        viewModel.onRestart()

        val state = viewModel.uiState.value
        assertEquals(Polarity.CYAN, state.gameState.player.polarity)
        assertEquals(0f, state.gameState.altitudeScore)
    }

    @Test
    fun gameViewModel_onWingBoost_consumesTokenWhenAvailable() = runTest {
        val initialTokens = gameStateRepo.getReviveBoostTokens()
        assertTrue(initialTokens > 0)

        viewModel.onUseWingBoost()
        testDispatcher.scheduler.advanceUntilIdle()

        val remainingTokens = gameStateRepo.getReviveBoostTokens()
        assertEquals(initialTokens - 1, remainingTokens)
    }
}
