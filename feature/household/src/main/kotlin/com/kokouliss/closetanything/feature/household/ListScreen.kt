package com.kokouliss.closetanything.feature.household

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kokouliss.closetanything.core.domain.model.Stop
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.ThingList
import com.kokouliss.closetanything.core.domain.model.asText
import com.kokouliss.closetanything.core.ui.R as CoreR
import com.kokouliss.closetanything.core.ui.component.AppButton
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.AppLoader
import com.kokouliss.closetanything.core.ui.component.BackButton
import com.kokouliss.closetanything.core.ui.component.EmptyState
import com.kokouliss.closetanything.core.ui.component.LoadingCrossfade
import com.kokouliss.closetanything.core.ui.component.PopIn
import com.kokouliss.closetanything.core.ui.component.TextInputDialog
import com.kokouliss.closetanything.core.ui.component.pageWidth
import com.kokouliss.closetanything.core.ui.component.shareText
import com.kokouliss.closetanything.core.ui.theme.ClosetAnythingTheme
import com.kokouliss.closetanything.core.ui.theme.tabularFigures

@Composable
internal fun ListRoute(viewModel: ListViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    if (uiState is ListUiState.Gone) {
        LaunchedEffect(Unit) { onBack() }
    }
    ListScreen(
        uiState = uiState,
        onBack = onBack,
        onCheck = viewModel::setChecked,
        onSetOnList = viewModel::setOnList,
        onUncheckAll = viewModel::uncheckAll,
        onRename = viewModel::rename,
        onShare = { ready -> shareText(context, ready.list.asText(ready.stops, " › "), ready.list.name) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ListScreen(
    uiState: ListUiState,
    onBack: () -> Unit,
    onCheck: (thingId: String, checked: Boolean) -> Unit,
    onSetOnList: (thingId: String, onList: Boolean) -> Unit,
    onUncheckAll: () -> Unit,
    onRename: (String) -> Unit,
    onShare: (ListUiState.Ready) -> Unit,
    /** The last tick happened on this page just now: the one moment the app cheers. */
    earnedAtStart: Boolean = false,
) {
    val ready = uiState as? ListUiState.Ready
    val title = ready?.list?.name.orEmpty()
    var renaming by rememberSaveable { mutableStateOf(false) }
    var adding by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    // Cheered only when the last thing is ticked here, not each time a finished list is opened.
    var wasDone by remember { mutableStateOf<Boolean?>(null) }
    var earned by remember { mutableStateOf(earnedAtStart) }
    LaunchedEffect(ready?.done) {
        val done = ready?.done ?: return@LaunchedEffect
        if (wasDone == false && done) {
            earned = true
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        }
        wasDone = done
    }

    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (ready != null && ready.total > 0) {
                            Text(
                                stringResource(R.string.feature_household_list_progress, ready.ticked, ready.total),
                                style = MaterialTheme.typography.bodyMedium.tabularFigures(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    if (ready == null) return@TopAppBar
                    if (ready.total > 0) {
                        IconButton(onClick = { onShare(ready) }) {
                            AppIcon(AppIcons.Share, stringResource(R.string.feature_household_share_list))
                        }
                    }
                    ListPageMenu(canUntick = ready.ticked > 0, onUncheckAll = onUncheckAll, onRename = { renaming = true })
                },
            )
        },
        floatingActionButton = {
            PopIn(ready != null && ready.total > 0) {
                ExtendedFloatingActionButton(
                    onClick = { adding = true },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    icon = { AppIcon(AppIcons.Add, null) },
                    text = { Text(stringResource(R.string.feature_household_add_things)) },
                )
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).pageWidth()) {
            LoadingCrossfade(ready == null) {
                if (ready == null) return@LoadingCrossfade
                if (ready.total == 0) {
                    EmptyState(
                        title = stringResource(R.string.feature_household_list_empty_title),
                        body = stringResource(R.string.feature_household_list_empty_body),
                    ) {
                        AppButton(onClick = { adding = true }) { Text(stringResource(R.string.feature_household_add_things)) }
                    }
                } else {
                    Walk(
                        ready = ready,
                        earned = earned,
                        onCheck = { thingId, checked ->
                            haptics.performHapticFeedback(if (checked) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                            onCheck(thingId, checked)
                        },
                        onTakeOff = { onSetOnList(it, false) },
                    )
                }
            }
        }
    }

    if (ready != null && adding) {
        ThingPickerSheet(
            things = ready.things,
            places = ready.places,
            picked = ready.list.thingIds.toSet(),
            onDismiss = { adding = false },
            onToggle = onSetOnList,
        )
    }
    if (ready != null && renaming) {
        TextInputDialog(
            title = stringResource(R.string.feature_household_rename_list),
            label = stringResource(R.string.feature_household_list_name),
            confirmLabel = stringResource(CoreR.string.core_ui_save),
            initialValue = ready.list.name,
            onConfirm = {
                onRename(it)
                renaming = false
            },
            onDismiss = { renaming = false },
        )
    }
}

/** The list in the order of a walk through the house: each place once, with what to take there. */
@Composable
private fun Walk(
    ready: ListUiState.Ready,
    earned: Boolean,
    onCheck: (thingId: String, checked: Boolean) -> Unit,
    onTakeOff: (thingId: String) -> Unit,
) {
    LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp)) {
        item(key = "done") {
            AnimatedVisibility(ready.done) { DoneBanner(earned) }
        }
        ready.stops.forEach { stop ->
            item(key = "stop-${stop.path.joinToString("/")}") {
                Row(
                    Modifier.animateItem().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(AppIcons.Location, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                    SectionTitle(stop.path.asPath())
                }
            }
            items(stop.things, key = { it.id }) { thing ->
                val checked = thing.id in ready.list.checked
                ListItem(
                    leadingContent = { Checkbox(checked = checked, onCheckedChange = null) },
                    headlineContent = {
                        Text(
                            if (thing.quantity > 1) stringResource(R.string.feature_household_name_times, thing.name, thing.quantity) else thing.name,
                            color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    // On a walk to fetch things, "Nikos has it" saves the trip.
                    supportingContent = (thing.lentTo?.let { stringResource(R.string.feature_household_with, it) } ?: thing.note)
                        ?.let { { Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis) } },
                    trailingContent = {
                        IconButton(onClick = { onTakeOff(thing.id) }) {
                            AppIcon(AppIcons.Close, stringResource(R.string.feature_household_take_off_list, thing.name))
                        }
                    },
                    modifier = Modifier.animateItem().toggleable(value = checked, role = Role.Checkbox) { onCheck(thing.id, it) },
                )
            }
        }
    }
}

/** "That's all of it." When it was earned on this page, the app's own chest gets its six knobs, once. */
@Composable
private fun DoneBanner(earned: Boolean) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (earned) AppLoader(Modifier.size(48.dp), once = true) else AppIcon(AppIcons.CheckCircle, null)
            Text(
                stringResource(R.string.feature_household_list_done),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}

@Composable
private fun ListPageMenu(canUntick: Boolean, onUncheckAll: () -> Unit, onRename: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            AppIcon(AppIcons.MoreVert, stringResource(CoreR.string.core_ui_more_options))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (canUntick) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_household_untick_all)) },
                    leadingIcon = { AppIcon(AppIcons.Refresh, null) },
                    onClick = {
                        expanded = false
                        onUncheckAll()
                    },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_household_rename_list)) },
                leadingIcon = { AppIcon(AppIcons.Edit, null) },
                onClick = {
                    expanded = false
                    onRename()
                },
            )
        }
    }
}

