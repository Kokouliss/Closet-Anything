package com.kokouliss.closetanything.feature.household

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.kokouliss.closetanything.core.domain.export.InventoryCsv
import com.kokouliss.closetanything.core.domain.model.Household
import com.kokouliss.closetanything.core.domain.model.InviteCode
import com.kokouliss.closetanything.core.domain.model.Label
import com.kokouliss.closetanything.core.domain.model.Member
import com.kokouliss.closetanything.core.domain.model.Room
import com.kokouliss.closetanything.core.domain.model.Season
import com.kokouliss.closetanything.core.domain.model.Space
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.ThingFilter
import com.kokouliss.closetanything.core.domain.model.ThingList
import com.kokouliss.closetanything.core.ui.R as CoreR
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.BackButton
import com.kokouliss.closetanything.core.ui.component.ConfirmDialog
import com.kokouliss.closetanything.core.ui.component.LoadingCrossfade
import com.kokouliss.closetanything.core.ui.component.PopIn
import com.kokouliss.closetanything.core.ui.component.TextInputDialog
import com.kokouliss.closetanything.core.ui.component.UndoSnackbar
import com.kokouliss.closetanything.core.ui.component.destructiveMenuItemColors
import com.kokouliss.closetanything.core.ui.component.pageWidth
import com.kokouliss.closetanything.core.ui.component.shareFile
import com.kokouliss.closetanything.core.ui.theme.ClosetAnythingTheme
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class HouseholdDialog { None, NewRoom, NewList, Rename, Leave, Delete, ResetCode }

/** The three pages at the foot of a household. */
internal enum class HouseholdTab(val label: Int, val icon: Int) {
    Rooms(R.string.feature_household_tab_rooms, AppIcons.Home),
    Things(R.string.feature_household_tab_things, AppIcons.Search),
    Lists(R.string.feature_household_tab_lists, AppIcons.Checklist),
}

/** What the household page can ask for. One object, so the page is not handed twenty separate callbacks. */
internal class HouseholdActions(
    val createRoom: (String) -> Unit = {},
    val renameRoom: (roomId: String, name: String) -> Unit = { _, _ -> },
    val deleteRoom: (Room) -> Unit = {},
    val createSpace: (roomId: String, name: String) -> Unit = { _, _ -> },
    val renameHousehold: (String) -> Unit = {},
    val createList: (name: String, thingIds: List<String>) -> Unit = { _, _ -> },
    val addToList: (ThingList, thingIds: List<String>) -> Unit = { _, _ -> },
    val renameList: (listId: String, name: String) -> Unit = { _, _ -> },
    val deleteList: (ThingList) -> Unit = {},
    val scanLabel: () -> Unit = {},
    val export: () -> Unit = {},
    val shareCode: (Household) -> Unit = {},
    val resetCode: () -> Unit = {},
    val inviteEmail: (String) -> Unit = {},
    val cancelEmailInvite: (String) -> Unit = {},
    val removeMember: (memberId: String) -> Unit = {},
    val leaveHousehold: () -> Unit = {},
    val deleteHousehold: () -> Unit = {},
)

