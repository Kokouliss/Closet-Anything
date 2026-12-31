package com.kokouliss.closetanything.feature.household

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kokouliss.closetanything.core.domain.model.ImageData
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.ThingDraft
import com.kokouliss.closetanything.core.domain.model.ThingList
import com.kokouliss.closetanything.core.ui.R as CoreR
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.BackButton
import com.kokouliss.closetanything.core.ui.component.LoadingCrossfade
import com.kokouliss.closetanything.core.ui.component.TextInputDialog
import com.kokouliss.closetanything.core.ui.component.destructiveMenuItemColors
import com.kokouliss.closetanything.core.ui.component.pageWidth
import com.kokouliss.closetanything.core.ui.theme.ClosetAnythingTheme
import kotlinx.coroutines.launch

private enum class ThingDialog { None, Move, Lend, PickList, NewList }

/** What the thing page can ask for. */
internal class ThingActions(
    /** `another`: the page stays open, empty, for the next thing of the same place. */
    val save: (draft: ThingDraft, isBox: Boolean, photoUri: String?, another: Boolean) -> Unit = { _, _, _, _ -> },
    val setPhoto: (photoUri: String) -> Unit = {},
    val removePhoto: () -> Unit = {},
    val move: (Destination) -> Unit = {},
    /** Who has it now, or null when it is back. */
    val lend: (String?) -> Unit = {},
    val addToList: (ThingList) -> Unit = {},
    val createList: (name: String) -> Unit = {},
    val delete: (Thing) -> Unit = {},
)

@Composable
internal fun ThingRoute(viewModel: ThingViewModel, onBack: () -> Unit, onGone: (Notice) -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val photo by viewModel.photo.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    val host = remember { SnackbarHostState() }
    // Counts the things added in a row: each one gets an empty form of its own.
    var round by rememberSaveable { mutableIntStateOf(0) }
    if (uiState is ThingUiState.Gone) {
        LaunchedEffect(Unit) { onBack() }
    }
    val added = { count: Int, list: String ->
        scope.launch { host.showSnackbar(resources.getQuantityString(R.plurals.feature_household_added_to_list, count, count, list)) }
    }
    ThingScreen(
        uiState = uiState,
        photo = photo,
        round = round,
        snackbarHostState = host,
        onBack = onBack,
        actions = ThingActions(
            save = { draft, isBox, photoUri, another ->
                scope.launch {
                    viewModel.save(draft, isBox, photoUri)
                    if (another) {
                        round++
                        host.showSnackbar(resources.getString(R.string.feature_household_saved, draft.name))
                    } else {
                        onBack()
                    }
                }
            },
            setPhoto = viewModel::setPhoto,
            removePhoto = viewModel::removePhoto,
            move = viewModel::move,
            lend = viewModel::lend,
            addToList = { list ->
                if (viewModel.addToList(list)) added(1, list.name) else scope.launch { host.showSnackbar(resources.getString(R.string.feature_household_list_full, list.name)) }
            },
            createList = { name ->
                viewModel.createList(name)
                added(1, name)
            },
            delete = { thing ->
                scope.launch {
                    viewModel.trash(thing)
                    // No "Are you sure?": the page below says where it went and offers Undo.
                    onGone(Notice(resources.getString(R.string.feature_household_thing_trashed, thing.name), thing.id))
                }
            },
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ThingScreen(
    uiState: ThingUiState,
    /** The stored full-size photo of an existing thing, once loaded. */
    photo: ImageData?,
    /** Which new thing in a row this is. A new number empties the form. */
    round: Int,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    actions: ThingActions,
) {
    val ready = uiState as? ThingUiState.Ready
    val thing = ready?.thing
    val title = when {
        ready == null -> ""
        thing == null -> stringResource(R.string.feature_household_new_thing_title)
        else -> stringResource(R.string.feature_household_edit_thing)
    }
    var dialog by rememberSaveable { mutableStateOf(ThingDialog.None) }
    val closeDialog = { dialog = ThingDialog.None }

    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (ready != null) Hint(ready.path.asPath(), maxLines = 1)
                    }
                },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    if (thing != null) {
                        ThingMenu(
                            // A box is not something to pack or fetch: its things are.
                            canList = !thing.isBox,
                            onSelect = { dialog = it },
                            onDelete = { actions.delete(thing) },
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).pageWidth()) {
            LoadingCrossfade(ready == null) {
                if (ready == null) return@LoadingCrossfade
                key(round) { ThingForm(ready, photo, actions, onLend = { dialog = ThingDialog.Lend }) }
            }
        }
    }

    if (ready == null) return
    when (dialog) {
        ThingDialog.None -> Unit
        ThingDialog.Move -> MoveSheet(
            title = stringResource(R.string.feature_household_move_to),
            destinations = ready.destinations,
            onDismiss = closeDialog,
            onMove = {
                closeDialog()
                actions.move(it)
            },
        )
        ThingDialog.Lend -> TextInputDialog(
            title = stringResource(R.string.feature_household_lend_title),
            label = stringResource(R.string.feature_household_lend_label),
            supportingText = stringResource(R.string.feature_household_lend_hint),
            confirmLabel = stringResource(R.string.feature_household_lend),
            onConfirm = {
                actions.lend(it)
                closeDialog()
            },
            onDismiss = closeDialog,
        )
        ThingDialog.PickList -> ListPickerSheet(
            lists = ready.lists,
            onDismiss = closeDialog,
            onPick = {
                closeDialog()
                actions.addToList(it)
            },
            onNew = { dialog = ThingDialog.NewList },
        )
        ThingDialog.NewList -> TextInputDialog(
            title = stringResource(R.string.feature_household_new_list),
            label = stringResource(R.string.feature_household_list_name),
            supportingText = stringResource(R.string.feature_household_list_name_hint),
            confirmLabel = stringResource(R.string.feature_household_create),
            onConfirm = {
                actions.createList(it)
                closeDialog()
            },
            onDismiss = closeDialog,
        )
    }
}

