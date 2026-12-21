package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FunContent
import com.example.data.FunStats
import com.example.data.MiniGameId
import com.example.ui.components.StatPill
import com.example.ui.theme.BerryAccent
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.HyggeAmber
import com.example.ui.theme.HyggeEspresso
import com.example.ui.theme.MarigoldTertiary
import com.example.ui.theme.TurquoiseSecondary

@Composable
fun PlayScreen(
    stats: FunStats,
    dailySparkIndex: Int,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenGame: (MiniGameId) -> Unit,
    onOpenHygge: () -> Unit,
    onNextSpark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rank = stats.rank()
    val sparkItem = FunContent.laughsDeck[dailySparkIndex % FunContent.laughsDeck.size]
    var sparkRevealed by remember(sparkItem.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(198.dp)
                    .clip(RoundedCornerShape(30.dp)),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_arcade_1797867046415),
                    contentDescription = stringResource(R.string.cd_hero_art),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color(0xD9181A2A),
                                    0.58f to Color(0x99181A2A),
                                    1.0f to Color(0x18181A2A),
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = MarigoldTertiary,
                        ) {
                            Text(
                                text = stringResource(R.string.hero_kicker),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF3E2900),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("theme_toggle_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = stringResource(R.string.cd_theme_toggle),
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.fillMaxWidth(0.72f)) {
                        Text(
                            text = stringResource(R.string.hero_title),
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.hero_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }
            }
        }

        // XP + Streak Strip
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StatPill(
                                label = rank.title.uppercase(),
                                value = "${stats.totalXp} XP",
                                containerColor = CoralPrimary.copy(alpha = 0.14f),
                                contentColor = CoralPrimary,
                                icon = Icons.Rounded.Star,
                            )
                        }
                        StatPill(
                            label = stringResource(R.string.label_streak),
                            value = "${stats.currentStreak}d",
                            containerColor = MarigoldTertiary.copy(alpha = 0.22f),
                            contentColor = if (isDark) MarigoldTertiary else Color(0xFF704B00),
                            icon = Icons.Rounded.LocalFireDepartment,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val progress = if (rank.nextXp != null) {
                        ((stats.totalXp - rank.minXp).toFloat() / (rank.nextXp - rank.minXp).toFloat()).coerceIn(0f, 1f)
                    } else 1f
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(100.dp)),
                        color = CoralPrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (rank.nextXp != null) {
                            "${rank.nextXp - stats.totalXp} XP to next rank"
                        } else {
                            "Max Rank Unlocked! Pure Legend."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Section Header
        item {
            Text(
                text = stringResource(R.string.section_pick_game),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        // 2x2 Mini-Game Arcade Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ArcadeGameCard(
                    title = stringResource(R.string.game_tap_blitz),
                    desc = "30s reflex rush",
                    bestText = if (stats.bestTapBlitz > 0) "Best ${stats.bestTapBlitz}" else "New!",
                    accent = CoralPrimary,
                    icon = Icons.Rounded.Bolt,
                    testTag = "game_card_tap_blitz",
                    onClick = { onOpenGame(MiniGameId.TAP_BLITZ) },
                    modifier = Modifier.weight(1f),
                )
                ArcadeGameCard(
                    title = stringResource(R.string.game_memory_flip),
                    desc = "Match all pairs",
                    bestText = if (stats.bestMemoryMoves > 0) "Best ${stats.bestMemoryMoves}m" else "New!",
                    accent = TurquoiseSecondary,
                    icon = Icons.Rounded.GridView,
                    testTag = "game_card_memory_flip",
                    onClick = { onOpenGame(MiniGameId.MEMORY_FLIP) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ArcadeGameCard(
                    title = stringResource(R.string.game_quick_quiz),
                    desc = "10 rapid trivia",
                    bestText = if (stats.bestQuizScore > 0) "Best ${stats.bestQuizScore}/10" else "New!",
                    accent = MarigoldTertiary,
                    icon = Icons.Rounded.Quiz,
                    testTag = "game_card_quick_quiz",
                    darkForeground = true,
                    onClick = { onOpenGame(MiniGameId.QUICK_QUIZ) },
                    modifier = Modifier.weight(1f),
                )
                ArcadeGameCard(
                    title = stringResource(R.string.game_color_clash),
                    desc = "Stroop mind bend",
                    bestText = if (stats.bestColorClash > 0) "Best ${stats.bestColorClash}" else "New!",
                    accent = BerryAccent,
                    icon = Icons.Rounded.Palette,
                    testTag = "game_card_color_clash",
                    onClick = { onOpenGame(MiniGameId.COLOR_CLASH) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Featured Hygge Mood Generator Shortcut
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .clickable(onClick = onOpenHygge)
                    .testTag("home_hygge_banner"),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hygge_cozy_1797867533043),
                    contentDescription = stringResource(R.string.cd_hygge_art),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0.0f to HyggeEspresso.copy(alpha = 0.88f),
                                    0.62f to HyggeEspresso.copy(alpha = 0.56f),
                                    1.0f to Color.Transparent,
                                ),
                            ),
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = HyggeAmber,
                        ) {
                            Text(
                                text = "NEW • COZY MODE",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.hygge_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Text(
                            text = "Activities, warm drinks & Nordic playlists",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Open Hygge Mood Generator",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }

        // Daily Quick Spark Teaser
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_daily_spark),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                IconButton(
                    onClick = onNextSpark,
                    modifier = Modifier.testTag("spark_next_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Next quick spark",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .clickable { sparkRevealed = !sparkRevealed }
                    .testTag("spark_card"),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "${sparkItem.category.label.uppercase()} • ${sparkItem.tag.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = sparkItem.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    AnimatedContent(
                        targetState = sparkRevealed,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "spark_reveal",
                    ) { revealed ->
                        if (revealed) {
                            Text(
                                text = sparkItem.reveal,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        } else {
                            Text(
                                text = "Tap to reveal the punchline",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.72f),
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ArcadeGameCard(
    title: String,
    desc: String,
    bestText: String,
    accent: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkForeground: Boolean = false,
) {
    val fg = if (darkForeground) Color(0xFF2E1E00) else Color.White
    Surface(
        modifier = modifier
            .height(176.dp)
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(28.dp),
        color = accent,
        shadowElevation = 4.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle decorative circle top-right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(92.dp)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(fg.copy(alpha = 0.14f)),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(fg.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = fg.copy(alpha = 0.22f),
                    ) {
                        Text(
                            text = bestText,
                            style = MaterialTheme.typography.labelSmall,
                            color = fg,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = fg.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play $title",
                            tint = fg,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}
