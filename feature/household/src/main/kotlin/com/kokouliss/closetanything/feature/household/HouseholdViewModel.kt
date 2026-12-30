package com.kokouliss.closetanything.feature.household

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kokouliss.closetanything.core.domain.model.Household
import com.kokouliss.closetanything.core.domain.model.MAX_LIST_THINGS
import com.kokouliss.closetanything.core.domain.model.Room
import com.kokouliss.closetanything.core.domain.model.Space
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.ThingList
import com.kokouliss.closetanything.core.domain.model.expired
import com.kokouliss.closetanything.core.domain.model.inPlace
import com.kokouliss.closetanything.core.domain.model.normalizeEmail
import com.kokouliss.closetanything.core.domain.repository.AuthRepository
import com.kokouliss.closetanything.core.domain.repository.HouseholdRepository
import com.kokouliss.closetanything.core.domain.repository.ListRepository
import com.kokouliss.closetanything.core.domain.repository.PlaceRepository
import com.kokouliss.closetanything.core.domain.repository.ThingRepository
import com.kokouliss.closetanything.core.ui.component.Undoable
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal sealed interface HouseholdUiState {
    data object Loading : HouseholdUiState

    /** The household was deleted, or this user left or was removed. The screen closes itself. */
    data object Gone : HouseholdUiState

    data class Ready(
        val household: Household,
        val rooms: List<Room>,
        val spaces: List<Space>,
        /** Every thing in its place. What is in the trash is only counted. */
        val things: List<Thing>,
        val lists: List<ThingList>,
        val trashCount: Int,
        val currentUserId: String,
    ) : HouseholdUiState {
        val isOwner: Boolean get() = household.ownerId == currentUserId
    }
}

