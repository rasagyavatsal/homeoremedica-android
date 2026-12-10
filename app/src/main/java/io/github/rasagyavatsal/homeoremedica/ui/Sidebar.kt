package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalWideNavigationRail
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailState
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.rasagyavatsal.homeoremedica.chat.ChatSummary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

// The saved chats, in Material 3 Expressive's expanded navigation rail, which takes the navigation drawer's place.

/** Wide screens' list offers a search once it has this many chats; phones' offers it from the first. */
private const val SEARCH_FROM = 6

/**
 * Saved chats in an expanded navigation rail: its header holds the name, a new chat as an extended floating action
 * button and a search, then come the chats by age as rail items, and [footer] at its foot. On phones it is the
 * modal rail, which [state] opens over the chat; on wide screens it stays expanded beside it.
 */
@Composable
fun ChatRail(
    /** Saved chats, newest first; null while they load. */
    chats: List<ChatSummary>?,
    activeId: String,
    onNew: () -> Unit,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    state: WideNavigationRailState,
    footer: (@Composable () -> Unit)? = null,
) {
    val compact = LocalCompact.current
    val search = rememberTextFieldState()
    val query = search.text.toString()
    val header = @Composable {
        Column(Modifier.width(RailWidth), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 24.dp, end = 8.dp, top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Brand()
                // Phones choose the theme in the account sheet.
                if (!compact) ThemeToggle()
            }
            NewChatButton(onNew, Modifier.padding(horizontal = 20.dp))
            if (compact && !chats.isNullOrEmpty() || chats != null && chats.size >= SEARCH_FROM) {
                SearchField(search, Modifier.padding(horizontal = 12.dp))
            }
        }
    }
    // The modal rail's window gets no navigation bar inset of its own, so its foot takes the app window's.
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // The header goes in with the chats rather than in the rail's header slot, whose gap below it the rail
    // leaves out of its items' height, which would push the foot off the screen.
    val content = @Composable {
        Column(Modifier.width(RailWidth).fillMaxHeight()) {
            header()
            RailChats(chats, query.trim(), activeId, onOpen, onDelete, footer, bottom, Modifier.weight(1f))
        }
    }
    if (compact) {
        ModalWideNavigationRail(
            state = state,
            hideOnCollapse = true,
            // The name's row is the rail's top space; the foot pads itself for the navigation bar.
            windowInsets = RailInsets,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.semantics { contentDescription = "Chats" },
            content = {
                // A window of its own over the chat, whose bars follow the theme.
                BarsFollowTheme()
                content()
            },
        )
    } else {
        WideNavigationRail(
            state = state,
            colors = WideNavigationRailDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            windowInsets = RailInsets,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.fillMaxHeight().semantics { contentDescription = "Chats" },
            content = content,
        )
    }
}

/** The rail's width when expanded, inside Material's range of 220 to 360dp. */
private val RailWidth = 300.dp

/** The rail's insets, all but the bottom, which [RailChats] keeps clear of the navigation bar itself. */
private val RailInsets: WindowInsets
    @Composable get() = WideNavigationRailDefaults.windowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Start)

/** A rail that starts expanded, for wide screens. */
@Composable
fun rememberExpandedRail(): WideNavigationRailState = rememberWideNavigationRailState(WideNavigationRailValue.Expanded)

/** The chats by age under their labels, or a line saying there are none, then [footer]. */
@Composable
private fun RailChats(
    chats: List<ChatSummary>?,
    search: String,
    activeId: String,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    footer: (@Composable () -> Unit)?,
    /** Room at the foot for the navigation bar. */
    bottom: Dp,
    modifier: Modifier,
) {
    val filtered = chats.orEmpty().filter { it.title.contains(search, ignoreCase = true) }
    val empty = when {
        chats == null -> "Loading chats…"
        chats.isEmpty() -> "Your chats will appear here."
        filtered.isEmpty() -> "No chats match “$search”."
        else -> null
    }
    Column(modifier.fillMaxWidth()) {
        if (empty != null) {
            Text(
                empty,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        } else {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(start = 8.dp, end = 4.dp, bottom = 16.dp)) {
                for (group in groupByAge(filtered)) {
                    item(key = group.label) {
                        Text(
                            group.label,
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
                                .semantics { heading() },
                        )
                    }
                    items(group.chats, key = { it.id }) { chat ->
                        ChatItem(chat, chat.id == activeId, onOpen = { onOpen(chat.id) }, onDelete = { onDelete(chat.id) })
                    }
                }
            }
        }
        if (footer != null) Box(Modifier.fillMaxWidth().padding(bottom = bottom).padding(12.dp)) { footer() }
    }
}

