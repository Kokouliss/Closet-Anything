package com.kokouliss.closetanything.feature.household

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.ThingList
import com.kokouliss.closetanything.core.domain.model.find
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons

/** A space, or a box in a space, that a thing can be moved to. */
internal data class Destination(val roomId: String, val spaceId: String, val boxId: String?, val path: List<String>)

/** A sheet that asks one question with a list of answers under it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PickerSheet(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceBright,
    ) {
        SectionTitle(title, Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
        content()
    }
}

/** Rows on a sheet take the sheet's own colour. */
@Composable
private fun sheetRowColors() = ListItemDefaults.colors(containerColor = Color.Transparent)

@Composable
internal fun MoveSheet(title: String, destinations: List<Destination>, onDismiss: () -> Unit, onMove: (Destination) -> Unit) {
    PickerSheet(title, onDismiss) {
        if (destinations.isEmpty()) {
            Hint(stringResource(R.string.feature_household_move_nowhere), Modifier.padding(horizontal = 24.dp, vertical = 16.dp))
        }
        LazyColumn {
            items(destinations, key = { "${it.spaceId}/${it.boxId}" }) { destination ->
                ListItem(
                    leadingContent = { AppIcon(if (destination.boxId != null) AppIcons.Box else AppIcons.Location, null) },
                    headlineContent = { Text(destination.path.asPath(), maxLines = 2, overflow = TextOverflow.Ellipsis) },
                    colors = sheetRowColors(),
                    modifier = Modifier.clickable(role = Role.Button) { onMove(destination) },
                )
            }
        }
    }
}

/** "Which list?": the lists there are, then a new one. */
@Composable
internal fun ListPickerSheet(lists: List<ThingList>, onDismiss: () -> Unit, onPick: (ThingList) -> Unit, onNew: () -> Unit) {
    PickerSheet(stringResource(R.string.feature_household_pick_list), onDismiss) {
        LazyColumn {
            items(lists, key = { it.id }) { list ->
                ListItem(
                    leadingContent = { AppIcon(AppIcons.Checklist, null) },
                    headlineContent = { Text(list.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                    colors = sheetRowColors(),
                    modifier = Modifier.clickable(role = Role.Button) { onPick(list) },
                )
            }
            item(key = "new") {
                ListItem(
                    leadingContent = { AppIcon(AppIcons.Add, null) },
                    headlineContent = { Text(stringResource(R.string.feature_household_new_list)) },
                    colors = sheetRowColors(),
                    modifier = Modifier.clickable(role = Role.Button, onClick = onNew),
                )
            }
        }
    }
}

/** "Add things": every thing with where it is, a tick on the ones already on the list, and a field to narrow them. */
@Composable
internal fun ThingPickerSheet(
    things: List<Thing>,
    places: Map<String, String>,
    picked: Set<String>,
    onDismiss: () -> Unit,
    onToggle: (thingId: String, onList: Boolean) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val hits = remember(things, query) { things.find(query).map { it.thing } }
    PickerSheet(stringResource(R.string.feature_household_add_things), onDismiss) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it.take(60) },
            placeholder = { Text(stringResource(R.string.feature_household_search_hint)) },
            leadingIcon = { AppIcon(AppIcons.Search, null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        )
        if (hits.isEmpty()) {
            Hint(stringResource(R.string.feature_household_nothing_matches), Modifier.padding(horizontal = 24.dp, vertical = 16.dp))
        }
        LazyColumn {
            items(hits, key = { it.id }) { thing ->
                val onList = thing.id in picked
                ListItem(
                    leadingContent = { Checkbox(checked = onList, onCheckedChange = null) },
                    headlineContent = { Text(thing.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                    supportingContent = places[thing.id]?.let { { Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis) } },
                    colors = sheetRowColors(),
                    modifier = Modifier.toggleable(value = onList, role = Role.Checkbox) { onToggle(thing.id, it) },
                )
            }
        }
    }
}
