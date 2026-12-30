package com.kokouliss.closetanything.core.domain.model

/**
 * What a printed label says: which space, or which box, it is stuck on. The QR code holds [toLink].
 *
 * The link uses the app's own scheme, so nothing printed depends on a web address, and it starts
 * with a version: paper already printed cannot be updated, so a change of format gets a new number
 * and the app goes on reading this one. Keep the scheme and host in step with the intent filter in
 * app/src/main/AndroidManifest.xml.
 */
data class Label(val householdId: String, val spaceId: String, val boxId: String? = null) {

    fun toLink(): String = listOfNotNull(PREFIX + householdId, spaceId, boxId).joinToString("/")

    companion object {
        private const val PREFIX = "closetanything://l/1/"

        /** Database ids only: letters and digits. Anything else in a scanned code is not a label. */
        private val ID = Regex("[A-Za-z0-9]{1,64}")

        /** The label inside a scanned code or a tapped link, or null when [text] is something else. */
        fun fromLink(text: String): Label? {
            val parts = text.trim().takeIf { it.startsWith(PREFIX) }?.removePrefix(PREFIX)?.split('/') ?: return null
            if (parts.size !in 2..3 || !parts.all(ID::matches)) return null
            return Label(parts[0], parts[1], parts.getOrNull(2))
        }
    }
}

/** What opened the app from outside: a tapped invite link or a scanned label. */
sealed interface Arrival {
    data class Invite(val code: String) : Arrival
    data class Scanned(val label: Label) : Arrival

    companion object {
        /** Reads a link that came from outside the app. Null when it is neither. */
        fun from(link: String): Arrival? =
            InviteCode.fromLink(link)?.let(::Invite) ?: Label.fromLink(link)?.let(::Scanned)
    }
}
