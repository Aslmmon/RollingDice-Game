package com.aerobounce.domain.engine

import com.aerobounce.domain.model.AtmosphericBiome
import com.aerobounce.domain.model.FloatingText
import com.aerobounce.domain.model.GameState
import com.aerobounce.domain.model.Platform
import com.aerobounce.domain.model.PlatformType
import com.aerobounce.domain.model.Player
import com.aerobounce.domain.model.Polarity
import com.aerobounce.domain.model.SuperBounceParticle
import kotlin.random.Random

object PhysicsEngine {

    // --- SPEED & PHYSICS TUNING CONSTANTS ---
    const val TILT_STEERING_SPEED = 500f   // Horizontal speed multiplier (Lower = Slower, Higher = Faster)
    const val JUMP_IMPULSE = -680f         // Standard jump height velocity
    const val SUPER_BOUNCE_IMPULSE = -950f // Super-bounce matching color jump height
    const val PENALTY_IMPULSE = -350f       // Wrong color penalty jump height
    const val GRAVITY = 980f               // Downward gravitational acceleration (dp/s^2)
    const val CAMERA_UPPER_THRESHOLD = 0.45f

    fun step(
        state: GameState,
        dt: Float = 1f / 60f,
        screenWidth: Float = 360f,
        screenHeight: Float = 640f,
        hasVipPass: Boolean = false,
        tiltX: Float = 0f
    ): GameState {
        if (state.isGameOver || state.isPaused) return state

        var player = state.player

        // 1. Apply Horizontal Steering (Controlled by TILT_STEERING_SPEED)
        var vx = if (tiltX != 0f) tiltX * TILT_STEERING_SPEED else player.vx
        val nvy = player.vy + GRAVITY * dt
        var nx = player.x + vx * dt
        var ny = player.y + nvy * dt

        // 2. Solid Wall Collision (Left & Right Screen Boundaries)
        val maxX = (screenWidth - player.width).coerceAtLeast(0f)
        if (nx <= 0f) {
            nx = 0f
            vx = -vx * 0.4f // Elastic wall bounce off left wall
        } else if (nx >= maxX) {
            nx = maxX
            vx = -vx * 0.4f // Elastic wall bounce off right wall
        }

        player = player.copy(x = nx, y = ny, vx = vx, vy = nvy)

        // 3. Platform Collision & Super Bounce Shockwave Particle Resolution
        var updatedPlatforms = state.platforms.toMutableList()
        val newParticles = state.superBounceParticles.mapNotNull { p ->
            if (p.radius < p.maxRadius) p.copy(radius = p.radius + 140f * dt, alpha = (p.alpha - 2.5f * dt).coerceAtLeast(0f)) else null
        }.toMutableList()

        val newTexts = state.floatingTexts.mapNotNull { t ->
            if (t.alpha > 0.1f) t.copy(y = t.y - 50f * dt, alpha = t.alpha - 1.8f * dt) else null
        }.toMutableList()

        var combo = player.comboMultiplier
        var screenShake = (state.screenShakeOffset * 0.85f)

        if (nvy > 0f) {
            val playerFeetPrev = state.player.y + player.height
            val playerFeetCurr = ny + player.height

            for (i in updatedPlatforms.indices) {
                val p = updatedPlatforms[i]
                if (p.isShattered) continue

                val isOverlappingX = (nx + player.width >= p.x) && (nx <= p.x + p.width)
                val isIntersectingY = playerFeetPrev <= p.y + 4f && playerFeetCurr >= p.y

                if (isOverlappingX && isIntersectingY) {
                    when (p.type) {
                        PlatformType.STATIC_NEUTRAL -> {
                            player = player.copy(vy = JUMP_IMPULSE)
                        }
                        PlatformType.CYAN_PHASE, PlatformType.AMBER_PHASE -> {
                            val isMatch = player.polarity == p.polarity
                            if (isMatch) {
                                combo += 1
                                player = player.copy(vy = SUPER_BOUNCE_IMPULSE, comboMultiplier = combo)

                                val colorHex = if (player.polarity == Polarity.CYAN) "#00F0FF" else "#FFB300"
                                newParticles.add(
                                    SuperBounceParticle(
                                        id = "p_${Random.nextInt()}",
                                        x = p.x + p.width / 2f,
                                        y = p.y,
                                        colorHex = colorHex
                                    )
                                )
                                newTexts.add(
                                    FloatingText(
                                        id = "t_${Random.nextInt()}",
                                        text = "${combo}x SUPER JUMP!",
                                        x = p.x,
                                        y = p.y - 20f
                                    )
                                )
                                screenShake = 10f
                            } else {
                                combo = 1
                                player = player.copy(vy = PENALTY_IMPULSE, comboMultiplier = 1)
                                updatedPlatforms[i] = p.copy(isCracked = true)
                            }
                        }
                        PlatformType.MOVING_CLOUD -> {
                            player = player.copy(vy = JUMP_IMPULSE)
                        }
                        PlatformType.SHATTERING_GLASS -> {
                            updatedPlatforms[i] = p.copy(isShattered = true)
                        }
                    }
                    break
                }
            }
        }

        // 4. Update Moving Cloud Positions
        updatedPlatforms = updatedPlatforms.map { p ->
            if (p.type == PlatformType.MOVING_CLOUD) {
                var newX = p.x + p.moveSpeed * dt
                var newSpeed = p.moveSpeed
                if (newX <= 10f || newX + p.width >= screenWidth - 10f) {
                    newSpeed = -newSpeed
                    newX = newX.coerceIn(10f, screenWidth - p.width - 10f)
                }
                p.copy(x = newX, moveSpeed = newSpeed)
            } else {
                p
            }
        }.toMutableList()

        // 5. Camera Scroll & Altitude Accumulation
        var currentAltitude = state.altitudeScore
        val cameraThresholdY = screenHeight * CAMERA_UPPER_THRESHOLD

        if (player.y < cameraThresholdY) {
            val deltaY = cameraThresholdY - player.y
            player = player.copy(y = cameraThresholdY)
            currentAltitude += deltaY

            updatedPlatforms = updatedPlatforms.map { p ->
                p.copy(y = p.y + deltaY)
            }.toMutableList()
        }

        var recycledPlatforms = updatedPlatforms.filter { it.y < screenHeight + 50f }.toMutableList()
        val highestPlatformY = recycledPlatforms.minOfOrNull { it.y } ?: 0f

        if (recycledPlatforms.size < 8 && highestPlatformY > -200f) {
            val newY = highestPlatformY - (70f + Random.nextInt(0, 40))
            val newX = Random.nextInt(10, (screenWidth - 90f).toInt().coerceAtLeast(11)).toFloat()
            recycledPlatforms.add(
                WorldGenerator.generateNewPlatform("p_gen_${recycledPlatforms.size}_${Random.nextInt(1000, 9999)}", newX, newY)
            )
        }

        val isCeilingReached = !hasVipPass && currentAltitude >= 2500f
        val isGameOver = player.y > screenHeight + 60f || isCeilingReached

        val currentBiome = when {
            currentAltitude >= 2500f -> AtmosphericBiome.STRATOSPHERE_REALM
            currentAltitude >= 1200f -> AtmosphericBiome.GLITCH_STORM
            currentAltitude >= 500f -> AtmosphericBiome.SOLAR_FLARE
            else -> AtmosphericBiome.CYBER_VOID
        }

        val newHighest = maxOf(state.highestAltitude, currentAltitude)

        return state.copy(
            altitudeScore = currentAltitude,
            highestAltitude = newHighest,
            energyShards = (currentAltitude / 10f).toInt(),
            player = player,
            platforms = recycledPlatforms,
            biome = currentBiome,
            superBounceParticles = newParticles,
            floatingTexts = newTexts,
            screenShakeOffset = screenShake,
            isGameOver = isGameOver,
            isCeilingReachedInFreeMode = isCeilingReached
        )
    }

    fun togglePlayerPolarity(state: GameState): GameState {
        val newPolarity = state.player.polarity.toggle()
        return state.copy(player = state.player.copy(polarity = newPolarity))
    }

    fun setPlayerHorizontalTarget(state: GameState, targetX: Float): GameState {
        val dx = targetX - state.player.x
        val vx = (dx * 10f).coerceIn(-500f, 500f)
        return state.copy(player = state.player.copy(vx = vx, x = targetX))
    }
}
