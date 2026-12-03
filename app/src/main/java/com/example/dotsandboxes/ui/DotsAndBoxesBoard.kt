package com.example.dotsandboxes.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.dotsandboxes.model.GameUiState
import com.example.dotsandboxes.model.GridEdge
import com.example.dotsandboxes.model.PlayerId
import kotlin.math.hypot

@Composable
fun DotsAndBoxesBoard(
    uiState: GameUiState,
    onEdgeTapped: (GridEdge) -> Unit,
    modifier: Modifier = Modifier
) {
    val p1Painter = rememberVectorPainter(image = uiState.player1Icon.vector)
    val p2Painter = rememberVectorPainter(image = uiState.player2Icon.vector)
    val gridSize = uiState.gridSize

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(12.dp)
            .pointerInput(gridSize, uiState.drawnEdges, uiState.isGameOver) {
                detectTapGestures { tapOffset ->
                    if (uiState.isGameOver) return@detectTapGestures
                    val paddingPx = 24.dp.toPx()
                    val usableSpan = size.width - paddingPx * 2f
                    if (usableSpan <= 0f) return@detectTapGestures
                    val spacing = usableSpan / (gridSize - 1)
                    val hitRadius = spacing * 0.44f

                    val nearest = findNearestEdge(
                        tap = tapOffset,
                        gridSize = gridSize,
                        padding = paddingPx,
                        spacing = spacing,
                        maxDistance = hitRadius
                    )
                    if (nearest != null) {
                        onEdgeTapped(nearest)
                    }
                }
            }
    ) {
        val paddingPx = 24.dp.toPx()
        val usableSpan = size.width - paddingPx * 2f
        val spacing = usableSpan / (gridSize - 1)
        val dotRadius = 8.dp.toPx()
        val lineStroke = 7.dp.toPx()
        val guideStroke = 2.dp.toPx()

        // 1. Draw completed boxes (tinted fill + centered player graphical icon)
        uiState.completedBoxes.forEach { (cell, owner) ->
            val left = paddingPx + cell.col * spacing
            val top = paddingPx + cell.row * spacing
            drawRect(
                color = owner.fillTint,
                topLeft = Offset(left, top),
                size = Size(spacing, spacing)
            )
            val iconSize = spacing * 0.48f
            val iconLeft = left + (spacing - iconSize) / 2f
            val iconTop = top + (spacing - iconSize) / 2f
            val painter = if (owner == PlayerId.PLAYER_1) p1Painter else p2Painter

            translate(left = iconLeft, top = iconTop) {
                with(painter) {
                    draw(
                        size = Size(iconSize, iconSize),
                        colorFilter = ColorFilter.tint(owner.primaryColor)
                    )
                }
            }
        }

        // 2. Draw subtle guide tracks for unconnected edges
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize - 1) {
                val edge = GridEdge(isHorizontal = true, row = r, col = c)
                if (!uiState.drawnEdges.containsKey(edge)) {
                    drawLine(
                        color = Color(0xFFCBD5E1),
                        start = Offset(paddingPx + c * spacing, paddingPx + r * spacing),
                        end = Offset(paddingPx + (c + 1) * spacing, paddingPx + r * spacing),
                        strokeWidth = guideStroke,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        for (r in 0 until gridSize - 1) {
            for (c in 0 until gridSize) {
                val edge = GridEdge(isHorizontal = false, row = r, col = c)
                if (!uiState.drawnEdges.containsKey(edge)) {
                    drawLine(
                        color = Color(0xFFCBD5E1),
                        start = Offset(paddingPx + c * spacing, paddingPx + r * spacing),
                        end = Offset(paddingPx + c * spacing, paddingPx + (r + 1) * spacing),
                        strokeWidth = guideStroke,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // 3. Draw connected lines in each player's color
        uiState.drawnEdges.forEach { (edge, owner) ->
            val start = Offset(paddingPx + edge.col * spacing, paddingPx + edge.row * spacing)
            val end = if (edge.isHorizontal) {
                Offset(paddingPx + (edge.col + 1) * spacing, paddingPx + edge.row * spacing)
            } else {
                Offset(paddingPx + edge.col * spacing, paddingPx + (edge.row + 1) * spacing)
            }
            drawLine(
                color = owner.primaryColor,
                start = start,
                end = end,
                strokeWidth = lineStroke,
                cap = StrokeCap.Round
            )
        }

        // 4. Draw crisp corner dots on top of line endpoints
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                drawCircle(
                    color = Color(0xFF1E293B),
                    radius = dotRadius,
                    center = Offset(paddingPx + c * spacing, paddingPx + r * spacing)
                )
            }
        }
    }
}

private fun findNearestEdge(
    tap: Offset,
    gridSize: Int,
    padding: Float,
    spacing: Float,
    maxDistance: Float
): GridEdge? {
    var bestEdge: GridEdge? = null
    var bestDist = maxDistance

    // Check horizontal edge midpoints
    for (r in 0 until gridSize) {
        for (c in 0 until gridSize - 1) {
            val midX = padding + (c + 0.5f) * spacing
            val midY = padding + r * spacing
            val dist = hypot(tap.x - midX, tap.y - midY)
            if (dist < bestDist) {
                bestDist = dist
                bestEdge = GridEdge(isHorizontal = true, row = r, col = c)
            }
        }
    }

    // Check vertical edge midpoints
    for (r in 0 until gridSize - 1) {
        for (c in 0 until gridSize) {
            val midX = padding + c * spacing
            val midY = padding + (r + 0.5f) * spacing
            val dist = hypot(tap.x - midX, tap.y - midY)
            if (dist < bestDist) {
                bestDist = dist
                bestEdge = GridEdge(isHorizontal = false, row = r, col = c)
            }
        }
    }

    return bestEdge
}
