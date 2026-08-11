package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Movie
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Movie
import com.example.data.model.MovieLanguage
import com.example.ui.components.FilmStripHeader
import com.example.ui.components.ImmersiveBackground
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.ImmersiveBlack
import com.example.ui.theme.ImmersiveCard
import com.example.ui.theme.ImmersiveSurfaceVariant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomMoviesScreen(
    customMovies: List<Movie>,
    totalMovieCount: Int,
    onBack: () -> Unit,
    onAddMovie: (title: String, lang: MovieLanguage, year: Int, genre: String, starring: String, director: String, clues: List<String>) -> Unit,
    onDeleteMovie: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf(MovieLanguage.MALAYALAM) }
    var yearText by remember { mutableStateOf("2024") }
    var genre by remember { mutableStateOf("Comedy / Drama") }
    var starring by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var clueText by remember { mutableStateOf("") }

    ImmersiveBackground {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Movie Pool ($totalMovieCount)", fontWeight = FontWeight.Bold, color = Gold500) },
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Header Banner with Add Custom Movie Button
                Card(
                    colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Gold500.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("🎬 Curated + Custom Movie Pool", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Gold500)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Ships pre-loaded with 200+ top Malayalam & Tamil blockbusters. You can also add custom movies for your friend group!", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { showAddDialog = !showAddDialog },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("add_custom_movie_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = ImmersiveBlack)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (showAddDialog) "Close Form" else "Add Custom Movie", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Form to Add Movie
                if (showAddDialog) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Gold500, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(18.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Add Custom Movie", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Gold500)

                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Movie Title") },
                                modifier = Modifier.fillMaxWidth().testTag("custom_title_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Gold500,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                    focusedLabelColor = Gold500,
                                    unfocusedLabelColor = Color.Gray,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MovieLanguage.entries.forEach { lang ->
                                    FilterChip(
                                        selected = selectedLang == lang,
                                        onClick = { selectedLang = lang },
                                        label = { Text("${lang.flagEmoji} ${lang.displayName}") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Gold500,
                                            selectedLabelColor = ImmersiveBlack,
                                            containerColor = ImmersiveSurfaceVariant,
                                            labelColor = Color.White
                                        )
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = yearText,
                                onValueChange = { yearText = it },
                                label = { Text("Release Year") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Gold500,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                    focusedLabelColor = Gold500,
                                    unfocusedLabelColor = Color.Gray,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            OutlinedTextField(
                                value = genre,
                                onValueChange = { genre = it },
                                label = { Text("Genre") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Gold500,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                    focusedLabelColor = Gold500,
                                    unfocusedLabelColor = Color.Gray,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            OutlinedTextField(
                                value = starring,
                                onValueChange = { starring = it },
                                label = { Text("Starring / Lead Actors") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Gold500,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                    focusedLabelColor = Gold500,
                                    unfocusedLabelColor = Color.Gray,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            OutlinedTextField(
                                value = clueText,
                                onValueChange = { clueText = it },
                                label = { Text("Vague Clue (Comma separated)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Gold500,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                    focusedLabelColor = Gold500,
                                    unfocusedLabelColor = Color.Gray,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            Button(
                                onClick = {
                                    if (title.isNotBlank()) {
                                        val year = yearText.toIntOrNull() ?: 2024
                                        val clues = clueText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                        onAddMovie(title, selectedLang, year, genre, starring, director, if (clues.isEmpty()) listOf("Inside joke / Local movie") else clues)
                                        title = ""
                                        starring = ""
                                        clueText = ""
                                        showAddDialog = false
                                    }
                                },
                                enabled = title.isNotBlank(),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_movie_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = ImmersiveBlack)
                            ) {
                                Text("SAVE TO MOVIE POOL", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // List of Custom Added Movies
                Text("Your Added Custom Movies (${customMovies.size}):", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Gold400)

                if (customMovies.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    ) {
                        Text(
                            text = "No custom movies added yet. The game will play using the 200+ built-in Malayalam & Tamil movies!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(customMovies, key = { it.id }) { movie ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = ImmersiveCard),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = "${movie.language.flagEmoji} ${movie.title} (${movie.year})", fontWeight = FontWeight.Bold, color = Gold500)
                                        Text(text = "${movie.genre} • ${movie.starring}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                    }

                                    IconButton(onClick = { onDeleteMovie(movie.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Crimson500)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

