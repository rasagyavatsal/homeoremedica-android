package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import io.github.rasagyavatsal.homeoremedica.chat.ChatSummary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

// The saved chats, the content of the navigation drawer.

/** A permanent drawer's width on wide screens. */
val SidebarWidth = 300.dp

/** Wide screens' list offers a search once it has this many chats; phones' offers it from the first. */
private const val SEARCH_FROM = 6

/**
 * Saved chats, the navigation drawer's content: the name, a new chat, a search, the chats by age as drawer
 * items, and [footer]. Phones keep the new chat button at the bottom, by the thumb.
 */
@Composable
fun Sidebar(
    /** Saved chats, newest first; null while they load. */
    chats: List<ChatSummary>?,
    activeId: String,
    onNew: () -> Unit,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null,
) {
    val compact = LocalCompact.current
    var query by rememberSaveable { mutableStateOf("") }
    val search = query.trim()
    val filtered = chats.orEmpty().filter { it.title.contains(search, ignoreCase = true) }

    Column(modifier.semantics { contentDescription = "Chats" }) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 28.dp, end = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Brand()
            // Phones choose the theme in the account sheet.
            if (!compact) ThemeToggle()
        }

        Column(
            Modifier.padding(horizontal = 12.dp).padding(top = 4.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!compact) NewChatButton(onNew)
            if (compact && !chats.isNullOrEmpty() || chats != null && chats.size >= SEARCH_FROM) SearchField(query) { query = it }
        }

        val empty = when {
            chats == null -> "Loading chats…"
            chats.isEmpty() -> "Your chats will appear here."
            filtered.isEmpty() -> "No chats match “$search”."
            else -> null
        }
        if (empty != null) {
            Text(
                empty,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 28.dp, vertical = 16.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        } else {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp)) {
                groupByAge(filtered).forEachIndexed { index, group ->
                    item(key = group.label) {
                        if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                        Text(
                            group.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
                                .semantics { heading() },
                        )
                    }
                    items(group.chats, key = { it.id }) { chat ->
                        ChatItem(chat, chat.id == activeId, onOpen = { onOpen(chat.id) }, onDelete = { onDelete(chat.id) })
                    }
                }
            }
        }

        if (compact) {
            Row(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (footer != null) Box(Modifier.weight(1f)) { footer() }
                NewChatButton(onNew, if (footer == null) Modifier.fillMaxWidth() else Modifier)
            }
        } else if (footer != null) {
            HorizontalDivider()
            Box(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp)) { footer() }
        }
    }
}

/**
 * Starts a new chat: an extended floating action button, flat within the drawer. It fills the content slot itself:
 * the text-and-icon overload clears its label's semantics, which leaves the button without a name.
 */
@Composable
private fun NewChatButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
    ) {
        Icon(Icons.NewChat, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Text("New chat")
    }
}

/** Filters the chats by title: the input field of a Material search bar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    SearchBarDefaults.InputField(
        query = query,
        onQueryChange = onChange,
        onSearch = {},
        expanded = false,
        onExpandedChange = {},
        placeholder = { Text("Search chats") },
        leadingIcon = { Icon(Icons.Search, contentDescription = null) },
        trailingIcon = if (query.isNotEmpty()) ({ IconButton({ onChange("") }) { Icon(Icons.Close, contentDescription = "Clear search") } }) else null,
        colors = SearchBarDefaults.inputFieldColors(),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics { contentDescription = "Search chats" }
            // The search bar's filled, fully rounded container.
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, SearchBarDefaults.inputFieldShape),
    )
}

/**
 * A chat as a drawer item: tapping opens it, and its menu offers to delete it, which the snackbar that follows
 * can undo. Phones show when it was last used.
 */
@Composable
private fun ChatItem(chat: ChatSummary, active: Boolean, onOpen: () -> Unit, onDelete: () -> Unit) {
    var menu by rememberSaveable { mutableStateOf(false) }
    NavigationDrawerItem(
        label = { Text(chat.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        selected = active,
        onClick = onOpen,
        badge = {
            // The drawer item pads its badge by 24dp; the button's own 12dp inset would leave the icon 36dp in.
            Row(Modifier.offset(x = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                if (LocalCompact.current) Text(chatTime(chat.updatedAt), style = MaterialTheme.typography.labelMedium)
                Box {
                    IconButton({ menu = true }) { Icon(Icons.MoreVert, contentDescription = "Actions for “${chat.title}”") }
                    DropdownMenu(menu, { menu = false }) {
                        DropdownMenuItem(
                            text = { Text("Delete chat") },
                            leadingIcon = { Icon(Icons.Trash, contentDescription = null) },
                            colors = MenuDefaults.itemColors(textColor = MaterialTheme.colorScheme.error, leadingIconColor = MaterialTheme.colorScheme.error),
                            onClick = {
                                menu = false
                                onDelete()
                            },
                        )
                    }
                }
            }
        },
        modifier = Modifier.semantics { onClick(label = "Open chat", action = null) },
    )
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
