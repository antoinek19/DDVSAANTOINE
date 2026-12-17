package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ChronoEngine
import com.example.model.ArchivedSession
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GridOutline
import com.example.ui.theme.LeanRed
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TabularTimerStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    sessions: List<ArchivedSession>,
    onBack: () -> Unit,
    onExportCsv: (ArchivedSession) -> Unit,
    onDeleteSession: (String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var showClearConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header bar
        Surface(
            color = SlateSurface,
            border = BorderStroke(1.dp, GridOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("history_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour aux chronomètres",
                            tint = CrispWhite
                        )
                    }
                    Column {
                        Text(
                            text = "Historique des relevés",
                            style = MaterialTheme.typography.titleLarge,
                            color = CrispWhite
                        )
                        Text(
                            text = "${sessions.size} session(s) archivée(s)",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = MutedSteel
                        )
                    }
                }

                if (sessions.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier.testTag("history_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Vider l'historique",
                            tint = LeanRed
                        )
                    }
                }
            }
        }

        if (sessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = MutedSteel.copy(alpha = 0.5f),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = "Aucune session archivée",
                        style = MaterialTheme.typography.titleLarge,
                        color = CrispWhite
                    )
                    Text(
                        text = "Utilisez « Enregistrer » sur l'écran principal après une observation pour archiver le relevé et l'exporter vers Excel.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSteel
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(sessions, key = { it.id }) { session ->
                    ArchivedSessionCard(
                        session = session,
                        onExportCsv = { onExportCsv(session) },
                        onDelete = { onDeleteSession(session.id) }
                    )
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = SlateSurface,
            title = {
                Text("Vider l'historique ?", color = CrispWhite)
            },
            text = {
                Text(
                    "Toutes les sessions archivées seront supprimées définitivement de cet appareil.",
                    color = MutedSteel
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        onClearHistory()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LeanRed, contentColor = CrispWhite)
                ) {
                    Text("Tout supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Annuler", color = MutedSteel)
                }
            }
        )
    }
}

@Composable
private fun ArchivedSessionCard(
    session: ArchivedSession,
    onExportCsv: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy à HH:mm", Locale.FRANCE)
    }
    val totalCumulative = session.totalCumulativeMs
    val totalExclusive = session.totalExclusiveMs

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SlateSurface,
        border = BorderStroke(1.dp, GridOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.sessionName,
                        style = MaterialTheme.typography.titleLarge,
                        color = CrispWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = dateFormatter.format(Date(session.timestampMs)),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = MutedSteel
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Supprimer cette session",
                        tint = MutedSteel
                    )
                }
            }

            // Summary metrics row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardSurface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricMini(label = "CUMUL", value = ChronoEngine.formatDuration(totalCumulative))
                MetricMini(label = "EXCLUSIF", value = ChronoEngine.formatDuration(totalExclusive))
                MetricMini(label = "UNITÉS", value = session.unitCount.toString())
                MetricMini(
                    label = "MOY / U",
                    value = session.avgUnitTimeMs?.let { ChronoEngine.formatDuration(it) } ?: "--:--.-"
                )
            }

            // Proportional stacked bar
            if (totalCumulative > 0L) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(CardSurface)
                        .border(1.dp, GridOutline, RoundedCornerShape(5.dp))
                ) {
                    Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                        session.timers.forEach { entry ->
                            val w = entry.durationMs.toFloat() / totalCumulative.toFloat()
                            if (w > 0.002f) {
                                Box(
                                    modifier = Modifier
                                        .weight(w)
                                        .fillMaxHeight()
                                        .background(entry.color.color)
                                )
                            }
                        }
                    }
                }
            }

            // Timer entries breakdown
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                session.timers.forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(entry.color.color)
                            )
                            Text(
                                text = "${entry.name} (${entry.mode.labelFr})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrispWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${ChronoEngine.formatDuration(entry.durationMs)}  •  ${
                                ChronoEngine.formatPercent(entry.durationMs, totalCumulative)
                            }",
                            style = TabularTimerStyle.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = entry.color.color
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onExportCsv,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("history_export_csv_${session.id}"),
                border = BorderStroke(1.dp, SignalCyan),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FileDownload,
                    contentDescription = null,
                    tint = SignalCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Exporter en CSV (Excel)",
                    color = SignalCyan,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun MetricMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MutedSteel
        )
        Text(
            text = value,
            style = TabularTimerStyle.copy(fontSize = 14.sp),
            color = CrispWhite
        )
    }
}
