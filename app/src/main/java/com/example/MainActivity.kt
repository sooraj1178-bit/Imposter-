package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.CustomMoviesScreen
import com.example.ui.screens.DiscussionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HowToPlayScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.RevealScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.VotingScreen
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MidnightBlack
                ) {
                    CinemaImposterApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun CinemaImposterApp(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Handle back button logically depending on screen
    BackHandler(enabled = uiState.currentScreen != Screen.HOME) {
        when (uiState.currentScreen) {
            Screen.SETUP, Screen.HOW_TO_PLAY, Screen.CUSTOM_MOVIES -> viewModel.navigateTo(Screen.HOME)
            Screen.REVEAL_SEQUENCE, Screen.DISCUSSION, Screen.VOTING -> viewModel.navigateTo(Screen.SETUP)
            Screen.RESULTS -> viewModel.navigateTo(Screen.HOME)
            Screen.HOME -> { /* Exit app default */ }
        }
    }

    Crossfade(targetState = uiState.currentScreen, label = "screen_transition") { screen ->
        when (screen) {
            Screen.HOME -> HomeScreen(
                uiState = uiState,
                onStartNewGame = { viewModel.navigateTo(Screen.SETUP) },
                onHowToPlay = { viewModel.navigateTo(Screen.HOW_TO_PLAY) },
                onCustomMovies = { viewModel.navigateTo(Screen.CUSTOM_MOVIES) }
            )

            Screen.SETUP -> SetupScreen(
                uiState = uiState,
                onBack = { viewModel.navigateTo(Screen.HOME) },
                onUpdatePlayerCount = { viewModel.updatePlayerCount(it) },
                onUpdatePlayerName = { index, name -> viewModel.updatePlayerName(index, name) },
                onSetLanguageFilter = { viewModel.setLanguageFilter(it) },
                onSetEraFilter = { viewModel.setEraFilter(it) },
                onSetGenreFilter = { viewModel.setGenreFilter(it) },
                onSetTimerDuration = { viewModel.setTimerDuration(it) },
                onSetVotingMode = { viewModel.setVotingMode(it) },
                onStartGame = { viewModel.startNewRound() }
            )

            Screen.REVEAL_SEQUENCE -> RevealScreen(
                uiState = uiState,
                onRevealRole = { viewModel.revealRoleForCurrentPlayer() },
                onFinishRevealAndPass = { viewModel.finishRoleRevealForCurrentPlayer() }
            )

            Screen.DISCUSSION -> DiscussionScreen(
                uiState = uiState,
                onStartTimer = { viewModel.startTimer() },
                onPauseTimer = { viewModel.pauseTimer() },
                onAddTimerSeconds = { viewModel.addTimerSeconds(it) },
                onNextSpeaker = { viewModel.nextSpeaker() },
                onProceedToVoting = { viewModel.startVotingPhase() }
            )

            Screen.VOTING -> VotingScreen(
                uiState = uiState,
                onCastVote = { voterIdx, suspectIdx -> viewModel.castVote(voterIdx, suspectIdx) },
                onCalculateResults = { viewModel.calculateResults() }
            )

            Screen.RESULTS -> ResultsScreen(
                uiState = uiState,
                onPlayNextRound = { viewModel.startNewRound() },
                onChangeSetup = { viewModel.navigateTo(Screen.SETUP) }
            )

            Screen.HOW_TO_PLAY -> HowToPlayScreen(
                onBack = { viewModel.navigateTo(Screen.HOME) }
            )

            Screen.CUSTOM_MOVIES -> CustomMoviesScreen(
                customMovies = viewModel.getCustomMovies(),
                totalMovieCount = viewModel.getAllMovies().size,
                onBack = { viewModel.navigateTo(Screen.HOME) },
                onAddMovie = { title, lang, year, genre, starring, director, clues ->
                    viewModel.addCustomMovie(title, lang, year, genre, starring, director, clues)
                },
                onDeleteMovie = { id ->
                    viewModel.deleteCustomMovie(id)
                }
            )
        }
    }
}
