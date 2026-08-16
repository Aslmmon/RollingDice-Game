package com.aerobounce.domain.engine

import com.aerobounce.domain.model.Platform
import com.aerobounce.domain.model.PlatformType
import kotlin.random.Random

object WorldGenerator {

    fun createInitialPlatforms(screenWidth: Float = 360f, screenHeight: Float = 640f): List<Platform> {
        val list = mutableListOf<Platform>()
        // Base starting platform - centered
        val baseWidth = (screenWidth * 0.45f).coerceIn(120f, 180f)
        list.add(
            Platform(
                id = "p_base",
                x = (screenWidth - baseWidth) / 2f,
                y = screenHeight - 70f,
                width = baseWidth,
                height = 18f,
                type = PlatformType.STATIC_NEUTRAL
            )
        )

        var currentY = screenHeight - 150f
        var index = 1
        while (currentY > -screenHeight) {
            val type = rollPlatformType()
            val width = if (type == PlatformType.SHATTERING_GLASS) 85f else 105f
            val x = Random.nextFloat() * (screenWidth - width - 20f).coerceAtLeast(10f) + 10f
            val moveSpeed = if (type == PlatformType.MOVING_CLOUD) 75f else 0f

            list.add(
                Platform(
                    id = "p_$index",
                    x = x,
                    y = currentY,
                    width = width,
                    height = 18f,
                    type = type,
                    moveSpeed = moveSpeed
                )
            )
            currentY -= Random.nextFloat() * 45f + 75f
            index++
        }
        return list
    }

    fun generateNewPlatform(id: String, x: Float, y: Float, platformWidth: Float = 105f): Platform {
        val type = rollPlatformType()
        val moveSpeed = if (type == PlatformType.MOVING_CLOUD) 75f else 0f
        return Platform(
            id = id,
            x = x,
            y = y,
            width = platformWidth,
            height = 18f,
            type = type,
            moveSpeed = moveSpeed
        )
    }

    private fun rollPlatformType(random: Random = Random): PlatformType {
        val roll = random.nextInt(1, 101)
        return when {
            roll <= 40 -> PlatformType.STATIC_NEUTRAL
            roll <= 60 -> PlatformType.CYAN_PHASE
            roll <= 80 -> PlatformType.AMBER_PHASE
            roll <= 90 -> PlatformType.MOVING_CLOUD
            else -> PlatformType.SHATTERING_GLASS
        }
    }
}
