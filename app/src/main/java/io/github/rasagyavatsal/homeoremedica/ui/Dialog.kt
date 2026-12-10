package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.material3.IconButtonDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * A task such as signing in: Material's full-screen dialog on phones, with a close button in its top app bar
 * and room for the keyboard, and a basic dialog on wide screens. Back and the close button call [onClose].
 * The [header] leads the page and names it, as [title] names it to accessibility services.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskPage(title: String, onClose: () -> Unit, header: @Composable () -> Unit, content: @Composable () -> Unit) {
    if (!LocalCompact.current) {
        BasicAlertDialog(
            onDismissRequest = onClose,
            modifier = Modifier.padding(24.dp).widthIn(max = 760.dp).semantics { paneTitle = title },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                shape = AlertDialogDefaults.shape,
                color = AlertDialogDefaults.containerColor,
                tonalElevation = AlertDialogDefaults.TonalElevation,
            ) {
                // Two panes: the header on the left and the form, which scrolls on short screens, on the right.
                Row(Modifier.padding(32.dp), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    Column(Modifier.weight(1f)) { header() }
                    Column(
                        Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) { content() }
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
                // Only the way out: the header below names the page.
                TopAppBar(
                    title = {},
                    subtitle = {},
                    navigationIcon = {
                        IconButton(onClose, shapes = IconButtonDefaults.shapes()) { Icon(Icons.Close, contentDescription = "Close") }
                    },
                    windowInsets = TopAppBarDefaults.windowInsets,
                )
            },
        ) { padding ->
            BoxWithConstraints(Modifier.fillMaxSize().padding(padding).imePadding()) {
                // The header at the top and the form at the bottom, within a thumb's reach and just above the
                // keyboard once it opens; the page scrolls when the two do not fit.
                Column(
                    Modifier
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(Modifier.widthIn(max = 440.dp).fillMaxWidth().padding(bottom = 32.dp)) { header() }
                    Column(Modifier.widthIn(max = 440.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) { content() }
                }
            }
        }
    }
}
