package com.aerobounce.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aerobounce.domain.engine.PhysicsEngine
import com.aerobounce.domain.engine.WorldGenerator
import com.aerobounce.domain.model.GameState
import com.aerobounce.domain.model.Player
import com.aerobounce.domain.repository.GameStateRepository
import com.aerobounce.domain.repository.PurchasesRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

/**
 * ViewModel for the game screen. Owns all game state and the fixed-timestep game loop.
 *
 * Exposes [uiState] and emits one-shot [effect]s for navigation, audio, and haptics.
 */
class GameViewModel(
    private val purchasesRepository: PurchasesRepository,
    private val gameStateRepository: GameStateRepository,
) : ViewModel() {

    // -- Persistent UI state (always has a current value) --
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    // -- One-shot effects (navigation, audio, haptics) --
    private val _effect = MutableSharedFlow<GameUiEffect>(extraBufferCapacity = 16)
    val effect: SharedFlow<GameUiEffect> = _effect.asSharedFlow()

    // Tracks real screen dimensions once received from the composable
    private var screenWidthDp: Float = 360f
    private var screenHeightDp: Float = 640f

    // KMP-compatible monotonic clock for real delta-time game loop
    private val timeSource = TimeSource.Monotonic
    private var lastFrameMark = timeSource.markNow()

    init {
        // Subscribe to live entitlement updates from RevenueCat
        viewModelScope.launch {
            purchasesRepository.entitlementsFlow.collect { entitlements ->
                _uiState.update { it.copy(entitlements = entitlements) }
            }
        }
    }

    /**
     * Called once from [GameScreen] with the measured screen dimensions in dp.
     * Initializes the game world after layout is known.
     */
    fun initScreen(widthDp: Float, heightDp: Float, selectedSkin: String) {
        if (screenWidthDp == widthDp && screenHeightDp == heightDp &&
            _uiState.value.gameState.platforms.isNotEmpty()) return

        screenWidthDp = widthDp
        screenHeightDp = heightDp

        val initialPlatforms = WorldGenerator.createInitialPlatforms(widthDp, heightDp)
        val player = Player(
            x = (widthDp - Player().width) / 2f,
            y = heightDp - 180f,
        )
        _uiState.update { it.copy(gameState = GameState(player = player, platforms = initialPlatforms)) }
        startGameLoop()
    }

    // -- Explicit MVVM Public Action Methods --

    fun onTap() = togglePolarity()

    fun onTilt(normalizedX: Float) = applyTilt(normalizedX)

    fun onDrag(targetXDp: Float) = applyDrag(targetXDp)

    fun onPause() {
        _uiState.update { it.copy(isPaused = true) }
    }

    fun onResume() {
        _uiState.update { it.copy(isPaused = false) }
        startGameLoop()
    }

    fun onRestart() = restart()

    fun onUseWingBoost() = handleWingBoost()

    fun onDismissPaywall() {
        _uiState.update { it.copy(showPaywall = false) }
    }

    fun onOpenLocker() = emitEffect(GameUiEffect.NavigateToLocker)

    // -- Game loop --
    private fun startGameLoop() {
        viewModelScope.launch {
            lastFrameMark = timeSource.markNow()
            while (!_uiState.value.gameState.isGameOver && !_uiState.value.isPaused) {
                kotlinx.coroutines.delay(16L)
                val now = timeSource.markNow()
                // Real elapsed delta-time; capped at 33ms (30fps floor) to prevent tunneling
                val dt = (now - lastFrameMark).inWholeMilliseconds.toFloat() / 1000f
                val cappedDt = dt.coerceAtMost(0.033f)
                lastFrameMark = now

                val current = _uiState.value
                val newGameState = PhysicsEngine.step(
                    state = current.gameState,
                    dt = cappedDt,
                    screenWidth = screenWidthDp,
                    screenHeight = screenHeightDp,
                    hasVipPass = current.entitlements.canAccessEndlessSky,
                    tiltX = 0f,
                )
                _uiState.update { it.copy(gameState = newGameState) }

                // Save high score whenever a new personal best is reached
                if (newGameState.altitudeScore > newGameState.highestAltitude) {
                    viewModelScope.launch {
                        gameStateRepository.saveHighScore(newGameState.altitudeScore)
                    }
                }
            }
        }
    }

    // -- Action handlers --
    private fun togglePolarity() {
        if (_uiState.value.gameState.isGameOver) return
        _uiState.update { it.copy(gameState = PhysicsEngine.togglePlayerPolarity(it.gameState)) }
        emitEffect(GameUiEffect.TriggerHaptic(isHeavy = false))
    }

    private fun applyTilt(normalizedX: Float) {
        if (_uiState.value.gameState.isGameOver || _uiState.value.isPaused) return
        val now = timeSource.markNow()
        val dt = (now - lastFrameMark).inWholeMilliseconds.toFloat() / 1000f
        val cappedDt = dt.coerceAtMost(0.033f)
        lastFrameMark = now
        val current = _uiState.value
        _uiState.update {
            it.copy(
                gameState = PhysicsEngine.step(
                    state = current.gameState,
                    dt = cappedDt,
                    screenWidth = screenWidthDp,
                    screenHeight = screenHeightDp,
                    hasVipPass = current.entitlements.canAccessEndlessSky,
                    tiltX = normalizedX,
                )
            )
        }
    }

    private fun applyDrag(targetXDp: Float) {
        if (_uiState.value.gameState.isGameOver) return
        _uiState.update { it.copy(gameState = PhysicsEngine.setPlayerHorizontalTarget(it.gameState, targetXDp)) }
    }

    private fun restart() {
        val initialPlatforms = WorldGenerator.createInitialPlatforms(screenWidthDp, screenHeightDp)
        val player = Player(
            x = (screenWidthDp - Player().width) / 2f,
            y = screenHeightDp - 180f,
        )
        _uiState.update {
            it.copy(
                gameState = GameState(player = player, platforms = initialPlatforms),
                showPaywall = false,
            )
        }
        startGameLoop()
    }

    private fun handleWingBoost() {
        viewModelScope.launch {
            val consumed = gameStateRepository.consumeReviveBoostToken()
            if (consumed) {
                // Revive player above the death line
                _uiState.update { current ->
                    current.copy(
                        gameState = current.gameState.copy(
                            player = current.gameState.player.copy(
                                y = screenHeightDp * 0.5f,
                                vy = PhysicsEngine.SUPER_BOUNCE_IMPULSE,
                            ),
                            isGameOver = false,
                        )
                    )
                }
                emitEffect(GameUiEffect.TriggerHaptic(isHeavy = true))
                startGameLoop()
            } else {
                // No tokens — show paywall
                _uiState.update { it.copy(showPaywall = true) }
                emitEffect(GameUiEffect.OpenPaywall)
            }
        }
    }

    private fun emitEffect(effect: GameUiEffect) {
        viewModelScope.launch { _effect.emit(effect) }
    }
}
