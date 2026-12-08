package com.avs.sea.battle.ui

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2

class LastShotRingTest {

    // On a Pixel 8a a portrait cell is about 81px; the grid line is 1px.
    private val cell = 81f
    private val center = Offset(cell / 2, cell / 2)
    private val points = lastShotRingPoints(cell)
    private val stroke = lastShotRingStrokeWidth(cell)
    private val distances = points.map { (it - center).getDistance() }

    @Test
    fun ringStaysInsideItsCellSoNeighboursAreNotTouched() {
        assertTrue(distances.max() + stroke / 2 <= cell / 2)
    }

    @Test
    fun ringLeavesClearSpaceAroundAMissDot() {
        listOf(BoardStyle.Portrait, BoardStyle.Landscape).forEach { style ->
            assertTrue("ring touches the $style dot", distances.min() - stroke / 2 >= dotRadiusFor(cell, style) * 3)
        }
    }

    // A compass circle would keep the same distance from the centre all the way round.
    @Test
    fun ringIsUnevenLikeAHandDrawnLoop() {
        assertTrue("ring is too round", distances.max() / distances.min() >= 1.1f)
    }

    @Test
    fun theLoopRunsPastItsStartInsteadOfClosingNeatly() {
        val angles = points.map { atan2(it.y - center.y, it.x - center.x) }
        val swept = angles.zipWithNext { from, to ->
            val step = to - from
            when {
                step > PI -> step - 2 * PI.toFloat()
                step < -PI -> step + 2 * PI.toFloat()
                else -> step
            }
        }.sum()
        assertTrue("loop sweeps only $swept radians", abs(swept) >= 2 * PI + 0.3)
        assertTrue("loop ends on its start", (points.last() - points.first()).getDistance() >= cell * 0.05f)
    }

    @Test
    fun ringIsDrawnAsASmoothCurve() {
        val longestSegment = points.zipWithNext { from, to -> (to - from).getDistance() }.max()
        assertTrue("segment of $longestSegment px shows corners", longestSegment <= cell * 0.05f)
    }

    @Test
    fun ringIsBolderThanAGridLine() {
        assertTrue(stroke >= 2f)
    }

    // Small phones in landscape have cells of 30px and less.
    @Test
    fun ringStaysBolderThanAGridLineOnSmallCells() {
        listOf(20f, 30f, 45f).forEach { small ->
            assertTrue("ring is too thin on a $small px cell", lastShotRingStrokeWidth(small) >= 2f)
        }
    }

    @Test
    fun ringIsLighterThanAHitCrossSoTheHitStaysTheMainMark() {
        assertTrue(stroke < hitStrokeWidth(cell))
    }

    @Test
    fun ringScalesWithTheCell() {
        lastShotRingPoints(40f).zip(lastShotRingPoints(80f)).forEach { (small, large) ->
            assertEquals(small.x * 2, large.x, 0.001f)
            assertEquals(small.y * 2, large.y, 0.001f)
        }
        assertEquals(lastShotRingStrokeWidth(60f) * 2, lastShotRingStrokeWidth(120f), 0.001f)
    }
}
