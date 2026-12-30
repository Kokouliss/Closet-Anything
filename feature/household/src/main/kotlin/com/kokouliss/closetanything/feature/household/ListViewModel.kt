package com.kokouliss.closetanything.feature.household

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kokouliss.closetanything.core.domain.model.MAX_LIST_THINGS
import com.kokouliss.closetanything.core.domain.model.Stop
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.ThingList
import com.kokouliss.closetanything.core.domain.model.inPlace
import com.kokouliss.closetanything.core.domain.model.locationIn
import com.kokouliss.closetanything.core.domain.model.progress
import com.kokouliss.closetanything.core.domain.model.walk
import com.kokouliss.closetanything.core.domain.repository.ListRepository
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

internal sealed interface ListUiState {
    data object Loading : ListUiState

    /** The list was deleted, or access to the household ended. The screen closes itself. */
    data object Gone : ListUiState

    data class Ready(
        val list: ThingList,
        /** The list as a walk through the house: one stop per place. */
        val stops: List<Stop>,
        val ticked: Int,
        val total: Int,
        /** Everything that can go on a list, with where it is, for the "Add things" sheet. */
        val things: List<Thing> = emptyList(),
        val places: Map<String, String> = emptyMap(),
    ) : ListUiState {
        /** Something is on the list and all of it is ticked. */
        val done: Boolean get() = total > 0 && ticked == total
    }
}

@HiltViewModel(assistedFactory = ListViewModel.Factory::class)
internal class ListViewModel @AssistedInject constructor(
    @Assisted private val key: ListKey,
    private val listRepository: ListRepository,
    thingRepository: ThingRepository,
    placeRepository: PlaceRepository,
) : ViewModel() {

    val uiState: StateFlow<ListUiState> = combine(
        listRepository.observeLists(key.householdId),
        thingRepository.observeThings(key.householdId),
        placeRepository.observeRooms(key.householdId),
        placeRepository.observeSpaces(key.householdId),
    ) { lists, all, rooms, spaces ->
        val list = lists.firstOrNull { it.id == key.listId } ?: return@combine ListUiState.Gone
        val things = all.inPlace()
        val (ticked, total) = list.progress(things)
        ListUiState.Ready(
            list = list,
            stops = list.walk(things, rooms, spaces),
            ticked = ticked,
            total = total,
            things = things.filter { !it.isBox },
            places = things.associate { it.id to it.locationIn(rooms, spaces, things).asPath() },
        )
    }.catch { emit(ListUiState.Gone) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListUiState.Loading)

    private val list: ThingList? get() = (uiState.value as? ListUiState.Ready)?.list

    fun setChecked(thingId: String, checked: Boolean) {
        viewModelScope.launch { listRepository.setChecked(key.householdId, key.listId, thingId, checked) }
    }

    fun uncheckAll() {
        viewModelScope.launch { listRepository.uncheckAll(key.householdId, key.listId) }
    }

    fun rename(name: String) {
        viewModelScope.launch { listRepository.renameList(key.householdId, key.listId, name) }
    }

    /** Puts a thing on the list or takes it off. A full list takes no more. */
    fun setOnList(thingId: String, onList: Boolean) {
        val list = list ?: return
        viewModelScope.launch {
            when {
                !onList -> listRepository.removeThing(key.householdId, key.listId, thingId)
                thingId !in list.thingIds && list.thingIds.size < MAX_LIST_THINGS -> listRepository.addThings(key.householdId, key.listId, listOf(thingId))
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: ListKey): ListViewModel
    }
}
