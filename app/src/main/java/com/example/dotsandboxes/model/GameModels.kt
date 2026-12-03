package com.example.dotsandboxes.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class PlayerIcon(val label: String, val vector: ImageVector) {
    STAR("Star", Icons.Rounded.Star),
    HEART("Heart", Icons.Rounded.Favorite),
    CROWN("Crown", Icons.Rounded.WorkspacePremium),
    LIGHTNING("Lightning Bolt", Icons.Rounded.Bolt),
    SMILEY("Smiley Face", Icons.Rounded.EmojiEmotions)
}

enum class PlayerId(val displayName: String, val primaryColor: Color, val fillTint: Color) {
    PLAYER_1("Player 1", Color(0xFF2563EB), Color(0x332563EB)),
    PLAYER_2("Player 2", Color(0xFFEF4444), Color(0x33EF4444))
}

data class GridEdge(
    val isHorizontal: Boolean,
    val row: Int,
    val col: Int
)

data class GridCell(
    val row: Int,
    val col: Int
)

enum class GameScreen {
    SETUP,
    PLAYING
}

data class GameUiState(
    val screen: GameScreen = GameScreen.SETUP,
    val gridSize: Int = 5, // 5x5 dots (4x4 boxes) by default
    val player1Icon: PlayerIcon = PlayerIcon.STAR,
    val player2Icon: PlayerIcon = PlayerIcon.HEART,
    val currentTurn: PlayerId = PlayerId.PLAYER_1,
    val drawnEdges: Map<GridEdge, PlayerId> = emptyMap(),
    val completedBoxes: Map<GridCell, PlayerId> = emptyMap(),
    val lastDrawnEdge: GridEdge? = null,
    val isGameOver: Boolean = false
) {
    val player1Score: Int
        get() = completedBoxes.values.count { it == PlayerId.PLAYER_1 }

    val player2Score: Int
        get() = completedBoxes.values.count { it == PlayerId.PLAYER_2 }

    val totalBoxes: Int
        get() = (gridSize - 1) * (gridSize - 1)

    fun iconFor(player: PlayerId): PlayerIcon =
        if (player == PlayerId.PLAYER_1) player1Icon else player2Icon
}
