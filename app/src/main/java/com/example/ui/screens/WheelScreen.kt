package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FunContent
import com.example.ui.components.ConfettiBurst
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.MarigoldTertiary
import com.example.ui.theme.WheelPalette
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WheelScreen(
    selectedPresetId: String,
    customItems: List<String>,
    totalSpins: Int,
    hapticsEnabled: Boolean,
    onSelectPreset: (String) -> Unit,
    onAddCustomItem: (String) -> Unit,
    onRemoveCustomItem: (Int) -> Unit,
    onSpinComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var winnerText by remember(selectedPresetId) { mutableStateOf<String?>(null) }
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var newOptionText by remember { mutableStateOf("") }

    val activeItems = remember(selectedPresetId, customItems) {
        if (selectedPresetId == "custom") {
            customItems.ifEmpty { listOf("Option 1", "Option 2") }
        } else {
            FunContent.wheelPresets.firstOrNull { it.id == selectedPresetId }?.items
                ?: FunContent.wheelPresets.first().items
        }
    }

    fun spinWheel() {
        if (isSpinning || activeItems.isEmpty()) return
        isSpinning = true
        winnerText = null
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        val extraTurns = 5 + Random.nextInt(4)
        val extraDegrees = Random.nextFloat() * 360f
        val target = rotation.value + extraTurns * 360f + extraDegrees
        scope.launch {
            rotation.animateTo(
                targetValue = target,
                animationSpec = tween(
                    durationMillis = 3200,
                    easing = CubicBezierEasing(0.12f, 0.85f, 0.16f, 1.0f),
                ),
            )
            // Compute winning slice under top pointer (270 degrees in Canvas coordinates)
            val sweep = 360f / activeItems.size
            val normalizedRot = ((rotation.value % 360f) + 360f) % 360f
            val pointerAngleOnWheel = ((270f - normalizedRot) % 360f + 360f) % 360f
            val winningIndex = (pointerAngleOnWheel / sweep).toInt().coerceIn(0, activeItems.lastIndex)
            winnerText = activeItems[winningIndex]
            isSpinning = false
            confettiTrigger += 1
            onSpinComplete()
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.wheel_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = MarigoldTertiary.copy(alpha = 0.22f),
                        ) {
                            Text(
                                text = "$totalSpins SPINS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.wheel_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Preset Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FunContent.wheelPresets.forEach { preset ->
                        FilterChip(
                            selected = selectedPresetId == preset.id,
                            onClick = { if (!isSpinning) onSelectPreset(preset.id) },
                            label = { Text(preset.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoralPrimary,
                                selectedLabelColor = Color.White,
                            ),
                            modifier = Modifier.testTag("wheel_preset_${preset.id}"),
                        )
                    }
                }
            }

            // Spin Wheel Canvas
            item {
                Box(
                    modifier = Modifier
                        .widthIn(max = 330.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .padding(top = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val textPaint = remember {
                        Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = android.graphics.Color.WHITE
                            textAlign = Paint.Align.CENTER
                            typeface = Typeface.DEFAULT_BOLD
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 14.dp),
                    ) {
                        val diameter = minOf(size.width, size.height)
                        val radius = diameter / 2f
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val sweep = 360f / activeItems.size

                        // Outer shadow ring
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.08f),
                            radius = radius + 6f,
                            center = center,
                        )

                        rotate(degrees = rotation.value, pivot = center) {
                            activeItems.forEachIndexed { idx, label ->
                                val startAngle = idx * sweep
                                val sliceColor = WheelPalette[idx % WheelPalette.size]
                                drawArc(
                                    color = sliceColor,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = true,
                                    topLeft = topLeft,
                                    size = Size(diameter, diameter),
                                )
                                drawArc(
                                    color = Color.White.copy(alpha = 0.65f),
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = true,
                                    topLeft = topLeft,
                                    size = Size(diameter, diameter),
                                    style = Stroke(width = 4f),
                                )

                                // Label along slice bisector
                                val angleRad = Math.toRadians((startAngle + sweep / 2f).toDouble())
                                val labelRadius = radius * 0.62f
                                val lx = center.x + (cos(angleRad) * labelRadius).toFloat()
                                val ly = center.y + (sin(angleRad) * labelRadius).toFloat()
                                val shortText = if (label.length > 13) label.take(12) + "…" else label

                                textPaint.textSize = (radius * 0.115f).coerceIn(22f, 34f)
                                textPaint.color = if (sliceColor == MarigoldTertiary) {
                                    android.graphics.Color.parseColor("#3E2900")
                                } else {
                                    android.graphics.Color.WHITE
                                }

                                drawContext.canvas.nativeCanvas.save()
                                drawContext.canvas.nativeCanvas.rotate(
                                    startAngle + sweep / 2f,
                                    lx,
                                    ly,
                                )
                                drawContext.canvas.nativeCanvas.drawText(
                                    shortText,
                                    lx,
                                    ly + (textPaint.textSize / 3f),
                                    textPaint,
                                )
                                drawContext.canvas.nativeCanvas.restore()
                            }
                        }

                        // Outer rim
                        drawCircle(
                            color = Color.White,
                            radius = radius,
                            center = center,
                            style = Stroke(width = 10f),
                        )

                        // Pointer Triangle at top
                        val pointerPath = Path().apply {
                            moveTo(center.x, topLeft.y + 34f)
                            lineTo(center.x - 26f, topLeft.y - 22f)
                            lineTo(center.x + 26f, topLeft.y - 22f)
                            close()
                        }
                        drawPath(pointerPath, color = Color(0xFF181A2A))
                        drawPath(pointerPath, color = Color.White, style = Stroke(width = 4f))
                    }

                    // Center hub dot
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .padding(top = 14.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CoralPrimary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Casino,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }

            // Result banner
            item {
                AnimatedVisibility(visible = winnerText != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MarigoldTertiary,
                        shadowElevation = 4.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "THE WHEEL HAS SPOKEN",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF4B3200),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = winnerText.orEmpty(),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E1E00),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            // Spin Button
            item {
                Button(
                    onClick = ::spinWheel,
                    enabled = !isSpinning,
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .height(56.dp)
                        .testTag("wheel_spin_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSpinning) stringResource(R.string.action_spinning) else stringResource(R.string.action_spin),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            // Custom Wheel Editor
            if (selectedPresetId == "custom") {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Customize Slices (${customItems.size}/12)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedTextField(
                                    value = newOptionText,
                                    onValueChange = { if (it.length <= 28) newOptionText = it },
                                    label = { Text(stringResource(R.string.action_add_slice)) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("wheel_custom_input"),
                                )
                                IconButton(
                                    onClick = {
                                        if (newOptionText.isNotBlank()) {
                                            onAddCustomItem(newOptionText)
                                            newOptionText = ""
                                        }
                                    },
                                    modifier = Modifier.testTag("wheel_add_button"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(CoralPrimary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.action_add_slice),
                                            tint = Color.White,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                customItems.forEachIndexed { idx, item ->
                                    InputChip(
                                        selected = false,
                                        onClick = { if (customItems.size > 2) onRemoveCustomItem(idx) },
                                        label = { Text(item) },
                                        trailingIcon = if (customItems.size > 2) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Remove $item",
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        } else null,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
        ConfettiBurst(trigger = confettiTrigger)
    }
}
