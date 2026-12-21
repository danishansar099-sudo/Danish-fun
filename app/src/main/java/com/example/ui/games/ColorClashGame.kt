package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Palette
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.theme.BerryAccent
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.MintSuccess
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class ClashColor(val name: String, val color: Color)

private val ClashPalette = listOf(
    ClashColor("CORAL", Color(0xFFFF5A36)),
    ClashColor("TEAL", Color(0xFF00B8A9)),
    ClashColor("GOLD", Color(0xFFE6A100)),
    ClashColor("BLUE", Color(0xFF2563EB)),
    ClashColor("BERRY", Color(0xFF7B4BFF)),
    ClashColor("GREEN", Color(0xFF18B87A)),
)

private data class ClashRound(
    val word: String,
    val ink: ClashColor,
    val isMatch: Boolean,
)

private fun nextRound(): ClashRound {
    val wordColor = ClashPalette.random()
    val shouldMatch = Random.nextBoolean()
    val ink = if (shouldMatch) {
        wordColor
    } else {
        ClashPalette.filter { it.name != wordColor.name }.random()
    }
    return ClashRound(word = wordColor.name, ink = ink, isMatch = shouldMatch)
}

private enum class ClashPhase { READY, PLAYING, FINISHED }

@Composable
fun ColorClashGame(
    bestScore: Int,
    hapticsEnabled: Boolean,
    onFinish: (score: Int, xp: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current

    var phase by remember { mutableStateOf(ClashPhase.READY) }
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var round by remember { mutableStateOf(nextRound()) }
    var roundId by remember { mutableIntStateOf(0) }
    var timerProgress by remember { mutableFloatStateOf(1f) }
    var feedbackText by remember { mutableStateOf("") }
    var isNewBest by remember { mutableStateOf(false) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    fun endGame() {
        isNewBest = score > bestScore
        val xp = (score * 8).coerceAtLeast(15)
        onFinish(score, xp)
        if (isNewBest || score >= 12) confettiTrigger += 1
        phase = ClashPhase.FINISHED
    }

    fun handleAnswer(guessMatch: Boolean?) {
        if (phase != ClashPhase.PLAYING) return
        val correct = guessMatch != null && guessMatch == round.isMatch
        if (correct) {
            score += 1
            feedbackText = "Sharp!"
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        } else {
            lives -= 1
            feedbackText = if (guessMatch == null) "Too slow!" else "Oops!"
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        if (lives <= 0) {
            endGame()
        } else {
            round = nextRound()
            roundId += 1
        }
    }

    LaunchedEffect(phase, roundId) {
        if (phase != ClashPhase.PLAYING) return@LaunchedEffect
        val limitMs = (3200 - score * 95).coerceAtLeast(1350)
        val stepMs = 40L
        var elapsed = 0L
        timerProgress = 1f
        while (elapsed < limitMs) {
            delay(stepMs)
            elapsed += stepMs
            timerProgress = (1f - elapsed.toFloat() / limitMs.toFloat()).coerceIn(0f, 1f)
        }
        handleAnswer(null)
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = stringResource(R.string.game_color_clash),
                onBack = onBack,
                accentColor = BerryAccent,
                trailing = {
                    StatPill(
                        label = stringResource(R.string.label_best),
                        value = bestScore.toString(),
                        containerColor = BerryAccent.copy(alpha = 0.14f),
                        contentColor = BerryAccent,
                    )
                },
            )

            when (phase) {
                ClashPhase.READY -> {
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
                                .background(BerryAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = BerryAccent,
                                modifier = Modifier.size(52.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Trust Your Eyes!",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.game_color_clash_desc),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(28.dp))
                        Button(
                            onClick = {
                                score = 0
                                lives = 3
                                feedbackText = ""
                                round = nextRound()
                                roundId += 1
                                phase = ClashPhase.PLAYING
                            },
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BerryAccent),
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(56.dp)
                                .testTag("clash_start_button"),
                        ) {
                            Text(stringResource(R.string.action_start_game), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                ClashPhase.PLAYING -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatPill(
                                    label = stringResource(R.string.label_score),
                                    value = score.toString(),
                                    containerColor = BerryAccent,
                                    contentColor = Color.White,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    repeat(3) { idx ->
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = if (idx < lives) "Life remaining" else "Life lost",
                                            tint = if (idx < lives) DangerCrimson else MaterialTheme.colorScheme.outlineVariant,
                                            modifier = Modifier.size(26.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            LinearProgressIndicator(
                                progress = { timerProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(100.dp)),
                                color = if (timerProgress < 0.35f) DangerCrimson else BerryAccent,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "DOES THE WORD MATCH ITS INK?",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(32.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 6.dp,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 52.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = round.word,
                                        style = MaterialTheme.typography.displayLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = round.ink.color,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = feedbackText.ifEmpty { "Go fast!" },
                                style = MaterialTheme.typography.titleMedium,
                                color = BerryAccent,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Button(
                                onClick = { handleAnswer(false) },
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DangerCrimson),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                                    .testTag("clash_nope_button"),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("NOPE", style = MaterialTheme.typography.titleLarge)
                            }
                            Button(
                                onClick = { handleAnswer(true) },
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MintSuccess),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                                    .testTag("clash_match_button"),
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("MATCH", style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }

                ClashPhase.FINISHED -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        GameResultCard(
                            scoreLabel = stringResource(R.string.label_score),
                            scoreValue = score.toString(),
                            subtitle = when {
                                score >= 20 -> "Superhuman focus! Your brain is wired fast!"
                                score >= 10 -> "Nice streaks—those trick colors stood no chance!"
                                else -> "Brain-bending, right? Try another run!"
                            },
                            xpEarned = (score * 8).coerceAtLeast(15),
                            isNewBest = isNewBest,
                            accentColor = BerryAccent,
                            onPlayAgain = {
                                score = 0
                                lives = 3
                                feedbackText = ""
                                round = nextRound()
                                roundId += 1
                                phase = ClashPhase.PLAYING
                            },
                            onExit = onBack,
                        )
                    }
                }
            }
        }
        ConfettiBurst(trigger = confettiTrigger)
    }
}
