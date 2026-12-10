package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.rasagyavatsal.homeoremedica.R

// Material Symbols (Outlined, weight 400, 24dp), kept as vector drawables in res/drawable.

object Icons {
    val ArrowUp: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_arrow_upward)
    val ArrowLeft: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_arrow_back)
    val ArrowRight: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_arrow_forward)
    val Plus: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_add)
    val Share: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_share)
    val NewChat: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_edit_square)
    val Menu: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_menu)
    val Copy: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_content_copy)
    val Check: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_check)
    val Flag: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_flag)
    val Chevron: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_chevron_right)
    val ExpandMore: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_expand_more)
    val MoreVert: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_more_vert)
    val Stop: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_stop_fill1)
    val Close: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_close)
    val Retry: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_refresh)
    val Alert: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_error)
    val Trash: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_delete)
    val Search: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_search)
    val Document: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_description)
    val Shield: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_policy)
    val Sun: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_light_mode)
    val Moon: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_dark_mode)
    val Monitor: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_brightness_auto)
    val Palette: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_palette)
    val User: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_person)
    val SignIn: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_login)
    val SignOut: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_logout)
    val Mail: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_mail)
    val ThumbUp: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_thumb_up)
    val ThumbUpChosen: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_thumb_up_fill1)
    val ThumbDown: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_thumb_down)
    val ThumbDownChosen: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_thumb_down_fill1)

    /** Google's mark in its own colours, which is never tinted. */
    val Google = ImageVector.Builder("Google", 24.dp, 24.dp, 24f, 24f).apply {
        for ((color, path) in listOf(
            0xFF4285F4 to "M22.6 12.2c0-.8-.1-1.5-.2-2.2H12v4.2h5.9a5 5 0 0 1-2.2 3.3v2.7h3.6c2-1.9 3.3-4.7 3.3-8Z",
            0xFF34A853 to "M12 23c3 0 5.5-1 7.3-2.7l-3.6-2.8c-1 .7-2.2 1.1-3.7 1.1-2.9 0-5.3-1.9-6.2-4.5H2.1v2.9A11 11 0 0 0 12 23Z",
            0xFFFBBC05 to "M5.8 14.1a6.6 6.6 0 0 1 0-4.2V7H2.1a11 11 0 0 0 0 10l3.7-2.9Z",
            0xFFEA4335 to "M12 5.4c1.6 0 3.1.6 4.2 1.7l3.2-3.2A11 11 0 0 0 2.1 7l3.7 2.9C6.7 7.3 9.1 5.4 12 5.4Z",
        )) addPath(pathData = addPathNodes(path), fill = SolidColor(Color(color)))
    }.build()
}

/** An icon in [color], or in its own colours when [color] is unspecified. */
@Composable
fun Icon(icon: ImageVector, color: Color, size: Dp, modifier: Modifier = Modifier, contentDescription: String? = null) {
    Image(
        painter = rememberVectorPainter(icon),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        colorFilter = if (color.isSpecified) ColorFilter.tint(color) else null,
    )
}
