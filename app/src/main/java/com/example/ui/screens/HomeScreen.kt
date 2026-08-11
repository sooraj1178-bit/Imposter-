package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FilmStripHeader
import com.example.ui.components.ImmersiveBackground
import com.example.ui.components.ImmersiveHeroCard
import com.example.ui.components.MasqueradeLogo
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.ImmersiveBlack
import com.example.ui.theme.ImmersiveCard
import com.example.ui.theme.ImmersiveSurfaceVariant
import com.example.ui.viewmodel.GameUiState

@Composable
fun HomeScreen(
    uiState: GameUiState,
    onStartNewGame: () -> Unit,
    onHowToPlay: () -> Unit,
    onCustomMovies: () -> Unit
) {
    ImmersiveBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            FilmStripHeader()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Round / Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Gold500.copy(alpha = 0.15f))
                        .border(1.dp, Gold500.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "PARTY GAME MODE • 3-10 PLAYERS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        ),
                        color = Gold500
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Hero Card Container
                ImmersiveHeroCard {
                    // Masquerade Mask Logo
                    MasqueradeLogo(
                        modifier = Modifier
                            .shadow(16.dp, CircleShape)
                            .testTag("home_logo"),
                        size = 130.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Main Title
                    Text(
                        text = "IMPOSTER",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 4.sp
                        ),
                        color = Gold500,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("home_title")
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Primary Play Button
                Button(
                    onClick = onStartNewGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = Gold500)
                        .testTag("start_game_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold500,
                        contentColor = ImmersiveBlack
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "START PARTY GAME",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Secondary Action Row: How To Play & Custom Movies
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onHowToPlay,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("how_to_play_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = ImmersiveCard),
                        border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(Gold500, Gold400)))
                    ) {
                        Icon(imageVector = Icons.Default.Help, contentDescription = null, tint = Gold500, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("How to Play", color = Gold500, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onCustomMovies,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("custom_movies_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = ImmersiveCard),
                        border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(Crimson500, Gold400)))
                    ) {
                        Icon(imageVector = Icons.Default.Movie, contentDescription = null, tint = Crimson500, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Movie Pool", color = Crimson500, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Game Statistics Banner
                if (uiState.totalRoundsPlayed > 0) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Gold500.copy(alpha = 0.3f), RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "SESSION STATS",
                                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                                color = Gold400,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                StatItem("Rounds", "${uiState.totalRoundsPlayed}")
                                StatItem("Group Wins", "${uiState.groupWinsCount}", Gold500)
                                StatItem("Imposter Wins", "${uiState.imposterWinsCount}", Crimson500)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Feature Highlights
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    FeatureBadge("🌴 50+ Malayalam")
                    FeatureBadge("🦁 50+ Tamil")
                    FeatureBadge("📱 Pass & Play")
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, color: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = color)
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FeatureBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(ImmersiveSurfaceVariant)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = Gold400, fontWeight = FontWeight.Bold)
    }
}

