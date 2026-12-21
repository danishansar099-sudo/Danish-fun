package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FunContent
import com.example.data.FunPreferencesRepository
import com.example.data.FunStats
import com.example.data.FunTab
import com.example.data.HyggeCompany
import com.example.data.HyggeContent
import com.example.data.HyggeEnergy
import com.example.data.HyggeRitual
import com.example.data.HyggeWeather
import com.example.data.LaughCategory
import com.example.data.LaughItem
import com.example.data.MiniGameId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FunViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FunPreferencesRepository(application.applicationContext)

    val stats: StateFlow<FunStats> = repo.statsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FunStats(),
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

    // Hygge Mood Generator state
    private val _hyggeWeather = MutableStateFlow(HyggeWeather.RAINY)
    val hyggeWeather: StateFlow<HyggeWeather> = _hyggeWeather.asStateFlow()

    private val _hyggeCompany = MutableStateFlow(HyggeCompany.SOLO)
    val hyggeCompany: StateFlow<HyggeCompany> = _hyggeCompany.asStateFlow()

    private val _hyggeEnergy = MutableStateFlow(HyggeEnergy.CALM)
    val hyggeEnergy: StateFlow<HyggeEnergy> = _hyggeEnergy.asStateFlow()

    private val _currentRitual = MutableStateFlow(
        HyggeContent.generateRitual(HyggeWeather.RAINY, HyggeCompany.SOLO, HyggeEnergy.CALM),
    )
    val currentRitual: StateFlow<HyggeRitual> = _currentRitual.asStateFlow()

    private val _candleGlowEnabled = MutableStateFlow(true)
    val candleGlowEnabled: StateFlow<Boolean> = _candleGlowEnabled.asStateFlow()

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

    fun selectHyggeWeather(weather: HyggeWeather) {
        _hyggeWeather.value = weather
    }

    fun selectHyggeCompany(company: HyggeCompany) {
        _hyggeCompany.value = company
    }

    fun selectHyggeEnergy(energy: HyggeEnergy) {
        _hyggeEnergy.value = energy
    }

    fun generateHyggeRitual(surprise: Boolean = false) {
        if (surprise) {
            _hyggeWeather.value = HyggeWeather.entries.random()
            _hyggeCompany.value = HyggeCompany.entries.random()
            _hyggeEnergy.value = HyggeEnergy.entries.random()
        }
        _currentRitual.value = HyggeContent.generateRitual(
            weather = _hyggeWeather.value,
            company = _hyggeCompany.value,
            energy = _hyggeEnergy.value,
            previousKey = _currentRitual.value.key,
        )
        viewModelScope.launch {
            repo.recordHyggeGenerated()
        }
    }

    fun rerollHyggeActivity() {
        val current = _currentRitual.value
        val pool = HyggeContent.activities.filter { it.id != current.activity.id }.ifEmpty { HyggeContent.activities }
        val preferred = pool.filter { current.company in it.companies || current.energy in it.energies }.ifEmpty { pool }
        _currentRitual.value = current.copy(activity = preferred.random())
    }

    fun rerollHyggeDrink() {
        val current = _currentRitual.value
        val pool = HyggeContent.drinks.filter { it.id != current.drink.id }.ifEmpty { HyggeContent.drinks }
        val preferred = pool.filter { current.weather in it.weathers || current.energy in it.energies }.ifEmpty { pool }
        _currentRitual.value = current.copy(drink = preferred.random())
    }

    fun rerollHyggePlaylist() {
        val current = _currentRitual.value
        val pool = HyggeContent.playlists.filter { it.id != current.playlist.id }.ifEmpty { HyggeContent.playlists }
        val preferred = pool.filter { current.company in it.companies || current.energy in it.energies }.ifEmpty { pool }
        _currentRitual.value = current.copy(playlist = preferred.random())
    }

    fun loadSavedRitual(ritual: HyggeRitual) {
        _hyggeWeather.value = ritual.weather
        _hyggeCompany.value = ritual.company
        _hyggeEnergy.value = ritual.energy
        _currentRitual.value = ritual
    }

    fun toggleSavedHygge(key: String) {
        viewModelScope.launch {
            repo.toggleSavedHygge(key)
        }
    }

    fun toggleCandleGlow() {
        _candleGlowEnabled.value = !_candleGlowEnabled.value
    }

    fun addCustomWheelItem(raw: String) {
        val cleaned = raw.trim().take(28)
        if (cleaned.isEmpty()) return
        val current = stats.value.customWheelItems
        if (current.size >= 12) return
        viewModelScope.launch {
            repo.saveCustomWheelItems(current + cleaned)
        }
    }

    fun removeCustomWheelItem(index: Int) {
        val current = stats.value.customWheelItems
        if (current.size <= 2 || index !in current.indices) return
        viewModelScope.launch {
            repo.saveCustomWheelItems(current.toMutableList().also { it.removeAt(index) })
        }
    }

    fun recordGameResult(game: MiniGameId, score: Int, xpEarned: Int) {
        viewModelScope.launch {
            repo.recordGameResult(game, score, xpEarned)
        }
    }

    fun recordSpin() {
        viewModelScope.launch {
            repo.recordSpin()
        }
    }

    fun toggleFavoriteLaugh(id: String) {
        viewModelScope.launch {
            repo.toggleFavoriteLaugh(id)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.setHapticsEnabled(enabled)
        }
    }

    fun toggleThemeMode(currentDark: Boolean) {
        viewModelScope.launch {
            repo.cycleThemeMode(currentDark)
        }
    }

    fun resetAllStats() {
        viewModelScope.launch {
            repo.resetAllStats()
        }
    }
}
