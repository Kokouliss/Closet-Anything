package com.kokouliss.closetanything.feature.household

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kokouliss.closetanything.core.domain.model.ThingList
import com.kokouliss.closetanything.core.domain.model.progress
import com.kokouliss.closetanything.core.ui.component.AppButton
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.EmptyState
import com.kokouliss.closetanything.core.ui.component.destructiveMenuItemColors
import com.kokouliss.closetanything.core.ui.theme.tabularFigures

/** The household's lists, each with how far it is: "3 of 12". */
@Composable
internal fun ListsTab(
    state: HouseholdUiState.Ready,
    onOpenList: (listId: String) -> Unit,
    onNewList: () -> Unit,
    onRename: (listId: String) -> Unit,
    onDelete: (ThingList) -> Unit,
) {
    if (state.lists.isEmpty()) {
        EmptyState(
            title = stringResource(R.string.feature_household_lists_empty_title),
            body = stringResource(R.string.feature_household_lists_empty_body),
        ) {
            AppButton(onClick = onNewList) { Text(stringResource(R.string.feature_household_new_list)) }
        }
        return
    }
    LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp)) {
        items(state.lists, key = { it.id }) { list ->
            val (ticked, all) = remember(list, state.things) { list.progress(state.things) }
            val done = all > 0 && ticked == all
            ListItem(
                leadingContent = {
                    AppIcon(
                        if (done) AppIcons.CheckCircle else AppIcons.Checklist,
                        null,
                        tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                headlineContent = { Text(list.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                supportingContent = {
                    Text(stringResource(R.string.feature_household_list_progress, ticked, all), style = MaterialTheme.typography.bodyMedium.tabularFigures())
                },
                trailingContent = { ListMenu(list, onRename = { onRename(list.id) }, onDelete = { onDelete(list) }) },
                modifier = Modifier.animateItem().clickable(role = Role.Button) { onOpenList(list.id) },
            )
        }
    }
}

@Composable
private fun ListMenu(list: ThingList, onRename: () -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            AppIcon(AppIcons.MoreVert, stringResource(R.string.feature_household_options_for, list.name))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_household_rename_list)) },
                leadingIcon = { AppIcon(AppIcons.Edit, null) },
                onClick = {
                    expanded = false
                    onRename()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_household_delete_list)) },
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