@Composable
internal fun HouseholdRoute(
    viewModel: HouseholdViewModel,
    onOpen: (NavKey) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
    onGone: (message: String) -> Unit,
    notice: Notice?,
    onNoticeShown: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val host = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val say = { message: String -> scope.launch { host.showSnackbar(message) } }

    if (uiState is HouseholdUiState.Gone) {
        LaunchedEffect(Unit) { onGone(resources.getString(R.string.feature_household_gone)) }
    }
    NoticeSnackbar(notice, onNoticeShown, host, onUndo = viewModel::restore)
    UndoSnackbar(viewModel.cancelledInvites, host) { resources.getString(R.string.feature_household_invite_cancelled, it) }
    UndoSnackbar(viewModel.deletedRooms, host) { resources.getString(R.string.feature_household_room_deleted, it.name) }
    UndoSnackbar(viewModel.deletedLists, host) { resources.getString(R.string.feature_household_list_deleted, it.name) }

    val actions = HouseholdActions(
        createRoom = viewModel::createRoom,
        renameRoom = viewModel::renameRoom,
        deleteRoom = viewModel::deleteRoom,
        createSpace = viewModel::createSpace,
        renameHousehold = viewModel::renameHousehold,
        createList = { name, thingIds ->
            viewModel.createList(name, thingIds)
            if (thingIds.isNotEmpty()) {
                say(resources.getQuantityString(R.plurals.feature_household_added_to_list, thingIds.size, thingIds.size, name))
            }
        },
        addToList = { list, thingIds ->
            val added = viewModel.addToList(list, thingIds)
            say(resources.getQuantityString(R.plurals.feature_household_added_to_list, added, added, list.name))
        },
        renameList = viewModel::renameList,
        deleteList = viewModel::deleteList,
        scanLabel = {
            scanQr(context, onFailure = { say(resources.getString(R.string.feature_household_scan_failed)) }) { text ->
                val label = text?.let(Label::fromLink)
                if (label == null) {
                    say(resources.getString(R.string.feature_household_scan_not_label))
                } else {
                    onOpen(SpaceKey(label.householdId, label.spaceId, label.boxId, fromLabel = true))
                }
            }
        },
        export = {
            val ready = uiState as? HouseholdUiState.Ready
            if (ready == null || ready.things.none { !it.isBox }) {
                say(resources.getString(R.string.feature_household_export_nothing))
            } else {
                val csv = InventoryCsv.of(
                    things = ready.things,
                    rooms = ready.rooms,
                    spaces = ready.spaces,
                    header = resources.getStringArray(R.array.feature_household_csv_columns).toList(),
                    memberName = { id -> ready.household.members.firstOrNull { it.id == id }?.name },
                    seasonName = { resources.getString(it.label) },
                )
                scope.launch {
                    val file = withContext(Dispatchers.IO) {
                        File(context.cacheDir, "shared/${InventoryCsv.FILE_NAME}").apply {
                            parentFile?.mkdirs()
                            writeText(csv)
                        }
                    }
                    shareFile(context, file, "text/csv", resources.getString(R.string.feature_household_export_csv))
                }
            }
        },
        shareCode = { household ->
            val text = resources.getString(
                R.string.feature_household_share_text,
                household.name,
                household.inviteCode,
                InviteCode.link(household.inviteCode),
            )
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
            context.startActivity(Intent.createChooser(send, null))
        },
        resetCode = viewModel::resetInviteCode,
        inviteEmail = viewModel::inviteEmail,
        cancelEmailInvite = viewModel::cancelEmailInvite,
        removeMember = viewModel::removeMember,
        leaveHousehold = viewModel::leaveHousehold,
        deleteHousehold = viewModel::deleteHousehold,
    )
    HouseholdScreen(uiState, host, onBack, onOpen, onOpenSettings, actions)
}

/** The name of a season on a chip, a row and in the export. */
internal val Season.label: Int
    get() = if (this == Season.SUMMER) R.string.feature_household_season_summer else R.string.feature_household_season_winter

