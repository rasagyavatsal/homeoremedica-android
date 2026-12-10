package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * A task such as signing in: Material's full-screen dialog on phones, with a close button in its top app bar
 * and room for the keyboard, and a basic dialog on wide screens. Back and the close button call [onClose].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskPage(title: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    if (!LocalCompact.current) {
        BasicAlertDialog(onDismissRequest = onClose, modifier = Modifier.semantics { paneTitle = title }) {
            Surface(
                shape = AlertDialogDefaults.shape,
                color = AlertDialogDefaults.containerColor,
                tonalElevation = AlertDialogDefaults.TonalElevation,
            ) {
                Column(
                    Modifier
                        .widthIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Text(title, style = MaterialTheme.typography.headlineSmallEmphasized, modifier = Modifier.semantics { heading() })
                    content()
                }
            }
        }
        return
    }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        // It draws under the system bars, which take their icons' colour from this window, not the app's.
        BarsFollowTheme()
        Scaffold(
            modifier = Modifier.semantics { paneTitle = title },
            // The content pads itself for the keyboard and the navigation bar.
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                // A flexible app bar's large, emphasized title leads the page.
                MediumFlexibleTopAppBar(
                    title = { Text(title, modifier = Modifier.semantics { heading() }) },
                    navigationIcon = {
                        IconButton(onClose, shapes = IconButtonDefaults.shapes()) { Icon(Icons.Close, contentDescription = "Close") }
                    },
                    windowInsets = TopAppBarDefaults.windowInsets,
                )
            },
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                // At the bottom of the page, within a thumb's reach, and just above the keyboard once it opens.
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.widthIn(max = 440.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) { content() }
            }
        }
    }
}
