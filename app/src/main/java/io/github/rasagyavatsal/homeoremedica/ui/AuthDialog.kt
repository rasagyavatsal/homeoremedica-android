package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import io.github.rasagyavatsal.homeoremedica.account.AuthClient
import io.github.rasagyavatsal.homeoremedica.account.AuthException
import io.github.rasagyavatsal.homeoremedica.account.authFormError
import kotlinx.coroutines.launch

// Signing in, creating an account and resetting a password: a full-screen dialog on phones.

/** Material's medium button height, for the page's main actions. */
private val MediumButton = ButtonDefaults.MediumContainerHeight

private enum class Mode(val title: String) {
    SignIn("Sign in"),
    SignUp("Create an account"),
    Reset("Reset your password"),
}

@Composable
fun AuthDialog(auth: AuthClient, onClose: () -> Unit) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    var mode by rememberSaveable { mutableStateOf(Mode.SignIn) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var sent by rememberSaveable { mutableStateOf(false) }
    var working by rememberSaveable { mutableStateOf(false) }

    fun attempt(action: suspend () -> Unit, after: () -> Unit = onClose) {
        if (working) return
        working = true
        error = null
        scope.launch {
            try {
                action()
                after()
            } catch (failure: AuthException) {
                error = failure.message
            } finally {
                working = false
            }
        }
    }

    fun submit() {
        val address = email.trim()
        val invalid = authFormError(address, password.takeUnless { mode == Mode.Reset }, signingUp = mode == Mode.SignUp)
        if (invalid != null) {
            error = invalid
            return
        }
        focus.clearFocus()
        when (mode) {
            Mode.Reset -> attempt({ auth.resetPassword(address) }) { sent = true }
            Mode.SignUp -> attempt({ auth.signUp(address, password) })
            Mode.SignIn -> attempt({ auth.signIn(address, password) })
        }
    }

    fun switchTo(next: Mode) {
        mode = next
        error = null
        sent = false
    }

    TaskPage(mode.title, onClose) {
        if (mode != Mode.Reset && auth.google) {
            OutlinedButton(
                { attempt({ auth.signInWithGoogle(context) }) },
                shapes = ButtonDefaults.shapesFor(MediumButton),
                modifier = Modifier.fillMaxWidth().heightIn(min = MediumButton),
                enabled = !working,
                contentPadding = ButtonDefaults.contentPaddingFor(MediumButton),
            ) {
                // Google's mark keeps its own colours.
                Icon(Icons.Google, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(ButtonDefaults.iconSizeFor(MediumButton)))
                Text(
                    "Continue with Google",
                    style = ButtonDefaults.textStyleFor(MediumButton),
                    modifier = Modifier.padding(start = ButtonDefaults.iconSpacingFor(MediumButton)),
                )
            }
            LabelledDivider("or with email")
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FormField(
                "Email",
                email,
                { email = it },
                ContentType.EmailAddress,
                keyboardType = KeyboardType.Email,
                imeAction = if (mode == Mode.Reset) ImeAction.Send else ImeAction.Next,
                onAction = { if (mode == Mode.Reset) submit() else focus.moveFocus(FocusDirection.Down) },
            )
            if (mode != Mode.Reset) {
                FormField(
                    "Password",
                    password,
                    { password = it },
                    if (mode == Mode.SignUp) ContentType.NewPassword else ContentType.Password,
                    keyboardType = KeyboardType.Password,
                    password = true,
                    imeAction = ImeAction.Done,
                    onAction = ::submit,
                )
            }
            error?.let { FormMessage(it) }
            if (sent) FormMessage("If an account uses ${email.trim()}, a reset link is on its way.", success = true)
            // The page's main action: a medium button whose round shape squares off as it is pressed.
            Button(
                ::submit,
                shapes = ButtonDefaults.shapesFor(MediumButton),
                modifier = Modifier.fillMaxWidth().heightIn(min = MediumButton),
                enabled = !working,
                contentPadding = ButtonDefaults.contentPaddingFor(MediumButton),
            ) {
                Text(if (mode == Mode.Reset) "Send reset link" else mode.title, style = ButtonDefaults.textStyleFor(MediumButton))
            }
        }

        AuthLinks(mode, ::switchTo)

        if (mode != Mode.Reset) LegalNote()
    }
}

/** The other ways through the dialog, as text buttons. */
@Composable
private fun AuthLinks(mode: Mode, switchTo: (Mode) -> Unit) {
    val prompt = @Composable { text: String ->
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (LocalCompact.current) {
        // One under another on phones, where a row would squeeze them.
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            when (mode) {
                Mode.SignIn -> {
                    TextButton({ switchTo(Mode.SignUp) }, shapes = ButtonDefaults.shapes()) { Text("Create an account") }
                    TextButton({ switchTo(Mode.Reset) }, shapes = ButtonDefaults.shapes()) { Text("Forgot password?") }
                }
                Mode.SignUp -> Row(verticalAlignment = Alignment.CenterVertically) {
                    prompt("Already have an account?")
                    TextButton({ switchTo(Mode.SignIn) }, shapes = ButtonDefaults.shapes()) { Text("Sign in") }
                }
                Mode.Reset -> TextButton({ switchTo(Mode.SignIn) }, shapes = ButtonDefaults.shapes()) { Text("Back to sign in") }
            }
        }
        return
    }
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        when (mode) {
            Mode.SignIn -> {
                TextButton({ switchTo(Mode.Reset) }, shapes = ButtonDefaults.shapes()) { Text("Forgot password?") }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    prompt("New here?")
                    TextButton({ switchTo(Mode.SignUp) }, shapes = ButtonDefaults.shapes()) { Text("Create an account") }
                }
            }
            Mode.SignUp -> Row(verticalAlignment = Alignment.CenterVertically) {
                prompt("Already have an account?")
                TextButton({ switchTo(Mode.SignIn) }, shapes = ButtonDefaults.shapes()) { Text("Sign in") }
            }
            Mode.Reset -> TextButton({ switchTo(Mode.SignIn) }, shapes = ButtonDefaults.shapes()) { Text("Back to sign in") }
        }
    }
}

/** What signing in agrees to. */
@Composable
private fun LegalNote() {
    val openLegal = LocalOpenLegal.current
    val link = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline))
    Text(
        buildAnnotatedString {
            append("By continuing, you agree to the ")
            for ((index, page) in listOf(LegalPageName.Terms, LegalPageName.Privacy).withIndex()) {
                if (index > 0) append(" and ")
                withLink(LinkAnnotation.Clickable(page.name, link) { openLegal(page) }) { append(page.title) }
            }
            append(".")
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
