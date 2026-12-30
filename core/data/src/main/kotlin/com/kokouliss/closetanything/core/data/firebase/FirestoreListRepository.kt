package com.kokouliss.closetanything.core.data.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.kokouliss.closetanything.core.domain.model.MAX_LIST_THINGS
import com.kokouliss.closetanything.core.domain.model.ThingList
import com.kokouliss.closetanything.core.domain.repository.ListRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class FirestoreListRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
) : ListRepository {

    private fun lists(householdId: String) = db.household(householdId).collection(Collections.LISTS)

    override fun observeLists(householdId: String): Flow<List<ThingList>> =
        lists(householdId).snapshots().map { snapshot ->
            snapshot.documents.mapNotNull { it.toThingList() }.sortedByDescending { it.createdAtMillis }
        }

    override suspend fun createList(householdId: String, name: String, thingIds: List<String>): String {
        val list = lists(householdId).document()
        list.set(
            mapOf(
                Fields.NAME to name,
                Fields.THING_IDS to thingIds.distinct().take(MAX_LIST_THINGS),
                Fields.CHECKED to emptyList<String>(),
                Fields.CREATED_BY_NAME to auth.requireUser().memberName,
                Fields.CREATED_AT to FieldValue.serverTimestamp(),
            ),
        ).logFailure("create list")
        return list.id
    }

    override suspend fun renameList(householdId: String, listId: String, name: String) {
        lists(householdId).document(listId).update(Fields.NAME, name).logFailure("rename list")
    }

    override suspend fun deleteList(householdId: String, listId: String) {
        lists(householdId).document(listId).delete().logFailure("delete list")
    }

    // Only what changes is sent, as a union or a removal, so two people ticking the same list at
    // the same time never undo each other. The rules refuse a list that grows past its limit.
    override suspend fun addThings(householdId: String, listId: String, thingIds: List<String>) {
        if (thingIds.isEmpty()) return
        lists(householdId).document(listId).update(Fields.THING_IDS, FieldValue.arrayUnion(*thingIds.toTypedArray())).logFailure("add to list")
    }

    override suspend fun removeThing(householdId: String, listId: String, thingId: String) {
        lists(householdId).document(listId)
            .update(Fields.THING_IDS, FieldValue.arrayRemove(thingId), Fields.CHECKED, FieldValue.arrayRemove(thingId))
            .logFailure("take off list")
    }

    override suspend fun setChecked(householdId: String, listId: String, thingId: String, checked: Boolean) {
        lists(householdId).document(listId)
            .update(Fields.CHECKED, if (checked) FieldValue.arrayUnion(thingId) else FieldValue.arrayRemove(thingId))
            .logFailure("tick on list")
    }

    override suspend fun uncheckAll(householdId: String, listId: String) {
        lists(householdId).document(listId).update(Fields.CHECKED, emptyList<String>()).logFailure("untick list")
    }
}
