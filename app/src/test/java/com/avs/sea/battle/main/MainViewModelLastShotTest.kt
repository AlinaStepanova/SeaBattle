package com.avs.sea.battle.main

import com.avs.sea.battle.SECOND_IN_MILLIS
import com.avs.sea.battle.SQUARES_COUNT
import com.avs.sea.battle.battle_field.Coordinate
import com.avs.sea.battle.ui.GamePhase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelLastShotTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: MainViewModel

    private val state get() = viewModel.uiState.value

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = MainViewModel()
        viewModel.startGame()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun nothingIsMarkedWhenTheBattleStarts() {
        assertNull(state.lastComputerShot)
    }

    @Test
    fun nothingIsMarkedWhileTheComputerIsStillAiming() {
        viewModel.onComputerBoardTap(openWater())
        assertEquals(GamePhase.COMPUTER_TURN, state.phase)
        assertNull(state.lastComputerShot)
    }

    // The computer shoots at random, so a whole lost game is played and every shot is checked as it
    // appears: a hit is the one new cross, a miss the one new dot. A hit gives the computer another
    // shot, which moves the mark on.
    @Test
    fun eachComputerShotIsMarkedWhenItAppears() {
        var hits = 0
        var misses = 0
        while (state.phase != GamePhase.OVER) {
            viewModel.onComputerBoardTap(openWater())
            while (state.phase == GamePhase.COMPUTER_TURN) {
                val before = state
                showNextComputerShot()
                val newCrosses = state.personBoardCrosses - before.personBoardCrosses.toSet()
                if (newCrosses.isNotEmpty()) {
                    hits++
                    assertEquals(newCrosses, listOf(state.lastComputerShot))
                } else {
                    misses++
                    assertEquals(state.personBoardDots - before.personBoardDots.toSet(), listOf(state.lastComputerShot))
                }
            }
        }
        assertTrue("the computer never hit", hits > 0)
        assertTrue("the computer never missed", misses > 0)
    }

    @Test
    fun theShotThatWinsTheGameForTheComputerStaysMarked() {
        while (state.phase != GamePhase.OVER) finishAComputerTurn()
        assertTrue(state.lastComputerShot in state.personBoardCrosses)
    }

    @Test
    fun aHitByThePlayerClearsTheMark() {
        finishAComputerTurn()
        assertNotNull(state.lastComputerShot)
        viewModel.onComputerBoardTap(viewModel.getComputerBattleField().getShipsCoordinates().first())
        assertEquals(GamePhase.BATTLE, state.phase)
        assertNull(state.lastComputerShot)
    }

    @Test
    fun aMissByThePlayerClearsTheMarkUntilTheComputersNextShotAppears() {
        finishAComputerTurn()
        assertNotNull(state.lastComputerShot)
        viewModel.onComputerBoardTap(openWater())
        assertNull(state.lastComputerShot)
        showNextComputerShot()
        assertNotNull(state.lastComputerShot)
    }

    @Test
    fun aNewGameClearsTheMark() {
        finishAComputerTurn()
        assertNotNull(state.lastComputerShot)
        viewModel.startNewGame()
        assertNull(state.lastComputerShot)
    }

    private fun finishAComputerTurn() {
        viewModel.onComputerBoardTap(openWater())
        while (state.phase == GamePhase.COMPUTER_TURN) showNextComputerShot()
    }

    private fun showNextComputerShot() {
        testDispatcher.scheduler.advanceTimeBy(SECOND_IN_MILLIS)
        testDispatcher.scheduler.runCurrent()
    }

    private fun openWater(): Coordinate {
        val field = viewModel.getComputerBattleField()
        val ships = field.getShipsCoordinates()
        return (0 until SQUARES_COUNT).flatMap { x -> (0 until SQUARES_COUNT).map { y -> Coordinate(x, y) } }
            .first { it !in ships && field.isCellFreeToBeSelected(it) }
    }
}
