package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.SensifyUiState
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.NeonOnPrimary
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SaveProfileDialog(
    state: SensifyUiState,
    onDismiss: () -> Unit,
    onConfirmSave: (name: String, notes: String, saveAsNew: Boolean) -> Unit
) {
    val editing = state.editingProfile
    val defaultName = editing?.name
        ?: "${state.selectedGame.shortName} · ${state.playStyle.label} (${state.activeDevice.refreshRateLabel})"

    var profileName by remember(editing?.id) { mutableStateOf(defaultName) }
    var notes by remember(editing?.id) { mutableStateOf(editing?.notes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = if (editing != null) "Update Profile" else "Save Sensitivity Profile",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Saved locally on your device for ${state.selectedGame.displayName}. No account required.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = profileName,
                    onValueChange = { if (it.length <= 42) profileName = it },
                    label = { Text("Profile Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = NeonGreenBright,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = NeonGreen,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = SurfaceElevated,
                        unfocusedContainerColor = SurfaceElevated
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_profile_name_input")
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= 160) notes = it },
                    label = { Text("Optional Notes (e.g. DPI, HUD, weapon)") },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonGreen,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = NeonGreenBright,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = NeonGreen,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = SurfaceElevated,
                        unfocusedContainerColor = SurfaceElevated
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Gen ${state.currentValues.general} · Red ${state.currentValues.redDot} · 2X ${state.currentValues.scope2x} · 4X ${state.currentValues.scope4x} · Snp ${state.currentValues.sniperScope} · Look ${state.currentValues.freeLook}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonGreenBright
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmSave(profileName, notes, editing == null) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen,
                    contentColor = NeonOnPrimary
                ),
                modifier = Modifier.testTag("confirm_save_profile_button")
            ) {
                Text(
                    text = if (editing != null) "Update" else "Save",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
