package com.kokouliss.closetanything.feature.household

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kokouliss.closetanything.core.ui.R as CoreR
import java.io.Serializable as JavaSerializable
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

/** The signed-in start screen: the user's households and pending invitations. */
@Serializable
data object HouseholdsKey : NavKey

/** One household: its rooms with their spaces, every thing in it, and its lists. */
@Serializable
data class HouseholdKey(val householdId: String) : NavKey

/**
 * The things in one space, or, with [boxId], inside one box. A box is found by its own id, so the
 * label printed for it still opens it after the box moved. [fromLabel]: a scanned label opened this.
 */
@Serializable
data class SpaceKey(val householdId: String, val spaceId: String, val boxId: String? = null, val fromLabel: Boolean = false) : NavKey

/** One thing to look at and edit, or, with [thingId] null, a new thing for [spaceId] (inside [boxId] when set). */
@Serializable
data class ThingKey(val householdId: String, val thingId: String? = null, val spaceId: String? = null, val boxId: String? = null) : NavKey

/** One list as a walk through the house, room by room. */
@Serializable
data class ListKey(val householdId: String, val listId: String) : NavKey

/** What was deleted in the last 30 days. */
@Serializable
data class TrashKey(val householdId: String) : NavKey

/** A message from a page that closed itself, shown once by the page below. With [trashedThingId] it offers Undo. */
data class Notice(val message: String, val trashedThingId: String? = null) : JavaSerializable

fun EntryProviderScope<NavKey>.householdEntries(
    /** Opens the given page on top. */
    onOpen: (NavKey) -> Unit,
    onOpenSettings: () -> Unit,
    /** Closes the given page, if it is still the one on top. */
    onBack: (NavKey) -> Unit,
    /** The page closes itself and the notice goes on the one below. */
    onGone: (NavKey, Notice) -> Unit,
    notice: Notice?,
    onNoticeShown: () -> Unit,
    /** The code of an invite link that opened the app. The households page joins with it. */
    inviteCode: String?,
    onInviteHandled: () -> Unit,
    /** What the app says once after it starts, on the first page's snackbar host. */
    startNotices: @Composable (SnackbarHostState) -> Unit,
) {
    entry<HouseholdsKey> {
        HouseholdsRoute(
            onOpen = onOpen,
            onOpenSettings = onOpenSettings,
            notice = notice,
            onNoticeShown = onNoticeShown,
            inviteCode = inviteCode,
            onInviteHandled = onInviteHandled,
            startNotices = startNotices,
        )
    }
    entry<HouseholdKey> { key ->
        HouseholdRoute(
            viewModel = hiltViewModel<HouseholdViewModel, HouseholdViewModel.Factory> { it.create(key) },
            onOpen = onOpen,
            onOpenSettings = onOpenSettings,
            onBack = { onBack(key) },
            onGone = { onGone(key, Notice(it)) },
            notice = notice,
            onNoticeShown = onNoticeShown,
        )
    }
    entry<SpaceKey> { key ->
        SpaceRoute(
            viewModel = hiltViewModel<SpaceViewModel, SpaceViewModel.Factory> { it.create(key) },
            fromLabel = key.fromLabel,
            onOpen = onOpen,
            onBack = { onBack(key) },
            onGone = { onGone(key, Notice(it)) },
            // The page of a box that just went to the trash closes too: the page under it offers the Undo.
            notice = notice?.takeIf { it.trashedThingId == null || it.trashedThingId != key.boxId },
            onNoticeShown = onNoticeShown,
        )
    }
    entry<ThingKey> { key ->
        ThingRoute(
            viewModel = hiltViewModel<ThingViewModel, ThingViewModel.Factory> { it.create(key) },
            onBack = { onBack(key) },
            onGone = { onGone(key, it) },
        )
    }
    entry<ListKey> { key ->
        ListRoute(
            viewModel = hiltViewModel<ListViewModel, ListViewModel.Factory> { it.create(key) },
            onBack = { onBack(key) },
        )
    }
    entry<TrashKey> { key ->
        TrashRoute(
            viewModel = hiltViewModel<TrashViewModel, TrashViewModel.Factory> { it.create(key) },
            onBack = { onBack(key) },
        )
    }
}

/** Shows [notice] once on [host]. A notice about a thing that went to the trash offers Undo. */
@Composable
internal fun NoticeSnackbar(notice: Notice?, onShown: () -> Unit, host: SnackbarHostState, onUndo: (thingId: String) -> Unit = {}) {
    val undo = stringResource(CoreR.string.core_ui_undo)
    // Outlives the effect: marking the notice as shown restarts the effect, and the snackbar must stay.
    val scope = rememberCoroutineScope()
    LaunchedEffect(notice) {
        if (notice == null) return@LaunchedEffect
        scope.launch {
            val thingId = notice.trashedThingId
            val result = host.showSnackbar(notice.message, actionLabel = undo.takeIf { thingId != null }, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed && thingId != null) onUndo(thingId)
        }
        onShown()
    }
}
