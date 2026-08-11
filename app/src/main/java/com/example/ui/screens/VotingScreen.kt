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
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VotingMode
import com.example.ui.components.FilmStripHeader
import com.example.ui.components.ImmersiveBackground
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.ImmersiveBlack
import com.example.ui.theme.ImmersiveCard
import com.example.ui.theme.ImmersiveSurfaceVariant
import com.example.ui.viewmodel.GameUiState

@Composable
fun VotingScreen(
    uiState: GameUiState,
    onCastVote: (voterIndex: Int, suspectIndex: Int) -> Unit,
    onCalculateResults: () -> Unit
) {
    if (uiState.votingMode == VotingMode.SECRET_PASS) {
        SecretPassVotingFlow(uiState = uiState, onCastVote = onCastVote)
    } else {
        OpenGroupVotingFlow(uiState = uiState, onCastVote = onCastVote, onCalculateResults = onCalculateResults)
    }
}

@Composable
private fun SecretPassVotingFlow(
    uiState: GameUiState,
    onCastVote: (voterIndex: Int, suspectIndex: Int) -> Unit
) {
    val voterIndex = uiState.votingPlayerIndex
    val voterName = uiState.playerNames.getOrElse(voterIndex) { "Player ${voterIndex + 1}" }

    var selectedSuspectIndex by remember(voterIndex) { mutableStateOf<Int?>(null) }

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
                // Header Progress Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Gold500.copy(alpha = 0.15f))
                        .border(1.dp, Gold500.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "VOTING PHASE • PLAYER ${voterIndex + 1} OF ${uiState.playerNames.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Gold400,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Active Voter Banner Card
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
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(Gold500.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PersonSearch, contentDescription = null, tint = Gold500, modifier = Modifier.size(40.dp))
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("SECRET BALLOT FOR", style = MaterialTheme.typography.labelSmall, color = Gold400, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = voterName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = Gold500
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Who do you suspect is the Imposter?", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)

                        Spacer(modifier = Modifier.height(24.dp))

                        // Player Suspect Buttons Grid
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            uiState.playerNames.forEachIndexed { candidateIdx, candidateName ->
                                val isSelf = candidateIdx == voterIndex
                                val isSelected = selectedSuspectIndex == candidateIdx

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            when {
                                                isSelected -> Crimson500
                                                isSelf -> ImmersiveSurfaceVariant.copy(alpha = 0.5f)
                                                else -> ImmersiveSurfaceVariant
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            when {
                                                isSelected -> Crimson500
                                                else -> Color.White.copy(alpha = 0.1f)
                                            },
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clickable(enabled = !isSelf) {
                                            selectedSuspectIndex = candidateIdx
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                        .testTag("suspect_item_$candidateIdx")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = if (isSelected) Color.White else if (isSelf) Color.Gray else Gold400
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = candidateName + if (isSelf) " (You)" else "",
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else if (isSelf) Color.Gray else Color.White
                                            )
                                        }

                                        if (isSelected) {
                                            Text("🎭 SUSPECT", fontWeight = FontWeight.Black, color = Color.White, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                selectedSuspectIndex?.let { suspectIdx ->
                                    onCastVote(voterIndex, suspectIdx)
                                }
                            },
                            enabled = selectedSuspectIndex != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(12.dp, RoundedCornerShape(18.dp), spotColor = Crimson500)
                                .testTag("confirm_vote_button"),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Crimson500,
                                contentColor = Color.White,
                                disabledContainerColor = Color.DarkGray
                            )
                        ) {
                            Icon(Icons.Default.HowToVote, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("LOCK IN VOTE & PASS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpenGroupVotingFlow(
    uiState: GameUiState,
    onCastVote: (voterIndex: Int, suspectIndex: Int) -> Unit,
    onCalculateResults: () -> Unit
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
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Gold500.copy(alpha = 0.15f))
                        .border(1.dp, Gold500.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🗳️ OPEN GROUP VOTING",
                        style = MaterialTheme.typography.labelLarge,
                        color = Gold400,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Count hands or select votes below:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Gold500.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        uiState.playerNames.forEachIndexed { voterIdx, voterName ->
                            val currentVote = uiState.votes[voterIdx]
                            Text(
                                text = "Vote of $voterName:",
                                style = MaterialTheme.typography.labelMedium,
                                color = Gold400,
                                modifier = Modifier.padding(top = 8.dp, bottom = 6.dp),
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                uiState.playerNames.forEachIndexed { suspectIdx, suspectName ->
                                    if (voterIdx != suspectIdx) {
                                        val isChosen = currentVote == suspectIdx
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isChosen) Crimson500 else ImmersiveSurfaceVariant)
                                                .border(1.dp, if (isChosen) Crimson500 else Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                                .clickable { onCastVote(voterIdx, suspectIdx) }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = suspectName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isChosen) Color.White else Color.LightGray,
                                                maxLines = 1,
                                                fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onCalculateResults,
                    enabled = uiState.votes.size >= uiState.playerNames.size / 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = Gold500)
                        .testTag("tally_results_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = ImmersiveBlack)
                ) {
                    Text("REVEAL RESULTS 🎭", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

