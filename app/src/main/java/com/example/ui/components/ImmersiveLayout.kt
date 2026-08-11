package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.ImmersiveBlack
import com.example.ui.theme.ImmersiveCard

@Composable
fun ImmersiveBackground(
    modifier: Modifier = Modifier,
    glowColor: Color = Gold500,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ImmersiveBlack)
    ) {
        // Top Radial Gradient Lighting Highlight (matches: radial-gradient(circle at 50% -20%, #EAB308 0%, transparent 70%))
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.20f),
                        glowColor.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, -size.height * 0.15f),
                    radius = size.width * 1.2f
                )
            )
            // Bottom subtle glow accent
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, glowColor.copy(alpha = 0.08f)),
                    startY = size.height * 0.7f,
                    endY = size.height
                )
            )
        }

        content()
    }
}

/**
 * Top sprocket hole decoration row matching the film reel card design in the Immersive UI theme
 */
@Composable
fun SprocketHoleRow(
    modifier: Modifier = Modifier,
    holeColor: Color = Color.White.copy(alpha = 0.20f)
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(5) {
            Box(
                modifier = Modifier
                    .size(width = 16.dp, height = 10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(holeColor)
            )
        }
    }
}

/**
 * Immersive Hero Card wrapper with filmstrip sprockets, golden glowing border, and dark card surface
 */
@Composable
fun ImmersiveHeroCard(
    modifier: Modifier = Modifier,
    borderColor: Color = Gold500.copy(alpha = 0.4f),
    containerColor: Color = ImmersiveCard,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(24.dp, RoundedCornerShape(32.dp), spotColor = borderColor)
            .border(2.dp, borderColor, RoundedCornerShape(32.dp)),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SprocketHoleRow()
            Spacer(modifier = Modifier.height(16.dp))
            content()
            Spacer(modifier = Modifier.height(16.dp))
            SprocketHoleRow()
        }
    }
}
