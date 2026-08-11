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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EraFilter
import com.example.data.model.LanguageFilter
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    uiState: GameUiState,
    onBack: () -> Unit,
    onUpdatePlayerCount: (Int) -> Unit,
    onUpdatePlayerName: (Int, String) -> Unit,
    onSetLanguageFilter: (LanguageFilter) -> Unit,
    onSetEraFilter: (EraFilter) -> Unit,
    onSetGenreFilter: (String) -> Unit,
    onSetTimerDuration: (Int) -> Unit,
    onSetVotingMode: (VotingMode) -> Unit,
    onStartGame: () -> Unit
) {
    ImmersiveBackground {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Game Setup", fontWeight = FontWeight.Bold, color = Gold500) },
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                // Error notice if filters produced 0 movies
                uiState.errorMessage?.let { error ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Crimson500.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, Crimson500, RoundedCornerShape(16.dp))
                    ) {
                        Text(
                            text = error,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                // Section 1: Number of Players
                Card(
                    colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Gold500.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Group, contentDescription = null, tint = Gold500)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Player Count", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }

                            // Stepper (- / +)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onUpdatePlayerCount(uiState.playerCount - 1) },
                                    enabled = uiState.playerCount > 3
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = if (uiState.playerCount > 3) Gold500 else Color.Gray)
                                }
                                Text(
                                    text = "${uiState.playerCount}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = Gold500,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                                IconButton(
                                    onClick = { onUpdatePlayerCount(uiState.playerCount + 1) },
                                    enabled = uiState.playerCount < 10
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = if (uiState.playerCount < 10) Gold500 else Color.Gray)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Player Name Inputs
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            uiState.playerNames.forEachIndexed { index, name ->
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { onUpdatePlayerName(index, it) },
                                    label = { Text("Player ${index + 1}") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("player_input_$index"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Gold500,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                        focusedLabelColor = Gold500,
                                        unfocusedContainerColor = ImmersiveSurfaceVariant,
                                        focusedContainerColor = ImmersiveSurfaceVariant
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                                )
                            }
                        }
                    }
                }

                // Section 2: Movie Language Filter
                Card(
                    colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Gold500.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = Gold500)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Movie Language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LanguageFilter.entries.forEach { filter ->
                                val isSelected = uiState.languageFilter == filter
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSelected) Gold500 else ImmersiveSurfaceVariant)
                                        .border(1.dp, if (isSelected) Gold500 else Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                        .clickable { onSetLanguageFilter(filter) }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = filter.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) ImmersiveBlack else Color.White,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 3: Era & Genre Filter
                Card(
                    colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Gold500.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Era & Release Period", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EraFilter.entries.forEach { era ->
                                val isSelected = uiState.eraFilter == era
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSetEraFilter(era) },
                                    label = { Text(era.displayName) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Gold500,
                                        selectedLabelColor = ImmersiveBlack,
                                        containerColor = ImmersiveSurfaceVariant
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Genre Focus", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        val genres = listOf("All", "Action", "Comedy", "Thriller", "Romance", "Crime", "Drama")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(genres) { genre ->
                                val isSelected = uiState.genreFilter == genre
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSetGenreFilter(genre) },
                                    label = { Text(genre) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Crimson500,
                                        selectedLabelColor = Color.White,
                                        containerColor = ImmersiveSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }

                // Section 4: Discussion Round Timer
                Card(
                    colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Gold500.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = Gold500)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Discussion Round Timer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val timerOptions = listOf(
                            60 to "1 Min",
                            120 to "2 Min",
                            180 to "3 Min",
                            300 to "5 Min"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            timerOptions.forEach { (sec, label) ->
                                val isSelected = uiState.timerDurationSeconds == sec
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isSelected) Gold500 else ImmersiveSurfaceVariant)
                                        .border(1.dp, if (isSelected) Gold500 else Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                                        .clickable { onSetTimerDuration(sec) }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) ImmersiveBlack else Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 5: Voting Mode
                Card(
                    colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Gold500.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Voting Style", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))

                        VotingMode.entries.forEach { mode ->
                            val isSelected = uiState.votingMode == mode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) Gold500.copy(alpha = 0.15f) else Color.Transparent)
                                    .border(1.dp, if (isSelected) Gold500 else Color.Transparent, RoundedCornerShape(16.dp))
                                    .clickable { onSetVotingMode(mode) }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isSelected) "🔘" else "⚪",
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                Column {
                                    Text(mode.displayName, fontWeight = FontWeight.Bold, color = if (isSelected) Gold500 else Color.White)
                                    Text(mode.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }

                // Big Start Game Button
                Button(
                    onClick = onStartGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = Gold500)
                        .testTag("start_round_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = ImmersiveBlack)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("LET'S PLAY!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

