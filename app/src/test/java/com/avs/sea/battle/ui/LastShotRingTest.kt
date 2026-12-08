package com.avs.sea.battle.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LastShotRingTest {

    // On a Pixel 8a a portrait cell is about 81px; the grid line is 1px.
    private val cell = 81f

    @Test
    fun ringStaysInsideItsCellSoNeighboursAreNotTouched() {
        assertTrue(lastShotRingRadius(cell) + lastShotRingStrokeWidth(cell) / 2 <= cell / 2)
    }

    @Test
    fun ringLeavesClearSpaceAroundAMissDot() {
        listOf(BoardStyle.Portrait, BoardStyle.Landscape).forEach { style ->
            val innerEdge = lastShotRingRadius(cell) - lastShotRingStrokeWidth(cell) / 2
            assertTrue("ring touches the $style dot", innerEdge >= dotRadiusFor(cell, style) * 3)
        }
    }

    @Test
    fun ringIsBolderThanAGridLine() {
        assertTrue(lastShotRingStrokeWidth(cell) >= 2f)
    }

    @Test
    fun ringIsLighterThanAHitCrossSoTheHitStaysTheMainMark() {
        assertTrue(lastShotRingStrokeWidth(cell) < hitStrokeWidth(cell))
    }

    @Test
    fun ringScalesWithTheCell() {
        assertEquals(lastShotRingRadius(40f) * 2, lastShotRingRadius(80f), 0.001f)
        assertEquals(lastShotRingStrokeWidth(40f) * 2, lastShotRingStrokeWidth(80f), 0.001f)
    }
}
