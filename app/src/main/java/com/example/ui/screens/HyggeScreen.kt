package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HyggeActivity
import com.example.data.HyggeCompany
import com.example.data.HyggeContent
import com.example.data.HyggeDrink
import com.example.data.HyggeEnergy
import com.example.data.HyggePlaylist
import com.example.data.HyggeRitual
import com.example.data.HyggeWeather
import com.example.ui.components.ConfettiBurst
import com.example.ui.components.shareHyggeRitual
import com.example.ui.theme.HyggeAmber
import com.example.ui.theme.HyggeCandleGlow
import com.example.ui.theme.HyggeEspresso
import com.example.ui.theme.HyggeHearth
import com.example.ui.theme.HyggeSage

@Composable
fun HyggeScreen(
    selectedWeather: HyggeWeather,
    selectedCompany: HyggeCompany,
    selectedEnergy: HyggeEnergy,
    ritual: HyggeRitual,
    savedKeys: Set<String>,
    ritualsCreated: Int,
    candleGlowEnabled: Boolean,
    hapticsEnabled: Boolean,
    onSelectWeather: (HyggeWeather) -> Unit,
    onSelectCompany: (HyggeCompany) -> Unit,
    onSelectEnergy: (HyggeEnergy) -> Unit,
    onGenerate: (Boolean) -> Unit,
    onRerollActivity: () -> Unit,
    onRerollDrink: () -> Unit,
    onRerollPlaylist: () -> Unit,
    onToggleSave: (String) -> Unit,
    onLoadSaved: (HyggeRitual) -> Unit,
    onToggleCandleGlow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var sparkleTrigger by remember { mutableIntStateOf(0) }
    var checkedSteps by remember(ritual.activity.id) { mutableStateOf<Set<Int>>(emptySet()) }
    val isSaved = savedKeys.contains(ritual.key)

    val savedRituals = remember(savedKeys) {
        savedKeys.mapNotNull { HyggeContent.resolveSavedRitual(it) }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "candle_flicker")
    val flickerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.44f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1650),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "candle_alpha",
    )

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Cozy Candlelit Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(194.dp)
                        .clip(RoundedCornerShape(30.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hygge_cozy_1797867533043),
                        contentDescription = stringResource(R.string.cd_hygge_art),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (candleGlowEnabled) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        HyggeCandleGlow.copy(alpha = flickerAlpha),
                                        HyggeAmber.copy(alpha = flickerAlpha * 0.35f),
                                        Color.Transparent,
                                    ),
                                    center = Offset(size.width * 0.56f, size.height * 0.56f),
                                    radius = size.width * 0.45f,
                                ),
                                center = Offset(size.width * 0.56f, size.height * 0.56f),
                                radius = size.width * 0.45f,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colorStops = arrayOf(
                                        0.0f to HyggeEspresso.copy(alpha = 0.86f),
                                        0.56f to HyggeEspresso.copy(alpha = 0.62f),
                                        1.0f to Color.Transparent,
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
                                color = HyggeCandleGlow,
                            ) {
                                Text(
                                    text = "DANISH LIFESTYLE • $ritualsCreated RITUALS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HyggeEspresso,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            IconButton(
                                onClick = onToggleCandleGlow,
                                modifier = Modifier.testTag("hygge_candle_toggle"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (candleGlowEnabled) HyggeCandleGlow.copy(alpha = 0.30f)
                                            else Color.Black.copy(alpha = 0.35f),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WbTwilight,
                                        contentDescription = stringResource(R.string.hygge_candle_mode),
                                        tint = if (candleGlowEnabled) HyggeCandleGlow else Color.White.copy(alpha = 0.65f),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.fillMaxWidth(0.76f)) {
                            Text(
                                text = stringResource(R.string.hygge_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.hygge_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.90f),
                            )
                        }
                    }
                }
            }

            // Mood Selector Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Set Your Cozy Mood",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        MoodChipRow(
                            label = "WEATHER",
                            items = HyggeWeather.entries,
                            selected = selectedWeather,
                            textOf = { it.label },
                            accent = HyggeAmber,
                            onSelect = onSelectWeather,
                            tagPrefix = "hygge_weather",
                        )
                        MoodChipRow(
                            label = "COMPANY",
                            items = HyggeCompany.entries,
                            selected = selectedCompany,
                            textOf = { it.label },
                            accent = HyggeSage,
                            onSelect = onSelectCompany,
                            tagPrefix = "hygge_company",
                        )
                        MoodChipRow(
                            label = "ENERGY",
                            items = HyggeEnergy.entries,
                            selected = selectedEnergy,
                            textOf = { it.label },
                            accent = HyggeHearth,
                            onSelect = onSelectEnergy,
                            tagPrefix = "hygge_energy",
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onGenerate(false)
                                    sparkleTrigger += 1
                                },
                                shape = RoundedCornerShape(100.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = HyggeAmber),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("hygge_generate_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.hygge_generate),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onGenerate(true)
                                    sparkleTrigger += 1
                                },
                                shape = RoundedCornerShape(100.dp),
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("hygge_surprise_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = stringResource(R.string.hygge_surprise),
                                    tint = HyggeHearth,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Active Ritual Action Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your Hygge Ritual",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${ritual.weather.label} • ${ritual.company.label} • ${ritual.energy.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onToggleSave(ritual.key) },
                            modifier = Modifier.testTag("hygge_save_button"),
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isSaved) stringResource(R.string.hygge_saved) else stringResource(R.string.hygge_save),
                                tint = if (isSaved) HyggeAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { shareHyggeRitual(context, ritual) },
                            modifier = Modifier.testTag("hygge_share_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.hygge_share),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // 1. Cozy Activity Card
            item {
                AnimatedContent(
                    targetState = ritual.activity,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "hygge_activity_swap",
                ) { activity ->
                    HyggeActivityCard(
                        activity = activity,
                        checkedSteps = checkedSteps,
                        onToggleStep = { idx ->
                            checkedSteps = if (idx in checkedSteps) checkedSteps - idx else checkedSteps + idx
                            if (checkedSteps.size == activity.steps.size) {
                                sparkleTrigger += 1
                            }
                        },
                        onReroll = onRerollActivity,
                    )
                }
            }

            // 2. Warm Drink Recipe Card
            item {
                AnimatedContent(
                    targetState = ritual.drink,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "hygge_drink_swap",
                ) { drink ->
                    HyggeDrinkCard(
                        drink = drink,
                        onReroll = onRerollDrink,
                    )
                }
            }

            // 3. Relaxing Playlist Card
            item {
                AnimatedContent(
                    targetState = ritual.playlist,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "hygge_playlist_swap",
                ) { playlist ->
                    HyggePlaylistCard(
                        playlist = playlist,
                        onReroll = onRerollPlaylist,
                    )
                }
            }

            // Saved Rituals Vault
            if (savedRituals.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Saved Rituals (${savedRituals.size})",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                items(savedRituals, key = { "saved_${it.key}" }) { saved ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onLoadSaved(saved) },
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = saved.activity.englishTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${saved.drink.name} • ${saved.playlist.vibeTag}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = { onToggleSave(saved.key) },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove saved ritual",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
        ConfettiBurst(trigger = sparkleTrigger)
    }
}

