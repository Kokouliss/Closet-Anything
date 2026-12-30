package com.kokouliss.closetanything.feature.household

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kokouliss.closetanything.core.domain.model.Label
import com.kokouliss.closetanything.core.domain.model.Member
import com.kokouliss.closetanything.core.domain.model.Room
import com.kokouliss.closetanything.core.domain.model.Space
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.inPlace
import com.kokouliss.closetanything.core.domain.repository.HouseholdRepository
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

internal sealed interface SpaceUiState {
    data object Loading : SpaceUiState

    /** The space or box was deleted, or access to the household ended. The screen closes itself. */
    data object Gone : SpaceUiState

    data class Ready(
        val householdId: String,
        val room: Room?,
        val space: Space,
        /** The box whose contents are shown, or null for the space itself. */
        val box: Thing?,
        /** The things shown: the box's contents, or the space's things and boxes outside any box. */
        val things: List<Thing>,
        /** How many things each box on this page holds, by box id. */
        val boxCounts: Map<String, Int>,
        val members: List<Member>,
    ) : SpaceUiState {
        val title: String get() = box?.name ?: space.name

        /** Where this is, from the room down to the space, and the box when inside one. */
        val path: List<String> get() = listOfNotNull(room?.name, space.name.takeIf { box != null })

        /** What a label stuck on this place says. */
        val label: Label get() = Label(householdId, space.id, box?.id)
    }
}

@HiltViewModel(assistedFactory = SpaceViewModel.Factory::class)
internal class SpaceViewModel @AssistedInject constructor(
    @Assisted private val key: SpaceKey,
    private val placeRepository: PlaceRepository,
    private val thingRepository: ThingRepository,
    householdRepository: HouseholdRepository,
) : ViewModel() {

    /** Everything, the trash included: Undo needs the thing that just went there. */
    private var allThings: List<Thing> = emptyList()

    // Losing access ends these streams with an error, which reads as "gone".
    val uiState: StateFlow<SpaceUiState> = combine(
        placeRepository.observeRooms(key.householdId),
        placeRepository.observeSpaces(key.householdId),
        thingRepository.observeThings(key.householdId),
        householdRepository.observeHousehold(key.householdId),
    ) { rooms, spaces, all, household ->
        allThings = all
        val things = all.inPlace()
        // A box is found by its own id: it may have moved since the page was opened or its label printed.
        val box = key.boxId?.let { boxId -> things.firstOrNull { it.id == boxId } ?: return@combine SpaceUiState.Gone }
        val space = spaces.firstOrNull { it.id == (box?.spaceId ?: key.spaceId) }
        if (space == null || household == null) return@combine SpaceUiState.Gone
        SpaceUiState.Ready(
            householdId = key.householdId,
            room = rooms.firstOrNull { it.id == space.roomId },
            space = space,
            box = box,
            things = if (box != null) things.filter { it.boxId == box.id } else things.filter { it.spaceId == space.id && it.boxId == null },
            boxCounts = things.filter { it.boxId != null }.groupingBy { it.boxId.orEmpty() }.eachCount(),
            members = household.members,
        )
    }.catch { emit(SpaceUiState.Gone) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SpaceUiState.Loading)

    fun renameSpace(name: String) {
        viewModelScope.launch { placeRepository.renameSpace(key.householdId, key.spaceId, name) }
    }

    /** The space goes for good and what was in it goes to the trash. Awaited: the page closes right after, and the write must not go with it. */
    suspend fun deleteSpace() = placeRepository.deleteSpace(key.householdId, key.spaceId)

    /** Takes a thing back out of the trash, to where it was. */
    fun restore(thingId: String) {
        val thing = allThings.firstOrNull { it.id == thingId } ?: return
        viewModelScope.launch { thingRepository.restoreThing(key.householdId, thing) }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: SpaceKey): SpaceViewModel
    }
}
