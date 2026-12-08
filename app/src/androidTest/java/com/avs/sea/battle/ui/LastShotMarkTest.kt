package com.avs.sea.battle.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.avs.sea.battle.battle_field.Coordinate
import com.avs.sea.battle.ui.theme.SeaBattleTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LastShotMarkTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun theComputersLastShotIsMarkedOnThePlayersBoardOnly() {
        setScreen(BATTLE.copy(lastComputerShot = Coordinate(3, 7)))
        grid(PERSON).assert(SemanticsMatcher.expectValue(LastShotKey, Coordinate(3, 7)))
        grid(COMPUTER).assert(SemanticsMatcher.keyNotDefined(LastShotKey))
    }

    @Test
    fun neitherBoardIsMarkedBeforeTheComputerHasFired() {
        setScreen(BATTLE)
        listOf(PERSON, COMPUTER).forEach { board ->
            grid(board).assert(SemanticsMatcher.keyNotDefined(LastShotKey))
        }
    }

    private fun grid(index: Int) = composeTestRule.onAllNodesWithTag(BOARD_GRID_TAG)[index]

    private fun setScreen(uiState: GameUiState) {
        composeTestRule.setContent {
            SeaBattleTheme {
                // Pixel 8a window size
                Box(Modifier.requiredSize(width = 411.dp, height = 914.dp)) {
                    GameScreen(
                        uiState = uiState,
                        onGenerateShips = {},
                        onStartGame = {},
                        onNewGame = {},
                        onComputerCellClick = {},
                        onMenuAction = {},
                        onPersonCellClick = {},
                        onConfirmNewGame = {},
                        onDismissNewGame = {},
                    )
                }
            }
        }
    }

    private companion object {
        const val PERSON = 0
        const val COMPUTER = 1
        val BATTLE = GameUiState(
            phase = GamePhase.BATTLE,
            statusResId = null,
            personFleet = fleetShips(emptyList()),
            computerFleet = fleetShips(emptyList()),
        )
    }
}
