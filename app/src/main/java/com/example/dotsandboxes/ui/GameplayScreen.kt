package com.example.dotsandboxes.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dotsandboxes.model.GameUiState
import com.example.dotsandboxes.model.GridEdge
import com.example.dotsandboxes.model.PlayerId

@Composable
fun GameplayScreen(
    uiState: GameUiState,
    onEdgeTapped: (GridEdge) -> Unit,
    onRestartGame: () -> Unit,
    onQuitToSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showRestartConfirm by remember { mutableStateOf(false) }
    var showQuitConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Scoreboard & Active Turn Banner
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlayerScoreCard(
                    player = PlayerId.PLAYER_1,
                    icon = uiState.player1Icon,
                    score = uiState.player1Score,
                    isActiveTurn = uiState.currentTurn == PlayerId.PLAYER_1 && !uiState.isGameOver,
                    modifier = Modifier.weight(1f)
                )
                PlayerScoreCard(
                    player = PlayerId.PLAYER_2,
                    icon = uiState.player2Icon,
                    score = uiState.player2Score,
                    isActiveTurn = uiState.currentTurn == PlayerId.PLAYER_2 && !uiState.isGameOver,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val activePlayer = uiState.currentTurn
            Surface(
                shape = CircleShape,
                color = activePlayer.primaryColor.copy(alpha = 0.14f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = uiState.iconFor(activePlayer).vector,
                        contentDescription = null,
                        tint = activePlayer.primaryColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${activePlayer.displayName}'s Turn",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = activePlayer.primaryColor
                    )
                }
            }
        }

        // Interactive Canvas Board
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            DotsAndBoxesBoard(
                uiState = uiState,
                onEdgeTapped = onEdgeTapped
            )
        }

        // Bottom Controls: Restart & Stop/Quit
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { showRestartConfirm = true },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Restart", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Restart", fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = { showQuitConfirm = true },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ExitToApp,
                    contentDescription = "Stop / Quit",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Stop / Quit", fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showRestartConfirm) {
        AlertDialog(
            onDismissRequest = { showRestartConfirm = false },
            title = { Text("Restart Match?") },
            text = { Text("Clear the board and start over with the same icons?") },
            confirmButton = {
                Button(onClick = {
                    showRestartConfirm = false
                    onRestartGame()
                }) { Text("Restart") }
            },
            dismissButton = {
                TextButton(onClick = { showRestartConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showQuitConfirm) {
        AlertDialog(
            onDismissRequest = { showQuitConfirm = false },
            title = { Text("Stop & Quit Game?") },
            text = { Text("End the current match and return to player setup?") },
            confirmButton = {
                Button(onClick = {
                    showQuitConfirm = false
                    onQuitToSetup()
                }) { Text("Quit") }
            },
            dismissButton = {
                TextButton(onClick = { showQuitConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (uiState.isGameOver) {
        GameOverDialog(
            uiState = uiState,
            onPlayAgain = onRestartGame,
            onChangePlayers = onQuitToSetup
        )
    }
}
@Composable
private fun PlayerScoreCard(
    player: PlayerId,
    icon: com.example.dotsandboxes.model.PlayerIcon,
    score: Int,
    isActiveTurn: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActiveTurn) {
                player.primaryColor.copy(alpha = 0.1f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isActiveTurn) 2.5.dp else 1.dp,
            color = if (isActiveTurn) player.primaryColor else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = player.primaryColor,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon.vector,
                            contentDescription = icon.label,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = player.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = player.primaryColor
                    )
                    Text(
                        text = if (isActiveTurn) "Your move" else "Waiting",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = score.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = player.primaryColor
            )
        }
    }
}

@Composable
private fun GameOverDialog(
    uiState: GameUiState,
    onPlayAgain: () -> Unit,
    onChangePlayers: () -> Unit
) {
    val p1 = uiState.player1Score
    val p2 = uiState.player2Score
    val winner: PlayerId? = when {
        p1 > p2 -> PlayerId.PLAYER_1
        p2 > p1 -> PlayerId.PLAYER_2
        else -> null
    }

    AlertDialog(
        onDismissRequest = {},
        icon = {
            if (winner != null) {
                Surface(
                    shape = CircleShape,
                    color = winner.primaryColor,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = uiState.iconFor(winner).vector,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        },
        title = {
            Text(
                text = if (winner != null) "${winner.displayName} Wins!" else "It's a Draw!",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Text(
                text = "Final Score — Player 1: $p1  |  Player 2: $p2",
                style = MaterialTheme.typography.bodyLarge
            )
        },
        confirmButton = {
            Button(onClick = onPlayAgain) {
                Text("Play Again")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onChangePlayers) {
                Text("Change Players")
            }
        }
    )
}
