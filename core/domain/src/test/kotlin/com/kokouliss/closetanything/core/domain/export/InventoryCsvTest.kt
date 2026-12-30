package com.kokouliss.closetanything.core.domain.export

import com.google.common.truth.Truth.assertThat
import com.kokouliss.closetanything.core.domain.model.Room
import com.kokouliss.closetanything.core.domain.model.Season
import com.kokouliss.closetanything.core.domain.model.Space
import com.kokouliss.closetanything.core.domain.model.Thing
import org.junit.Test

class InventoryCsvTest {
    private val header = listOf("Thing", "Quantity", "Room", "Space", "Box", "Whose", "Season", "Tags", "Note", "Lent to")
    private val rooms = listOf(Room("r1", "Hall"))
    private val spaces = listOf(Space("s1", "r1", "Shoe rack"))

    private fun thing(id: String, name: String, isBox: Boolean = false, boxId: String? = null) =
        Thing(id, name, "r1", "s1", boxId, isBox, null, 1, emptyList(), null, "Panos", 0)

    private fun csv(things: List<Thing>) =
        InventoryCsv.of(things, rooms, spaces, header, memberName = { if (it == "u1") "Maria" else null }, seasonName = { it.name.lowercase() })

    @Test
    fun oneRowPerThingWithItsPlaceAndBoxesAsAColumn() {
        val box = thing("b1", "Winter box", isBox = true)
        val boots = thing("t1", "Boots", boxId = "b1").copy(quantity = 2, ownerId = "u1", season = Season.WINTER, tags = listOf("ski", "gift"), lentTo = "Nikos")
        val lines = csv(listOf(box, boots, thing("t2", "Old hat").copy(trashedAtMillis = 1))).removePrefix("\uFEFF").split("\r\n")
        assertThat(lines).containsExactly(
            "Thing,Quantity,Room,Space,Box,Whose,Season,Tags,Note,Lent to",
            "Boots,2,Hall,Shoe rack,Winter box,Maria,winter,\"ski, gift\",,Nikos",
        ).inOrder()
    }

    @Test
    fun cellsWithCommasQuotesAndFormulasAreMadeSafe() {
        assertThat(InventoryCsv.cell("plain")).isEqualTo("plain")
        assertThat(InventoryCsv.cell("a, b")).isEqualTo("\"a, b\"")
        assertThat(InventoryCsv.cell("say \"hi\"")).isEqualTo("\"say \"\"hi\"\"\"")
        assertThat(InventoryCsv.cell("=SUM(A1)")).isEqualTo("'=SUM(A1)")
        assertThat(csv(emptyList())).startsWith("\uFEFF")
    }
}
