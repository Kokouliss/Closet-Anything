package com.kokouliss.closetanything

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import com.kokouliss.closetanything.core.data.log.AppLog
import com.kokouliss.closetanything.core.ui.settings.installedFromPlay
import com.kokouliss.closetanything.core.ui.settings.postponeRating
import com.kokouliss.closetanything.core.ui.settings.ratingAnswered
import com.kokouliss.closetanything.core.ui.settings.ratingDueNow
import com.kokouliss.closetanything.feature.auth.WhatsNew
import com.kokouliss.closetanything.feature.auth.WhatsNewDialog
import com.kokouliss.closetanything.feature.auth.buildNumber
import kotlin.coroutines.cancellation.CancellationException
import com.kokouliss.closetanything.feature.auth.R as AuthR

/**
 * What the app has to say when it opens, as one line at the foot of the first page instead of a dialog over
 * the rooms. Once after an update: the build it moved to, with What's new one tap away (also
 * under the build row in Settings). Otherwise, two weeks into using the app, a request to rate it:
 * letting the line go asks again in two weeks, three times at most; "Rate it" never asks again.
 * Only on a phone that got the app from Google Play, since only there is a listing to rate.
 */
@Composable
internal fun StartNotices(host: SnackbarHostState) {
    val context = LocalContext.current
    // Saved, so coming back to Home or turning the phone does not say it twice.
    var said by rememberSaveable { mutableStateOf(false) }
    var showWhatsNew by rememberSaveable { mutableStateOf(false) }
    val updated = stringResource(R.string.whats_new_updated, buildNumber(context))
    val whatsNew = stringResource(AuthR.string.feature_auth_whats_new)
    val ask = stringResource(R.string.rating_ask)
    val rate = stringResource(R.string.rating_rate)
    LaunchedEffect(Unit) {
        if (said) return@LaunchedEffect
        said = true
        if (WhatsNew.isUnseen(context)) {
            WhatsNew.markSeen(context)
            val result = host.showSnackbar(updated, actionLabel = whatsNew, withDismissAction = true, duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) showWhatsNew = true
        } else if (installedFromPlay(context) && ratingDueNow(context)) {
            try {
                val result = host.showSnackbar(ask, actionLabel = rate, withDismissAction = true, duration = SnackbarDuration.Long)
                if (result == SnackbarResult.ActionPerformed) {
                    ratingAnswered(context)
                    AppLog.i("Rating", "Went to rate")
                    context.openPlayListing()
                } else {
                    postponeRating(context)
                    AppLog.i("Rating", "Later")
                }
            } catch (e: CancellationException) {
                // Left Home before answering: the same as later.
                postponeRating(context)
                throw e
            }
        }
    }
    if (showWhatsNew) WhatsNewDialog(onDismiss = { showWhatsNew = false })
}

private fun Context.openPlayListing() {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri()))
    } catch (e: ActivityNotFoundException) {
        // No Play app after all: the listing in the browser, if there is one.
        try {
            startActivity(Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$packageName".toUri()))
        } catch (e: ActivityNotFoundException) {
            AppLog.w("Rating", "Nothing on this phone opens the Play listing", e)
        }
    }
}
