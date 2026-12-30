package com.kokouliss.closetanything.core.ui.settings

import android.content.Context
import android.os.Build
import androidx.core.content.edit

private const val PREFERENCES = "rating"
private const val KEY_SINCE = "since"
private const val KEY_POSTPONED = "postponed"
private const val KEY_ANSWERED = "answered"
private const val DAY_MILLIS = 24 * 60 * 60 * 1000L

/** Days of use before the app asks for a rating, and again after a "Later". */
const val RATING_AFTER_DAYS = 14

/** After this many "Later", the app stops asking. */
const val RATING_MAX_ASKS = 3

/** Whether to ask now: not answered yet, postponed fewer than [RATING_MAX_ASKS] times, and [RATING_AFTER_DAYS] since [sinceMillis]. */
fun ratingDue(sinceMillis: Long, postponed: Int, answered: Boolean, nowMillis: Long): Boolean =
    !answered && postponed < RATING_MAX_ASKS && sinceMillis > 0 && nowMillis - sinceMillis >= RATING_AFTER_DAYS * DAY_MILLIS

/** Remembers the first opening, then says whether the rating prompt is due now. */
fun ratingDueNow(context: Context, nowMillis: Long = System.currentTimeMillis()): Boolean {
    val prefs = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
    if (prefs.getLong(KEY_SINCE, 0L) == 0L) prefs.edit { putLong(KEY_SINCE, nowMillis) }
    return ratingDue(prefs.getLong(KEY_SINCE, nowMillis), prefs.getInt(KEY_POSTPONED, 0), prefs.getBoolean(KEY_ANSWERED, false), nowMillis)
}

/** "Later": the app asks again after [RATING_AFTER_DAYS], [RATING_MAX_ASKS] times in all. */
fun postponeRating(context: Context, nowMillis: Long = System.currentTimeMillis()) {
    val prefs = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
    prefs.edit {
        putLong(KEY_SINCE, nowMillis)
        putInt(KEY_POSTPONED, prefs.getInt(KEY_POSTPONED, 0) + 1)
    }
}

/** The person went to rate the app: it never asks again. */
fun ratingAnswered(context: Context) {
    context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit { putBoolean(KEY_ANSWERED, true) }
}

/** True when Google Play installed this app: only then is there a listing to rate. */
fun installedFromPlay(context: Context): Boolean {
    val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.getInstallerPackageName(context.packageName)
    }
    return installer == "com.android.vending"
}