private val FilterSaver = listSaver<ThingFilter, Any?>(
    save = { listOf(it.ownerId, it.season?.stored, it.lent) },
    restore = { ThingFilter(it[0] as String?, Season.of(it[1] as String?), it[2] as Boolean) },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HouseholdScreen(
    uiState: HouseholdUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onOpen: (NavKey) -> Unit,
    onOpenSettings: () -> Unit,
    actions: HouseholdActions,
    startTab: HouseholdTab = HouseholdTab.Rooms,
) {
    var tab by rememberSaveable { mutableStateOf(startTab) }
    var dialog by rememberSaveable { mutableStateOf(HouseholdDialog.None) }
    var showMembers by rememberSaveable { mutableStateOf(false) }
    var memberToRemove by rememberSaveable { mutableStateOf<String?>(null) }
    // The room or list a dialog is about, one at a time.
    var newSpaceIn by rememberSaveable { mutableStateOf<String?>(null) }
    var renamingRoom by rememberSaveable { mutableStateOf<String?>(null) }
    var renamingList by rememberSaveable { mutableStateOf<String?>(null) }
    // What the Things page is narrowed to. Kept here so the line about lent things can switch it on.
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable(stateSaver = FilterSaver) { mutableStateOf(ThingFilter()) }
    // The things waiting for "Which list?", and then for the name of a new list.
    var forList by rememberSaveable { mutableStateOf<List<String>?>(null) }
    var pickingList by rememberSaveable { mutableStateOf(false) }
    val ready = uiState as? HouseholdUiState.Ready
    val closeDialog = { dialog = HouseholdDialog.None }
    val now = remember { System.currentTimeMillis() }

    val title = ready?.household?.name.orEmpty()
    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        // The open sheet covers this host, so it shows its own copy of the snackbar instead.
        snackbarHost = { if (!showMembers) SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    if (ready != null) {
                        IconButton(onClick = actions.scanLabel) {
                            AppIcon(AppIcons.QrCodeScanner, stringResource(R.string.feature_household_scan_label))
                        }
                        IconButton(onClick = { showMembers = true }) {
                            AppIcon(AppIcons.Group, stringResource(R.string.feature_household_members))
                        }
                        HouseholdMenu(
                            isOwner = ready.isOwner,
                            onSelect = { dialog = it },
                            onOpenTrash = { onOpen(TrashKey(ready.household.id)) },
                            onExport = actions.export,
                            onOpenSettings = onOpenSettings,
                        )
                    }
                },
            )
        },
        bottomBar = {
            if (ready != null) {
                NavigationBar {
                    HouseholdTab.entries.forEach { entry ->
                        NavigationBarItem(
                            selected = tab == entry,
                            onClick = { tab = entry },
                            icon = { AppIcon(entry.icon, null) },
                            label = { Text(stringResource(entry.label)) },
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            // One button per page, and only once the page has something: an empty page carries its own.
            val add = when {
                ready == null -> null
                tab == HouseholdTab.Rooms && ready.rooms.isNotEmpty() -> HouseholdDialog.NewRoom
                tab == HouseholdTab.Lists && ready.lists.isNotEmpty() -> HouseholdDialog.NewList
                else -> null
            }
            PopIn(add != null) {
                ExtendedFloatingActionButton(
                    onClick = { if (add != null) dialog = add },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    icon = { AppIcon(AppIcons.Add, null) },
                    text = {
                        Text(
                            stringResource(
                                if (tab == HouseholdTab.Lists) R.string.feature_household_new_list else R.string.feature_household_new_room,
                            ),
                        )
                    },
                )
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).pageWidth()) {
            LoadingCrossfade(ready == null) {
                if (ready == null) return@LoadingCrossfade
                when (tab) {
                    HouseholdTab.Rooms -> RoomsTab(
                        state = ready,
                        nowMillis = now,
                        onOpenSpace = { onOpen(SpaceKey(ready.household.id, it)) },
                        onAddSpace = { newSpaceIn = it },
                        onRenameRoom = { renamingRoom = it },
                        onDeleteRoom = actions.deleteRoom,
                        onNewRoom = { dialog = HouseholdDialog.NewRoom },
                        onShowLent = {
                            query = ""
                            filter = ThingFilter(lent = true)
                            tab = HouseholdTab.Things
                        },
                    )
                    HouseholdTab.Things -> ThingsTab(
                        state = ready,
                        query = query,
                        onQuery = { query = it },
                        filter = filter,
                        onFilter = { filter = it },
                        onOpenThing = { thing ->
                            onOpen(
                                if (thing.isBox) SpaceKey(ready.household.id, thing.spaceId, thing.id) else ThingKey(ready.household.id, thing.id),
                            )
                        },
                        onAddToList = {
                            forList = it
                            pickingList = true
                        },
                        onShowRooms = { tab = HouseholdTab.Rooms },
                    )
                    HouseholdTab.Lists -> ListsTab(
                        state = ready,
                        onOpenList = { onOpen(ListKey(ready.household.id, it)) },
                        onNewList = { dialog = HouseholdDialog.NewList },
                        onRename = { renamingList = it },
                        onDelete = actions.deleteList,
                    )
                }
            }
        }
    }

    if (ready != null && showMembers) {
        MembersSheet(
            state = ready,
            snackbarHostState = snackbarHostState,
            onDismiss = { showMembers = false },
            onShareCode = { actions.shareCode(ready.household) },
            onResetCode = { dialog = HouseholdDialog.ResetCode },
            onInviteEmail = actions.inviteEmail,
            onCancelEmailInvite = actions.cancelEmailInvite,
            onRemoveMember = { memberToRemove = it },
        )
    }
    val things = forList
    if (ready != null && things != null && pickingList) {
        ListPickerSheet(
            lists = ready.lists,
            onDismiss = { forList = null },
            onPick = {
                actions.addToList(it, things)
                forList = null
            },
            onNew = {
                pickingList = false
                dialog = HouseholdDialog.NewList
            },
        )
    }

    when (dialog) {
        HouseholdDialog.None -> Unit
        HouseholdDialog.NewRoom -> TextInputDialog(
            title = stringResource(R.string.feature_household_new_room),
            label = stringResource(R.string.feature_household_room_name),
            supportingText = stringResource(R.string.feature_household_room_name_hint),
            confirmLabel = stringResource(R.string.feature_household_create),
            suggestions = unused(R.array.feature_household_room_suggestions, ready?.rooms.orEmpty().map { it.name }),
            onConfirm = {
                actions.createRoom(it)
                closeDialog()
            },
            onDismiss = closeDialog,
        )
        HouseholdDialog.NewList -> TextInputDialog(
            title = stringResource(R.string.feature_household_new_list),
            label = stringResource(R.string.feature_household_list_name),
            supportingText = stringResource(R.string.feature_household_list_name_hint),
            confirmLabel = stringResource(R.string.feature_household_create),
            onConfirm = {
                actions.createList(it, forList.orEmpty())
                forList = null
                closeDialog()
            },
            onDismiss = {
                forList = null
                closeDialog()
            },
        )
        HouseholdDialog.Rename -> TextInputDialog(
            title = stringResource(R.string.feature_household_rename_household),
            label = stringResource(R.string.feature_household_name),
            confirmLabel = stringResource(CoreR.string.core_ui_save),
            initialValue = ready?.household?.name.orEmpty(),
            onConfirm = {
                actions.renameHousehold(it)
                closeDialog()
            },
            onDismiss = closeDialog,
        )
        HouseholdDialog.Leave -> ConfirmDialog(
            title = stringResource(R.string.feature_household_leave_household),
            text = stringResource(R.string.feature_household_leave_confirm_text),
            confirmLabel = stringResource(R.string.feature_household_leave),
            onConfirm = {
                closeDialog()
                actions.leaveHousehold()
            },
            onDismiss = closeDialog,
        )
        HouseholdDialog.Delete -> ConfirmDialog(
            title = stringResource(R.string.feature_household_delete_household),
            text = stringResource(R.string.feature_household_delete_confirm_text),
            confirmLabel = stringResource(CoreR.string.core_ui_delete),
            onConfirm = {
                closeDialog()
                actions.deleteHousehold()
            },
            onDismiss = closeDialog,
        )
        HouseholdDialog.ResetCode -> ConfirmDialog(
            title = stringResource(R.string.feature_household_reset_code_confirm_title),
            text = stringResource(R.string.feature_household_reset_code_confirm_text),
            confirmLabel = stringResource(R.string.feature_household_reset_code),
            onConfirm = {
                closeDialog()
                actions.resetCode()
            },
            onDismiss = closeDialog,
        )
    }

    val roomForNewSpace = ready?.rooms?.firstOrNull { it.id == newSpaceIn }
    if (roomForNewSpace != null) {
        TextInputDialog(
            title = stringResource(R.string.feature_household_new_space_in, roomForNewSpace.name),
            label = stringResource(R.string.feature_household_space_name),
            supportingText = stringResource(R.string.feature_household_space_name_hint),
            confirmLabel = stringResource(R.string.feature_household_create),
            suggestions = unused(
                R.array.feature_household_space_suggestions,
                ready.spaces.filter { it.roomId == roomForNewSpace.id }.map { it.name },
            ),
            onConfirm = {
                actions.createSpace(roomForNewSpace.id, it)
                newSpaceIn = null
            },
            onDismiss = { newSpaceIn = null },
        )
    }
    val roomToRename = ready?.rooms?.firstOrNull { it.id == renamingRoom }
    if (roomToRename != null) {
        TextInputDialog(
            title = stringResource(R.string.feature_household_rename_room),
            label = stringResource(R.string.feature_household_room_name),
            confirmLabel = stringResource(CoreR.string.core_ui_save),
            initialValue = roomToRename.name,
            onConfirm = {
                actions.renameRoom(roomToRename.id, it)
                renamingRoom = null
            },
            onDismiss = { renamingRoom = null },
        )
    }
    val listToRename = ready?.lists?.firstOrNull { it.id == renamingList }
    if (listToRename != null) {
        TextInputDialog(
            title = stringResource(R.string.feature_household_rename_list),
            label = stringResource(R.string.feature_household_list_name),
            confirmLabel = stringResource(CoreR.string.core_ui_save),
            initialValue = listToRename.name,
            onConfirm = {
                actions.renameList(listToRename.id, it)
                renamingList = null
            },
            onDismiss = { renamingList = null },
        )
    }

    val removing = ready?.household?.members?.firstOrNull { it.id == memberToRemove }
    if (removing != null) {
        ConfirmDialog(
            title = stringResource(R.string.feature_household_remove_member, removing.name),
            text = stringResource(R.string.feature_household_remove_member_confirm_text, removing.name),
            confirmLabel = stringResource(R.string.feature_household_remove),
            onConfirm = {
                memberToRemove = null
                actions.removeMember(removing.id)
            },
            onDismiss = { memberToRemove = null },
        )
    }
}

/** The one-tap names of [array] that are not taken yet. */
@Composable
private fun unused(array: Int, taken: List<String>): List<String> =
    LocalResources.current.getStringArray(array).filter { name -> taken.none { it.equals(name, ignoreCase = true) } }

@Composable
private fun HouseholdMenu(
    isOwner: Boolean,
    onSelect: (HouseholdDialog) -> Unit,
    onOpenTrash: () -> Unit,
    onExport: () -> Unit,
    onOpenSettings: () -> Unit,
) {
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
                text = { Text(stringResource(R.string.feature_household_trash)) },
                leadingIcon = { AppIcon(AppIcons.Delete, null) },
                onClick = { close(onOpenTrash) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_household_export_csv)) },
                leadingIcon = { AppIcon(AppIcons.Download, null) },
                onClick = { close(onExport) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_household_settings)) },
                leadingIcon = { AppIcon(AppIcons.Settings, null) },
                onClick = { close(onOpenSettings) },
            )
            if (isOwner) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_household_rename_household)) },
                    leadingIcon = { AppIcon(AppIcons.Edit, null) },
                    onClick = { close { onSelect(HouseholdDialog.Rename) } },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_household_delete_household)) },
                    leadingIcon = { AppIcon(AppIcons.DeleteSweep, null) },
                    colors = destructiveMenuItemColors(),
                    onClick = { close { onSelect(HouseholdDialog.Delete) } },
                )
            } else {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feature_household_leave_household)) },
                    leadingIcon = { AppIcon(AppIcons.Logout, null) },
                    onClick = { close { onSelect(HouseholdDialog.Leave) } },
                )
            }
        }
    }
}

