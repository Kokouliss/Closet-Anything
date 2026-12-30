package com.kokouliss.closetanything.core.domain.repository

import com.kokouliss.closetanything.core.domain.model.ThingList
import kotlinx.coroutines.flow.Flow

/** The lists of a household: things gathered for a trip, a change of season or a clear-out. */
interface ListRepository {
    /** Newest first. */
    fun observeLists(householdId: String): Flow<List<ThingList>>

    /** Returns the id of the new list. */
    suspend fun createList(householdId: String, name: String, thingIds: List<String> = emptyList()): String
    suspend fun renameList(householdId: String, listId: String, name: String)
    suspend fun deleteList(householdId: String, listId: String)

    /** Things already on the list stay once. */
    suspend fun addThings(householdId: String, listId: String, thingIds: List<String>)
    suspend fun removeThing(householdId: String, listId: String, thingId: String)
    suspend fun setChecked(householdId: String, listId: String, thingId: String, checked: Boolean)
    suspend fun uncheckAll(householdId: String, listId: String)
}
