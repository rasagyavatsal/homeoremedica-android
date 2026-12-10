package io.github.rasagyavatsal.homeoremedica.ui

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
        title = { Text("Update HomeoRemedica") },
        text = { Text("This version of HomeoRemedica no longer works. Update it to keep using it.") },
        confirmButton = { TextButton(onUpdate) { Text("Update") } },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    )
}
