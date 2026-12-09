package com.avs.sea.battle.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionAreaTest {

    @Test
    fun theNewGameStripIs44dpAtTheNormalFontSize() {
        assertEquals(44.dp, actionAreaHeight(fontScale = 1f))
    }

    @Test
    fun aSmallerFontKeepsTheFullStrip() {
        assertEquals(44.dp, actionAreaHeight(fontScale = 0.85f))
    }

    @Test
    fun theStripGrowsWithTheFont() {
        assertEquals(88f, actionAreaHeight(fontScale = 2f).value, 0.01f)
    }

    // Neucha's line is about 1.05x the font size, and the 20sp label gets 4dp of button padding
    // and 4dp of row padding above and below. The strip has to hold that at every font size, so
    // it never grows, and moves the boards, when New game appears.
    @Test
    fun theStripAlwaysHoldsTheOneLineNewGameButton() {
        listOf(1f, 1.15f, 1.3f, 1.5f, 1.8f, 2f).forEach { fontScale ->
            val button = (20f * fontScale * 1.1f).dp + 16.dp
            assertTrue("button of $button doesn't fit at ${fontScale}x", actionAreaHeight(fontScale) >= button)
        }
    }
}