/** True while a preview or a drawn screen renders in Greek, so the sample names below follow the strings. */
@Composable
internal fun inGreek() = LocalResources.current.configuration.locales[0].language == "el"

/** Sample data for the previews and the drawn screens, with Greek names when [greek]. */
internal fun sampleHousehold(greek: Boolean = false): HouseholdUiState.Ready {
    fun s(en: String, el: String) = if (greek) el else en
    val day = 24 * 60 * 60 * 1000L
    // Half a day past the mark, so the screen's own clock read a moment later never lands on the other side of a day.
    val now = System.currentTimeMillis() - day / 2
    val panos = s("Panos", "Πάνος")
    val maria = s("Maria", "Μαρία")
    fun thing(id: String, name: String, space: String, room: String = "r1") =
        Thing(id, name, room, space, null, false, null, 1, emptyList(), null, panos, 0)
    return HouseholdUiState.Ready(
        household = Household("h1", s("Home", "Σπίτι"), "u1", "ABCD2345", listOf(Member("u1", panos, 0), Member("u2", maria, 1)), emptyList()),
        rooms = listOf(Room("r1", s("Bedroom", "Υπνοδωμάτιο")), Room("r2", s("Storage", "Αποθήκη"))),
        spaces = listOf(
            Space("s1", "r1", s("Wardrobe", "Ντουλάπα")),
            Space("s2", "r1", s("Chest of drawers", "Συρταριέρα")),
            Space("s3", "r1", s("Under the bed", "Κάτω από το κρεβάτι")),
            Space("s4", "r2", s("Top shelf", "Πάνω ράφι")),
            Space("s5", "r2", s("Toolbox", "Εργαλειοθήκη")),
        ),
        things = listOf(
            thing("t1", s("Ski jacket", "Μπουφάν σκι"), "s1")
                .copy(ownerId = "u1", season = Season.WINTER, note = s("Size L, the red one", "Μέγεθος L, το κόκκινο")),
            thing("t2", s("Wool socks", "Μάλλινες κάλτσες"), "s2").copy(quantity = 6, season = Season.WINTER, tags = listOf(s("ski", "σκι"))),
            thing("t3", s("Beach towels", "Πετσέτες θαλάσσης"), "s3").copy(quantity = 4, season = Season.SUMMER),
            thing("t4", s("Sun hat", "Ψάθινο καπέλο"), "s1").copy(ownerId = "u2", season = Season.SUMMER),
            thing("b1", s("Christmas box", "Κουτί Χριστουγέννων"), "s4", "r2").copy(isBox = true),
            thing("t5", s("Tree lights", "Λαμπάκια δέντρου"), "s4", "r2").copy(boxId = "b1", tags = listOf(s("christmas", "χριστούγεννα"))),
            thing("t6", s("Drill", "Τρυπάνι"), "s5", "r2").copy(lentTo = s("Nikos", "Νίκος"), lentAtMillis = now - 41 * day),
            thing("t7", s("Tent", "Σκηνή"), "s4", "r2").copy(tags = listOf(s("camping", "κάμπινγκ"))),
        ),
        lists = listOf(
            ThingList("l1", s("Ski trip", "Ταξίδι για σκι"), listOf("t1", "t2", "t7"), setOf("t1"), panos, 0),
            ThingList("l2", s("Winter swap", "Αλλαγή εποχής"), listOf("t3", "t4"), emptySet(), maria, 0),
        ),
        trashCount = 1,
        currentUserId = "u1",
    )
}

