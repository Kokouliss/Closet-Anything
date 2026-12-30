package com.kokouliss.closetanything.core.domain.repository

import com.kokouliss.closetanything.core.domain.model.ImageData
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.ThingDraft
import kotlinx.coroutines.flow.Flow

interface ThingRepository {
    /** Every thing of the household, boxes and the trash included. */
    fun observeThings(householdId: String): Flow<List<Thing>>

    /** Returns the id of the new thing. [boxId] is the box it goes into, if any; a box never goes into a box. */
    suspend fun createThing(householdId: String, draft: ThingDraft, roomId: String, spaceId: String, boxId: String?, isBox: Boolean): String

    /** [thing] is the thing as it was, so that only what changed is written. */
    suspend fun updateThing(householdId: String, thing: Thing, draft: ThingDraft)

    /** [to] is who has it now, or null when it is back. */
    suspend fun lendThing(householdId: String, thingId: String, to: String?)

    /** To the trash, where it stays for 30 days. A box takes its contents along. */
    suspend fun trashThing(householdId: String, thing: Thing)

    /** Out of the trash, back to its place. With a [spaceId], into that space instead, for a thing whose place is gone. */
    suspend fun restoreThing(householdId: String, thing: Thing, roomId: String? = null, spaceId: String? = null)

    /** Puts [thing] in another space, or into or out of a box. A box takes its contents along. */
    suspend fun moveThing(householdId: String, thing: Thing, roomId: String, spaceId: String, boxId: String?)

    /** For good, with its photo. A box is deleted together with its contents. */
    suspend fun deleteThing(householdId: String, thing: Thing)

    /** [photoUri] is a content URI the app may read. The picture is shrunk before it is stored. */
    suspend fun setPhoto(householdId: String, thingId: String, photoUri: String)

    suspend fun removePhoto(householdId: String, thingId: String)

    /** The full-size photo, or null when the thing has none or it is not available offline. */
    suspend fun loadPhoto(householdId: String, thingId: String): ImageData?
}
