package com.example.dotsandboxes.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dotsandboxes.model.GameUiState
import com.example.dotsandboxes.model.PlayerIcon
import com.example.dotsandboxes.model.PlayerId

@Composable
fun SetupScreen(
    uiState: GameUiState,
    onSelectIcon: (PlayerId, PlayerIcon) -> Unit,
    onSelectGridSize: (Int) -> Unit,
    onStartGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Dots & Boxes",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "2-Player Local Pass & Play",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PlayerIconPickerCard(
                player = PlayerId.PLAYER_1,
                selectedIcon = uiState.player1Icon,
                disabledIcon = uiState.player2Icon,
                onSelectIcon = { onSelectIcon(PlayerId.PLAYER_1, it) }
            )

            PlayerIconPickerCard(
                player = PlayerId.PLAYER_2,
                selectedIcon = uiState.player2Icon,
                disabledIcon = uiState.player1Icon,
                onSelectIcon = { onSelectIcon(PlayerId.PLAYER_2, it) }
            )

            GridSizeSelectorCard(
                selectedSize = uiState.gridSize,
                onSelectGridSize = onSelectGridSize
            )
        }

        Button(
            onClick = onStartGame,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = "Start Game",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PlayerIconPickerCard(
    player: PlayerId,
    selectedIcon: PlayerIcon,
    disabledIcon: PlayerIcon,
    onSelectIcon: (PlayerIcon) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, player.primaryColor.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(player.primaryColor)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "${player.displayName} Icon",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = player.primaryColor
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PlayerIcon.entries.forEach { icon ->
                    val isSelected = icon == selectedIcon
                    val isDisabled = icon == disabledIcon
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .alpha(if (isDisabled) 0.3f else 1f)
                            .clip(CircleShape)
                            .clickable(enabled = !isDisabled) { onSelectIcon(icon) },
                        shape = CircleShape,
                        color = if (isSelected) player.primaryColor else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (isSelected) BorderStroke(2.dp, Color.White) else null
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon.vector,
                                contentDescription = icon.label,
                                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GridSizeSelectorCard(
    selectedSize: Int,
    onSelectGridSize: (Int) -> Unit
) {
    val sizes = listOf(4 to "4×4 Dots", 5 to "5×5 Dots", 6 to "6×6 Dots")
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Board Size",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sizes.forEach { (size, label) ->
                    FilterChip(
                        selected = selectedSize == size,
                        onClick = { onSelectGridSize(size) },
                        label = { Text(label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