@Composable
private fun <T> MoodChipRow(
    label: String,
    items: List<T>,
    selected: T,
    textOf: (T) -> String,
    accent: Color,
    onSelect: (T) -> Unit,
    tagPrefix: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEachIndexed { idx, item ->
                FilterChip(
                    selected = item == selected,
                    onClick = { onSelect(item) },
                    label = { Text(textOf(item)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent,
                        selectedLabelColor = Color.White,
                    ),
                    modifier = Modifier.testTag("${tagPrefix}_$idx"),
                )
            }
        }
    }
}

@Composable
private fun HyggeActivityCard(
    activity: HyggeActivity,
    checkedSteps: Set<Int>,
    onToggleStep: (Int) -> Unit,
    onReroll: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = HyggeSage.copy(alpha = 0.16f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = HyggeSage,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "COZY ACTIVITY • ${activity.duration.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = HyggeSage,
                        )
                    }
                }
                IconButton(
                    onClick = onReroll,
                    modifier = Modifier.testTag("hygge_reroll_activity"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "New activity idea",
                        tint = HyggeSage,
                    )
                }
            }
            Text(
                text = activity.englishTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${activity.danishName}  ·  “${activity.meaning}”",
                style = MaterialTheme.typography.labelMedium,
                fontStyle = FontStyle.Italic,
                color = HyggeSage,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = activity.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "RITUAL CHECKLIST (${checkedSteps.size}/${activity.steps.size})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            activity.steps.forEachIndexed { idx, step ->
                val done = idx in checkedSteps
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onToggleStep(idx) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (done) "Completed step" else "Incomplete step",
                        tint = if (done) HyggeSage else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodyMedium,
                        textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun HyggeDrinkCard(
    drink: HyggeDrink,
    onReroll: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = HyggeAmber.copy(alpha = 0.16f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalCafe,
                            contentDescription = null,
                            tint = HyggeAmber,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "WARM DRINK RECIPE",
                            style = MaterialTheme.typography.labelSmall,
                            color = HyggeAmber,
                        )
                    }
                }
                IconButton(
                    onClick = onReroll,
                    modifier = Modifier.testTag("hygge_reroll_drink"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "New drink recipe",
                        tint = HyggeAmber,
                    )
                }
            }
            Text(
                text = drink.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = drink.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(14.dp))
                        Text("${drink.prepTime} • ${drink.servings}", style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (drink.isCaffeineFree) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = HyggeSage.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = "CAFFEINE-FREE",
                            style = MaterialTheme.typography.labelSmall,
                            color = HyggeSage,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "INGREDIENTS",
                style = MaterialTheme.typography.labelSmall,
                color = HyggeAmber,
            )
            Spacer(modifier = Modifier.height(4.dp))
            drink.ingredients.forEach { ing ->
                Text(
                    text = "•  $ing",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 2.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "HOW TO BREW",
                style = MaterialTheme.typography.labelSmall,
                color = HyggeAmber,
            )
            Spacer(modifier = Modifier.height(4.dp))
            drink.instructions.forEachIndexed { idx, step ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(HyggeAmber.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = HyggeAmber,
                        )
                    }
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HyggePlaylistCard(
    playlist: HyggePlaylist,
    onReroll: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = HyggeHearth.copy(alpha = 0.14f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QueueMusic,
                            contentDescription = null,
                            tint = HyggeHearth,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "${playlist.vibeTag.uppercase()} • ${playlist.duration.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = HyggeHearth,
                        )
                    }
                }
                IconButton(
                    onClick = onReroll,
                    modifier = Modifier.testTag("hygge_reroll_playlist"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "New playlist idea",
                        tint = HyggeHearth,
                    )
                }
            }
            Text(
                text = playlist.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = playlist.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            playlist.tracks.forEach { track ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(HyggeHearth.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = HyggeHearth,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = track.artist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = HyggeAmber,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
