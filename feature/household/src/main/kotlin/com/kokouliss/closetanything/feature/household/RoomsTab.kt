package com.kokouliss.closetanything.feature.household

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kokouliss.closetanything.core.domain.model.Room
import com.kokouliss.closetanything.core.domain.model.Space
import com.kokouliss.closetanything.core.domain.model.lentLong
import com.kokouliss.closetanything.core.ui.component.AppButton
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.EmptyState
import com.kokouliss.closetanything.core.ui.component.PieceMark
import com.kokouliss.closetanything.core.ui.component.destructiveMenuItemColors

/** The house as chests of drawers: each room is a chest, and each space in it a drawer front with its knob. */
@Composable
internal fun RoomsTab(
    state: HouseholdUiState.Ready,
    nowMillis: Long,
    onOpenSpace: (spaceId: String) -> Unit,
    onAddSpace: (roomId: String) -> Unit,
    onRenameRoom: (roomId: String) -> Unit,
    onDeleteRoom: (Room) -> Unit,
    onNewRoom: () -> Unit,
    onShowLent: () -> Unit,
) {
    if (state.rooms.isEmpty()) {
        EmptyState(
            title = stringResource(R.string.feature_household_rooms_empty_title),
            body = stringResource(R.string.feature_household_rooms_empty_body),
        ) {
            AppButton(onClick = onNewRoom) { Text(stringResource(R.string.feature_household_new_room)) }
        }
        return
    }
    val counts = remember(state.things) { state.things.groupingBy { it.spaceId }.eachCount() }
    val away = remember(state.things, nowMillis) { state.things.lentLong(nowMillis) }
    LazyColumn(
        // Bottom room so the last chest is not hidden behind the floating button.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        if (away.isNotEmpty()) {
            item(key = "away") {
                Surface(
                    onClick = onShowLent,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.animateItem().fillMaxWidth(),
                ) {
                    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(AppIcons.SwapHoriz, null)
                        Text(
                            stringResource(R.string.feature_household_lent_long, away.joinToString(", ") { it.name }),
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        var knob = 0
        state.rooms.forEach { room ->
            val spaces = state.spaces.filter { it.roomId == room.id }
            val firstKnob = knob
            knob += spaces.size
            item(key = room.id) {
                Chest(
                    room = room,
                    spaces = spaces,
                    counts = counts,
                    firstKnob = firstKnob,
                    onOpenSpace = onOpenSpace,
                    onAddSpace = { onAddSpace(room.id) },
                    onRename = { onRenameRoom(room.id) },
                    onDelete = { onDeleteRoom(room) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

/** One room: its name, a drawer front per space, the place for a new one, and the two feet it stands on. */
@Composable
private fun Chest(
    room: Room,
    spaces: List<Space>,
    counts: Map<String, Int>,
    /** Which of the six pieces the first drawer's knob is. They take turns through the house. */
    firstKnob: Int,
    onOpenSpace: (spaceId: String) -> Unit,
    onAddSpace: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                room.name,
                Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            RoomMenu(room, onRename, onDelete)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            spaces.forEachIndexed { index, space ->
                DrawerFront(onClick = { onOpenSpace(space.id) }) {
                    PieceMark(firstKnob + index)
                    Text(space.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    val count = counts[space.id] ?: 0
                    if (count > 0) {
                        Text(
                            pluralStringResource(R.plurals.feature_household_thing_count, count, count),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AppIcon(AppIcons.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            DrawerFront(onClick = onAddSpace, filled = false, label = stringResource(R.string.feature_household_new_space_in, room.name)) {
                AppIcon(AppIcons.Add, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                Text(
                    stringResource(R.string.feature_household_new_space),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            repeat(2) { Box(Modifier.size(width = 14.dp, height = 8.dp).background(MaterialTheme.colorScheme.outlineVariant, FootShape)) }
        }
    }
}

private val FootShape = RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp)

/** A row drawn as the front of a drawer. [filled] off: the outline of a drawer that is not there yet. */
@Composable
private fun DrawerFront(onClick: () -> Unit, filled: Boolean = true, label: String? = null, content: @Composable () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (filled) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.background,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        // A button that repeats in every room says which room it acts on.
        modifier = Modifier.fillMaxWidth().semantics { if (label != null) contentDescription = label },
    ) {
        Row(
            Modifier.heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { content() }
    }
}

@Composable
private fun RoomMenu(room: Room, onRename: () -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            AppIcon(AppIcons.MoreVert, stringResource(R.string.feature_household_room_options, room.name))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_household_rename_room)) },
                leadingIcon = { AppIcon(AppIcons.Edit, null) },
                onClick = {
                    expanded = false
                    onRename()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_household_delete_room)) },
                leadingIcon = { AppIcon(AppIcons.Delete, null) },
                colors = destructiveMenuItemColors(),
                onClick = {
                    expanded = false
                    onDelete()
                },
            )
        }
    }
}
