package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold600

@Composable
fun MasqueradeLogo(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    isImposter: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val primaryColor = if (isImposter) Crimson500 else Gold500
    val secondaryColor = if (isImposter) Color(0xFF991B1B) else Gold600

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val width = this.size.width
            val height = this.size.height

            // Glowing radial aura behind
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(width / 2, height / 2),
                    radius = width * 0.7f
                )
            )

            // Outer Film Reel Ring
            drawCircle(
                color = primaryColor.copy(alpha = 0.4f),
                radius = width * 0.42f,
                style = Stroke(width = 3.dp.toPx())
            )

            // Masquerade Mask Path
            val maskPath = Path().apply {
                val cx = width / 2
                val cy = height / 2

                moveTo(cx - width * 0.35f, cy - height * 0.05f)
                cubicTo(
                    cx - width * 0.2f, cy - height * 0.2f,
                    cx - width * 0.05f, cy - height * 0.1f,
                    cx, cy + height * 0.02f
                )
                cubicTo(
                    cx + width * 0.05f, cy - height * 0.1f,
                    cx + width * 0.2f, cy - height * 0.2f,
                    cx + width * 0.35f, cy - height * 0.05f
                )
                cubicTo(
                    cx + width * 0.42f, cy + height * 0.12f,
                    cx + width * 0.35f, cy * 1.35f,
                    cx + width * 0.18f, cy * 1.38f
                )
                cubicTo(
                    cx + width * 0.08f, cy * 1.4f,
                    cx + width * 0.04f, cy * 1.15f,
                    cx, cy * 1.08f
                )
                cubicTo(
                    cx - width * 0.04f, cy * 1.15f,
                    cx - width * 0.08f, cy * 1.4f,
                    cx - width * 0.18f, cy * 1.38f
                )
                cubicTo(
                    cx - width * 0.35f, cy * 1.35f,
                    cx - width * 0.42f, cy + height * 0.12f,
                    cx - width * 0.35f, cy - height * 0.05f
                )
                close()
            }

            drawPath(
                path = maskPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Gold400, primaryColor, secondaryColor)
                )
            )

            // Left Eye Cutout
            val leftEye = Path().apply {
                val cx = width * 0.36f
                val cy = height * 0.48f
                moveTo(cx - width * 0.09f, cy)
                cubicTo(cx - width * 0.04f, cy - height * 0.08f, cx + width * 0.04f, cy - height * 0.08f, cx + width * 0.09f, cy)
                cubicTo(cx + width * 0.04f, cy + height * 0.08f, cx - width * 0.04f, cy + height * 0.08f, cx - width * 0.09f, cy)
                close()
            }
            drawPath(path = leftEye, color = Color(0xFF0F172A))

            // Right Eye Cutout
            val rightEye = Path().apply {
                val cx = width * 0.64f
                val cy = height * 0.48f
                moveTo(cx - width * 0.09f, cy)
                cubicTo(cx - width * 0.04f, cy - height * 0.08f, cx + width * 0.04f, cy - height * 0.08f, cx + width * 0.09f, cy)
                cubicTo(cx + width * 0.04f, cy + height * 0.08f, cx - width * 0.04f, cy + height * 0.08f, cx - width * 0.09f, cy)
                close()
            }
            drawPath(path = rightEye, color = Color(0xFF0F172A))
        }
    }
}
