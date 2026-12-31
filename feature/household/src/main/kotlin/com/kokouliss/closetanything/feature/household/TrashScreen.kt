package com.kokouliss.closetanything.feature.household

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.trashDaysLeft
import com.kokouliss.closetanything.core.ui.R as CoreR
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.BackButton
import com.kokouliss.closetanything.core.ui.component.ConfirmDialog
import com.kokouliss.closetanything.core.ui.component.EmptyState
import com.kokouliss.closetanything.core.ui.component.LoadingCrossfade
import com.kokouliss.closetanything.core.ui.component.pageWidth
import com.kokouliss.closetanything.core.ui.theme.ClosetAnythingTheme
import kotlinx.coroutines.launch

@Composable
internal fun TrashRoute(viewModel: TrashViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val resources = LocalResources.current
    val host = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    if (uiState is TrashUiState.Gone) {
        LaunchedEffect(Unit) { onBack() }
    }
    TrashScreen(
        uiState = uiState,
        snackbarHostState = host,
        onBack = onBack,
        onRestore = { thing, to ->
            viewModel.restore(thing, to)
            scope.launch { host.showSnackbar(resources.getString(R.string.feature_household_restored, thing.name)) }
        },
        onDeleteForGood = viewModel::deleteForGood,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TrashScreen(
    uiState: TrashUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    /** [to] is the place picked for a thing whose own place is gone. */
    onRestore: (Thing, to: Destination?) -> Unit,
    onDeleteForGood: (Thing) -> Unit,
) {
    val ready = uiState as? TrashUiState.Ready
    val title = stringResource(R.string.feature_household_trash)
    // The thing a sheet or dialog is about, one at a time.
    var placing by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    val now = remember { System.currentTimeMillis() }

    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text(title) }, navigationIcon = { BackButton(onBack) }) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).pageWidth()) {
            LoadingCrossfade(ready == null) {
                if (ready == null) return@LoadingCrossfade
                if (ready.things.isEmpty()) {
                    // No button: the only way to fill a trash is to delete something.
                    EmptyState(
                        title = stringResource(R.string.feature_household_trash_empty_title),
                        body = stringResource(R.string.feature_household_trash_empty_body),
                    )
                } else {
                    LazyColumn(contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)) {
                        item(key = "hint") {
                            Hint(stringResource(R.string.feature_household_trash_hint), Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                        }
                        items(ready.things, key = { it.id }) { thing ->
                            val days = thing.trashDaysLeft(now)
                            val restore = stringResource(R.string.feature_household_restore_thing, thing.name)
                            ListItem(
                                leadingContent = { Thumbnail(thing) },
                                headlineContent = { Text(thing.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                                // Restore sits under the text, not beside it: a long Greek word there squeezed the name.
                                supportingContent = {
                                    Column {
                                        Text(pluralStringResource(R.plurals.feature_household_trash_days_left, days, days))
                                        ready.homes[thing.id]?.let { Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                        TextButton(
                                            onClick = { if (thing.id in ready.homes) onRestore(thing, null) else placing = thing.id },
                                            contentPadding = PaddingValues(0.dp),
                                            // A button that repeats on every row says which thing it acts on.
                                            modifier = Modifier.semantics { contentDescription = restore },
                                        ) { Text(stringResource(R.string.feature_household_restore)) }
                                    }
                                },
                                trailingContent = {
                                    IconButton(onClick = { deleting = thing.id }) {
                                        AppIcon(
                                            AppIcons.Delete,
                                            stringResource(R.string.feature_household_delete_for_good, thing.name),
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }
            }
        }
    }

    val toPlace = ready?.things?.firstOrNull { it.id == placing }
    if (ready != null && toPlace != null) {
        MoveSheet(
            title = stringResource(R.string.feature_household_restore_where),
            destinations = ready.spaces,
            onDismiss = { placing = null },
            onMove = {
                placing = null
                onRestore(toPlace, it)
            },
        )
    }
    val toDelete = ready?.things?.firstOrNull { it.id == deleting }
    if (toDelete != null) {
        // Nothing brings it back after this, so this one asks first.
        ConfirmDialog(
            title = stringResource(R.string.feature_household_delete_for_good, toDelete.name),
            text = stringResource(R.string.feature_household_delete_for_good_text),
            confirmLabel = stringResource(CoreR.string.core_ui_delete),
            onConfirm = {
                deleting = null
                onDeleteForGood(toDelete)
            },
            onDismiss = { deleting = null },
        )
    }
}

/** Sample data for the previews and the drawn screens, with Greek names when [greek]. */
internal fun sampleTrash(greek: Boolean = false): TrashUiState.Ready {
    fun s(en: String, el: String) = if (greek) el else en
    val day = 24 * 60 * 60 * 1000L
    // Half a day past the mark, so the screen's own clock read a moment later never lands on the other side of a day.
    val now = System.currentTimeMillis() - day / 2
    fun thing(id: String, name: String, space: String, daysAgo: Int) =
        Thing(id, name, "r1", space, null, false, null, 1, emptyList(), null, s("Panos", "Πάνος"), 0, trashedAtMillis = now - daysAgo * day)
    return TrashUiState.Ready(
        things = listOf(thing("x1", s("Old trainers", "Παλιά αθλητικά"), "s1", 2), thing("x2", s("Broken umbrella", "Σπασμένη ομπρέλα"), "gone", 21)),
        homes = mapOf("x1" to s("Bedroom › Wardrobe", "Υπνοδωμάτιο › Ντουλάπα")),
        spaces = emptyList(),
    )
}

@PreviewLightDark
@Preview(locale = "el")
@Composable
private fun TrashScreenPreview() {
    ClosetAnythingTheme {
        TrashScreen(sampleTrash(inGreek()), SnackbarHostState(), onBack = {}, onRestore = { _, _ -> }, onDeleteForGood = {})
    }
}
