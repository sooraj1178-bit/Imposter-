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
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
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
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.ImmersiveBlack
import com.example.ui.theme.ImmersiveCard
import com.example.ui.theme.ImmersiveSurfaceVariant
import com.example.ui.viewmodel.GameUiState
import com.example.ui.viewmodel.WinningTeam

@Composable
fun ResultsScreen(
    uiState: GameUiState,
    onPlayNextRound: () -> Unit,
    onChangeSetup: () -> Unit
) {
    val imposterName = uiState.playerNames.getOrElse(uiState.imposterIndex) { "Player ${uiState.imposterIndex + 1}" }
    val movie = uiState.currentMovie
    val groupWon = uiState.winningTeam == WinningTeam.GROUP_WINS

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
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Main Victory Banner Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background((if (groupWon) Emerald400 else Crimson500).copy(alpha = 0.15f))
                        .border(1.dp, (if (groupWon) Emerald400 else Crimson500).copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (groupWon) "🎉 GROUP VICTORY!" else "🎭 IMPOSTER VICTORY!",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = if (groupWon) Emerald400 else Crimson500,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("victory_banner_title")
                    )
                }

                Text(
                    text = if (groupWon) "The Group successfully caught the Imposter!" else "$imposterName fooled the group and escaped!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                // Imposter Reveal Card
                ImmersiveHeroCard(
                    borderColor = if (groupWon) Emerald400 else Crimson500
                ) {
                    MasqueradeLogo(size = 80.dp, isImposter = !groupWon)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("THE SECRET IMPOSTER WAS", style = MaterialTheme.typography.labelSmall, color = Gold400, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = imposterName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = if (groupWon) Emerald400 else Crimson500,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("revealed_imposter_name")
                    )
                }

                // Real Movie Reveal Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Gold500.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                        .shadow(16.dp, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = Gold500)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SECRET MOVIE REVEALED", style = MaterialTheme.typography.labelSmall, color = Gold400, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = movie?.title ?: "Movie Title",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Black,
                            color = Gold500,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("revealed_movie_title")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val lang = movie?.language
                            ResultBadge("${lang?.flagEmoji ?: "🎬"} ${lang?.displayName ?: ""}")
                            ResultBadge("${movie?.year ?: ""}")
                            ResultBadge(movie?.genre ?: "")
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("Starring: ${movie?.starring ?: ""}", style = MaterialTheme.typography.bodyMedium, color = Color.LightGray)
                        Text("Director: ${movie?.director ?: ""}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }

                // Vote Breakdown Tally
                Card(
                    colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.HowToVote, contentDescription = null, tint = Gold500)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("VOTE TALLY BREAKDOWN", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Gold400, letterSpacing = 1.sp)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        uiState.playerNames.forEachIndexed { idx, name ->
                            val count = uiState.voteCounts[idx] ?: 0
                            val isImposter = idx == uiState.imposterIndex

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = name + if (isImposter) " 🎭" else "",
                                        fontWeight = if (isImposter) FontWeight.Black else FontWeight.Normal,
                                        color = if (isImposter) Crimson500 else Color.White
                                    )
                                }
                                Text(
                                    text = "$count ${if (count == 1) "vote" else "votes"}",
                                    fontWeight = FontWeight.Bold,
                                    color = Gold500
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action Buttons
                Button(
                    onClick = onPlayNextRound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = Gold500)
                        .testTag("play_next_round_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = ImmersiveBlack)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("PLAY NEXT ROUND 🎬", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }

                OutlinedButton(
                    onClick = onChangeSetup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("change_setup_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ImmersiveSurfaceVariant),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(Gold500, Gold400)))
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = Gold500)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Change Game Setup", color = Gold500, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ResultBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ImmersiveSurfaceVariant)
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = Gold400, fontWeight = FontWeight.Bold)
    }
}

