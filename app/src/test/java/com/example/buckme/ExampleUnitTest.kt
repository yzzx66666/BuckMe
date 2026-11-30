package com.example.buckme

import com.example.buckme.utils.AmountFormatter
import com.example.buckme.utils.MascotStage
import com.example.buckme.utils.MascotUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Local unit tests for Buckme core money & mascot-progress logic.
 *
 * NOTE: These are instrumented at the logic level only (no Android framework
 * dependencies), so they can run on the host JVM.
 */
class ExampleUnitTest {

    @Test
    fun amountFormatter_formatsAndParsesCorrectly() {
        assertEquals("$100.00", AmountFormatter.formatCentsToCurrency(10000L))
        assertEquals("$5,000.00", AmountFormatter.formatCentsToCurrency(500000L))
        assertEquals("-$45.00", AmountFormatter.formatCentsToCurrency(-4500L))
        assertEquals("$0.00", AmountFormatter.formatCentsToCurrency(0L))

        assertEquals(10000L, AmountFormatter.parseCurrencyToCents("100"))
        assertEquals(10050L, AmountFormatter.parseCurrencyToCents("100.5"))
        assertEquals(500000L, AmountFormatter.parseCurrencyToCents("5,000.00"))
        assertNull(AmountFormatter.parseCurrencyToCents(""))
        assertNull(AmountFormatter.parseCurrencyToCents("abc"))
        assertNull(AmountFormatter.parseCurrencyToCents("100.123"))
    }

    @Test
    fun mascotStage_switchesAtCorrectThresholds() {
        val target = 500000L // $5,000.00

        assertEquals(MascotStage.POOR, MascotUtils.getMascotStage(0L, target))
        assertEquals(MascotStage.STRUGGLING, MascotUtils.getMascotStage(75000L, target))   // 15%
        assertEquals(MascotStage.NEUTRAL, MascotUtils.getMascotStage(200000L, target))     // 40%
        assertEquals(MascotStage.NEAR_GOAL, MascotUtils.getMascotStage(400000L, target))   // 80%
        assertEquals(MascotStage.GOAL_REACHED, MascotUtils.getMascotStage(500000L, target))// 100%
        assertEquals(MascotStage.GOAL_REACHED, MascotUtils.getMascotStage(600000L, target))// 120%

        assertEquals(100000L, MascotUtils.calculateSurplusCents(600000L, target))
        assertEquals(0L, MascotUtils.calculateRemainingCents(600000L, target))
    }

    @Test
    fun progress_handlesZeroTargetSafely() {
        assertEquals(0f, MascotUtils.calculateProgressPercentage(1000L, 0L), 0.001f)
        assertEquals(MascotStage.POOR, MascotUtils.getMascotStage(1000L, 0L))
        assertEquals(0L, MascotUtils.calculateRemainingCents(1000L, 0L))
    }
}
