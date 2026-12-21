package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.funDataStore: DataStore<Preferences> by preferencesDataStore(name = "danish_fun_prefs")

class FunPreferencesRepository(private val context: Context) {

    private object Keys {
        val TOTAL_XP = intPreferencesKey("total_xp")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val BEST_TAP_BLITZ = intPreferencesKey("best_tap_blitz")
        val BEST_MEMORY_MOVES = intPreferencesKey("best_memory_moves")
        val BEST_QUIZ_SCORE = intPreferencesKey("best_quiz_score")
        val BEST_COLOR_CLASH = intPreferencesKey("best_color_clash")
        val TOTAL_SPINS = intPreferencesKey("total_spins")
        val HYGGE_RITUALS = intPreferencesKey("hygge_rituals_created")
        val FAVORITE_LAUGHS = stringSetPreferencesKey("favorite_laughs")
        val SAVED_HYGGE = stringSetPreferencesKey("saved_hygge_keys")
        val CUSTOM_WHEEL = stringPreferencesKey("custom_wheel_items")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val DARK_MODE_OVERRIDE = stringPreferencesKey("dark_mode_override")
        val STREAK = intPreferencesKey("current_streak")
        val LAST_ACTIVE_DAY = longPreferencesKey("last_active_day")
    }

    val statsFlow: Flow<FunStats> = context.funDataStore.data.map { prefs ->
        val rawWheel = prefs[Keys.CUSTOM_WHEEL]
        val wheelItems = if (rawWheel.isNullOrBlank()) {
            FunStats().customWheelItems
        } else {
            rawWheel.split(WHEEL_SEPARATOR).map { it.trim() }.filter { it.isNotEmpty() }
        }
        val darkOverride = when (prefs[Keys.DARK_MODE_OVERRIDE]) {
            "dark" -> true
            "light" -> false
            else -> null
        }
        FunStats(
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            gamesPlayed = prefs[Keys.GAMES_PLAYED] ?: 0,
            bestTapBlitz = prefs[Keys.BEST_TAP_BLITZ] ?: 0,
            bestMemoryMoves = prefs[Keys.BEST_MEMORY_MOVES] ?: 0,
            bestQuizScore = prefs[Keys.BEST_QUIZ_SCORE] ?: 0,
            bestColorClash = prefs[Keys.BEST_COLOR_CLASH] ?: 0,
            totalSpins = prefs[Keys.TOTAL_SPINS] ?: 0,
            hyggeRitualsCreated = prefs[Keys.HYGGE_RITUALS] ?: 0,
            favoriteLaughIds = prefs[Keys.FAVORITE_LAUGHS] ?: emptySet(),
            savedHyggeKeys = prefs[Keys.SAVED_HYGGE] ?: emptySet(),
            customWheelItems = wheelItems,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            darkModeOverride = darkOverride,
            currentStreak = prefs[Keys.STREAK] ?: 1,
            lastActiveDayEpoch = prefs[Keys.LAST_ACTIVE_DAY] ?: 0L,
        )
    }

    suspend fun recordGameResult(game: MiniGameId, score: Int, xpEarned: Int) {
        val today = System.currentTimeMillis() / MILLIS_PER_DAY
        context.funDataStore.edit { prefs ->
            prefs[Keys.TOTAL_XP] = (prefs[Keys.TOTAL_XP] ?: 0) + xpEarned
            prefs[Keys.GAMES_PLAYED] = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
            updateStreak(prefs, today)

            when (game) {
                MiniGameId.TAP_BLITZ -> {
                    val prev = prefs[Keys.BEST_TAP_BLITZ] ?: 0
                    if (score > prev) prefs[Keys.BEST_TAP_BLITZ] = score
                }
                MiniGameId.MEMORY_FLIP -> {
                    val prev = prefs[Keys.BEST_MEMORY_MOVES] ?: 0
                    if (score > 0 && (prev == 0 || score < prev)) {
                        prefs[Keys.BEST_MEMORY_MOVES] = score
                    }
                }
                MiniGameId.QUICK_QUIZ -> {
                    val prev = prefs[Keys.BEST_QUIZ_SCORE] ?: 0
                    if (score > prev) prefs[Keys.BEST_QUIZ_SCORE] = score
                }
                MiniGameId.COLOR_CLASH -> {
                    val prev = prefs[Keys.BEST_COLOR_CLASH] ?: 0
                    if (score > prev) prefs[Keys.BEST_COLOR_CLASH] = score
                }
            }
        }
    }