@HiltViewModel(assistedFactory = HouseholdViewModel.Factory::class)
internal class HouseholdViewModel @AssistedInject constructor(
    @Assisted private val key: HouseholdKey,
    private val householdRepository: HouseholdRepository,
    private val placeRepository: PlaceRepository,
    private val thingRepository: ThingRepository,
    private val listRepository: ListRepository,
    authRepository: AuthRepository,
) : ViewModel() {

    private val householdId = key.householdId

    // Taken off the page at once, and written only once their Undo snackbar is gone.
    val cancelledInvites = Undoable<String>(viewModelScope) { householdRepository.cancelEmailInvite(householdId, it) }
    val deletedRooms = Undoable<Room>(viewModelScope) { placeRepository.deleteRoom(householdId, it.id) }
    val deletedLists = Undoable<ThingList>(viewModelScope) { listRepository.deleteList(householdId, it.id) }

    /** Everything, the trash included: Undo needs the thing that just went there. */
    private var allThings: List<Thing> = emptyList()

    // Losing access ends these streams with an error; the household stream reports that as "gone".
    val uiState: StateFlow<HouseholdUiState> = combine(
        householdRepository.observeHousehold(householdId),
        combine(
            placeRepository.observeRooms(householdId).catch { emit(emptyList()) },
            placeRepository.observeSpaces(householdId).catch { emit(emptyList()) },
        ) { rooms, spaces -> rooms to spaces },
        combine(
            thingRepository.observeThings(householdId).catch { emit(emptyList()) },
            listRepository.observeLists(householdId).catch { emit(emptyList()) },
        ) { things, lists -> things to lists },
        authRepository.currentUser,
        combine(cancelledInvites.pending, deletedRooms.pending, deletedLists.pending) { invite, room, list -> Triple(invite, room, list) },
    ) { household, (rooms, spaces), (things, lists), user, (invite, room, list) ->
        if (household == null || user == null) {
            HouseholdUiState.Gone
        } else {
            allThings = things
            val goneRoom = room?.removal?.id
            val inPlace = things.inPlace().filter { it.roomId != goneRoom }
            HouseholdUiState.Ready(
                household = household.copy(invitedEmails = household.invitedEmails.filter { it != invite?.removal }),
                rooms = rooms.filter { it.id != goneRoom },
                spaces = spaces.filter { it.roomId != goneRoom },
                things = inPlace,
                lists = lists.filter { it.id != list?.removal?.id },
                trashCount = things.size - things.inPlace().size,
                currentUserId = user.id,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HouseholdUiState.Loading)

    private val ready: HouseholdUiState.Ready? get() = uiState.value as? HouseholdUiState.Ready

    init {
        // The trash lets go after 30 days. Whichever member opens the household next does the sweeping.
        viewModelScope.launch {
            val things = thingRepository.observeThings(householdId).catch { emit(emptyList()) }.firstOrNull().orEmpty()
            val gone = things.expired(System.currentTimeMillis())
            // What is in an expired box goes with the box.
            gone.filter { thing -> gone.none { it.id == thing.boxId } }.forEach { thingRepository.deleteThing(householdId, it) }
        }
    }

    fun createRoom(name: String) {
        viewModelScope.launch { placeRepository.createRoom(householdId, name) }
    }

    fun renameRoom(roomId: String, name: String) {
        viewModelScope.launch { placeRepository.renameRoom(householdId, roomId, name) }
    }

    fun deleteRoom(room: Room) = deletedRooms.remove(room)

    fun createSpace(roomId: String, name: String) {
        viewModelScope.launch { placeRepository.createSpace(householdId, roomId, name) }
    }

    fun renameHousehold(name: String) {
        viewModelScope.launch { householdRepository.renameHousehold(householdId, name) }
    }

    /** Takes a thing back out of the trash, to where it was. */
    fun restore(thingId: String) {
        val thing = allThings.firstOrNull { it.id == thingId } ?: return
        viewModelScope.launch { thingRepository.restoreThing(householdId, thing) }
    }

    /** A new list holding [thingIds], as many as a list takes. */
    fun createList(name: String, thingIds: List<String> = emptyList()) {
        viewModelScope.launch { listRepository.createList(householdId, name, thingIds.take(MAX_LIST_THINGS)) }
    }

    /** Adds what the list does not hold yet, as far as it has room. Returns how many that is. */
    fun addToList(list: ThingList, thingIds: List<String>): Int {
        val fresh = (thingIds - list.thingIds.toSet()).take((MAX_LIST_THINGS - list.thingIds.size).coerceAtLeast(0))
        if (fresh.isNotEmpty()) viewModelScope.launch { listRepository.addThings(householdId, list.id, fresh) }
        return fresh.size
    }

    fun renameList(listId: String, name: String) {
        viewModelScope.launch { listRepository.renameList(householdId, listId, name) }
    }

    fun deleteList(list: ThingList) = deletedLists.remove(list)

    /** The screen only enables sending for a valid address; the new invite then shows up in the pending list. */
    fun inviteEmail(input: String) {
        val email = normalizeEmail(input) ?: return
        viewModelScope.launch { householdRepository.inviteEmail(householdId, email) }
    }

    fun cancelEmailInvite(email: String) = cancelledInvites.remove(email)

    fun removeMember(memberId: String) {
        val household = ready?.household ?: return
        viewModelScope.launch { householdRepository.removeMember(household, memberId) }
    }

    fun resetInviteCode() {
        val household = ready?.household ?: return
        viewModelScope.launch { householdRepository.resetInviteCode(household) }
    }

    fun leaveHousehold() {
        viewModelScope.launch { householdRepository.leaveHousehold(householdId) }
    }

    fun deleteHousehold() {
        val household = ready?.household ?: return
        viewModelScope.launch { householdRepository.deleteHousehold(household) }
    }

    override fun onCleared() {
        cancelledInvites.flush()
        deletedRooms.flush()
        deletedLists.flush()
    }

    @AssistedFactory
    interface Factory {
        fun create(key: HouseholdKey): HouseholdViewModel
    }
}
