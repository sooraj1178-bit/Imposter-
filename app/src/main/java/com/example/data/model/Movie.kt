package com.example.data.model

enum class MovieLanguage(val displayName: String, val flagEmoji: String) {
    MALAYALAM("Malayalam", "🌴"),
    TAMIL("Tamil", "🦁")
}

enum class MovieEra(val displayName: String) {
    CLASSIC("Classic (Pre-2010)"),
    RECENT("Recent Hits (2010+)"),
    ANY("All Eras")
}

data class Movie(
    val id: String,
    val title: String,
    val language: MovieLanguage,
    val year: Int,
    val genre: String,
    val starring: String,
    val director: String,
    val clues: List<String>,
    val isCustom: Boolean = false
) {
    val era: MovieEra
        get() = if (year < 2010) MovieEra.CLASSIC else MovieEra.RECENT
}

enum class LanguageFilter(val displayName: String) {
    BOTH("Both (Malayalam + Tamil)"),
    MALAYALAM_ONLY("Malayalam Only"),
    TAMIL_ONLY("Tamil Only")
}

enum class EraFilter(val displayName: String) {
    ANY("All Eras"),
    CLASSIC("Classics (Pre-2010)"),
    RECENT("Recent (2010+)")
}

enum class VotingMode(val displayName: String, val description: String) {
    SECRET_PASS("Secret Pass & Vote", "Pass device around so votes are private"),
    OPEN_GROUP("Open Group Vote", "Discuss aloud and pick together")
}
