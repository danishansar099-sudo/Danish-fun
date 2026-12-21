package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.SentimentSatisfiedAlt
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FunTab
import com.example.data.MiniGameId
import com.example.ui.FunViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutFromFirebase
import com.example.ui.games.ColorClashGame
import com.example.ui.games.MemoryFlipGame
import com.example.ui.games.QuickQuizGame
import com.example.ui.games.TapBlitzGame
import com.example.ui.screens.LaughsScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.TrophiesScreen
import com.example.ui.screens.WheelScreen
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DanishFunTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private data class NavDestination(
    val tab: FunTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val Destinations = listOf(
    NavDestination(
        tab = FunTab.PLAY,
        labelRes = R.string.nav_play,
        selectedIcon = Icons.Rounded.SportsEsports,
        unselectedIcon = Icons.Outlined.SportsEsports,
        testTag = "nav_play",
    ),
    NavDestination(
        tab = FunTab.WHEEL,
        labelRes = R.string.nav_wheel,
        selectedIcon = Icons.Rounded.Casino,
        unselectedIcon = Icons.Outlined.Casino,
        testTag = "nav_wheel",
    ),
    NavDestination(
        tab = FunTab.LAUGHS,
        labelRes = R.string.nav_laughs,
        selectedIcon = Icons.Rounded.SentimentVerySatisfied,
        unselectedIcon = Icons.Outlined.SentimentSatisfiedAlt,
        testTag = "nav_laughs",
    ),
    NavDestination(
        tab = FunTab.TROPHIES,
        labelRes = R.string.nav_trophies,
        selectedIcon = Icons.Rounded.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents,
        testTag = "nav_trophies",
    ),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val credentialManager = remember(context) { CredentialManager.create(context) }
            val auth = remember { Firebase.auth }
            var currentUser by remember { mutableStateOf(auth.currentUser) }

            DisposableEffect(auth) {
                val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    currentUser = firebaseAuth.currentUser
                }
                auth.addAuthStateListener(listener)
                onDispose { auth.removeAuthStateListener(listener) }
            }

            val systemDark = isSystemInDarkTheme()
            val user = currentUser

            if (user == null) {
                DanishFunTheme(darkTheme = systemDark) {
                    AuthScreen(
                        onAuthSuccess = { currentUser = auth.currentUser },
                    )
                }
            } else {
                key(user.uid) {
                    val viewModel: FunViewModel = viewModel(
                        key = user.uid,
                        factory = FunViewModel.factory(context, user.uid),
                    )
                    val stats by viewModel.stats.collectAsStateWithLifecycle()
                    val isDark = stats.darkModeOverride ?: systemDark
                    val displayName = user.displayName?.trim()?.takeIf { it.isNotEmpty() }
                        ?: user.email?.substringBefore("@")
                        ?: "Danish Player"

                    DanishFunTheme(darkTheme = isDark) {
                        DanishFunApp(
                            viewModel = viewModel,
                            userDisplayName = displayName,
                            isDark = isDark,
                            onSignOut = {
                                signOutFromFirebase(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DanishFunApp(
    viewModel: FunViewModel,
    userDisplayName: String,
    isDark: Boolean,
    onSignOut: () -> Unit,
) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val recentSessions by viewModel.recentSessions.collectAsStateWithLifecycle()
    val cloudError by viewModel.cloudError.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeGame by viewModel.activeGame.collectAsStateWithLifecycle()
    val sparkIndex by viewModel.dailySparkIndex.collectAsStateWithLifecycle()
    val laughCategory by viewModel.laughCategory.collectAsStateWithLifecycle()
    val deckItems by viewModel.deckItems.collectAsStateWithLifecycle()
    val selectedPresetId by viewModel.selectedWheelPresetId.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = activeGame,
        transitionSpec = {
            (slideInVertically { it / 6 } + fadeIn()) togetherWith
                (slideOutVertically { it / 6 } + fadeOut())
        },
        label = "app_root_transition",
    ) { gameId ->
        if (gameId != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)) {
                    when (gameId) {
                        MiniGameId.TAP_BLITZ -> TapBlitzGame(
                            bestScore = stats.bestTapBlitz,
                            hapticsEnabled = stats.hapticsEnabled,
                            onFinish = { score, xp -> viewModel.recordGameResult(MiniGameId.TAP_BLITZ, score, xp) },
                            onBack = viewModel::closeGame,
                        )
                        MiniGameId.MEMORY_FLIP -> MemoryFlipGame(
                            bestMoves = stats.bestMemoryMoves,
                            hapticsEnabled = stats.hapticsEnabled,
                            onFinish = { moves, xp -> viewModel.recordGameResult(MiniGameId.MEMORY_FLIP, moves, xp) },
                            onBack = viewModel::closeGame,
                        )
                        MiniGameId.QUICK_QUIZ -> QuickQuizGame(
                            bestScore = stats.bestQuizScore,
                            hapticsEnabled = stats.hapticsEnabled,
                            onFinish = { score, xp -> viewModel.recordGameResult(MiniGameId.QUICK_QUIZ, score, xp) },
                            onBack = viewModel::closeGame,
                        )
                        MiniGameId.COLOR_CLASH -> ColorClashGame(
                            bestScore = stats.bestColorClash,
                            hapticsEnabled = stats.hapticsEnabled,
                            onFinish = { score, xp -> viewModel.recordGameResult(MiniGameId.COLOR_CLASH, score, xp) },
                            onBack = viewModel::closeGame,
                        )
                    }
                }
            }
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            ) {
                val useRail = maxWidth >= 600.dp

                val contentBlock: @Composable (Modifier) -> Unit = { contentModifier ->
                    Box(
                        modifier = contentModifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tab_switch",
                            modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
                        ) { tab ->
                            when (tab) {
                                FunTab.PLAY -> PlayScreen(
                                    stats = stats,
                                    dailySparkIndex = sparkIndex,
                                    isDark = isDark,
                                    onToggleTheme = { viewModel.toggleThemeMode(isDark) },
                                    onOpenGame = viewModel::openGame,
                                    onNextSpark = viewModel::nextDailySpark,
                                )
                                FunTab.WHEEL -> WheelScreen(
                                    selectedPresetId = selectedPresetId,
                                    customItems = stats.customWheelItems,
                                    totalSpins = stats.totalSpins,
                                    hapticsEnabled = stats.hapticsEnabled,
                                    onSelectPreset = viewModel::selectWheelPreset,
                                    onAddCustomItem = viewModel::addCustomWheelItem,
                                    onRemoveCustomItem = viewModel::removeCustomWheelItem,
                                    onSpinComplete = viewModel::recordSpin,
                                )
                                FunTab.LAUGHS -> LaughsScreen(
                                    items = deckItems,
                                    selectedCategory = laughCategory,
                                    favoriteIds = stats.favoriteLaughIds,
                                    onSelectCategory = viewModel::selectLaughCategory,
                                    onToggleFavorite = viewModel::toggleFavoriteLaugh,
                                    onShuffle = viewModel::shuffleLaughDeck,
                                )
                                FunTab.TROPHIES -> TrophiesScreen(
                                    stats = stats,
                                    userDisplayName = userDisplayName,
                                    recentSessions = recentSessions,
                                    cloudError = cloudError,
                                    onDismissError = viewModel::clearCloudError,
                                    onSignOut = onSignOut,
                                    isDark = isDark,
                                    onToggleHaptics = viewModel::setHapticsEnabled,
                                    onToggleTheme = { viewModel.toggleThemeMode(isDark) },
                                    onResetStats = viewModel::resetAllStats,
                                )
                            }
                        }
                    }
                }

                if (useRail) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            Destinations.forEach { dest ->
                                val selected = selectedTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = CoralPrimary,
                                        selectedTextColor = CoralPrimary,
                                        indicatorColor = CoralPrimary.copy(alpha = 0.14f),
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                        contentBlock(Modifier.weight(1f))
                    }
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp,
                            ) {
                                Destinations.forEach { dest ->
                                    val selected = selectedTab == dest.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes),
                                            )
                                        },
                                        label = { Text(stringResource(dest.labelRes)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = CoralPrimary,
                                            selectedTextColor = CoralPrimary,
                                            indicatorColor = CoralPrimary.copy(alpha = 0.14f),
                                        ),
                                        modifier = Modifier.testTag(dest.testTag),
                                    )
                                }
                            }
                        },
                    ) { innerPadding ->
                        contentBlock(Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }
}
