package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.engine.ChronoEngine
import com.example.model.ArchivedSession
import com.example.model.TimerItem
import com.example.model.TimerMode
import com.example.ui.components.BottomFieldBar
import com.example.ui.components.ColorPickerDialog
import com.example.ui.components.CsvExportActionDialog
import com.example.ui.components.PresetsDialog
import com.example.ui.components.RenameDialog
import com.example.ui.components.ResetConfirmDialog
import com.example.ui.components.SummaryBanner
import com.example.ui.components.TimerCard
import com.example.ui.screens.HistoryScreen
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GridOutline
import com.example.ui.theme.LeanGreen
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.SlateSurface
import com.example.viewmodel.ChronoViewModel
import kotlinx.coroutines.launch
import java.io.File

private enum class ActiveScreen {
    TIMERS,
    HISTORY
}

@Composable
fun ChronoApp(viewModel: ChronoViewModel = viewModel()) {
    val isLoaded by viewModel.isLoaded.collectAsStateWithLifecycle()
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val nowMs by viewModel.nowMs.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeScreen by remember { mutableStateOf(ActiveScreen.TIMERS) }
    var editingSessionName by remember { mutableStateOf(false) }
    var editingTimer by remember { mutableStateOf<TimerItem?>(null) }
    var pickingColorForTimer by remember { mutableStateOf<TimerItem?>(null) }
    var showPresetsDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showGlobalModeMenu by remember { mutableStateOf(false) }
    var pendingCsvPayload by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showCsvActionDialog by remember { mutableStateOf(false) }

    // Keep Screen On & Fullscreen window controls
    val activity = remember(context) { context.findActivity() }
    LaunchedEffect(sessionState.keepScreenOn, activity) {
        val window = activity?.window ?: return@LaunchedEffect
        if (sessionState.keepScreenOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(sessionState.isFullscreen, activity) {
        val window = activity?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (sessionState.isFullscreen) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    DisposableEffect(activity) {
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Storage Access Framework CSV file creator
    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val payload = pendingCsvPayload
        if (uri != null && payload != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(payload.second.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                scope.launch {
                    snackbarHostState.showSnackbar("Fichier CSV enregistré : ${payload.first}")
                }
            }.onFailure {
                scope.launch {
                    snackbarHostState.showSnackbar("Impossible d'enregistrer le CSV")
                }
            }
        }
        pendingCsvPayload = null
    }

    fun triggerMicroVibration() {
        val vibrated = runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(25L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(25L)
                }
                true
            } else {
                false
            }
        }.getOrDefault(false)

        if (!vibrated) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    fun shareCsvPayload(fileName: String, csvContent: String) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, fileName)
            file.writeBytes(csvContent.toByteArray(Charsets.UTF_8))
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Relevé DDVSA - $fileName")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Partager le fichier CSV"))
        }.onFailure {
            scope.launch {
                snackbarHostState.showSnackbar("Partage CSV indisponible sur cet appareil")
            }
        }
    }

    if (!isLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = SignalCyan)
        }
        return
    }

    val totalMeasuredMs = sessionState.timers.sumOf { it.elapsedMs(nowMs) }
    val hasRunningTimer = sessionState.timers.any { it.isRunning }
    val hasRecordedData = totalMeasuredMs > 0L || sessionState.unitCount > 0 || hasRunningTimer

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (activeScreen == ActiveScreen.TIMERS) {
                BottomFieldBar(
                    hasRunningTimer = hasRunningTimer,
                    hasRecordedData = hasRecordedData,
                    onPauseAll = {
                        triggerMicroVibration()
                        viewModel.pauseAll()
                    },
                    onSaveSession = {
                        triggerMicroVibration()
                        viewModel.archiveAndResetSession { archived ->
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Session « ${archived.sessionName} » archivée"
                                )
                            }
                        }
                    },
                    onResetTap = { showResetConfirm = true },
                    onResetLongPressConfirmed = {
                        triggerMicroVibration()
                        viewModel.resetActiveSession()
                        scope.launch {
                            snackbarHostState.showSnackbar("Session réinitialisée")
                        }
                    },
                    onExportCsv = {
                        pendingCsvPayload = viewModel.buildActiveSessionSnapshotForCsv()
                        showCsvActionDialog = true
                    }
                )
            }
        }
    ) { innerPadding ->
        if (activeScreen == ActiveScreen.HISTORY) {
            HistoryScreen(
                sessions = history,
                onBack = { activeScreen = ActiveScreen.TIMERS },
                onExportCsv = { archived: ArchivedSession ->
                    pendingCsvPayload = viewModel.buildArchivedSessionCsv(archived)
                    showCsvActionDialog = true
                },
                onDeleteSession = { id -> viewModel.deleteArchivedSession(id) },
                onClearHistory = { viewModel.clearHistory() },
                modifier = Modifier
                    .padding(innerPadding)
                    .statusBarsPadding()
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Control Header
                TopFieldHeader(
                    historyCount = history.size,
                    keepScreenOn = sessionState.keepScreenOn,
                    isFullscreen = sessionState.isFullscreen,
                    showGlobalModeMenu = showGlobalModeMenu,
                    onToggleGlobalModeMenu = { showGlobalModeMenu = it },
                    onSetAllExclusive = {
                        showGlobalModeMenu = false
                        viewModel.setAllModes(TimerMode.EXCLUSIVE)
                        scope.launch {
                            snackbarHostState.showSnackbar("Tous les chronos passés en mode Exclusif")
                        }
                    },
                    onSetAllFree = {
                        showGlobalModeMenu = false
                        viewModel.setAllModes(TimerMode.FREE)
                        scope.launch {
                            snackbarHostState.showSnackbar("Tous les chronos passés en mode Libre")
                        }
                    },
                    onOpenPresets = { showPresetsDialog = true },
                    onToggleWakeLock = {
                        viewModel.toggleKeepScreenOn()
                        val nextState = !sessionState.keepScreenOn
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (nextState) "Écran maintenu allumé" else "Veille écran standard"
                            )
                        }
                    },
                    onToggleFullscreen = { viewModel.toggleFullscreen() },
                    onOpenHistory = { activeScreen = ActiveScreen.HISTORY }
                )

                // Adaptive Scrollable Main Body
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val isWide = maxWidth >= 600.dp

                    if (isWide) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 920.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item(span = { GridItemSpan(2) }) {
                                SummaryBanner(
                                    state = sessionState,
                                    nowMs = nowMs,
                                    onEditSessionName = { editingSessionName = true },
                                    onToggleTotalMode = { viewModel.toggleShowExclusiveTotalOnly() },
                                    onIncrementUnits = {
                                        triggerMicroVibration()
                                        viewModel.incrementUnits()
                                    },
                                    onDecrementUnits = {
                                        triggerMicroVibration()
                                        viewModel.decrementUnits()
                                    }
                                )
                            }

                            items(sessionState.timers, key = { it.id }) { timer ->
                                TimerCard(
                                    timer = timer,
                                    nowMs = nowMs,
                                    totalMeasuredMs = totalMeasuredMs,
                                    canRemove = sessionState.timers.size > ChronoEngine.MIN_TIMERS,
                                    onToggle = {
                                        triggerMicroVibration()
                                        viewModel.toggleTimer(timer.id)
                                    },
                                    onModeChange = { mode -> viewModel.setTimerMode(timer.id, mode) },
                                    onEditName = { editingTimer = timer },
                                    onPickColor = { pickingColorForTimer = timer },
                                    onRemove = { viewModel.removeTimer(timer.id) }
                                )
                            }

                            if (sessionState.timers.size < ChronoEngine.MAX_TIMERS) {
                                item(span = { GridItemSpan(2) }) {
                                    AddTimerButton(
                                        currentCount = sessionState.timers.size,
                                        onClick = { viewModel.addTimer() }
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 600.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item(key = "summary_banner") {
                                SummaryBanner(
                                    state = sessionState,
                                    nowMs = nowMs,
                                    onEditSessionName = { editingSessionName = true },
                                    onToggleTotalMode = { viewModel.toggleShowExclusiveTotalOnly() },
                                    onIncrementUnits = {
                                        triggerMicroVibration()
                                        viewModel.incrementUnits()
                                    },
                                    onDecrementUnits = {
                                        triggerMicroVibration()
                                        viewModel.decrementUnits()
                                    }
                                )
                            }

                            items(sessionState.timers, key = { it.id }) { timer ->
                                TimerCard(
                                    timer = timer,
                                    nowMs = nowMs,
                                    totalMeasuredMs = totalMeasuredMs,
                                    canRemove = sessionState.timers.size > ChronoEngine.MIN_TIMERS,
                                    onToggle = {
                                        triggerMicroVibration()
                                        viewModel.toggleTimer(timer.id)
                                    },
                                    onModeChange = { mode -> viewModel.setTimerMode(timer.id, mode) },
                                    onEditName = { editingTimer = timer },
                                    onPickColor = { pickingColorForTimer = timer },
                                    onRemove = { viewModel.removeTimer(timer.id) }
                                )
                            }

                            if (sessionState.timers.size < ChronoEngine.MAX_TIMERS) {
                                item(key = "add_timer_button") {
                                    AddTimerButton(
                                        currentCount = sessionState.timers.size,
                                        onClick = { viewModel.addTimer() }
                                    )
                                }
                            }

                            item { Spacer(modifier = Modifier.height(6.dp)) }
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (editingSessionName) {
        RenameDialog(
            title = "Nom du poste / session",
            initialValue = sessionState.sessionName,
            placeholder = "Ex. : Poste Emballage 04 - Ligne A",
            onDismiss = { editingSessionName = false },
            onConfirm = { newName ->
                viewModel.updateSessionName(newName)
                editingSessionName = false
            }
        )
    }

    editingTimer?.let { timer ->
        RenameDialog(
            title = "Renommer le chrono",
            initialValue = timer.name,
            placeholder = "Ex. : VA, Formation carton...",
            onDismiss = { editingTimer = null },
            onConfirm = { newName ->
                viewModel.renameTimer(timer.id, newName)
                editingTimer = null
            }
        )
    }

    pickingColorForTimer?.let { timer ->
        ColorPickerDialog(
            timerName = timer.name,
            currentColor = timer.color,
            onDismiss = { pickingColorForTimer = null },
            onSelectColor = { color ->
                viewModel.setTimerColor(timer.id, color)
                pickingColorForTimer = null
            }
        )
    }

    if (showPresetsDialog) {
        PresetsDialog(
            hasRecordedTime = totalMeasuredMs > 0L,
            onDismiss = { showPresetsDialog = false },
            onApplyPreset = { preset ->
                viewModel.applyPreset(preset)
                showPresetsDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar("Modèle « ${preset.titleFr} » chargé")
                }
            }
        )
    }

    if (showResetConfirm) {
        ResetConfirmDialog(
            onDismiss = { showResetConfirm = false },
            onConfirmReset = {
                triggerMicroVibration()
                viewModel.resetActiveSession()
                showResetConfirm = false
                scope.launch {
                    snackbarHostState.showSnackbar("Session réinitialisée")
                }
            }
        )
    }

    if (showCsvActionDialog && pendingCsvPayload != null) {
        val payload = pendingCsvPayload!!
        CsvExportActionDialog(
            title = "Export CSV (Excel FR)",
            onDismiss = {
                showCsvActionDialog = false
                pendingCsvPayload = null
            },
            onSaveFile = {
                showCsvActionDialog = false
                createCsvLauncher.launch(payload.first)
            },
            onShareFile = {
                showCsvActionDialog = false
                pendingCsvPayload = null
                shareCsvPayload(payload.first, payload.second)
            }
        )
    }
}

@Composable
private fun TopFieldHeader(
    historyCount: Int,
    keepScreenOn: Boolean,
    isFullscreen: Boolean,
    showGlobalModeMenu: Boolean,
    onToggleGlobalModeMenu: (Boolean) -> Unit,
    onSetAllExclusive: () -> Unit,
    onSetAllFree: () -> Unit,
    onOpenPresets: () -> Unit,
    onToggleWakeLock: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onOpenHistory: () -> Unit
) {
    Surface(
        color = SlateSurface,
        border = BorderStroke(1.dp, GridOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // App badge
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ChronoDDVSA",
                    style = MaterialTheme.typography.titleLarge,
                    color = CrispWhite,
                    maxLines = 1
                )
                Text(
                    text = "Terrain Lean • Multi-tâches",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                    color = MutedSteel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Global Mode Switcher dropdown
                Box {
                    IconButton(
                        onClick = { onToggleGlobalModeMenu(true) },
                        modifier = Modifier.testTag("global_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Mode global Exclusif ou Libre",
                            tint = CrispWhite
                        )
                    }
                    DropdownMenu(
                        expanded = showGlobalModeMenu,
                        onDismissRequest = { onToggleGlobalModeMenu(false) },
                        containerColor = SlateSurface
                    ) {
                        DropdownMenuItem(
                            text = { Text("Tous en Exclusif", color = CrispWhite) },
                            onClick = onSetAllExclusive
                        )
                        DropdownMenuItem(
                            text = { Text("Tous en Libre", color = CrispWhite) },
                            onClick = onSetAllFree
                        )
                    }
                }

                // Presets button
                IconButton(
                    onClick = onOpenPresets,
                    modifier = Modifier.testTag("presets_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = "Modèles rapides",
                        tint = SignalCyan
                    )
                }

                // Wake Lock toggle
                IconButton(
                    onClick = onToggleWakeLock,
                    modifier = Modifier.testTag("wakelock_button")
                ) {
                    Icon(
                        imageVector = if (keepScreenOn) Icons.Filled.LightMode else Icons.Outlined.LightMode,
                        contentDescription = if (keepScreenOn) "Écran maintenu allumé" else "Écran en veille normale",
                        tint = if (keepScreenOn) LeanGreen else MutedSteel
                    )
                }

                // Fullscreen toggle
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier.testTag("fullscreen_button")
                ) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = if (isFullscreen) "Quitter plein écran" else "Mode plein écran",
                        tint = if (isFullscreen) SignalCyan else MutedSteel
                    )
                }

                // History screen button
                Surface(
                    onClick = onOpenHistory,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_history_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, GridOutline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Historique",
                            tint = SignalCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        if (historyCount > 0) {
                            Text(
                                text = historyCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CrispWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddTimerButton(
    currentCount: Int,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("add_timer_button"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SignalCyan.copy(alpha = 0.7f))
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            tint = SignalCyan,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Ajouter un chrono ($currentCount/${ChronoEngine.MAX_TIMERS})",
            style = MaterialTheme.typography.labelLarge,
            color = SignalCyan
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