    suspend fun recordSpin() {
        val today = System.currentTimeMillis() / MILLIS_PER_DAY
        context.funDataStore.edit { prefs ->
            prefs[Keys.TOTAL_SPINS] = (prefs[Keys.TOTAL_SPINS] ?: 0) + 1
            prefs[Keys.TOTAL_XP] = (prefs[Keys.TOTAL_XP] ?: 0) + 10
            updateStreak(prefs, today)
        }
    }

    suspend fun toggleFavoriteLaugh(id: String) {
        context.funDataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITE_LAUGHS] ?: emptySet()).toMutableSet()
            if (current.contains(id)) {
                current.remove(id)
            } else {
                current.add(id)
            }
            prefs[Keys.FAVORITE_LAUGHS] = current
        }
    }

    suspend fun recordHyggeGenerated() {
        val today = System.currentTimeMillis() / MILLIS_PER_DAY
        context.funDataStore.edit { prefs ->
            prefs[Keys.HYGGE_RITUALS] = (prefs[Keys.HYGGE_RITUALS] ?: 0) + 1
            prefs[Keys.TOTAL_XP] = (prefs[Keys.TOTAL_XP] ?: 0) + 15
            updateStreak(prefs, today)
        }
    }

    suspend fun toggleSavedHygge(key: String) {
        context.funDataStore.edit { prefs ->
            val current = (prefs[Keys.SAVED_HYGGE] ?: emptySet()).toMutableSet()
            if (current.contains(key)) {
                current.remove(key)
            } else {
                current.add(key)
            }
            prefs[Keys.SAVED_HYGGE] = current
        }
    }

    suspend fun saveCustomWheelItems(items: List<String>) {
        context.funDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_WHEEL] = items.joinToString(WHEEL_SEPARATOR)
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.funDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun cycleThemeMode(currentDark: Boolean) {
        context.funDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE_OVERRIDE] = if (currentDark) "light" else "dark"
        }
    }

    suspend fun resetAllStats() {
        context.funDataStore.edit { prefs ->
            prefs[Keys.TOTAL_XP] = 0
            prefs[Keys.GAMES_PLAYED] = 0
            prefs[Keys.BEST_TAP_BLITZ] = 0
            prefs[Keys.BEST_MEMORY_MOVES] = 0
            prefs[Keys.BEST_QUIZ_SCORE] = 0
            prefs[Keys.BEST_COLOR_CLASH] = 0
            prefs[Keys.TOTAL_SPINS] = 0
            prefs[Keys.HYGGE_RITUALS] = 0
            prefs[Keys.STREAK] = 1
        }
    }

    private fun updateStreak(prefs: androidx.datastore.preferences.core.MutablePreferences, today: Long) {
        val last = prefs[Keys.LAST_ACTIVE_DAY] ?: 0L
        val current = prefs[Keys.STREAK] ?: 1
        when {
            last == 0L -> prefs[Keys.STREAK] = 1
            today == last -> Unit
            today == last + 1L -> prefs[Keys.STREAK] = current + 1
            else -> prefs[Keys.STREAK] = 1
        }
        prefs[Keys.LAST_ACTIVE_DAY] = today
    }

    companion object {
        private const val WHEEL_SEPARATOR = "\u001F"
        private const val MILLIS_PER_DAY = 86_400_000L
    }
}