@Composable
private fun ThingMenu(canList: Boolean, onSelect: (ThingDialog) -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val close = { action: () -> Unit ->
        expanded = false
        action()
    }
    Box {
        IconButton(onClick = { expanded = true }) {
            AppIcon(AppIcons.MoreVert, stringResource(CoreR.string.core_ui_more_options))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_household_move)) },
                leadingIcon = { AppIcon(AppIcons.Location, null) },
                onClick = { close { onSelect(ThingDialog.Move) } },
            )
            if (canList) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_household_add_to_list)) },
                    leadingIcon = { AppIcon(AppIcons.Checklist, null) },
                    onClick = { close { onSelect(ThingDialog.PickList) } },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(CoreR.string.core_ui_delete)) },
                leadingIcon = { AppIcon(AppIcons.Delete, null) },
                colors = destructiveMenuItemColors(),
                onClick = { close(onDelete) },
            )
        }
    }
}

/** Sample data for the previews and the drawn screens, with Greek names when [greek]. */
internal fun sampleThing(greek: Boolean = false): ThingUiState.Ready {
    val home = sampleHousehold(greek)
    return ThingUiState.Ready(
        thing = home.things.first { it.id == "t6" },
        roomId = "r2",
        spaceId = "s5",
        boxId = null,
        path = listOf(home.rooms.first { it.id == "r2" }.name, home.spaces.first { it.id == "s5" }.name),
        destinations = emptyList(),
        canBeBox = false,
        members = home.household.members,
        lists = home.lists,
        things = home.things,
        knownTags = home.things.flatMap { it.tags }.distinct(),
    )
}

@PreviewLightDark
@Preview(locale = "el")
@Composable
private fun ThingScreenPreview() {
    ClosetAnythingTheme {
        ThingScreen(sampleThing(inGreek()), photo = null, round = 0, snackbarHostState = SnackbarHostState(), onBack = {}, actions = ThingActions())
    }
}
