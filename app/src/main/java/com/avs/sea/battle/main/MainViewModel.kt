package com.avs.sea.battle.main

import androidx.annotation.VisibleForTesting
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avs.sea.battle.R
import com.avs.sea.battle.REJECTED_FLASH_MILLIS
import com.avs.sea.battle.SECOND_IN_MILLIS
import com.avs.sea.battle.battle_field.BattleField
import com.avs.sea.battle.battle_field.Coordinate
import com.avs.sea.battle.battle_field.FleetLayout
import com.avs.sea.battle.battle_field.PlacementResult
import com.avs.sea.battle.battle_field.ShotResult
import com.avs.sea.battle.ui.GamePhase
import com.avs.sea.battle.ui.GameUiState
import com.avs.sea.battle.ui.UiEvent
import com.avs.sea.battle.ui.fleetShips
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private lateinit var personBattleField: BattleField
    private lateinit var computerBattleField: BattleField
    private lateinit var shotManager: ShotManager

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private lateinit var fleetLayout: FleetLayout
    private var selectedShipIndex = 0
    private var computerTurnJob: Job? = null
    private var rejectedFlashJob: Job? = null

    init {
        initValues()
    }

    private fun initValues() {
        computerTurnJob?.cancel()
        rejectedFlashJob?.cancel()
        shotManager = ShotManager()
        personBattleField = BattleField()
        computerBattleField = BattleField()
        computerBattleField.randomizeShips()
        _uiState.value = GameUiState()
        showLayout(FleetLayout.initial())
    }

    fun generateShips() {
        if (_uiState.value.phase != GamePhase.PLACING) return
        showLayout(FleetLayout.random())
    }

    // Tapping the selected ship rotates it, another ship selects it, and an empty cell moves the
    // selected ship there.
    fun onPersonBoardTap(coordinate: Coordinate) {
        if (_uiState.value.phase != GamePhase.PLACING) return
        val tappedShip = fleetLayout.shipIndexAt(coordinate)
        when (tappedShip) {
            selectedShipIndex -> applyPlacement(fleetLayout.rotate(selectedShipIndex))
            null -> applyPlacement(fleetLayout.move(selectedShipIndex, coordinate))
            else -> {
                selectedShipIndex = tappedShip
                publishLayout()
            }
        }
    }

    private fun showLayout(layout: FleetLayout) {
        fleetLayout = layout
        selectedShipIndex = 0
        publishLayout()
    }

    private fun applyPlacement(result: PlacementResult) {
        when (result) {
            is PlacementResult.Placed -> {
                fleetLayout = result.layout
                publishLayout()
            }
            is PlacementResult.Rejected -> flashRejected(result.cells)
        }
    }

    // A red flash belongs to the refused attempt, so any accepted change clears it.
    private fun publishLayout() {
        rejectedFlashJob?.cancel()
        _uiState.update {
            it.copy(
                personBoardShips = fleetLayout.cells(),
                selectedShipCells = fleetLayout.ships[selectedShipIndex].cells(),
                rejectedCells = emptyList(),
            )
        }
    }

    private fun flashRejected(cells: List<Coordinate>) {
        rejectedFlashJob?.cancel()
        _uiState.update { it.copy(rejectedCells = cells) }
        rejectedFlashJob = viewModelScope.launch {
            delay(REJECTED_FLASH_MILLIS)
            _uiState.update { it.copy(rejectedCells = emptyList()) }
        }
    }

    fun startGame() {
        if (_uiState.value.phase != GamePhase.PLACING) return
        rejectedFlashJob?.cancel()
        personBattleField.placeShips(fleetLayout)
        _uiState.update {
            it.copy(
                phase = GamePhase.BATTLE,
                statusResId = null,
                personBoardShips = personBattleField.getShipsCoordinates(),
                selectedShipCells = emptyList(),
                rejectedCells = emptyList(),
                personFleet = fleetShips(emptyList()),
                computerFleet = fleetShips(emptyList()),
            )
        }
    }

    // Restarting mid-battle throws away progress, so it is confirmed first.
    fun onNewGameRequested() {
        val phase = _uiState.value.phase
        if (phase == GamePhase.BATTLE || phase == GamePhase.COMPUTER_TURN) {
            _uiState.update { it.copy(showNewGameConfirmation = true) }
        } else {
            startNewGame()
        }
    }

    fun dismissNewGame() {
        _uiState.update { it.copy(showNewGameConfirmation = false) }
    }

    fun startNewGame() {
        // Ask for a review only once the player has seen their win and chosen to play again,
        // so the dialog doesn't cover the result screen.
        if (_uiState.value.winner == Player.PERSON) {
            _events.tryEmit(UiEvent.RequestReview)
        }
        initValues()
    }

    // One tap fires. Cells already shot at, the computer's turn and game over ignore taps, so a
    // fast double tap fires only once.
    fun onComputerBoardTap(coordinate: Coordinate) {
        if (_uiState.value.phase == GamePhase.BATTLE && computerBattleField.isCellFreeToBeSelected(coordinate)) {
            fireAt(coordinate)
        }
    }

    private fun fireAt(coordinate: Coordinate) {
        val result = computerBattleField.handleShot(coordinate)
        val missed = result == ShotResult.Miss
        // The player's shot clears the mark on the computer's last shot.
        showShot(
            board = Player.COMPUTER,
            result = result,
            phase = if (missed) GamePhase.COMPUTER_TURN else GamePhase.BATTLE,
            lastComputerShot = null,
        )
        when {
            missed -> playAsComputer()
            computerBattleField.isGameOver() -> endGame(isPersonWon = true)
        }
    }

    private fun playAsComputer() {
        val target = shotManager.getCoordinateToShot()
        val result = personBattleField.handleShot(target)
        shotManager.handleShot(result)
        computerTurnJob = viewModelScope.launch {
            delay(SECOND_IN_MILLIS)
            val missed = result == ShotResult.Miss
            showShot(
                board = Player.PERSON,
                result = result,
                phase = if (missed) GamePhase.BATTLE else GamePhase.COMPUTER_TURN,
                lastComputerShot = target,
            )
            when {
                missed -> Unit
                personBattleField.isGameOver() -> endGame(isPersonWon = false)
                else -> playAsComputer()
            }
        }
    }

    // Redraws the board that was shot at. Only a sinking hit changes its fleet, so other shots keep
    // the same list and the fleet isn't redrawn.
    private fun showShot(board: Player, result: ShotResult, phase: GamePhase, lastComputerShot: Coordinate?) {
        val field = if (board == Player.COMPUTER) computerBattleField else personBattleField
        val crosses = field.getCrossesCoordinates()
        val dots = field.getDotsCoordinates()
        val fleetAfterSinking = if (result is ShotResult.Sunk) fleetShips(field.sunkShipSizes()) else null
        _uiState.update {
            when (board) {
                Player.COMPUTER -> it.copy(
                    computerBoardCrosses = crosses,
                    computerBoardDots = dots,
                    computerFleet = fleetAfterSinking ?: it.computerFleet,
                    lastComputerShot = lastComputerShot,
                    phase = phase,
                )
                Player.PERSON -> it.copy(
                    personBoardCrosses = crosses,
                    personBoardDots = dots,
                    personFleet = fleetAfterSinking ?: it.personFleet,
                    lastComputerShot = lastComputerShot,
                    phase = phase,
                )
            }
        }
    }

    private fun endGame(isPersonWon: Boolean) {
        _uiState.update {
            it.copy(
                phase = GamePhase.OVER,
                // The computer keeps playing behind an open "New game?" dialog and may win.
                showNewGameConfirmation = false,
                winner = if (isPersonWon) Player.PERSON else Player.COMPUTER,
                computerBoardShips = computerBattleField.getShipsCoordinates(),
                statusResId = if (isPersonWon) {
                    R.string.status_game_over_you_win_text
                } else {
                    R.string.status_game_over_you_lose_text
                },
            )
        }
    }

    @VisibleForTesting
    fun getComputerBattleField(): BattleField = computerBattleField
}
