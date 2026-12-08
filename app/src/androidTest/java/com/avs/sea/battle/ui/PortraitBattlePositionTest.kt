package com.avs.sea.battle.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.avs.sea.battle.FLEET
import com.avs.sea.battle.R
import com.avs.sea.battle.ui.theme.SeaBattleTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// On short screens, such as Samsungs with the navigation buttons, the boards fill the height, so
// these tests use the space such a phone leaves between its status bar and navigation bar.
@RunWith(AndroidJUnit4::class)
class PortraitBattlePositionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val state = mutableStateOf(BATTLE)

    @Test
    fun yourFleetKeepsClearOfTheStatusBar() {
        setScreen()
        val gap = composeTestRule.onNodeWithTag(fleetTrackerTag(isOpponent = false)).getBoundsInRoot().top - screen().top
        assertTrue("your fleet is $gap below the top", gap >= 12.dp)
    }

    // Only the game moves down; the menu keeps its place in the top corner.
    @Test
    fun theMenuStaysInTheCorner() {
        setScreen()
        val gap = composeTestRule.onNodeWithContentDescription(string(R.string.more_settings)).getBoundsInRoot().top - screen().top
        assertTrue("the menu is $gap below the top", gap < 8.dp)
    }

    @Test
    fun theBoardsStayPutWhenNewGameAppearsWithALargerFont() {
        setScreen(fontScale = 1.2f)
        val before = composeTestRule.onAllNodesWithTag(BOARD_GRID_TAG).fetchSemanticsNodes().map { it.boundsInRoot }
        state.value = GAME_OVER
        composeTestRule.waitForIdle()
        val after = composeTestRule.onAllNodesWithTag(BOARD_GRID_TAG).fetchSemanticsNodes().map { it.boundsInRoot }
        assertEquals(before, after)
    }

    private fun screen() = composeTestRule.onNodeWithTag(SCREEN_TAG).getBoundsInRoot()

    private fun string(id: Int): String = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private fun setScreen(fontScale: Float = 1f) {
        composeTestRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                orientation = Configuration.ORIENTATION_PORTRAIT
            }
            val density = Density(LocalDensity.current.density, fontScale)
            CompositionLocalProvider(LocalConfiguration provides configuration, LocalDensity provides density) {
                SeaBattleTheme {
                    Box(
                        Modifier.requiredSize(width = 360.dp, height = 692.dp)
                            .consumeWindowInsets(WindowInsets.safeDrawing)
                            .testTag(SCREEN_TAG)
                    ) {
                        GameScreen(
                            uiState = state.value,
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
    }

    private companion object {
        const val SCREEN_TAG = "screen"
        val BATTLE = GameUiState(
            phase = GamePhase.BATTLE,
            statusResId = null,
            personFleet = fleetShips(emptyList()),
            computerFleet = fleetShips(listOf(4)),
        )
        val GAME_OVER = BATTLE.copy(
            phase = GamePhase.OVER,
            statusResId = R.string.status_game_over_you_win_text,
            computerFleet = fleetShips(FLEET),
        )
    }
}
