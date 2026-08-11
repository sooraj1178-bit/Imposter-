package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.ImmersiveBlack
import com.example.ui.theme.ImmersiveCard
import com.example.ui.theme.ImmersiveSurfaceVariant
import com.example.ui.viewmodel.GameUiState

@Composable
fun DiscussionScreen(
    uiState: GameUiState,
    onStartTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onAddTimerSeconds: (Int) -> Unit,
    onNextSpeaker: () -> Unit,
    onProceedToVoting: () -> Unit
) {
    val currentSpeakerName = uiState.playerNames.getOrElse(uiState.currentSpeakerIndex) { "Player ${uiState.currentSpeakerIndex + 1}" }

    val minutes = uiState.discussionTimeRemaining / 60
    val seconds = uiState.discussionTimeRemaining % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)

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
                // Header Banner Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Gold500.copy(alpha = 0.15f))
                        .border(1.dp, Gold500.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🗣️ DISCUSSION PHASE",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        ),
                        color = Gold400
                    )
                }

                Text(
                    text = "Everyone gives 1 vague clue about the movie!",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                // Current Speaker Spotlight Card
                ImmersiveHeroCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = Gold500)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("NOW SPEAKING", style = MaterialTheme.typography.labelSmall, color = Gold400, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = currentSpeakerName,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black,
                        color = Gold500,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("current_speaker_name")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Give your clue out loud! Don't say the movie title.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = onNextSpeaker,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("next_speaker_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = ImmersiveSurfaceVariant),
                        border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(Gold500, Gold400)))
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = null, tint = Gold500)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Next Speaker Turn", color = Gold500, fontWeight = FontWeight.Bold)
                    }
                }

                // Countdown Timer Card
                Card(
                    modifier = Modifier.fillMaxWidth().border(1.dp, Gold500.copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = Gold500)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("DISCUSSION TIMER", style = MaterialTheme.typography.labelSmall, color = Gold400, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Black,
                            color = if (uiState.discussionTimeRemaining < 15) Crimson500 else Gold500,
                            modifier = Modifier.testTag("discussion_timer_text")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Timer Controls Row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (uiState.isTimerRunning) {
                                Button(
                                    onClick = onPauseTimer,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Crimson500, contentColor = Color.White)
                                ) {
                                    Icon(Icons.Default.Pause, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pause")
                                }
                            } else {
                                Button(
                                    onClick = onStartTimer,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = ImmersiveBlack)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Start", fontWeight = FontWeight.Bold)
                                }
                            }

                            OutlinedButton(
                                onClick = { onAddTimerSeconds(30) },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Gold500)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+30s", color = Gold500, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Rules Reminder Checklist
                Card(
                    colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("💡 Discussion Guidelines:", fontWeight = FontWeight.Bold, color = Gold400, style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("1. Knowers give subtle clues (e.g., mention songs, setting, or director vibe).", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        Text("2. Imposter MUST bluff! Give vague clues like 'Great dialogue' or 'High energy'.", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        Text("3. Pay attention to who seems hesitant, overly vague, or repeats others!", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Proceed to Voting Button
                Button(
                    onClick = onProceedToVoting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = Gold500)
                        .testTag("proceed_to_voting_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = ImmersiveBlack)
                ) {
                    Icon(Icons.Default.HowToVote, contentDescription = null, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("PROCEED TO VOTING", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

