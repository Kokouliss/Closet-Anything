package com.kokouliss.closetanything.core.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ThingListTest {
    private val rooms = listOf(Room("r1", "Hall"), Room("r2", "Bedroom"))
    private val spaces = listOf(Space("s1", "r1", "Shoe rack"), Space("s2", "r2", "Wardrobe"), Space("s3", "r2", "Chest"))

    private fun thing(id: String, name: String, roomId: String, spaceId: String, boxId: String? = null, isBox: Boolean = false, quantity: Int = 1) =
        Thing(id, name, roomId, spaceId, boxId, isBox, null, quantity, emptyList(), null, "Panos", 0)

    private val box = thing("b1", "Winter box", "r2", "s2", isBox = true)
    private val boots = thing("t1", "Boots", "r1", "s1")
    private val scarf = thing("t2", "Scarf", "r2", "s2", boxId = "b1")
    private val gloves = thing("t3", "Gloves", "r2", "s2", boxId = "b1", quantity = 2)
    private val coat = thing("t4", "Coat", "r2", "s2")
    private val socks = thing("t5", "Socks", "r2", "s3")
    private val all = listOf(box, boots, scarf, gloves, coat, socks)
    private val list = ThingList("l1", "Ski trip", listOf("t1", "t2", "t3", "t4", "t5", "gone"), setOf("t1"), "Panos", 0)

    @Test
    fun theWalkGoesThroughEachPlaceOnceRoomByRoom() {
        val stops = list.walk(all, rooms, spaces)
        assertThat(stops.map { it.path }).containsExactly(
            listOf("Bedroom", "Chest"),
            listOf("Bedroom", "Wardrobe"),
            listOf("Bedroom", "Wardrobe", "Winter box"),
            listOf("Hall", "Shoe rack"),
        ).inOrder()
        assertThat(stops[2].things).containsExactly(gloves, scarf).inOrder()
    }

    @Test
    fun aThingThatWasDeletedOrTrashedLeavesTheWalkAndTheCount() {
        val trashed = all.map { if (it.id == "t5") it.copy(trashedAtMillis = 1) else it }
        assertThat(list.walk(trashed, rooms, spaces).flatMap { it.things }.map { it.id }).containsExactly("t4", "t3", "t2", "t1").inOrder()
        assertThat(list.progress(trashed)).isEqualTo(1 to 4)
        assertThat(list.progress(all)).isEqualTo(1 to 5)
    }

    @Test
    fun aListIsDoneWhenEverythingOnItIsTickedAndNeverWhenEmpty() {
        assertThat(list.isDone(all)).isFalse()
        assertThat(list.copy(checked = setOf("t1", "t2", "t3", "t4", "t5")).isDone(all)).isTrue()
        assertThat(list.copy(thingIds = emptyList()).isDone(all)).isFalse()
    }

    @Test
    fun theTextNamesEachPlaceAndMarksWhatIsTicked() {
        val text = list.asText(list.walk(all, rooms, spaces), " › ")
        assertThat(text).startsWith("Ski trip\n\nBedroom › Chest\n[ ] Socks\n\nBedroom › Wardrobe\n[ ] Coat")
        assertThat(text).contains("Bedroom › Wardrobe › Winter box\n[ ] Gloves ×2\n[ ] Scarf")
        assertThat(text).endsWith("Hall › Shoe rack\n[x] Boots")
    }
}
