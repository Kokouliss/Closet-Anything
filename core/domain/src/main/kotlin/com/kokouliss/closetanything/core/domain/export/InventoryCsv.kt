package com.kokouliss.closetanything.core.domain.export

import com.kokouliss.closetanything.core.domain.model.Room
import com.kokouliss.closetanything.core.domain.model.Season
import com.kokouliss.closetanything.core.domain.model.Space
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.folded
import com.kokouliss.closetanything.core.domain.model.inPlace

/**
 * Everything in a household as a CSV file that a spreadsheet opens: one row per thing, with where
 * it is. The file name carries the version of the columns, so a later change gets a new number.
 */
object InventoryCsv {
    const val FILE_NAME = "closet-anything-v1.csv"

    /** How many columns [header] must name: thing, quantity, room, space, box, whose, season, tags, note, lent to. */
    const val COLUMNS = 10

    fun of(
        things: List<Thing>,
        rooms: List<Room>,
        spaces: List<Space>,
        header: List<String>,
        memberName: (String) -> String?,
        seasonName: (Season) -> String,
    ): String {
        require(header.size == COLUMNS) { "The header names ${header.size} columns, not $COLUMNS" }
        val all = things.inPlace()
        val roomNames = rooms.associate { it.id to it.name }
        val spaceNames = spaces.associate { it.id to it.name }
        val boxNames = all.filter { it.isBox }.associate { it.id to it.name }
        val rows = all.filter { !it.isBox }
            .map { thing ->
                listOf(
                    thing.name,
                    thing.quantity.toString(),
                    roomNames[thing.roomId].orEmpty(),
                    spaceNames[thing.spaceId].orEmpty(),
                    thing.boxId?.let(boxNames::get).orEmpty(),
                    thing.ownerId?.let(memberName).orEmpty(),
                    thing.season?.let(seasonName).orEmpty(),
                    thing.tags.joinToString(", "),
                    thing.note.orEmpty(),
                    thing.lentTo.orEmpty(),
                )
            }
            .sortedWith(compareBy({ it[2].folded() }, { it[3].folded() }, { it[4].folded() }, { it[0].folded() }))
        // A byte order mark first: without it a spreadsheet reads Greek as the wrong letters.
        return "\uFEFF" + (listOf(header) + rows).joinToString("\r\n") { row -> row.joinToString(",", transform = ::cell) }
    }

    /** One cell, in quotes when it holds a comma, a quote or a line break. A leading = + - @ is defused, so a spreadsheet never runs a name as a formula. */
    internal fun cell(text: String): String {
        val safe = if (text.firstOrNull() in setOf('=', '+', '-', '@')) "'$text" else text
        return if (safe.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"" + safe.replace("\"", "\"\"") + "\"" else safe
    }
}
