package com.kokouliss.closetanything.core.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ThingTest {
    private val room = Room("r1", "My room")
    private val space = Space("s1", "r1", "Under the bed")
    private val box = thing("b1", "Jewellery box", isBox = true)
    private val ring = thing("t1", "Ruby ring", boxId = "b1", tags = listOf("Gift", "Γάμος"))
    private val shoes = thing("t2", "Nike shoes", note = "Size 42, the black ones")

    private fun thing(id: String, name: String, isBox: Boolean = false, boxId: String? = null, note: String? = null, tags: List<String> = emptyList()) =
        Thing(id, name, "r1", "s1", boxId, isBox, note, 1, tags, null, "Panos", 0)

    @Test
    fun findIgnoresAccentsAndCaseAndSaysWhereItMatched() {
        val all = listOf(box, ring, shoes)
        assertThat(all.find("RUBY")).containsExactly(Hit(ring, Match.NAME))
        assertThat(all.find("black")).containsExactly(Hit(shoes, Match.NOTE))
        assertThat(all.find("γαμοσ")).containsExactly(Hit(ring, Match.TAG))
        // Nothing typed: everything, by name, with no match to name.
        assertThat(all.find("  ").map { it.thing }).containsExactly(box, shoes, ring).inOrder()
        assertThat(all.find("").map { it.match }.toSet()).containsExactly(null)
    }

    @Test
    fun namesThatMatchComeBeforeTagsAndNotes() {
        val scarf = thing("t3", "Scarf", note = "goes with the ruby ring")
        assertThat(listOf(scarf, ring).find("ruby").map { it.thing }).containsExactly(ring, scarf).inOrder()
    }

    @Test
    fun filtersNarrowByPersonSeasonAndLentAndLeaveOutTheTrash() {
        val coat = shoes.copy(id = "t4", name = "Coat", ownerId = "maria", season = Season.WINTER)
        val drill = shoes.copy(id = "t5", name = "Drill", lentTo = "Nikos", lentAtMillis = 0)
        val gone = shoes.copy(id = "t6", name = "Old hat", season = Season.WINTER, trashedAtMillis = 5)
        val all = listOf(ring, shoes, coat, drill, gone)
        assertThat(all.find("", ThingFilter(ownerId = "maria")).map { it.thing }).containsExactly(coat)
        assertThat(all.find("", ThingFilter(season = Season.WINTER)).map { it.thing }).containsExactly(coat)
        assertThat(all.find("", ThingFilter(lent = true)).map { it.thing }).containsExactly(drill)
        assertThat(all.find("hat")).isEmpty()
        assertThat(ThingFilter().isOn).isFalse()
        assertThat(ThingFilter(lent = true).isOn).isTrue()
    }

    @Test
    fun theTrashKeepsThirtyDaysAndABoxBringsItsContentsBack() {
        val day = 24 * 60 * 60 * 1000L
        val oldBox = box.copy(trashedAtMillis = 0)
        val inOldBox = ring.copy(trashedAtMillis = 0)
        val fresh = shoes.copy(trashedAtMillis = 29 * day)
        val all = listOf(oldBox, inOldBox, fresh)
        assertThat(all.inPlace()).isEmpty()
        // Newest first, and what was in the trashed box is not listed on its own.
        assertThat(all.inTrash()).containsExactly(fresh, oldBox).inOrder()
        assertThat(all.expired(30 * day)).containsExactly(oldBox, inOldBox)
        assertThat(all.expired(30 * day - 1)).isEmpty()
        assertThat(fresh.trashDaysLeft(30 * day)).isEqualTo(29)
        assertThat(oldBox.trashDaysLeft(45 * day)).isEqualTo(0)
    }

    @Test
    fun aLentThingCountsItsDaysAwayAndAMonthIsWorthALine() {
        val day = 24 * 60 * 60 * 1000L
        val drill = shoes.copy(id = "t5", name = "Drill", lentTo = "Nikos", lentAtMillis = 0)
        val book = shoes.copy(id = "t7", name = "Book", lentTo = "Eleni", lentAtMillis = 20 * day)
        assertThat(shoes.lentDays(40 * day)).isNull()
        assertThat(drill.lentDays(40 * day)).isEqualTo(40)
        assertThat(listOf(shoes, book, drill).lentLong(40 * day)).containsExactly(drill)
        assertThat(listOf(drill.copy(trashedAtMillis = 1)).lentLong(40 * day)).isEmpty()
    }

    @Test
    fun twinsAreThingsWithTheSameNameAndKnownTagsComeMostUsedFirst() {
        val all = listOf(box, ring, shoes, shoes.copy(id = "t8", name = "nike SHOES ", tags = listOf("Gift", "sport")))
        assertThat(all.twins("Nike Shoes", exceptId = "t2").map { it.id }).containsExactly("t8")
        assertThat(all.twins(" ")).isEmpty()
        assertThat(all.knownTags()).containsExactly("Gift", "sport", "Γάμος").inOrder()
    }

    @Test
    fun locationReadsFromTheRoomDownAndSkipsWhatIsMissing() {
        assertThat(ring.locationIn(listOf(room), listOf(space), listOf(box))).containsExactly("My room", "Under the bed", "Jewellery box").inOrder()
        assertThat(shoes.locationIn(emptyList(), listOf(space), emptyList())).containsExactly("Under the bed")
    }

    @Test
    fun tagsAreTrimmedDedupedAndCapped() {
        assertThat(parseTags(" winter, Winter ,, gift ")).containsExactly("winter", "gift").inOrder()
        assertThat(parseTags((1..20).joinToString(",") { "t$it" })).hasSize(MAX_TAGS)
    }
}
