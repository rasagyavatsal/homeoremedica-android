package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.material3.Button
import androidx.compose.material3.toShape
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.rasagyavatsal.homeoremedica.BuildConfig
import io.github.rasagyavatsal.homeoremedica.account.Account
import io.github.rasagyavatsal.homeoremedica.api.ApiException
import io.github.rasagyavatsal.homeoremedica.ui.theme.DynamicColorAvailable
import kotlinx.coroutines.launch

/**
 * The drawer's profile: a guest, or the signed-in [account], which opens the legal pages, what can be done, and
 * the app's version. [onSignIn] is null when this build has no accounts.
 */
@Composable
fun AccountControls(
    account: Account?,
    onSignIn: (() -> Unit)?,
    onResendVerification: () -> Unit,
    onSignOut: () -> Unit,
    /** Asks first, in [DeleteAccountDialog]. */
    onDeleteAccount: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    if (account == null) {
        AccountMenu(
            "Guest",
            avatar = { Icon(Icons.User, contentDescription = null, Modifier.size(20.dp)) },
            avatarColor = colors.secondaryContainer,
            avatarContent = colors.onSecondaryContainer,
        ) {
            if (onSignIn != null) {
                MenuDivider()
                MenuItem(Icons.SignIn, "Sign in to sync chats", onClick = onSignIn)
            }
        }
        return
    }
    val label = account.email ?: account.name ?: "Signed in"
    AccountMenu(
        label,
        avatar = { Text(label.take(1).uppercase(), style = MaterialTheme.typography.titleMediumEmphasized) },
        avatarColor = colors.primaryContainer,
        avatarContent = colors.onPrimaryContainer,
    ) {
        MenuDivider()
        if (!account.verified) MenuItem(Icons.Mail, "Resend verification email", onClick = onResendVerification)
        MenuItem(Icons.SignOut, "Sign out", onClick = onSignOut)
        MenuItem(Icons.Trash, "Delete account…", danger = true, onClick = onDeleteAccount)
    }
}

/** Confirms deleting the account; [onDelete] throws [ApiException] with a message to show if it fails. */
@Composable
fun DeleteAccountDialog(onDelete: suspend () -> Unit, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var working by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = { if (!working) onClose() },
        icon = { Icon(Icons.Trash, contentDescription = null) },
        title = { Text("Delete your account?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("This permanently deletes the account and every chat saved to it. It cannot be undone.")
                error?.let { FormMessage(it) }
            }
        },
        confirmButton = {
            // The destructive action, filled in the error colour so it cannot be mistaken.
            Button(
                {
                    working = true
                    error = null
                    scope.launch {
                        try {
                            onDelete()
                        } catch (failure: ApiException) {
                            error = failure.message
                            working = false
                        }
                    }
                },
                shapes = ButtonDefaults.shapes(),
                enabled = !working,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError),
            ) {
                Text(if (working) "Deleting…" else "Delete account")
            }
        },
        dismissButton = { TextButton(onClose, shapes = ButtonDefaults.shapes(), enabled = !working) { Text("Cancel") } },
        properties = DialogProperties(dismissOnBackPress = !working, dismissOnClickOutside = !working),
    )
}

/** What an account menu lists; choosing any item closes the menu first. In a [sheet], items are list items. */
private class MenuScope(val close: () -> Unit, val sheet: Boolean = false)

/**
 * The profile, which opens the legal pages followed by [items] and the version: in a modal bottom sheet on
 * phones, with the theme too, and in a dropdown menu on wide screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountMenu(
    label: String,
    avatar: @Composable () -> Unit,
    avatarColor: Color,
    avatarContent: Color,
    items: @Composable MenuScope.() -> Unit,
) {
    val compact = LocalCompact.current
    val openLegal = LocalOpenLegal.current
    var open by remember { mutableStateOf(false) }

    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(if (compact) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent)
                .clickable(onClickLabel = "Account", role = Role.Button) { open = !open }
                .semantics(mergeDescendants = true) { stateDescription = if (open) "Expanded" else "Collapsed" }
                .heightIn(min = 56.dp)
                .padding(start = 8.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(avatar, avatarColor, avatarContent, 40.dp)
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        if (open && compact) {
            val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            val scope = rememberCoroutineScope()
            val close = { scope.launch { sheet.hide() }.invokeOnCompletion { open = false } }
            ModalBottomSheet({ open = false }, sheetState = sheet, modifier = Modifier.semantics { paneTitle = "Account" }) {
                // The theme picker below can change the theme while the sheet is open.
                BarsFollowTheme()
                val menu = MenuScope({ close() }, sheet = true)
                ListItem(
                    headlineContent = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingContent = { Avatar(avatar, avatarColor, avatarContent, 40.dp) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                menu.items()
                menu.MenuDivider()
                ThemePicker(Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
                DynamicColorSwitch(Modifier.padding(horizontal = 8.dp))
                menu.MenuDivider()
                for (page in listOf(LegalPageName.Terms, LegalPageName.Privacy)) {
                    menu.MenuItem(if (page == LegalPageName.Terms) Icons.Document else Icons.Shield, page.title) { openLegal(page) }
                }
                Version(Modifier.padding(top = 8.dp, bottom = 16.dp))
            }
        } else {
            DropdownMenu(open, { open = false }, Modifier.semantics { paneTitle = "Account" }) {
                val menu = MenuScope({ open = false })
                for (page in listOf(LegalPageName.Terms, LegalPageName.Privacy)) {
                    menu.MenuItem(if (page == LegalPageName.Terms) Icons.Document else Icons.Shield, page.title) { openLegal(page) }
                }
                menu.items()
                if (DynamicColorAvailable) {
                    menu.MenuDivider()
                    DynamicColorMenuItem()
                }
                Version(Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
            }
        }
    }
}

/** The profile's picture: its initial or a person, in a six-sided cookie from Material's shape library. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Avatar(content: @Composable () -> Unit, color: Color, contentColor: Color, size: Dp) {
    Box(Modifier.size(size).clip(MaterialShapes.Cookie6Sided.toShape()).background(color), contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides contentColor) { content() }
    }
}

@Composable
private fun Version(modifier: Modifier) {
    Text(
        "v${BuildConfig.VERSION_NAME}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun MenuScope.MenuDivider() {
    HorizontalDivider(Modifier.padding(vertical = if (sheet) 8.dp else 4.dp))
}

/** One choice: a list item in the sheet, a menu item in the menu. */
@Composable
private fun MenuScope.MenuItem(icon: ImageVector, text: String, danger: Boolean = false, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val choose = {
        close()
        onClick()
    }
    if (sheet) {
        ListItem(
            headlineContent = { Text(text) },
            leadingContent = { Icon(icon, contentDescription = null) },
            colors = ListItemDefaults.colors(
                containerColor = Color.Transparent,
                headlineColor = if (danger) colors.error else colors.onSurface,
                leadingIconColor = if (danger) colors.error else colors.onSurfaceVariant,
            ),
            modifier = Modifier.clickable(role = Role.Button, onClick = choose).padding(horizontal = 8.dp),
        )
        return
    }
    DropdownMenuItem(
        text = { Text(text) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        colors = if (danger) MenuDefaults.itemColors(textColor = colors.error, leadingIconColor = colors.error) else MenuDefaults.itemColors(),
        onClick = choose,
    )
}
