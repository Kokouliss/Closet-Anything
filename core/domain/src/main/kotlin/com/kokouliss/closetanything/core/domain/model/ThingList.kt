package com.kokouliss.closetanything.core.domain.model

/**
 * Things gathered for one job: a trip, a change of season, a clear-out. The list does not copy the
 * things, it points at them, so it always knows where each one is now.
 */
data class ThingList(
    val id: String,
    val name: String,
    val thingIds: List<String>,
    /** The things already taken out, by id. */
    val checked: Set<String>,
    val createdByName: String,
    val createdAtMillis: Long,
)

/** The most things on one list. The security rules enforce the same, so a list document stays small. */
const val MAX_LIST_THINGS = 300

/** One stop on the way through the house: a place, from the room down, and what to take there. */
data class Stop(val path: List<String>, val things: List<Thing>)

/** The things of the list that still exist and are not in the trash. */
fun ThingList.present(things: List<Thing>): List<Thing> {
    val byId = things.inPlace().associateBy { it.id }
    return thingIds.mapNotNull { byId[it] }
}

/**
 * The list as a walk through the house: one stop per place, rooms and places by name, so nobody
 * goes back into a room twice. Things in a box stop at the box.
 */
fun ThingList.walk(things: List<Thing>, rooms: List<Room>, spaces: List<Space>): List<Stop> =
    present(things)
        .groupBy { it.locationIn(rooms, spaces, things) }
        .map { (path, here) -> Stop(path, here.sortedBy { it.name.folded() }) }
        .sortedBy { stop -> stop.path.joinToString("\u0000") { it.folded() } }

/** How many of the list's things are ticked, and how many there are. */
fun ThingList.progress(things: List<Thing>): Pair<Int, Int> {
    val present = present(things)
    return present.count { it.id in checked } to present.size
}

/** True when there is something on the list and all of it is ticked. */
fun ThingList.isDone(things: List<Thing>): Boolean = progress(things).let { (ticked, all) -> all > 0 && ticked == all }

/**
 * The list as plain text, for a message or another list app: its name, then each stop with its
 * things. [separator] joins the parts of a place, for example " › ".
 */
fun ThingList.asText(stops: List<Stop>, separator: String): String = buildString {
    appendLine(name)
    stops.forEach { stop ->
        appendLine()
        appendLine(stop.path.joinToString(separator))
        stop.things.forEach { thing ->
            append(if (thing.id in checked) "[x] " else "[ ] ").append(thing.name)
            if (thing.quantity > 1) append(" ×").append(thing.quantity)
            appendLine()
        }
    }
}.trimEnd()
