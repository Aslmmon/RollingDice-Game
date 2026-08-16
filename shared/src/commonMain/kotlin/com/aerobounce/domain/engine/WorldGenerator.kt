package com.aerobounce.domain.engine

import com.aerobounce.domain.model.Platform
import com.aerobounce.domain.model.PlatformType
import kotlin.random.Random

object WorldGenerator {

    fun createInitialPlatforms(screenWidth: Float = 360f, screenHeight: Float = 640f): List<Platform> {
        val list = mutableListOf<Platform>()
        // Base ground platform
        list.add(
            Platform(
                id = "p_base",
                x = (screenWidth - 120f) / 2f,
                y = screenHeight - 60f,
                width = 120f,
                height = 16f,
                type = PlatformType.STATIC_NEUTRAL
            )
        )

        var currentY = screenHeight - 140f
        var index = 1
        while (currentY > -screenHeight) {
            val type = rollPlatformType()
            val width = if (type == PlatformType.SHATTERING_GLASS) 80f else 90f
            val x = Random.nextFloat() * (screenWidth - width).coerceAtLeast(10f)
            val moveSpeed = if (type == PlatformType.MOVING_CLOUD) 60f else 0f

            list.add(
                Platform(
                    id = "p_$index",
                    x = x,
                    y = currentY,
                    width = width,
                    height = 16f,
                    type = type,
                    moveSpeed = moveSpeed
                )
            )
            currentY -= Random.nextFloat() * 40f + 70f
            index++
        }
        return list
    }

    fun generateNewPlatform(id: String, x: Float, y: Float): Platform {
        val type = rollPlatformType()
        val moveSpeed = if (type == PlatformType.MOVING_CLOUD) 60f else 0f
        return Platform(
            id = id,
            x = x,
            y = y,
            width = 90f,
            height = 16f,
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
