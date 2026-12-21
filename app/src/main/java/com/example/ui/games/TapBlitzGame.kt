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
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ConfettiBurst
import com.example.ui.components.GameResultCard
import com.example.ui.components.GameTopBar
import com.example.ui.components.StatPill
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.MarigoldTertiary
import com.example.ui.theme.TurquoiseSecondary
import kotlinx.coroutines.delay
import kotlin.random.Random

private enum class TileType { EMPTY, STAR, GOLD, BOMB }
private enum class BlitzPhase { READY, PLAYING, FINISHED }

@Composable
fun TapBlitzGame(
    bestScore: Int,
    hapticsEnabled: Boolean,
    onFinish: (score: Int, xp: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current

    var phase by remember { mutableStateOf(BlitzPhase.READY) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var tiles by remember { mutableStateOf(List(9) { TileType.EMPTY }) }
    var lastPopup by remember { mutableStateOf("") }
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var isNewBest by remember { mutableStateOf(false) }

    fun spawnTiles() {
        val next = MutableList(9) { TileType.EMPTY }
        val targetCount = if (timeLeft <= 10) 3 else 2
        val chosen = (0..8).shuffled().take(targetCount)
        chosen.forEachIndexed { idx, cell ->
            next[cell] = when {
                idx == 0 -> if (Random.nextFloat() < 0.25f) TileType.GOLD else TileType.STAR
                idx == 1 && Random.nextFloat() < 0.35f -> TileType.BOMB
                else -> TileType.STAR
            }
        }
        tiles = next
    }

    LaunchedEffect(phase) {
        if (phase != BlitzPhase.PLAYING) return@LaunchedEffect
        score = 0
        combo = 0
        timeLeft = 30
        lastPopup = ""
        spawnTiles()
        while (timeLeft > 0) {
            delay(1_000L)
            timeLeft -= 1
            if (timeLeft > 0) spawnTiles()
        }
        isNewBest = score > bestScore
        val xp = (score * 2).coerceAtLeast(15)
        onFinish(score, xp)
        if (isNewBest || score >= 20) confettiTrigger += 1
        phase = BlitzPhase.FINISHED
    }

    LaunchedEffect(phase, timeLeft) {
        if (phase == BlitzPhase.PLAYING && timeLeft > 0) {
            val cadence = when {
                timeLeft <= 8 -> 620L
                timeLeft <= 18 -> 760L
                else -> 880L
            }
            delay(cadence)
            spawnTiles()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = stringResource(R.string.game_tap_blitz),
                onBack = onBack,
                accentColor = CoralPrimary,
                trailing = {
                    StatPill(
                        label = stringResource(R.string.label_best),
                        value = bestScore.toString(),
                        containerColor = CoralPrimary.copy(alpha = 0.14f),
                        contentColor = CoralPrimary,
                    )
                },
            )

            when (phase) {
                BlitzPhase.READY -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(30.dp))
                                .background(CoralPrimary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(52.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Ready to Blitz?",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.game_tap_blitz_desc),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatPill("STAR", "+1", TurquoiseSecondary.copy(alpha = 0.16f), TurquoiseSecondary, Icons.Rounded.Star)
                            StatPill("CROWN", "+3", MarigoldTertiary.copy(alpha = 0.2f), Color(0xFF704B00), Icons.Rounded.WorkspacePremium)
                            StatPill("BOMB", "-2", DangerCrimson.copy(alpha = 0.16f), DangerCrimson, Icons.Rounded.Dangerous)
                        }
                        Spacer(modifier = Modifier.height(30.dp))
                        Button(
                            onClick = { phase = BlitzPhase.PLAYING },
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(56.dp)
                                .testTag("blitz_start_button"),
                        ) {
                            Text(stringResource(R.string.action_start_game), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                BlitzPhase.PLAYING -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatPill(
                                label = stringResource(R.string.label_score),
                                value = score.toString(),
                                containerColor = CoralPrimary,
                                contentColor = Color.White,
                            )
                            StatPill(
                                label = "COMBO",
                                value = "x${(1 + combo / 4).coerceAtMost(4)}",
                                containerColor = MarigoldTertiary.copy(alpha = 0.25f),
                                contentColor = MaterialTheme.colorScheme.onBackground,
                                icon = Icons.Rounded.LocalFireDepartment,
                            )
                            StatPill(
                                label = stringResource(R.string.label_time),
                                value = "${timeLeft}s",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (timeLeft <= 7) DangerCrimson else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { timeLeft / 30f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(100.dp)),
                            color = if (timeLeft <= 7) DangerCrimson else CoralPrimary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = lastPopup.ifEmpty { "Smash the stars & dodge bombs!" },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(22.dp))

                        // 3x3 Arcade Pad
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            for (row in 0..2) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    for (col in 0..2) {
                                        val index = row * 3 + col
                                        val tile = tiles[index]
                                        val scale by animateFloatAsState(
                                            targetValue = if (tile == TileType.EMPTY) 0.96f else 1.0f,
                                            animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
                                            label = "tile_scale_$index",
                                        )
                                        val tileColor = when (tile) {
                                            TileType.EMPTY -> MaterialTheme.colorScheme.surfaceVariant
                                            TileType.STAR -> TurquoiseSecondary
                                            TileType.GOLD -> MarigoldTertiary
                                            TileType.BOMB -> DangerCrimson
                                        }
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .scale(scale)
                                                .clip(RoundedCornerShape(26.dp))
                                                .clickable {
                                                    when (tile) {
                                                        TileType.STAR -> {
                                                            combo += 1
                                                            val mult = (1 + combo / 4).coerceAtMost(4)
                                                            score += mult
                                                            lastPopup = "+$mult Nice!"
                                                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            tiles = tiles.toMutableList().also { it[index] = TileType.EMPTY }
                                                        }
                                                        TileType.GOLD -> {
                                                            combo += 2
                                                            val gain = 3 * (1 + combo / 4).coerceAtMost(3)
                                                            score += gain
                                                            lastPopup = "+$gain GOLDEN!"
                                                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            tiles = tiles.toMutableList().also { it[index] = TileType.EMPTY }
                                                        }
                                                        TileType.BOMB -> {
                                                            combo = 0
                                                            score = (score - 2).coerceAtLeast(0)
                                                            lastPopup = "-2 BOOM!"
                                                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            tiles = tiles.toMutableList().also { it[index] = TileType.EMPTY }
                                                        }
                                                        TileType.EMPTY -> {
                                                            combo = 0
                                                        }
                                                    }
                                                }
                                                .testTag("blitz_tile_$index"),
                                            shape = RoundedCornerShape(26.dp),
                                            color = tileColor,
                                            shadowElevation = if (tile != TileType.EMPTY) 6.dp else 0.dp,
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                when (tile) {
                                                    TileType.STAR -> Icon(
                                                        imageVector = Icons.Rounded.Star,
                                                        contentDescription = "Star target",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(48.dp),
                                                    )
                                                    TileType.GOLD -> Icon(
                                                        imageVector = Icons.Rounded.WorkspacePremium,
                                                        contentDescription = "Golden crown bonus",
                                                        tint = Color(0xFF3E2900),
                                                        modifier = Modifier.size(52.dp),
                                                    )
                                                    TileType.BOMB -> Icon(
                                                        imageVector = Icons.Rounded.Dangerous,
                                                        contentDescription = "Bomb avoid",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(46.dp),
                                                    )
                                                    TileType.EMPTY -> Unit
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                BlitzPhase.FINISHED -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        GameResultCard(
                            scoreLabel = stringResource(R.string.label_score),
                            scoreValue = score.toString(),
                            subtitle = when {
                                score >= 45 -> "Lightning fingers! That was unreal!"
                                score >= 25 -> "Awesome speed and killer combos!"
                                else -> "Great warm-up—go beat your record!"
                            },
                            xpEarned = (score * 2).coerceAtLeast(15),
                            isNewBest = isNewBest,
                            accentColor = CoralPrimary,
                            onPlayAgain = { phase = BlitzPhase.PLAYING },
                            onExit = onBack,
                        )
                    }
                }
            }
        }
        ConfettiBurst(trigger = confettiTrigger)
    }
}
