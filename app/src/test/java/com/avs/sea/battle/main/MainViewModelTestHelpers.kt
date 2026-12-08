package com.avs.sea.battle.main

import com.avs.sea.battle.SQUARES_COUNT
import com.avs.sea.battle.battle_field.Coordinate

// A cell on the computer's board that is still open water, so firing at it misses.
internal fun MainViewModel.openWater(): Coordinate {
    val field = getComputerBattleField()
    val ships = field.getShipsCoordinates()
    return (0 until SQUARES_COUNT).flatMap { x -> (0 until SQUARES_COUNT).map { y -> Coordinate(x, y) } }
        .first { it !in ships && field.isCellFreeToBeSelected(it) }
}
