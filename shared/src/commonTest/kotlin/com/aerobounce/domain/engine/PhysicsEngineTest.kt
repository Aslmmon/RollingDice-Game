package com.aerobounce.domain.engine

import com.aerobounce.domain.model.GameState
import com.aerobounce.domain.model.Platform
import com.aerobounce.domain.model.PlatformType
import com.aerobounce.domain.model.Player
import com.aerobounce.domain.model.Polarity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PhysicsEngineTest {

    @Test
    fun testGravityStepAcceleratesPlayerDownward() {
        val initialPlayer = Player(y = 100f, vy = 0f)
        val state = GameState(player = initialPlayer)

        val nextState = PhysicsEngine.step(state, dt = 1f / 60f)

        assertTrue(nextState.player.vy > 0f)
        assertTrue(nextState.player.y > 100f)
    }

    @Test
    fun testMatchingPolarityTriggersSuperBounce() {
        val cyanPlatform = Platform(
            id = "p_cyan",
            x = 100f,
            y = 300f,
            width = 100f,
            height = 16f,
            type = PlatformType.CYAN_PHASE
        )
        val playerFalling = Player(
            x = 110f,
            y = 295f - 44f,
            vy = 100f,
            polarity = Polarity.CYAN
        )
        val state = GameState(
            player = playerFalling,
            platforms = listOf(cyanPlatform)
        )

        val bouncedState = PhysicsEngine.step(state, dt = 1f / 60f)

        assertEquals(PhysicsEngine.SUPER_BOUNCE_IMPULSE, bouncedState.player.vy)
        assertEquals(2, bouncedState.player.comboMultiplier)
    }

    @Test
    fun testMismatchingPolarityTriggersPenaltyBounceAndCracksPlatform() {
        val cyanPlatform = Platform(
            id = "p_cyan",
            x = 100f,
            y = 300f,
            width = 100f,
            height = 16f,
            type = PlatformType.CYAN_PHASE
        )
        val playerAmber = Player(
            x = 110f,
            y = 295f - 44f,
            vy = 100f,
            polarity = Polarity.AMBER
        )
        val state = GameState(
            player = playerAmber,
            platforms = listOf(cyanPlatform)
        )

        val penaltyState = PhysicsEngine.step(state, dt = 1f / 60f)

        assertEquals(PhysicsEngine.PENALTY_IMPULSE, penaltyState.player.vy)
        assertTrue(penaltyState.platforms.first { it.id == "p_cyan" }.isCracked)
    }

    @Test
    fun testLeftWallCollisionClampsAndBouncesVelocity() {
        val playerAtLeftWall = Player(x = -10f, vx = -500f, width = 32f)
        val state = GameState(player = playerAtLeftWall)

        val nextState = PhysicsEngine.step(state, dt = 1f / 60f, screenWidth = 360f, screenHeight = 640f)

        assertEquals(0f, nextState.player.x)
        assertTrue(nextState.player.vx > 0f) // Velocity bounced back positive!
    }

    @Test
    fun testRightWallCollisionClampsAndBouncesVelocity() {
        val playerAtRightWall = Player(x = 340f, vx = 500f, width = 32f)
        val state = GameState(player = playerAtRightWall)

        val nextState = PhysicsEngine.step(state, dt = 1f / 60f, screenWidth = 360f, screenHeight = 640f)

        assertEquals(328f, nextState.player.x) // 360 - 32 = 328
        assertTrue(nextState.player.vx < 0f) // Velocity bounced back negative!
    }

    @Test
    fun testTogglePlayerPolarity() {
        val state = GameState(player = Player(polarity = Polarity.CYAN))
        val shifted = PhysicsEngine.togglePlayerPolarity(state)
        assertEquals(Polarity.AMBER, shifted.player.polarity)

        val shiftedBack = PhysicsEngine.togglePlayerPolarity(shifted)
        assertEquals(Polarity.CYAN, shiftedBack.player.polarity)
    }
}
