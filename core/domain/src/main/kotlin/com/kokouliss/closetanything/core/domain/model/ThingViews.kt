package com.kokouliss.closetanything.core.domain.model

// What the screens show of the things of a household: which are in their place, in the trash or
// away, and which answer a search. Decided here, in plain Kotlin, so that it can be tested.

/** How long the trash keeps a thing before it is deleted for good. */
const val TRASH_DAYS = 30

/** After this many days away, a lent thing is worth a reminder. */
const val LENT_LONG_DAYS = 30

private const val DAY_MILLIS = 24 * 60 * 60 * 1000L

val Thing.isTrashed: Boolean get() = trashedAtMillis != null

val Thing.isLent: Boolean get() = lentTo != null

/** The things that are in the house, not in the trash. */
fun List<Thing>.inPlace(): List<Thing> = filter { !it.isTrashed }

/** The trash, newest first. What was in a trashed box is not listed: it comes back with the box. */
fun List<Thing>.inTrash(): List<Thing> {
    val trashed = filter { it.isTrashed }
    val boxes = trashed.filter { it.isBox }.map { it.id }.toSet()
    return trashed.filter { it.boxId !in boxes }.sortedByDescending { it.trashedAtMillis }
}

/** What the trash has kept for [TRASH_DAYS] or longer: to be deleted for good. */
fun List<Thing>.expired(nowMillis: Long): List<Thing> =
    filter { thing -> thing.trashedAtMillis?.let { nowMillis - it >= TRASH_DAYS * DAY_MILLIS } == true }

/** Days until the trash lets go of this thing, at least 0. */
fun Thing.trashDaysLeft(nowMillis: Long): Int =
    (TRASH_DAYS - ((nowMillis - (trashedAtMillis ?: nowMillis)) / DAY_MILLIS)).toInt().coerceIn(0, TRASH_DAYS)

/** Whole days this thing has been away, or null when it is at home. */
fun Thing.lentDays(nowMillis: Long): Int? =
    if (isLent) ((nowMillis - (lentAtMillis ?: nowMillis)) / DAY_MILLIS).toInt().coerceAtLeast(0) else null

/** Things away for [LENT_LONG_DAYS] or longer, longest first: worth one line on the first page. */
fun List<Thing>.lentLong(nowMillis: Long): List<Thing> =
    inPlace().filter { (it.lentDays(nowMillis) ?: 0) >= LENT_LONG_DAYS }.sortedBy { it.lentAtMillis }

/** What narrows the Things page besides the words typed. */
data class ThingFilter(
    val ownerId: String? = null,
    val season: Season? = null,
    val lent: Boolean = false,
) {
    val isOn: Boolean get() = ownerId != null || season != null || lent
}

/** Where the typed words were found. */
enum class Match { NAME, NOTE, TAG }

/** A thing on the Things page. [match] is null when nothing was typed. */
data class Hit(val thing: Thing, val match: Match?)

/**
 * The things in their place that pass [filter] and hold [query] in their name, note or a tag,
 * whatever the accents and capitals. A blank query passes everything. Names that match come first.
 */
fun List<Thing>.find(query: String, filter: ThingFilter = ThingFilter()): List<Hit> {
    val words = query.trim().folded()
    return inPlace()
        .filter { thing ->
            (filter.ownerId == null || thing.ownerId == filter.ownerId) &&
                (filter.season == null || thing.season == filter.season) &&
                (!filter.lent || thing.isLent)
        }
        .mapNotNull { thing ->
            when {
                words.isEmpty() -> Hit(thing, null)
                words in thing.name.folded() -> Hit(thing, Match.NAME)
                thing.tags.any { words in it.folded() } -> Hit(thing, Match.TAG)
                thing.note?.folded()?.contains(words) == true -> Hit(thing, Match.NOTE)
                else -> null
            }
        }
        .sortedWith(compareBy<Hit> { it.match?.ordinal ?: 0 }.thenBy { it.thing.name.folded() })
}

/** Things in their place with the same name as [name], whatever the accents and capitals: "you already have one". */
fun List<Thing>.twins(name: String, exceptId: String? = null): List<Thing> {
    val wanted = name.trim().folded()
    if (wanted.isEmpty()) return emptyList()
    return inPlace().filter { it.id != exceptId && it.name.trim().folded() == wanted }
}

/** The tags the household already uses, most used first, for one-tap choices on the form. */
fun List<Thing>.knownTags(limit: Int = 12): List<String> =
    inPlace().flatMap { it.tags }.groupingBy { it }.eachCount().entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key.folded() })
        .take(limit).map { it.key }
