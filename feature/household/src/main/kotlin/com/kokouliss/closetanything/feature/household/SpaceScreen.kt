package com.kokouliss.closetanything.feature.household

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.kokouliss.closetanything.core.domain.model.Member
import com.kokouliss.closetanything.core.domain.model.Room
import com.kokouliss.closetanything.core.domain.model.Space
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.ui.R as CoreR
import com.kokouliss.closetanything.core.ui.component.AppButton
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.BackButton
import com.kokouliss.closetanything.core.ui.component.ConfirmDialog
import com.kokouliss.closetanything.core.ui.component.EmptyState
import com.kokouliss.closetanything.core.ui.component.LoadingCrossfade
import com.kokouliss.closetanything.core.ui.component.PieceMark
import com.kokouliss.closetanything.core.ui.component.PopIn
import com.kokouliss.closetanything.core.ui.component.TextInputDialog
import com.kokouliss.closetanything.core.ui.component.destructiveMenuItemColors
import com.kokouliss.closetanything.core.ui.component.pageWidth
import com.kokouliss.closetanything.core.ui.theme.ClosetAnythingTheme
import kotlinx.coroutines.launch

private enum class SpaceDialog { None, Rename, Delete }

@Composable
internal fun SpaceRoute(
    viewModel: SpaceViewModel,
    /** A scanned label opened this page. If nothing is there, the page below says so. */
    fromLabel: Boolean,
    onOpen: (NavKey) -> Unit,
    onBack: () -> Unit,
    onGone: (message: String) -> Unit,
    notice: Notice?,
    onNoticeShown: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val resources = LocalResources.current
    val host = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var seen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(uiState) {
        when (uiState) {
            is SpaceUiState.Ready -> seen = true
            SpaceUiState.Gone ->
                if (fromLabel && !seen) onGone(resources.getString(R.string.feature_household_label_unknown)) else onBack()
            SpaceUiState.Loading -> Unit
        }
    }
    NoticeSnackbar(notice, onNoticeShown, host, onUndo = viewModel::restore)
    SpaceScreen(
        uiState = uiState,
        snackbarHostState = host,
        onBack = onBack,
        onOpen = onOpen,
        onRenameSpace = viewModel::renameSpace,
        onDeleteSpace = { name ->
            scope.launch {
                viewModel.deleteSpace()
                onGone(resources.getString(R.string.feature_household_space_deleted, name))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SpaceScreen(
    uiState: SpaceUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onOpen: (NavKey) -> Unit,
    onRenameSpace: (String) -> Unit,
    onDeleteSpace: (name: String) -> Unit,
) {
    var dialog by rememberSaveable { mutableStateOf(SpaceDialog.None) }
    var showLabel by rememberSaveable { mutableStateOf(false) }
    val ready = uiState as? SpaceUiState.Ready
    val closeDialog = { dialog = SpaceDialog.None }
    val title = ready?.title.orEmpty()

    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (ready != null && ready.path.isNotEmpty()) Hint(ready.path.asPath(), maxLines = 1)
                    }
                },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    if (ready == null) return@TopAppBar
                    IconButton(onClick = { showLabel = true }) {
                        AppIcon(AppIcons.Label, stringResource(R.string.feature_household_label))
                    }
                    val box = ready.box
                    if (box != null) {
                        // A box is a thing: its name, photo, place and deletion are edited like any other.
                        IconButton(onClick = { onOpen(ThingKey(ready.householdId, thingId = box.id)) }) {
                            AppIcon(AppIcons.Edit, stringResource(CoreR.string.core_ui_edit))
                        }
                    } else {
                        SpaceMenu(onSelect = { dialog = it })
                    }
                },
            )
        },
        floatingActionButton = {
            PopIn(ready != null && ready.things.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { ready?.let { onOpen(ThingKey(it.householdId, spaceId = it.space.id, boxId = it.box?.id)) } },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    icon = { AppIcon(AppIcons.Add, null) },
                    text = { Text(stringResource(R.string.feature_household_add_thing)) },
                )
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).pageWidth()) {
            LoadingCrossfade(ready == null) {
                if (ready == null) return@LoadingCrossfade
                if (ready.things.isEmpty()) {
                    EmptyState(
                        title = stringResource(R.string.feature_household_things_empty_title),
                        body = stringResource(
                            if (ready.box != null) R.string.feature_household_box_empty_body else R.string.feature_household_things_empty_body,
                        ),
                    ) {
                        AppButton(onClick = { onOpen(ThingKey(ready.householdId, spaceId = ready.space.id, boxId = ready.box?.id)) }) {
                            Text(stringResource(R.string.feature_household_add_thing))
                        }
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp)) {
                        items(ready.things, key = { it.id }) { thing ->
                            if (thing.isBox) {
                                BoxCard(
                                    box = thing,
                                    count = ready.boxCounts[thing.id] ?: 0,
                                    onClick = { onOpen(SpaceKey(ready.householdId, ready.space.id, boxId = thing.id)) },
                                    modifier = Modifier.animateItem(),
                                )
                            } else {
                                ThingRow(
                                    thing = thing,
                                    onClick = { onOpen(ThingKey(ready.householdId, thingId = thing.id)) },
                                    modifier = Modifier.animateItem(),
                                    owner = ready.members.firstOrNull { it.id == thing.ownerId },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (ready != null && showLabel) {
        LabelSheet(name = ready.title, path = ready.path, link = ready.label.toLink(), onDismiss = { showLabel = false })
    }
    when (dialog) {
        SpaceDialog.None -> Unit
        SpaceDialog.Rename -> TextInputDialog(
            title = stringResource(R.string.feature_household_rename_space),
            label = stringResource(R.string.feature_household_space_name),
            confirmLabel = stringResource(CoreR.string.core_ui_save),
            initialValue = ready?.space?.name.orEmpty(),
            onConfirm = {
                onRenameSpace(it)
                closeDialog()
            },
            onDismiss = closeDialog,
        )
        // The space itself does not come back, so this one asks first. Its things wait in the trash.
        SpaceDialog.Delete -> ConfirmDialog(
            title = stringResource(R.string.feature_household_delete_space),
            text = stringResource(R.string.feature_household_delete_space_text),
            confirmLabel = stringResource(CoreR.string.core_ui_delete),
            onConfirm = {
                closeDialog()
                onDeleteSpace(ready?.space?.name.orEmpty())
            },
            onDismiss = closeDialog,
        )
    }
}

/**
 * A thing as one row: its photo or icon, its name with the quantity, then who has it, its note or
 * its tags. [owner] puts that member's piece at the end of the row.
 */
@Composable
internal fun ThingRow(
    thing: Thing,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    owner: Member? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val details = supporting
        ?: thing.lentTo?.let { stringResource(R.string.feature_household_with, it) }
        ?: thing.note?.takeIf { it.isNotBlank() }
        ?: thing.tags.takeIf { it.isNotEmpty() }?.joinToString(", ")
    ListItem(
        leadingContent = { Thumbnail(thing) },
        headlineContent = {
            Text(
                if (thing.quantity > 1) stringResource(R.string.feature_household_name_times, thing.name, thing.quantity) else thing.name,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = details?.takeIf { it.isNotEmpty() }?.let { { Text(it, maxLines = 2, overflow = TextOverflow.Ellipsis) } },
        trailingContent = trailing ?: owner?.let { { Box(Modifier.semantics { contentDescription = it.name }) { PieceMark(it.piece) } } },
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
    )
}

/** A box in a space, drawn as the card on its lid: its name and how much is inside. */
@Composable
private fun BoxCard(box: Thing, count: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        ListItem(
            leadingContent = { Thumbnail(box) },
            headlineContent = { Text(box.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            supportingContent = {
                Text(if (count == 0) stringResource(R.string.feature_household_box_empty) else pluralStringResource(R.plurals.feature_household_thing_count, count, count))
            },
            trailingContent = { AppIcon(AppIcons.ChevronRight, null) },
        )
    }
}

@Composable
private fun SpaceMenu(onSelect: (SpaceDialog) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val select = { target: SpaceDialog ->
        expanded = false
        onSelect(target)
    }
    Box {
        IconButton(onClick = { expanded = true }) {
            AppIcon(AppIcons.MoreVert, stringResource(CoreR.string.core_ui_more_options))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_household_rename_space)) },
                leadingIcon = { AppIcon(AppIcons.Edit, null) },
                onClick = { select(SpaceDialog.Rename) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_household_delete_space)) },
                leadingIcon = { AppIcon(AppIcons.Delete, null) },
                colors = destructiveMenuItemColors(),
                onClick = { select(SpaceDialog.Delete) },
            )
        }
    }
}

/** Sample data for the previews and the drawn screens, with Greek names when [greek]. */
internal fun sampleSpace(greek: Boolean = false): SpaceUiState.Ready {
    fun s(en: String, el: String) = if (greek) el else en
    val home = sampleHousehold(greek)
    val space = home.spaces.first { it.id == "s4" }
    return SpaceUiState.Ready(
        householdId = home.household.id,
        room = home.rooms.first { it.id == space.roomId },
        space = space,
        box = null,
        things = home.things.filter { it.spaceId == space.id && it.boxId == null } +
            Thing(
                "t8", s("Sleeping bags", "Υπνόσακοι"), "r2", "s4", null, false, s("The two green ones", "Οι δύο πράσινοι"), 2,
                home.things.first { it.id == "t7" }.tags, null, home.household.members.first { it.id == "u2" }.name, 0, ownerId = "u2",
            ),
        boxCounts = mapOf("b1" to 1),
        members = home.household.members,
    )
}

@PreviewLightDark
@Preview(locale = "el")
@Composable
private fun SpaceScreenPreview() {
    ClosetAnythingTheme {
        SpaceScreen(sampleSpace(inGreek()), SnackbarHostState(), onBack = {}, onOpen = {}, onRenameSpace = {}, onDeleteSpace = {})
    }
}
