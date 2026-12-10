package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.rasagyavatsal.homeoremedica.ui.theme.Ease
import io.github.rasagyavatsal.homeoremedica.ui.theme.Fonts

/** Keys that have already played their entrance, so items scrolled back into view do not replay it. */
class Entrances {
    private val seen = mutableSetOf<Any>()
    fun first(key: Any): Boolean = seen.add(key)
}

val LocalEntrances = compositionLocalOf { Entrances() }

/** An entrance: fade in while moving up 6dp, after [delayMillis] and once the launch screen lifts. */
@Composable
fun Modifier.rise(key: Any, durationMillis: Int = 320, delayMillis: Int = 0): Modifier {
    val entrances = LocalEntrances.current
    val launching = LocalLaunching.current
    val progress = remember(key) { Animatable(if (entrances.first(key)) 0f else 1f) }
    LaunchedEffect(key, launching) { if (!launching) progress.animateTo(1f, tween(durationMillis, delayMillis, easing = Ease)) }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1 - progress.value) * 6.dp.toPx()
    }
}

// How long the pen takes to write the name and the greeting, and its curve.
const val PEN_MILLIS = 1300
val PenEasing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)

/** Draws only the first [pen] of this, from the left, as if written out with a pen. */
fun Modifier.penStroke(pen: () -> Float): Modifier = drawWithContent {
    clipRect(right = size.width * pen(), top = -size.height, bottom = size.height * 2) { this@drawWithContent.drawContent() }
}

/**
 * The name: an italic Homeo in the primary colour and an upright Remedica. [pen] is how much of it is written
 * out, left to right.
 */
@Composable
fun Brand(modifier: Modifier = Modifier, fontSize: TextUnit = 23.sp, pen: () -> Float = { 1f }) {
    val colors = MaterialTheme.colorScheme
    BasicText(
        buildAnnotatedString {
            withStyle(SpanStyle(color = colors.primary, fontStyle = FontStyle.Italic)) { append("Homeo") }
            append("Remedica")
        },
        style = TextStyle(color = colors.onSurface, fontFamily = Fonts.brand, fontSize = fontSize),
        modifier = modifier
            .semantics { heading() }
            .penStroke(pen),
    )
}
