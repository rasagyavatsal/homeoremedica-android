package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupMenuState
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * One button of an [ActionGroup]: the button itself, given the modifier and interaction source that let the group
 * widen it as it is pressed, and what stands in for it in the overflow menu.
 */
class GroupItem(
    val button: @Composable (modifier: Modifier, interactions: MutableInteractionSource) -> Unit,
    val menu: @Composable (ButtonGroupMenuState) -> Unit,
)

/**
 * Icon buttons in Material's standard button group: the pressed one widens and its neighbours give way, and those
 * that do not fit go to an overflow menu.
 */
@Composable
fun ActionGroup(items: List<GroupItem>, modifier: Modifier = Modifier) {
    ButtonGroup(
        overflowIndicator = { menu ->
            IconButton({ menu.show() }, shapes = IconButtonDefaults.shapes()) { Icon(Icons.MoreVert, contentDescription = "More actions") }
        },
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (item in items) {
            customItem(
                buttonGroupContent = {
                    val interactions = remember { MutableInteractionSource() }
                    item.button(Modifier.animateWidth(interactions), interactions)
                },
                menuContent = item.menu,
            )
        }
    }
}

/** What a button of an [ActionGroup] becomes in its overflow menu: an item that does the same, then closes it. */
@Composable
fun GroupMenuItem(label: String, menu: ButtonGroupMenuState, onClick: () -> Unit) {
    DropdownMenuItem(
        onClick = {
            menu.dismiss()
            onClick()
        },
        text = { Text(label) },
        shape = MenuDefaults.standaloneItemShape,
    )
}