/** Sample data for the previews and the drawn screens. [done]: everything ticked. [greek]: Greek names. */
internal fun sampleList(done: Boolean = false, greek: Boolean = false): ListUiState.Ready {
    val home = sampleHousehold(greek)
    val things = home.things.associateBy { it.id }
    fun stop(room: String, space: String, ids: List<String>) =
        Stop(listOf(home.rooms.first { it.id == room }.name, home.spaces.first { it.id == space }.name), ids.mapNotNull(things::get))
    val ids = listOf("t1", "t2", "t6", "t7")
    return ListUiState.Ready(
        list = home.lists.first { it.id == "l1" }.copy(thingIds = ids, checked = if (done) ids.toSet() else setOf("t1")),
        stops = listOf(
            stop("r1", "s2", ids = listOf("t2")),
            stop("r1", "s1", ids = listOf("t1")),
            stop("r2", "s5", ids = listOf("t6")),
            stop("r2", "s4", ids = listOf("t7")),
        ),
        ticked = if (done) ids.size else 1,
        total = ids.size,
    )
}

@PreviewLightDark
@Preview(locale = "el")
@Composable
private fun ListScreenPreview() {
    ClosetAnythingTheme {
        ListScreen(sampleList(greek = inGreek()), onBack = {}, onCheck = { _, _ -> }, onSetOnList = { _, _ -> }, onUncheckAll = {}, onRename = {}, onShare = {})
    }
}

@PreviewLightDark
@Preview(locale = "el")
@Composable
private fun ListDonePreview() {
    ClosetAnythingTheme {
        ListScreen(
            sampleList(done = true, greek = inGreek()), onBack = {}, onCheck = { _, _ -> }, onSetOnList = { _, _ -> }, onUncheckAll = {}, onRename = {}, onShare = {},
            earnedAtStart = true,
        )
    }
}
