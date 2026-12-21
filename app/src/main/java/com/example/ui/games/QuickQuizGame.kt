package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FunContent
import com.example.ui.components.ConfettiBurst
import com.example.ui.components.GameResultCard
import com.example.ui.components.GameTopBar
import com.example.ui.components.StatPill
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.MarigoldTertiary
import com.example.ui.theme.MintSuccess

@Composable
fun QuickQuizGame(
    bestScore: Int,
    hapticsEnabled: Boolean,
    onFinish: (score: Int, xp: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current
    val totalQuestions = 10

    var deck by remember { mutableStateOf(FunContent.triviaQuestions.shuffled().take(totalQuestions)) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var isNewBest by remember { mutableStateOf(false) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    fun restart() {
        deck = FunContent.triviaQuestions.shuffled().take(totalQuestions)
        currentIndex = 0
        selectedOption = null
        score = 0
        streak = 0
        finished = false
        isNewBest = false
    }

    val question = deck[currentIndex]
    val answered = selectedOption != null

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = stringResource(R.string.game_quick_quiz),
                onBack = onBack,
                accentColor = Color(0xFFB77900),
                trailing = {
                    StatPill(
                        label = stringResource(R.string.label_best),
                        value = "$bestScore/$totalQuestions",
                        containerColor = MarigoldTertiary.copy(alpha = 0.25f),
                        contentColor = MaterialTheme.colorScheme.onBackground,
                    )
                },
            )

            if (finished) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    GameResultCard(
                        scoreLabel = stringResource(R.string.label_score),
                        scoreValue = "$score/$totalQuestions",
                        subtitle = when {
                            score >= 9 -> "Trivia Royalty! Unstoppable brainpower!"
                            score >= 6 -> "Solid knowledge—you nailed most of them!"
                            else -> "Fun round! Replay to unlock more facts."
                        },
                        xpEarned = (score * 15).coerceAtLeast(20),
                        isNewBest = isNewBest,
                        accentColor = Color(0xFFC48200),
                        onPlayAgain = ::restart,
                        onExit = onBack,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatPill(
                            label = "Q",
                            value = "${currentIndex + 1}/$totalQuestions",
                            containerColor = MarigoldTertiary,
                            contentColor = Color(0xFF3E2900),
                        )
                        StatPill(
                            label = stringResource(R.string.label_streak),
                            value = streak.toString(),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            icon = Icons.Rounded.LocalFireDepartment,
                        )
                        StatPill(
                            label = stringResource(R.string.label_score),
                            value = score.toString(),
                            containerColor = MintSuccess.copy(alpha = 0.16f),
                            contentColor = MintSuccess,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { (currentIndex + if (answered) 1 else 0).toFloat() / totalQuestions },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(100.dp)),
                        color = MarigoldTertiary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    // Question Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        shadowElevation = 2.dp,
                    ) {
                        Column(modifier = Modifier.padding(22.dp)) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = MarigoldTertiary.copy(alpha = 0.22f),
                            ) {
                                Text(
                                    text = question.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = question.question,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Options
                    question.options.forEachIndexed { idx, optionText ->
                        val isCorrect = idx == question.correctIndex
                        val isSelected = idx == selectedOption
                        val bgColor = when {
                            !answered -> MaterialTheme.colorScheme.surface
                            isCorrect -> MintSuccess.copy(alpha = 0.18f)
                            isSelected -> DangerCrimson.copy(alpha = 0.18f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                        val letterColor = when {
                            !answered -> MarigoldTertiary
                            isCorrect -> MintSuccess
                            isSelected -> DangerCrimson
                            else -> MaterialTheme.colorScheme.outline
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(enabled = !answered) {
                                    selectedOption = idx
                                    if (isCorrect) {
                                        score += 1
                                        streak += 1
                                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    } else {
                                        streak = 0
                                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                }
                                .testTag("quiz_option_$idx"),
                            shape = RoundedCornerShape(20.dp),
                            color = bgColor,
                            tonalElevation = if (!answered) 2.dp else 0.dp,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(letterColor.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = ('A' + idx).toString(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                if (answered && isCorrect) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Correct answer",
                                        tint = MintSuccess,
                                    )
                                } else if (answered && isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Cancel,
                                        contentDescription = "Wrong answer",
                                        tint = DangerCrimson,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    AnimatedVisibility(
                        visible = answered,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = question.funFact,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    if (currentIndex + 1 >= totalQuestions) {
                                        isNewBest = score > bestScore
                                        val xp = (score * 15).coerceAtLeast(20)
                                        onFinish(score, xp)
                                        if (isNewBest || score >= 7) confettiTrigger += 1
                                        finished = true
                                    } else {
                                        currentIndex += 1
                                        selectedOption = null
                                    }
                                },
                                shape = RoundedCornerShape(100.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MarigoldTertiary,
                                    contentColor = Color(0xFF3E2900),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("quiz_next_button"),
                            ) {
                                Text(
                                    text = if (currentIndex + 1 >= totalQuestions) "See My Score" else "Next Question",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
        ConfettiBurst(trigger = confettiTrigger)
    }
}
