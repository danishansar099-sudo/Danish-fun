package com.example.data

enum class FunTab {
    PLAY,
    HYGGE,
    WHEEL,
    LAUGHS,
    TROPHIES,
}

enum class MiniGameId {
    TAP_BLITZ,
    MEMORY_FLIP,
    QUICK_QUIZ,
    COLOR_CLASH,
}

enum class LaughCategory(val label: String) {
    ALL("All"),
    JOKES("Jokes"),
    RIDDLES("Riddles"),
    FACTS("Facts"),
}

data class TriviaQuestion(
    val id: String,
    val category: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val funFact: String,
)

data class LaughItem(
    val id: String,
    val category: LaughCategory,
    val prompt: String,
    val reveal: String,
    val tag: String,
)

data class WheelPreset(
    val id: String,
    val name: String,
    val items: List<String>,
)

data class PlayerRank(
    val title: String,
    val minXp: Int,
    val nextXp: Int?,
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressText: String,
)

data class FunStats(
    val totalXp: Int = 0,
    val gamesPlayed: Int = 0,
    val bestTapBlitz: Int = 0,
    val bestMemoryMoves: Int = 0, // Lower is better; 0 means unplayed
    val bestQuizScore: Int = 0,
    val bestColorClash: Int = 0,
    val totalSpins: Int = 0,
    val hyggeRitualsCreated: Int = 0,
    val favoriteLaughIds: Set<String> = emptySet(),
    val savedHyggeKeys: Set<String> = emptySet(),
    val customWheelItems: List<String> = listOf(
        "Order pizza",
        "Watch a comedy",
        "10 jumping jacks",
        "Call a friend",
        "Learn a magic trick",
        "Ice cream run",
    ),
    val hapticsEnabled: Boolean = true,
    val darkModeOverride: Boolean? = null,
    val currentStreak: Int = 1,
    val lastActiveDayEpoch: Long = 0L,
) {
    fun rank(): PlayerRank = when {
        totalXp >= 2000 -> PlayerRank("Fun Legend", 2000, null)
        totalXp >= 1000 -> PlayerRank("Arcade Ace", 1000, 2000)
        totalXp >= 450 -> PlayerRank("Combo Hero", 450, 1000)
        totalXp >= 150 -> PlayerRank("Spark Player", 150, 450)
        else -> PlayerRank("Rookie", 0, 150)
    }
}
