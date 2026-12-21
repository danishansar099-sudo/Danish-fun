package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ConfettiBurst
import com.example.ui.components.GameResultCard
import com.example.ui.components.GameTopBar
import com.example.ui.components.StatPill
import com.example.ui.theme.TurquoiseSecondary
import com.example.ui.theme.WheelPalette
import kotlinx.coroutines.delay

private data class MemoryCard(
    val uid: Int,
    val pairId: Int,
    val icon: ImageVector,
    val color: Color,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
)

private val MemoryIcons = listOf(
    Icons.Rounded.RocketLaunch,
    Icons.Rounded.Pets,
    Icons.Rounded.MusicNote,
    Icons.Rounded.Diamond,
    Icons.Rounded.Favorite,
    Icons.Rounded.WbSunny,
    Icons.Rounded.Cake,
    Icons.Rounded.Bolt,
)

private fun createShuffledDeck(): List<MemoryCard> {
    var uid = 0
    return MemoryIcons.flatMapIndexed { pairId, icon ->
        val color = WheelPalette[pairId % WheelPalette.size]
        listOf(
            MemoryCard(uid = uid++, pairId = pairId, icon = icon, color = color),
            MemoryCard(uid = uid++, pairId = pairId, icon = icon, color = color),
        )
    }.shuffled()
}

@Composable
fun MemoryFlipGame(
    bestMoves: Int,
    hapticsEnabled: Boolean,
    onFinish: (moves: Int, xp: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current

    var cards by remember { mutableStateOf(createShuffledDeck()) }
    var flippedIndices by remember { mutableStateOf<List<Int>>(emptyList()) }
    var moves by remember { mutableIntStateOf(0) }
    var matches by remember { mutableIntStateOf(0) }
    var locked by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var isNewBest by remember { mutableStateOf(false) }

    fun resetGame() {
        cards = createShuffledDeck()
        flippedIndices = emptyList()
        moves = 0
        matches = 0
        locked = false
        finished = false
        isNewBest = false
    }

    LaunchedEffect(flippedIndices) {
        if (flippedIndices.size == 2) {
            locked = true
            val firstIdx = flippedIndices[0]
            val secondIdx = flippedIndices[1]
            val first = cards[firstIdx]
            val second = cards[secondIdx]
            delay(520L)
            if (first.pairId == second.pairId) {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                cards = cards.mapIndexed { idx, card ->
                    if (idx == firstIdx || idx == secondIdx) card.copy(isMatched = true) else card
                }
                matches += 1
                if (matches == MemoryIcons.size) {
                    isNewBest = bestMoves == 0 || moves < bestMoves
                    val xp = (120 - moves * 2).coerceAtLeast(35)
                    onFinish(moves, xp)
                    confettiTrigger += 1
                    finished = true
                }
            } else {
                cards = cards.mapIndexed { idx, card ->
                    if (idx == firstIdx || idx == secondIdx) card.copy(isFaceUp = false) else card
                }
            }
            flippedIndices = emptyList()
            locked = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = stringResource(R.string.game_memory_flip),
                onBack = onBack,
                accentColor = TurquoiseSecondary,
                trailing = {
                    StatPill(
                        label = stringResource(R.string.label_best),
                        value = if (bestMoves == 0) "—" else "${bestMoves}m",
                        containerColor = TurquoiseSecondary.copy(alpha = 0.14f),
                        contentColor = TurquoiseSecondary,
                    )
                },
            )

            if (finished) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    GameResultCard(
                        scoreLabel = stringResource(R.string.label_moves),
                        scoreValue = moves.toString(),
                        subtitle = when {
                            moves <= 12 -> "Photographic memory unlocked!"
                            moves <= 18 -> "Sharp focus! Awesome clearing speed!"
                            else -> "All pairs matched! Try for fewer moves."
                        },
                        xpEarned = (120 - moves * 2).coerceAtLeast(35),
                        isNewBest = isNewBest,
                        accentColor = TurquoiseSecondary,
                        onPlayAgain = ::resetGame,
                        onExit = onBack,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        StatPill(
                            label = stringResource(R.string.label_moves),
                            value = moves.toString(),
                            containerColor = TurquoiseSecondary,
                            contentColor = Color.White,
                        )
                        StatPill(
                            label = stringResource(R.string.label_matches),
                            value = "$matches/${MemoryIcons.size}",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Flip two cards to uncover matching pairs.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(22.dp))

                    // 4x4 Grid
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        for (row in 0..3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                for (col in 0..3) {
                                    val idx = row * 4 + col
                                    val card = cards[idx]
                                    val revealed = card.isFaceUp || card.isMatched
                                    val rotation by animateFloatAsState(
                                        targetValue = if (revealed) 180f else 0f,
                                        animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
                                        label = "card_flip_$idx",
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.92f)
                                            .graphicsLayer {
                                                rotationY = rotation
                                                cameraDistance = 12f * density
                                            }
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable(enabled = !locked && !revealed) {
                                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                cards = cards.mapIndexed { i, c ->
                                                    if (i == idx) c.copy(isFaceUp = true) else c
                                                }
                                                val updated = flippedIndices + idx
                                                if (updated.size == 2) moves += 1
                                                flippedIndices = updated
                                            }
                                            .testTag("memory_card_$idx"),
                                        shape = RoundedCornerShape(20.dp),
                                        color = when {
                                            card.isMatched -> card.color.copy(alpha = 0.25f)
                                            revealed -> card.color
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        shadowElevation = if (revealed && !card.isMatched) 6.dp else 1.dp,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (rotation >= 90f) {
                                                Icon(
                                                    imageVector = card.icon,
                                                    contentDescription = "Card symbol",
                                                    tint = if (card.isMatched) card.color else Color.White,
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .graphicsLayer { rotationY = 180f },
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.QuestionMark,
                                                    contentDescription = "Face down card",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                                    modifier = Modifier.size(28.dp),
                                                )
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
        ConfettiBurst(trigger = confettiTrigger)
    }
}
