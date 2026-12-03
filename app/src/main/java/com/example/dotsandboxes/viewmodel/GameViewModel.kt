package com.example.dotsandboxes.viewmodel

import androidx.lifecycle.ViewModel
import com.example.dotsandboxes.model.GameScreen
import com.example.dotsandboxes.model.GameUiState
import com.example.dotsandboxes.model.GridCell
import com.example.dotsandboxes.model.GridEdge
import com.example.dotsandboxes.model.PlayerIcon
import com.example.dotsandboxes.model.PlayerId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun selectPlayerIcon(player: PlayerId, icon: PlayerIcon) {
        _uiState.update { state ->
            if (player == PlayerId.PLAYER_1 && icon != state.player2Icon) {
                state.copy(player1Icon = icon)
            } else if (player == PlayerId.PLAYER_2 && icon != state.player1Icon) {
                state.copy(player2Icon = icon)
            } else {
                state
            }
        }
    }

    fun selectGridSize(size: Int) {
        if (size in 4..6) {
            _uiState.update { it.copy(gridSize = size) }
        }
    }

    fun startGame() {
        _uiState.update { state ->
            state.copy(
                screen = GameScreen.PLAYING,
                currentTurn = PlayerId.PLAYER_1,
                drawnEdges = emptyMap(),
                completedBoxes = emptyMap(),
                lastDrawnEdge = null,
                isGameOver = false
            )
        }
    }

    fun restartGame() {
        startGame()
    }

    fun quitToSetup() {
        _uiState.update { state ->
            state.copy(
                screen = GameScreen.SETUP,
                drawnEdges = emptyMap(),
                completedBoxes = emptyMap(),
                lastDrawnEdge = null,
                isGameOver = false
            )
        }
    }

    fun onEdgeTapped(edge: GridEdge) {
        _uiState.update { state ->
            if (state.isGameOver || state.drawnEdges.containsKey(edge)) return@update state

            val activePlayer = state.currentTurn
            val updatedEdges = state.drawnEdges + (edge to activePlayer)
            val newlyCompleted = findNewlyCompletedBoxes(edge, updatedEdges, state.gridSize)
            val updatedBoxes = state.completedBoxes + newlyCompleted.associateWith { activePlayer }

            val allBoxesFilled = updatedBoxes.size == state.totalBoxes
            // Classic Dots & Boxes rule: completing a box grants another turn
            val nextTurn = if (newlyCompleted.isNotEmpty() && !allBoxesFilled) {
                activePlayer
            } else {
                if (activePlayer == PlayerId.PLAYER_1) PlayerId.PLAYER_2 else PlayerId.PLAYER_1
            }

            state.copy(
                drawnEdges = updatedEdges,
                completedBoxes = updatedBoxes,
                lastDrawnEdge = edge,
                currentTurn = nextTurn,
                isGameOver = allBoxesFilled
            )
        }
    }

    private fun findNewlyCompletedBoxes(
        edge: GridEdge,
        edges: Map<GridEdge, PlayerId>,
        gridSize: Int
    ): List<GridCell> {
        val boxLimit = gridSize - 1
        val candidates = if (edge.isHorizontal) {
            listOf(
                GridCell(edge.row - 1, edge.col), // Box above horizontal line
                GridCell(edge.row, edge.col)      // Box below horizontal line
            )
        } else {
            listOf(
                GridCell(edge.row, edge.col - 1), // Box left of vertical line
                GridCell(edge.row, edge.col)      // Box right of vertical line
            )
        }

        return candidates.filter { cell ->
            cell.row in 0 until boxLimit &&
                cell.col in 0 until boxLimit &&
                isBoxComplete(cell, edges)
        }
    }

    private fun isBoxComplete(cell: GridCell, edges: Map<GridEdge, PlayerId>): Boolean {
        val top = GridEdge(isHorizontal = true, row = cell.row, col = cell.col)
        val bottom = GridEdge(isHorizontal = true, row = cell.row + 1, col = cell.col)
        val left = GridEdge(isHorizontal = false, row = cell.row, col = cell.col)
        val right = GridEdge(isHorizontal = false, row = cell.row, col = cell.col + 1)
        return edges.containsKey(top) &&
            edges.containsKey(bottom) &&
            edges.containsKey(left) &&
            edges.containsKey(right)
    }
}
