package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Gold500

@Composable
fun FilmStripHeader(
    modifier: Modifier = Modifier,
    color: Color = Gold500.copy(alpha = 0.6f)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp)
    ) {
        val width = size.width
        val height = size.height

        // Dark film ribbon background
        drawRect(
            color = Color(0xFF131722),
            size = Size(width, height)
        )

        // Film Sprocket Holes
        val holeWidth = 12.dp.toPx()
        val holeHeight = 10.dp.toPx()
        val spacing = 20.dp.toPx()
        val cornerRadius = CornerRadius(2.dp.toPx())

        var currentX = 10.dp.toPx()
        while (currentX + holeWidth < width) {
            drawRoundRect(
                color = color,
                topLeft = Offset(currentX, (height - holeHeight) / 2),
                size = Size(holeWidth, holeHeight),
                cornerRadius = cornerRadius
            )
            currentX += holeWidth + spacing
        }
    }
}
