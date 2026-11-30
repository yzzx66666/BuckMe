package com.example.buckme.utils

import com.example.buckme.R

enum class MascotStage(
    val stageName: String,
    val minPercent: Float,
    val maxPercent: Float,
    val drawableResId: Int
) {
    POOR("穷光蛋", 0f, 10f, R.drawable.mascot_poor),
    STRUGGLING("努力攒钱", 10f, 30f, R.drawable.mascot_struggling),
    NEUTRAL("逐渐充实", 30f, 60f, R.drawable.mascot_neutral),
    NEAR_GOAL("接近目标", 60f, 100f, R.drawable.mascot_near_goal),
    GOAL_REACHED("目标达成", 100f, Float.MAX_VALUE, R.drawable.mascot_goal_reached)
}

object MascotUtils {

    fun calculateProgressPercentage(savedAmountCents: Long, targetAmountCents: Long): Float {
        if (targetAmountCents <= 0) return 0f
        if (savedAmountCents <= 0) return 0f
        return (savedAmountCents.toDouble() / targetAmountCents.toDouble() * 100.0).toFloat()
    }

    fun getMascotStage(savedAmountCents: Long, targetAmountCents: Long): MascotStage {
        val percentage = calculateProgressPercentage(savedAmountCents, targetAmountCents)
        return when {
            percentage < 10f -> MascotStage.POOR
            percentage < 30f -> MascotStage.STRUGGLING
            percentage < 60f -> MascotStage.NEUTRAL
            percentage < 100f -> MascotStage.NEAR_GOAL
            else -> MascotStage.GOAL_REACHED
        }
    }

    fun calculateRemainingCents(savedAmountCents: Long, targetAmountCents: Long): Long {
        val diff = targetAmountCents - savedAmountCents
        return if (diff < 0) 0L else diff
    }

    fun calculateSurplusCents(savedAmountCents: Long, targetAmountCents: Long): Long {
        val surplus = savedAmountCents - targetAmountCents
        return if (surplus > 0) surplus else 0L
    }
}
