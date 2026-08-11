package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.example.ui.components.SprocketHoleRow
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.ImmersiveBlack
import com.example.ui.theme.ImmersiveCard
import com.example.ui.theme.ImmersiveSurfaceVariant
import com.example.ui.viewmodel.GameUiState

@Composable
fun RevealScreen(
    uiState: GameUiState,
    onRevealRole: () -> Unit,
    onFinishRevealAndPass: () -> Unit
) {
    val currentPlayerName = uiState.playerNames.getOrElse(uiState.revealPlayerIndex) { "Player ${uiState.revealPlayerIndex + 1}" }
    val isImposter = uiState.revealPlayerIndex == uiState.imposterIndex
    val movie = uiState.currentMovie
    val glowColor = if (uiState.isRevealed && isImposter) Crimson500 else Gold500

    ImmersiveBackground(glowColor = glowColor) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            FilmStripHeader()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Header Player Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(glowColor.copy(alpha = 0.15f))
                        .border(1.dp, glowColor.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "PLAYER ${uiState.revealPlayerIndex + 1} OF ${uiState.playerNames.size}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        ),
                        color = glowColor
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (!uiState.isRevealed) {
                    // STATE A: Pass Phone Screen
                    ImmersiveHeroCard {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Gold500.copy(alpha = 0.15f))
                                .border(1.dp, Gold500.copy(alpha = 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Gold500,
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "PASS PHONE TO",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 2.sp
                        )

                        Text(
                            text = currentPlayerName,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Black,
                            color = Gold500,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        Text(
                            text = "Ensure nobody else is looking at the screen!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        Button(
                            onClick = onRevealRole,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Gold500)
                                .testTag("tap_to_reveal_button"),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = ImmersiveBlack)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("TAP TO REVEAL ROLE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                } else {
                    // STATE B: Revealed Secret Card
                    AnimatedVisibility(
                        visible = uiState.isRevealed,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        if (isImposter) {
                            // IMPOSTER CARD
                            ImmersiveHeroCard(
                                borderColor = Crimson500.copy(alpha = 0.6f),
                                containerColor = Color(0xFF1F0C15)
                            ) {
                                MasqueradeLogo(size = 90.dp, isImposter = true)

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "YOU ARE THE IMPOSTER!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Black,
                                    color = Crimson500,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("imposter_role_text")
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // STRATEGIC HINT FOR IMPOSTER
                                val imposterHint = buildString {
                                    movie?.let { m ->
                                        append("${m.language.flagEmoji} ${m.language.displayName} • ${m.genre} (${m.year})")
                                    } ?: append("🎬 Regional Cinema Blockbuster")
                                }

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Gold500.copy(alpha = 0.15f)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Gold500.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "🕵️ STRATEGIC MOVIE HINT:",
                                            fontWeight = FontWeight.Black,
                                            color = Gold500,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Category: $imposterHint",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Gold400
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Use this category to craft a clever, vague clue that fits without knowing the exact movie title!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.LightGray
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Crimson500.copy(alpha = 0.15f)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "🎭 Your Mission:",
                                            fontWeight = FontWeight.Bold,
                                            color = Crimson500,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "You DO NOT know the exact movie! Listen closely as others talk, blend in using your hint, and bluff your way through.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ImmersiveSurfaceVariant),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "💡 Safe Bluffing Tips:",
                                            fontWeight = FontWeight.Bold,
                                            color = Gold400,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text("• 'The background music was iconic!'", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                        Text("• 'The climax fight scene was intense!'", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                        Text("• 'A massive blockbuster for the lead actor.'", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Button(
                                    onClick = onFinishRevealAndPass,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Crimson500)
                                        .testTag("hide_pass_button"),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Crimson500, contentColor = Color.White)
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("GOT IT! HIDE & PASS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            // KNOWER CARD
                            ImmersiveHeroCard {
                                Icon(
                                    imageVector = Icons.Default.Movie,
                                    contentDescription = null,
                                    tint = Gold500,
                                    modifier = Modifier.size(54.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "YOU ARE A KNOWER",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald400,
                                    letterSpacing = 1.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Movie Title Display
                                Text(
                                    text = movie?.title ?: "Movie Name",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Black,
                                    color = Gold500,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("knower_movie_title")
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Badges
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val lang = movie?.language
                                    BadgeChip("${lang?.flagEmoji ?: "🎬"} ${lang?.displayName ?: ""}")
                                    BadgeChip("${movie?.year ?: ""}")
                                    BadgeChip(movie?.genre ?: "")
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ImmersiveSurfaceVariant),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("Cast: ${movie?.starring ?: ""}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                        Text("Director: ${movie?.director ?: ""}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Gold500.copy(alpha = 0.1f)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("💡 Give Vague Clues Like:", fontWeight = FontWeight.Bold, color = Gold400, style = MaterialTheme.typography.labelMedium)
                                        val sampleClue = movie?.clues?.randomOrNull() ?: "Describe the plot setting without mentioning character names!"
                                        Text("• \"$sampleClue\"", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                        Text("• Don't say the title directly!", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Button(
                                    onClick = onFinishRevealAndPass,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Gold500)
                                        .testTag("hide_pass_button"),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = ImmersiveBlack)
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("GOT IT! HIDE & PASS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ImmersiveSurfaceVariant)
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = Gold400, fontWeight = FontWeight.Bold)
    }
}

