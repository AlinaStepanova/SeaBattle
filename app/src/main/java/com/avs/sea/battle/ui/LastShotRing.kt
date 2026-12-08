package com.avs.sea.battle.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import com.avs.sea.battle.battle_field.Coordinate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// The computer's latest shot is circled the way a hand does it in pencil: a slightly oval, uneven
// loop that starts at the upper left and runs on past its start, ending a little further out
// instead of closing neatly. It stays inside its own cell, clear of the miss dot, so neighbouring
// marks are never touched. Points are relative to the cell's top-left corner.
internal fun lastShotRingPoints(cell: Float): List<Offset> {
    val center = cell / 2
    return (0..RING_POINTS).map { i ->
        val progress = i.toFloat() / RING_POINTS
        val angle = RING_START_ANGLE + RING_SWEEP * progress
        val wobble = 1 + 0.05f * sin(2 * angle + 0.6f) + 0.03f * sin(3 * angle + 1.9f)
        val radius = cell * RING_RADIUS_TO_CELL * wobble * (1 + RING_DRIFT * progress)
        Offset(center + radius * RING_WIDTH_SCALE * cos(angle), center + radius * RING_HEIGHT_SCALE * sin(angle))
    }
}

internal fun lastShotRingPath(cell: Float): Path = Path().apply {
    lastShotRingPoints(cell).forEachIndexed { index, point ->
        if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
    }
}

// Thinner than the red cross so a hit still reads as a hit, but never as thin as a grid line.
internal fun lastShotRingStrokeWidth(cell: Float): Float = (cell * RING_STROKE_TO_CELL).coerceAtLeast(MIN_RING_STROKE)

private const val RING_POINTS = 72
private const val RING_RADIUS_TO_CELL = 0.36f
private const val RING_START_ANGLE = -2.2f
private const val RING_SWEEP = 2 * PI.toFloat() + 0.6f
private const val RING_DRIFT = 0.08f
private const val RING_WIDTH_SCALE = 1.06f
private const val RING_HEIGHT_SCALE = 0.94f
private const val RING_STROKE_TO_CELL = 0.04f
private const val MIN_RING_STROKE = 2f

// Lets tests see which cell is ringed; accessibility services don't read custom keys.
internal val LastShotKey = SemanticsPropertyKey<Coordinate>("LastShot")
internal var SemanticsPropertyReceiver.lastShot by LastShotKey