@PreviewLightDark
@Preview(locale = "el")
@Composable
private fun HouseholdScreenPreview() {
    ClosetAnythingTheme {
        HouseholdScreen(sampleHousehold(inGreek()), SnackbarHostState(), onBack = {}, onOpen = {}, onOpenSettings = {}, actions = HouseholdActions())
    }
}

@PreviewLightDark
@Preview(locale = "el")
@Composable
private fun HouseholdThingsPreview() {
    ClosetAnythingTheme {
        HouseholdScreen(sampleHousehold(inGreek()), SnackbarHostState(), onBack = {}, onOpen = {}, onOpenSettings = {}, actions = HouseholdActions(), startTab = HouseholdTab.Things)
    }
}

@PreviewLightDark
@Composable
private fun HouseholdListsPreview() {
    ClosetAnythingTheme {
        HouseholdScreen(sampleHousehold(inGreek()), SnackbarHostState(), onBack = {}, onOpen = {}, onOpenSettings = {}, actions = HouseholdActions(), startTab = HouseholdTab.Lists)
    }
}

@PreviewLightDark
@Preview(locale = "el")
@Composable
private fun HouseholdEmptyPreview() {
    val home = sampleHousehold(inGreek())
    ClosetAnythingTheme {
        HouseholdScreen(
            home.copy(rooms = emptyList(), spaces = emptyList(), things = emptyList(), lists = emptyList(), trashCount = 0),
            SnackbarHostState(), onBack = {}, onOpen = {}, onOpenSettings = {}, actions = HouseholdActions(),
        )
    }
}
