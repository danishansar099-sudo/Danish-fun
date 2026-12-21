package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserArcadeProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val totalXp: Long = 0L,
    val gamesPlayed: Long = 0L,
    val bestTapBlitz: Long = 0L,
    val bestMemoryMoves: Long = 0L,
    val bestQuizScore: Long = 0L,
    val bestColorClash: Long = 0L,
    val totalSpins: Long = 0L,
    val currentStreak: Long = 1L,
    val lastActiveDayEpoch: Long = 0L,
    val favoriteLaughIds: List<String> = emptyList(),
    val customWheelItems: List<String> = FunStats().customWheelItems,
    val hapticsEnabled: Boolean = true,
    val darkModeOverride: String = "system",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toFunStats(): FunStats = FunStats(
        totalXp = totalXp.toInt().coerceAtLeast(0),
        gamesPlayed = gamesPlayed.toInt().coerceAtLeast(0),
        bestTapBlitz = bestTapBlitz.toInt().coerceAtLeast(0),
        bestMemoryMoves = bestMemoryMoves.toInt().coerceAtLeast(0),
        bestQuizScore = bestQuizScore.toInt().coerceIn(0, 10),
        bestColorClash = bestColorClash.toInt().coerceAtLeast(0),
        totalSpins = totalSpins.toInt().coerceAtLeast(0),
        favoriteLaughIds = favoriteLaughIds.toSet(),
        customWheelItems = customWheelItems.ifEmpty { FunStats().customWheelItems }.take(12),
        hapticsEnabled = hapticsEnabled,
        darkModeOverride = when (darkModeOverride) {
            "dark" -> true
            "light" -> false
            else -> null
        },
        currentStreak = currentStreak.toInt().coerceAtLeast(1),
        lastActiveDayEpoch = lastActiveDayEpoch.coerceAtLeast(0L),
    )
}

@Keep
@IgnoreExtraProperties
data class GameSession(
    @DocumentId val id: String = "",
    val gameId: String = MiniGameId.TAP_BLITZ.name,
    val score: Long = 0L,
    val xpEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun safeMiniGameId(): MiniGameId =
        enumValues<MiniGameId>().firstOrNull { it.name == gameId } ?: MiniGameId.TAP_BLITZ
}
