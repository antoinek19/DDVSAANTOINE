package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.model.SessionPreset
import com.example.model.TimerColor
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GridOutline
import com.example.ui.theme.LeanRed
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.SlateSurface

@Composable
fun RenameDialog(
    title: String,
    initialValue: String,
    placeholder: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember(initialValue) { mutableStateOf(initialValue) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = {
            Text(text = title, color = CrispWhite, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                placeholder = { Text(placeholder, color = MutedSteel) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (text.isNotBlank()) onConfirm(text.trim())
                }),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { if (text.isNotBlank()) onConfirm(text.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = SignalCyan, contentColor = ObsidianBg)
            ) {
                Text("Valider")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler", color = MutedSteel)
            }
        }
    )
}

@Composable
fun ColorPickerDialog(
    timerName: String,
    currentColor: TimerColor,
    onDismiss: () -> Unit,
    onSelectColor: (TimerColor) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = {
            Text(
                text = "Couleur : $timerName",
                color = CrispWhite,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TimerColor.entries.forEach { option ->
                    val selected = option == currentColor
                    Surface(
                        onClick = { onSelectColor(option) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) option.color.copy(alpha = 0.2f) else CardSurface,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) option.color else GridOutline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(option.color)
                                        .border(1.dp, CrispWhite.copy(alpha = 0.4f), CircleShape)
                                )
                                Text(
                                    text = option.labelFr,
                                    color = CrispWhite,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Sélectionné",
                                    tint = option.color
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fermer", color = MutedSteel)
            }
        }
    )
}

@Composable
fun PresetsDialog(
    hasRecordedTime: Boolean,
    onDismiss: () -> Unit,
    onApplyPreset: (SessionPreset) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = {
            Text(
                text = "Modèles rapides DDVSA",
                color = CrispWhite,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (hasRecordedTime) {
                    Text(
                        text = "Attention : appliquer un modèle remplace la configuration et remet les chronos à zéro.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                SessionPreset.entries.forEach { preset ->
                    Surface(
                        onClick = { onApplyPreset(preset) },
                        shape = RoundedCornerShape(14.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, GridOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = preset.titleFr,
                                style = MaterialTheme.typography.titleMedium,
                                color = SignalCyan
                            )
                            Text(
                                text = preset.subtitleFr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSteel
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fermer", color = MutedSteel)
            }
        }
    )
}

@Composable
fun ResetConfirmDialog(
    onDismiss: () -> Unit,
    onConfirmReset: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = LeanRed,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Réinitialiser la session ?",
                color = CrispWhite,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "Tous les chronomètres et le compteur d'unités seront remis à zéro. Pensez à enregistrer ou exporter si besoin.",
                color = MutedSteel,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmReset,
                colors = ButtonDefaults.buttonColors(containerColor = LeanRed, contentColor = CrispWhite)
            ) {
                Text("Réinitialiser")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, GridOutline)
            ) {
                Text("Annuler", color = CrispWhite)
            }
        }
    )
}

@Composable
fun CsvExportActionDialog(
    title: String,
    onDismiss: () -> Unit,
    onSaveFile: () -> Unit,
    onShareFile: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = {
            Text(text = title, color = CrispWhite, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Text(
                text = "Le fichier CSV est encodé en UTF-8 avec BOM et séparateur point-virgule (;) pour s'ouvrir directement dans Excel français.",
                color = MutedSteel,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onShareFile,
                    border = BorderStroke(1.dp, SignalCyan)
                ) {
                    Text("Partager", color = SignalCyan)
                }
                Button(
                    onClick = onSaveFile,
                    colors = ButtonDefaults.buttonColors(containerColor = SignalCyan, contentColor = ObsidianBg)
                ) {
                    Text("Enregistrer")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler", color = MutedSteel)
            }
        }
    )
}
