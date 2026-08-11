package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.EraFilter
import com.example.data.model.LanguageFilter
import com.example.data.model.Movie
import com.example.data.model.MovieLanguage
import com.example.data.model.VotingMode
import com.example.data.repository.MovieRepository
import com.example.ui.audio.SoundEffects
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Screen {
    HOME,
    SETUP,
    REVEAL_SEQUENCE,
    DISCUSSION,
    VOTING,
    RESULTS,
    HOW_TO_PLAY,
    CUSTOM_MOVIES
}

enum class WinningTeam {
    GROUP_WINS,
    IMPOSTER_WINS
}

data class GameUiState(
    val currentScreen: Screen = Screen.HOME,
    
    // Setup Settings
    val playerCount: Int = 4,
    val playerNames: List<String> = listOf("Player 1", "Player 2", "Player 3", "Player 4"),
    val languageFilter: LanguageFilter = LanguageFilter.BOTH,
    val eraFilter: EraFilter = EraFilter.ANY,
    val genreFilter: String = "All",
    val timerDurationSeconds: Int = 180, // 3 minutes default
    val votingMode: VotingMode = VotingMode.SECRET_PASS,
    
    // Round Active Data
    val currentMovie: Movie? = null,
    val imposterIndex: Int = -1,
    val revealPlayerIndex: Int = 0,
    val isRevealed: Boolean = false,
    val revealedPlayers: Set<Int> = emptySet(),
    
    // Discussion State
    val discussionTimeRemaining: Int = 180,
    val isTimerRunning: Boolean = false,
    val currentSpeakerIndex: Int = 0,
    
    // Voting State
    val votingPlayerIndex: Int = 0,
    val votes: Map<Int, Int> = emptyMap(), // VoterIndex -> SuspectIndex
    
    // Results State
    val winningTeam: WinningTeam? = null,
    val voteCounts: Map<Int, Int> = emptyMap(), // SuspectIndex -> VoteCount
    val imposterCaught: Boolean = false,
    val usedMovieIds: Set<String> = emptySet(),
    
    // Global Game Statistics
    val totalRoundsPlayed: Int = 0,
    val groupWinsCount: Int = 0,
    val imposterWinsCount: Int = 0,
    
    // Error / Notice Message
    val errorMessage: String? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MovieRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun navigateTo(screen: Screen) {
        _uiState.update { it.copy(currentScreen = screen, errorMessage = null) }
    }

    fun updatePlayerCount(count: Int) {
        val clamped = count.coerceIn(3, 10)
        _uiState.update { state ->
            val newNames = state.playerNames.toMutableList()
            if (clamped > newNames.size) {
                for (i in (newNames.size + 1)..clamped) {
                    newNames.add("Player $i")
                }
            } else if (clamped < newNames.size) {
                while (newNames.size > clamped) {
                    newNames.removeAt(newNames.size - 1)
                }
            }
            state.copy(playerCount = clamped, playerNames = newNames)
        }
    }

    fun updatePlayerName(index: Int, name: String) {
        _uiState.update { state ->
            val updated = state.playerNames.toMutableList()
            if (index in updated.indices) {
                updated[index] = name
            }
            state.copy(playerNames = updated)
        }
    }

    fun setLanguageFilter(filter: LanguageFilter) {
        _uiState.update { it.copy(languageFilter = filter) }
    }

    fun setEraFilter(filter: EraFilter) {
        _uiState.update { it.copy(eraFilter = filter) }
    }

    fun setGenreFilter(genre: String) {
        _uiState.update { it.copy(genreFilter = genre) }
    }

    fun setTimerDuration(seconds: Int) {
        _uiState.update { it.copy(timerDurationSeconds = seconds, discussionTimeRemaining = seconds) }
    }

    fun setVotingMode(mode: VotingMode) {
        _uiState.update { it.copy(votingMode = mode) }
    }

    fun startNewRound() {
        val state = uiState.value
        val pool = repository.getFilteredMovies(
            languageFilter = state.languageFilter,
            eraFilter = state.eraFilter,
            genreFilter = state.genreFilter,
            usedMovieIds = state.usedMovieIds
        )

        if (pool.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "No movies match your filters! Try changing language or genre.") }
            return
        }

        val selectedMovie = pool.random()
        val randomImposterIndex = (0 until state.playerNames.size).random()

        _uiState.update {
            it.copy(
                currentMovie = selectedMovie,
                imposterIndex = randomImposterIndex,
                revealPlayerIndex = 0,
                isRevealed = false,
                revealedPlayers = emptySet(),
                discussionTimeRemaining = state.timerDurationSeconds,
                isTimerRunning = false,
                currentSpeakerIndex = 0,
                votingPlayerIndex = 0,
                votes = emptyMap(),
                winningTeam = null,
                voteCounts = emptyMap(),
                errorMessage = null,
                currentScreen = Screen.REVEAL_SEQUENCE
            )
        }
    }

    fun revealRoleForCurrentPlayer() {
        _uiState.update { it.copy(isRevealed = true) }
        val isImposter = uiState.value.revealPlayerIndex == uiState.value.imposterIndex
        if (isImposter) {
            SoundEffects.playImposterAlert()
        } else {
            SoundEffects.playKnowerChime()
        }
    }

    fun finishRoleRevealForCurrentPlayer() {
        val state = uiState.value
        val updatedRevealed = state.revealedPlayers + state.revealPlayerIndex
        
        if (state.revealPlayerIndex + 1 < state.playerNames.size) {
            _uiState.update {
                it.copy(
                    revealPlayerIndex = state.revealPlayerIndex + 1,
                    isRevealed = false,
                    revealedPlayers = updatedRevealed
                )
            }
        } else {
            // All players revealed, proceed to Discussion
            _uiState.update {
                it.copy(
                    revealedPlayers = updatedRevealed,
                    isRevealed = false,
                    currentScreen = Screen.DISCUSSION,
                    discussionTimeRemaining = state.timerDurationSeconds,
                    isTimerRunning = true,
                    currentSpeakerIndex = 0
                )
            }
            startTimer()
        }
    }

    fun startTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(isTimerRunning = true) }
        timerJob = viewModelScope.launch {
            while (uiState.value.discussionTimeRemaining > 0 && uiState.value.isTimerRunning) {
                delay(1000L)
                _uiState.update {
                    val nextTime = (it.discussionTimeRemaining - 1).coerceAtLeast(0)
                    if (nextTime <= 10 && nextTime > 0) {
                        SoundEffects.playTimerTick()
                    }
                    it.copy(discussionTimeRemaining = nextTime)
                }
            }
            if (uiState.value.discussionTimeRemaining == 0) {
                _uiState.update { it.copy(isTimerRunning = false) }
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(isTimerRunning = false) }
    }

    fun addTimerSeconds(seconds: Int) {
        _uiState.update { it.copy(discussionTimeRemaining = (it.discussionTimeRemaining + seconds).coerceAtLeast(0)) }
    }

    fun nextSpeaker() {
        _uiState.update {
            val next = (it.currentSpeakerIndex + 1) % it.playerNames.size
            it.copy(currentSpeakerIndex = next)
        }
    }

    fun startVotingPhase() {
        pauseTimer()
        _uiState.update {
            it.copy(
                currentScreen = Screen.VOTING,
                votingPlayerIndex = 0,
                votes = emptyMap()
            )
        }
    }

    fun castVote(voterIndex: Int, suspectIndex: Int) {
        val state = uiState.value
        val updatedVotes = state.votes + (voterIndex to suspectIndex)
        SoundEffects.playRevealTone()

        if (state.votingMode == VotingMode.SECRET_PASS) {
            if (state.votingPlayerIndex + 1 < state.playerNames.size) {
                _uiState.update {
                    it.copy(
                        votes = updatedVotes,
                        votingPlayerIndex = state.votingPlayerIndex + 1
                    )
                }
            } else {
                // All secret votes in! Calculate results
                _uiState.update { it.copy(votes = updatedVotes) }
                calculateResults()
            }
        } else {
            // Open group voting mode
            _uiState.update { it.copy(votes = updatedVotes) }
        }
    }

    fun calculateResults() {
        val state = uiState.value
        val votes = state.votes
        
        // Count votes per suspect
        val counts = mutableMapOf<Int, Int>()
        for (i in 0 until state.playerNames.size) {
            counts[i] = 0
        }
        votes.values.forEach { suspectIdx ->
            counts[suspectIdx] = (counts[suspectIdx] ?: 0) + 1
        }

        val imposterIndex = state.imposterIndex
        val imposterVoteCount = counts[imposterIndex] ?: 0

        // Find max votes received by any player
        val maxVotes = counts.values.maxOrNull() ?: 0

        // Check if Imposter received strictly the highest vote count (majority caught them)
        // Tie or lower votes means Imposter Escapes!
        val highestVoteReceivers = counts.filter { it.value == maxVotes }.keys
        val imposterCaught = highestVoteReceivers.contains(imposterIndex) && highestVoteReceivers.size == 1 && maxVotes > 0

        val winningTeam = if (imposterCaught) WinningTeam.GROUP_WINS else WinningTeam.IMPOSTER_WINS

        if (imposterCaught) {
            SoundEffects.playVictoryFanfare()
        } else {
            SoundEffects.playImposterAlert()
        }

        val currentMovieId = state.currentMovie?.id
        val updatedUsedMovies = if (currentMovieId != null) state.usedMovieIds + currentMovieId else state.usedMovieIds

        _uiState.update {
            it.copy(
                winningTeam = winningTeam,
                voteCounts = counts,
                imposterCaught = imposterCaught,
                totalRoundsPlayed = it.totalRoundsPlayed + 1,
                groupWinsCount = if (winningTeam == WinningTeam.GROUP_WINS) it.groupWinsCount + 1 else it.groupWinsCount,
                imposterWinsCount = if (winningTeam == WinningTeam.IMPOSTER_WINS) it.imposterWinsCount + 1 else it.imposterWinsCount,
                usedMovieIds = updatedUsedMovies,
                currentScreen = Screen.RESULTS
            )
        }
    }

    // Custom Movies Management
    fun getCustomMovies(): List<Movie> = repository.getAllMovies().filter { it.isCustom }
    fun getAllMovies(): List<Movie> = repository.getAllMovies()

    fun addCustomMovie(
        title: String,
        language: MovieLanguage,
        year: Int,
        genre: String,
        starring: String,
        director: String,
        clues: List<String>
    ) {
        val id = "c_${System.currentTimeMillis()}"
        val movie = Movie(id, title, language, year, genre, starring, director, clues, isCustom = true)
        repository.saveCustomMovie(movie)
    }

    fun deleteCustomMovie(id: String) {
        repository.deleteCustomMovie(id)
    }
}
