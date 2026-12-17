package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ChronoEngine
import com.example.model.TimerItem
import com.example.model.TimerMode
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GridOutline
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TabularTimerStyle

@Composable
fun TimerCard(
    timer: TimerItem,
    nowMs: Long,
    totalMeasuredMs: Long,
    canRemove: Boolean,
    onToggle: () -> Unit,
    onModeChange: (TimerMode) -> Unit,
    onEditName: () -> Unit,
    onPickColor: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val elapsedMs = timer.elapsedMs(nowMs)
    val accent = timer.color.color
    val isRunning = timer.isRunning

    val borderColor by animateColorAsState(
        targetValue = if (isRunning) accent else GridOutline,
        animationSpec = tween(durationMillis = 160),
        label = "timerBorderColor"
    )
    val cardBg by animateColorAsState(
        targetValue = if (isRunning) accent.copy(alpha = 0.14f) else CardSurface,
        animationSpec = tween(durationMillis = 160),
        label = "timerBgColor"
    )

    val pulseTransition = rememberInfiniteTransition(label = "runningPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("timer_card_${timer.id}"),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(if (isRunning) 2.5.dp else 1.dp, borderColor),
        shadowElevation = if (isRunning) 6.dp else 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top row: Color pill + Editable Name + Running badge + Delete icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Color pill button (48dp touch target)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onPickColor)
                        .testTag("timer_color_${timer.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(accent)
                            .border(2.dp, CrispWhite.copy(alpha = 0.65f), CircleShape)
                    )
                }

                // Editable Name button (48dp min height)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onEditName)
                        .padding(horizontal = 6.dp)
                        .testTag("timer_name_${timer.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = timer.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        color = CrispWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Renommer ${timer.name}",
                        tint = MutedSteel,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (isRunning) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = accent,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .alpha(pulseAlpha)
                    ) {
                        Text(
                            text = "EN COURS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = ObsidianBg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (canRemove) {
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("timer_remove_${timer.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Supprimer ${timer.name}",
                            tint = MutedSteel,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Center readout row: Play/Pause indicator + Monospace time + Percentage
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isRunning) accent else CardElevated)
                            .border(1.dp, if (isRunning) accent else GridOutline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isRunning) "Mettre en pause" else "Démarrer",
                            tint = if (isRunning) ObsidianBg else CrispWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = ChronoEngine.formatDuration(elapsedMs),
                        style = TabularTimerStyle.copy(fontSize = 32.sp, letterSpacing = (-0.5).sp),
                        color = if (isRunning) CrispWhite else CrispWhite.copy(alpha = 0.9f),
                        maxLines = 1
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = ChronoEngine.formatPercent(elapsedMs, totalMeasuredMs),
                        style = TabularTimerStyle.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = accent
                    )
                    Text(
                        text = "du total",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                        color = MutedSteel
                    )
                }
            }

            // Bottom row: Direct Exclusive / Free mode segmented toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianBg.copy(alpha = 0.55f))
                    .border(1.dp, GridOutline, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ModeSegmentButton(
                    label = "Exclusif (Relais)",
                    selected = timer.mode == TimerMode.EXCLUSIVE,
                    accent = accent,
                    onClick = { onModeChange(TimerMode.EXCLUSIVE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_exclusive_${timer.id}")
                )
                ModeSegmentButton(
                    label = "Libre (Simultané)",
                    selected = timer.mode == TimerMode.FREE,
                    accent = accent,
                    onClick = { onModeChange(TimerMode.FREE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_free_${timer.id}")
                )
            }
        }
    }
}

@Composable
private fun ModeSegmentButton(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(9.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, accent.copy(alpha = 0.75f)) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) CrispWhite else MutedSteel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
