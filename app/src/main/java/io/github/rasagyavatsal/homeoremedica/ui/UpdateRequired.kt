package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.DialogProperties

/** Over the whole app, which can't be used until it is updated; nothing closes it. */
@Composable
fun UpdateRequired(onUpdate: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Update HomeoRemedica", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = { Text("This version of HomeoRemedica no longer works. Update it to keep using it.") },
        confirmButton = { Button(onUpdate, shapes = ButtonDefaults.shapes()) { Text("Update") } },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    )
}
