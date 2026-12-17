package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ChronoEngine
import com.example.model.ActiveSessionState
import com.example.model.TimerMode
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GridOutline
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TabularTimerStyle

@Composable
fun SummaryBanner(
    state: ActiveSessionState,
    nowMs: Long,
    onEditSessionName: () -> Unit,
    onToggleTotalMode: () -> Unit,
    onIncrementUnits: () -> Unit,
    onDecrementUnits: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCumulativeMs = state.timers.sumOf { it.elapsedMs(nowMs) }
    val totalExclusiveMs = state.timers
        .filter { it.mode == TimerMode.EXCLUSIVE }
        .sumOf { it.elapsedMs(nowMs) }
    val displayedTotalMs = if (state.showExclusiveTotalOnly) totalExclusiveMs else totalCumulativeMs
    val avgPerUnitMs = if (state.unitCount > 0) totalExclusiveMs / state.unitCount else null

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        color = SlateSurface,
        tonalElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, GridOutline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Editable session name row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardSurface)
                    .clickable(onClick = onEditSessionName)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("session_name_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "POSTE / SESSION",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSteel
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.sessionName.ifBlank { "Session sans nom" },
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Modifier le nom de la session",
                    tint = SignalCyan,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Total duration + Unit counter row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Total measured time card (clickable to switch Cumulé vs Exclusif)
                Surface(
                    onClick = onToggleTotalMode,
                    modifier = Modifier
                        .weight(1.15f)
                        .testTag("toggle_total_mode_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, GridOutline)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (state.showExclusiveTotalOnly) {
                                    "TOTAL EXCLUSIF"
                                } else {
                                    "TOTAL CUMULÉ"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SignalCyan
                            )
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Basculer cumulé / exclusif",
                                tint = MutedSteel,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ChronoEngine.formatDuration(displayedTotalMs),
                            style = TabularTimerStyle.copy(fontSize = 24.sp),
                            color = CrispWhite,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (state.showExclusiveTotalOnly) {
                                "Cumul total : ${ChronoEngine.formatDuration(totalCumulativeMs)}"
                            } else {
                                "Exclusif seul : ${ChronoEngine.formatDuration(totalExclusiveMs)}"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                            color = MutedSteel,
                            maxLines = 1
                        )
                    }
                }

                // Unit / package counter + Avg time per unit
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, GridOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Inventory2,
                                contentDescription = null,
                                tint = MutedSteel,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "UNITÉS / COLIS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSteel
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                onClick = onDecrementUnits,
                                enabled = state.unitCount > 0,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("unit_decrement_button"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (state.unitCount > 0) CardElevated else SlateSurface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, GridOutline)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Retirer une unité",
                                        tint = if (state.unitCount > 0) CrispWhite else MutedSteel.copy(alpha = 0.4f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Text(
                                text = state.unitCount.toString(),
                                style = TabularTimerStyle.copy(fontSize = 20.sp),
                                color = CrispWhite
                            )

                            Surface(
                                onClick = onIncrementUnits,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("unit_increment_button"),
                                shape = RoundedCornerShape(10.dp),
                                color = SignalCyan.copy(alpha = 0.18f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SignalCyan)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Ajouter une unité",
                                        tint = SignalCyan,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (avgPerUnitMs != null) {
                                "Moy : ${ChronoEngine.formatDuration(avgPerUnitMs)} / u"
                            } else {
                                "Moy : --:--.- / u"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (avgPerUnitMs != null) SignalCyan else MutedSteel,
                            maxLines = 1
                        )
                    }
                }
            }

            // Proportional stacked horizontal bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(CardSurface)
                        .border(1.dp, GridOutline, RoundedCornerShape(7.dp))
                ) {
                    if (totalCumulativeMs > 0L) {
                        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                            state.timers.forEach { timer ->
                                val elapsed = timer.elapsedMs(nowMs)
                                val weight = (elapsed.toFloat() / totalCumulativeMs.toFloat())
                                if (weight > 0.002f) {
                                    Box(
                                        modifier = Modifier
                                            .weight(weight)
                                            .fillMaxHeight()
                                            .background(timer.color.color)
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact color legend of non-zero timers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val activeEntries = state.timers.filter { it.elapsedMs(nowMs) > 0L }
                    if (activeEntries.isEmpty()) {
                        Text(
                            text = "Appuyez sur un chrono pour démarrer la mesure",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                            color = MutedSteel
                        )
                    } else {
                        activeEntries.take(4).forEach { item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(item.color.color)
                                )
                                Text(
                                    text = "${item.name.take(10)} ${ChronoEngine.formatPercent(item.elapsedMs(nowMs), totalCumulativeMs)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MutedSteel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
