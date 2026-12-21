package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.FunContent
import com.example.data.FunFirestoreRepository
import com.example.data.FunStats
import com.example.data.FunTab
import com.example.data.GameSession
import com.example.data.LaughCategory
import com.example.data.LaughItem
import com.example.data.MiniGameId
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FunViewModel(
    private val repo: FunFirestoreRepository,
    private val currentUserId: String,
) : ViewModel() {

    private val _cloudError = MutableStateFlow<String?>(null)
    val cloudError: StateFlow<String?> = _cloudError.asStateFlow()

    val stats: StateFlow<FunStats> = repo.observeProfile()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            if (Firebase.auth.currentUser?.uid == currentUserId) {
                _cloudError.value = firestoreError?.localizedMessage
                    ?: error.localizedMessage
                    ?: "Could not sync your arcade profile."
            }
            emit(FunStats())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = FunStats(),
        )

    val recentSessions: StateFlow<List<GameSession>> = repo.observeRecentSessions()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            if (Firebase.auth.currentUser?.uid == currentUserId) {
                _cloudError.value = firestoreError?.localizedMessage
                    ?: error.localizedMessage
                    ?: "Could not load recent rounds."
            }
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList(),
        )

    private val _selectedTab = MutableStateFlow(FunTab.PLAY)
    val selectedTab: StateFlow<FunTab> = _selectedTab.asStateFlow()

    private val _activeGame = MutableStateFlow<MiniGameId?>(null)
    val activeGame: StateFlow<MiniGameId?> = _activeGame.asStateFlow()

    private val _dailySparkIndex = MutableStateFlow(0)
    val dailySparkIndex: StateFlow<Int> = _dailySparkIndex.asStateFlow()

    private val _laughCategory = MutableStateFlow(LaughCategory.ALL)
    val laughCategory: StateFlow<LaughCategory> = _laughCategory.asStateFlow()

    private val _deckItems = MutableStateFlow(FunContent.laughsDeck)
    val deckItems: StateFlow<List<LaughItem>> = _deckItems.asStateFlow()

    private val _selectedWheelPresetId = MutableStateFlow(FunContent.wheelPresets.first().id)
    val selectedWheelPresetId: StateFlow<String> = _selectedWheelPresetId.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureUserProfile().onFailure { err ->
                if (Firebase.auth.currentUser?.uid == currentUserId) {
                    _cloudError.value = err.localizedMessage ?: "Could not initialize cloud profile."
                }
            }
        }
    }

    fun clearCloudError() {
        _cloudError.value = null
    }

    fun selectTab(tab: FunTab) {
        _selectedTab.value = tab
    }

    fun openGame(gameId: MiniGameId) {
        _activeGame.value = gameId
    }

    fun closeGame() {
        _activeGame.value = null
    }

    fun nextDailySpark() {
        _dailySparkIndex.value = (_dailySparkIndex.value + 1) % FunContent.laughsDeck.size
    }

    fun selectLaughCategory(category: LaughCategory) {
        _laughCategory.value = category
    }

    fun shuffleLaughDeck() {
        _deckItems.value = _deckItems.value.shuffled()
    }

    fun selectWheelPreset(presetId: String) {
        _selectedWheelPresetId.value = presetId
    }

    fun addCustomWheelItem(raw: String) {
        val cleaned = raw.trim().take(28)
        if (cleaned.isEmpty()) return
        val current = stats.value.customWheelItems
        if (current.size >= 12) return
        viewModelScope.launch {
            repo.updateCustomWheelItems(current + cleaned).onFailure { err ->
                _cloudError.value = err.localizedMessage ?: "Could not save wheel option."
            }
        }
    }

    fun removeCustomWheelItem(index: Int) {
        val current = stats.value.customWheelItems
        if (current.size <= 2 || index !in current.indices) return
        viewModelScope.launch {
            repo.updateCustomWheelItems(current.toMutableList().also { it.removeAt(index) })
                .onFailure { err ->
                    _cloudError.value = err.localizedMessage ?: "Could not remove wheel option."
                }
        }
    }

    fun recordGameResult(game: MiniGameId, score: Int, xpEarned: Int) {
        val snapshot = stats.value
        viewModelScope.launch {
            repo.recordGameResult(snapshot, game, score, xpEarned).onFailure { err ->
                _cloudError.value = err.localizedMessage ?: "Could not save game score."
            }
        }
    }

    fun recordSpin() {
        val snapshot = stats.value
        viewModelScope.launch {
            repo.recordSpin(snapshot).onFailure { err ->
                _cloudError.value = err.localizedMessage ?: "Could not record wheel spin."
            }
        }
    }

    fun toggleFavoriteLaugh(id: String) {
        val current = stats.value.favoriteLaughIds
        val updated = if (id in current) current - id else current + id
        viewModelScope.launch {
            repo.updateFavoriteLaughs(updated).onFailure { err ->
                _cloudError.value = err.localizedMessage ?: "Could not update favorite laughs."
            }
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.updateHaptics(enabled).onFailure { err ->
                _cloudError.value = err.localizedMessage ?: "Could not update haptic preference."
            }
        }
    }

    fun toggleThemeMode(currentDark: Boolean) {
        val nextMode = if (currentDark) "light" else "dark"
        viewModelScope.launch {
            repo.updateDarkModeOverride(nextMode).onFailure { err ->
                _cloudError.value = err.localizedMessage ?: "Could not update theme preference."
            }
        }
    }

    fun resetAllStats() {
        viewModelScope.launch {
            repo.resetAllStats().onFailure { err ->
                _cloudError.value = err.localizedMessage ?: "Could not reset arcade progress."
            }
        }
    }

    companion object {
        fun factory(context: Context, userId: String): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return viewModelFactory {
                initializer {
                    val db = FirebaseFirestore.getInstance(
                        appContext.getString(R.string.firestore_database_id),
                    )
                    FunViewModel(
                        repo = FunFirestoreRepository(db),
                        currentUserId = userId,
                    )
                }
            }
        }
    }
}
