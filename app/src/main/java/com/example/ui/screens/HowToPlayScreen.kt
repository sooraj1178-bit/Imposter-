package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.FilmStripHeader
import com.example.ui.components.ImmersiveBackground
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.ImmersiveBlack
import com.example.ui.theme.ImmersiveCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowToPlayScreen(onBack: () -> Unit) {
    ImmersiveBackground {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("How to Play", fontWeight = FontWeight.Bold, color = Gold500) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Gold500)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                RuleStepCard(
                    step = "1",
                    icon = Icons.Default.Group,
                    title = "Setup Players & Filters",
                    description = "Gather 3 to 10 friends around one phone. Choose whether you want Malayalam, Tamil, or Both, and select an Era or Genre filter."
                )

                RuleStepCard(
                    step = "2",
                    icon = Icons.Default.Visibility,
                    title = "Pass & Secret Reveal",
                    description = "Pass the phone to each player in sequence. Tap to reveal your secret role:\n• Knowers: See the real movie title & details.\n• Imposter (1 per round): Sees 'YOU ARE THE IMPOSTER' and must bluff!"
                )

                RuleStepCard(
                    step = "3",
                    icon = Icons.Default.RecordVoiceOver,
                    title = "Give Vague Clues",
                    description = "Talk out loud! Each player gives ONE vague clue about the movie without saying the title. The Imposter listens closely and bluffs along!"
                )

                RuleStepCard(
                    step = "4",
                    icon = Icons.Default.HowToVote,
                    title = "Vote for the Imposter",
                    description = "Pass the phone around to vote secretly (or count hands) on who you suspect is the Imposter."
                )

                RuleStepCard(
                    step = "5",
                    icon = Icons.Default.Star,
                    title = "Winning Conditions",
                    description = "• Group Wins: If the majority successfully votes for the Imposter!\n• Imposter Wins: If the Imposter escapes detection or gets fewer votes!"
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun RuleStepCard(
    step: String,
    icon: ImageVector,
    title: String,
    description: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Gold500,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("STEP $step: $title", fontWeight = FontWeight.Black, color = Gold500, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text(description, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
        }
    }
}