/**
 * Starts a new chat: the rail's small extended floating action button, flat within it. It fills the content slot
 * itself: the text-and-icon overload clears its label's semantics, which leaves the button without a name.
 */
@Composable
private fun NewChatButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    SmallExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
    ) {
        Icon(Icons.NewChat, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Text("New chat")
    }
}

/** Filters the chats by title: Material's search bar, which stays collapsed to its input field. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchField(search: TextFieldState, modifier: Modifier) {
    val bar = rememberSearchBarState()
    SearchBar(
        state = bar,
        modifier = modifier.fillMaxWidth(),
        inputField = {
            SearchBarDefaults.InputField(
                textFieldState = search,
                searchBarState = bar,
                onSearch = {},
                placeholder = { Text("Search chats") },
                leadingIcon = { Icon(Icons.Search, contentDescription = null) },
                trailingIcon = if (search.text.isNotEmpty()) {
                    { IconButton({ search.clearText() }, shapes = IconButtonDefaults.shapes()) { Icon(Icons.Close, contentDescription = "Clear search") } }
                } else {
                    null
                },
                modifier = Modifier.semantics { contentDescription = "Search chats" },
            )
        },
    )
}

/**
 * A chat as an expanded rail item, its icon filled while it is open: tapping opens it, and the menu beside it
 * offers to delete it, which the snackbar that follows can undo.
 */
@Composable
private fun ChatItem(chat: ChatSummary, active: Boolean, onOpen: () -> Unit, onDelete: () -> Unit) {
    var menu by rememberSaveable { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) {
            WideNavigationRailItem(
                selected = active,
                onClick = onOpen,
                icon = { Icon(if (active) Icons.ChatChosen else Icons.Chat, contentDescription = null) },
                label = { Text(chat.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                railExpanded = true,
                modifier = Modifier.semantics { onClick(label = "Open chat", action = null) },
            )
        }
        Box {
            IconButton({ menu = true }, shapes = IconButtonDefaults.shapes()) {
                Icon(Icons.MoreVert, contentDescription = "Actions for “${chat.title}”")
            }
            DropdownMenuPopup(menu, { menu = false }) {
                DropdownMenuGroup(MenuDefaults.groupShape(0, 1)) {
                    DropdownMenuItem(
                        onClick = {
                            menu = false
                            onDelete()
                        },
                        text = { Text("Delete chat") },
                        shape = MenuDefaults.standaloneItemShape,
                        leadingIcon = { Icon(Icons.Trash, contentDescription = null) },
                        colors = MenuDefaults.itemColors(textColor = MaterialTheme.colorScheme.error, leadingIconColor = MaterialTheme.colorScheme.error),
                    )
                }
            }
        }
    }
}

/** When a chat was last used, as short as its age allows: the time today, the weekday this week, else the date. */
fun chatTime(
    updatedAt: Long,
    today: LocalDate = LocalDate.now(),
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): String {
    val at = Instant.ofEpochMilli(updatedAt).atZone(zone)
    val pattern = when {
        at.toLocalDate() == today -> DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        at.toLocalDate() > today.minusDays(7) -> DateTimeFormatter.ofPattern("EEE")
        at.year == today.year -> DateTimeFormatter.ofPattern("d MMM")
        else -> DateTimeFormatter.ofPattern("d MMM yyyy")
    }
    return pattern.withLocale(locale).format(at)
}

/** A run of chats of about the same age, under its label. */
data class ChatGroup(val label: String, val chats: List<ChatSummary>)

/** Split chats, newest first, into Today, Yesterday, Previous 7 days and Older. */
fun groupByAge(chats: List<ChatSummary>, today: LocalDate = LocalDate.now(), zone: ZoneId = ZoneId.systemDefault()): List<ChatGroup> {
    fun start(daysAgo: Long) = today.minusDays(daysAgo).atStartOfDay(zone).toInstant().toEpochMilli()
    val bounds = listOf("Today" to start(0), "Yesterday" to start(1), "Previous 7 days" to start(7))
    val groups = mutableListOf<ChatGroup>()
    for (chat in chats) {
        val label = bounds.firstOrNull { (_, from) -> chat.updatedAt >= from }?.first ?: "Older"
        val last = groups.lastOrNull()
        if (last?.label == label) groups[groups.lastIndex] = last.copy(chats = last.chats + chat)
        else groups += ChatGroup(label, listOf(chat))
    }
    return groups
}
