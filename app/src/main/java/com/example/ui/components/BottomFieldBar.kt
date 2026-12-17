package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GridOutline
import com.example.ui.theme.LeanGreen
import com.example.ui.theme.LeanOrange
import com.example.ui.theme.LeanRed
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.SlateSurface
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BottomFieldBar(
    hasRunningTimer: Boolean,
    hasRecordedData: Boolean,
    onPauseAll: () -> Unit,
    onSaveSession: () -> Unit,
    onResetTap: () -> Unit,
    onResetLongPressConfirmed: () -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateSurface,
        border = BorderStroke(1.dp, GridOutline),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Primary Row: Tout mettre en pause + Enregistrer la session
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onPauseAll,
                    enabled = hasRunningTimer,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(52.dp)
                        .testTag("pause_all_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (hasRunningTimer) LeanOrange else CardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (hasRunningTimer) LeanOrange else GridOutline
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PauseCircle,
                            contentDescription = null,
                            tint = if (hasRunningTimer) ObsidianBg else MutedSteel.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tout en pause",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (hasRunningTimer) ObsidianBg else MutedSteel.copy(alpha = 0.5f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = onSaveSession,
                    enabled = hasRecordedData,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("save_session_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (hasRecordedData) LeanGreen.copy(alpha = 0.18f) else CardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (hasRecordedData) LeanGreen else GridOutline
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = null,
                            tint = if (hasRecordedData) LeanGreen else MutedSteel.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Enregistrer",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (hasRecordedData) LeanGreen else MutedSteel.copy(alpha = 0.5f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Secondary Row: Hold-to-Reset (1.5s) / Tap Reset + Export CSV
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HoldToResetButton(
                    enabled = hasRecordedData,
                    onTap = onResetTap,
                    onLongPressComplete = onResetLongPressConfirmed,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("reset_session_button")
                )

                Surface(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("export_active_csv_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SignalCyan.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = null,
                            tint = SignalCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Exporter CSV",
                            style = MaterialTheme.typography.labelLarge,
                            color = SignalCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldToResetButton(
    enabled: Boolean,
    onTap: () -> Unit,
    onLongPressComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var holdProgress by remember { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        holdProgress = 0f
                        var completed = false
                        val job: Job = scope.launch {
                            val totalMs = 1500L
                            val stepMs = 30L
                            var elapsed = 0L
                            while (elapsed < totalMs) {
                                delay(stepMs)
                                elapsed += stepMs
                                holdProgress = (elapsed.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
                            }
                            completed = true
                            isHolding = false
                            holdProgress = 0f
                            onLongPressComplete()
                        }
                        val released = tryAwaitRelease()
                        job.cancel()
                        isHolding = false
                        holdProgress = 0f
                        if (released && !completed) {
                            // Short tap opens confirmation dialog
                            onTap()
                        }
                    }
                )
            },
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        border = BorderStroke(
            1.dp,
            when {
                !enabled -> GridOutline
                isHolding -> LeanRed
                else -> LeanRed.copy(alpha = 0.65f)
            }
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = null,
                        tint = if (enabled) LeanRed else MutedSteel.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHolding) "Maintenir (1,5 s)..." else "Réinitialiser",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = if (enabled) LeanRed else MutedSteel.copy(alpha = 0.5f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (isHolding && holdProgress > 0f) {
                LinearProgressIndicator(
                    progress = { holdProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .align(Alignment.BottomCenter),
                    color = LeanRed,
                    trackColor = CardSurface
                )
            }
        }
    }
}
