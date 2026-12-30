package com.kokouliss.closetanything.feature.household

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kokouliss.closetanything.core.domain.model.Space
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.folded
import com.kokouliss.closetanything.core.domain.model.inPlace
import com.kokouliss.closetanything.core.domain.model.inTrash
import com.kokouliss.closetanything.core.domain.repository.PlaceRepository
import com.kokouliss.closetanything.core.domain.repository.ThingRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal sealed interface TrashUiState {
    data object Loading : TrashUiState

    /** Access to the household ended. The screen closes itself. */
    data object Gone : TrashUiState

    data class Ready(
        /** What is in the trash, newest first. */
        val things: List<Thing>,
        /** Where each thing goes back to, by thing id. Missing: its place is gone and Restore asks for one. */
        val homes: Map<String, String>,
        /** Every space, for a thing whose own place is gone. */
        val spaces: List<Destination>,
    ) : TrashUiState
}

@HiltViewModel(assistedFactory = TrashViewModel.Factory::class)
internal class TrashViewModel @AssistedInject constructor(
    @Assisted private val key: TrashKey,
    private val thingRepository: ThingRepository,
    placeRepository: PlaceRepository,
) : ViewModel() {

    private var spaces: List<Space> = emptyList()
    private var boxes: Set<String> = emptySet()

    val uiState: StateFlow<TrashUiState> = combine(
        thingRepository.observeThings(key.householdId),
        placeRepository.observeRooms(key.householdId),
        placeRepository.observeSpaces(key.householdId),
    ) { things, rooms, allSpaces ->
        spaces = allSpaces
        boxes = things.inPlace().filter { it.isBox }.map { it.id }.toSet()
        val roomNames = rooms.associate { it.id to it.name }
        val paths = allSpaces.associate { it.id to listOfNotNull(roomNames[it.roomId], it.name) }
        val trashed = things.inTrash()
        // Typed as the state, so losing access can turn the same stream into "gone" below.
        val ready: TrashUiState = TrashUiState.Ready(
            things = trashed,
            homes = trashed.mapNotNull { thing -> paths[thing.spaceId]?.let { thing.id to it.asPath() } }.toMap(),
            spaces = allSpaces.map { Destination(it.roomId, it.id, null, paths.getValue(it.id)) }.sortedBy { it.path.asPath().folded() },
        )
        ready
    }.catch { emit(TrashUiState.Gone) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrashUiState.Loading)

    /** Back to where it was, or to [to] when that place is gone. A thing whose box is gone goes back into the space. */
    fun restore(thing: Thing, to: Destination? = null) {
        val space = spaces.firstOrNull { it.id == thing.spaceId }
        val boxIsThere = thing.boxId == null || thing.boxId in boxes
        viewModelScope.launch {
            when {
                to != null -> thingRepository.restoreThing(key.householdId, thing, to.roomId, to.spaceId)
                space != null && boxIsThere -> thingRepository.restoreThing(key.householdId, thing)
                space != null -> thingRepository.restoreThing(key.householdId, thing, space.roomId, space.id)
            }
        }
    }

    fun deleteForGood(thing: Thing) {
        viewModelScope.launch { thingRepository.deleteThing(key.householdId, thing) }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: TrashKey): TrashViewModel
    }
}
