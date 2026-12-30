package com.kokouliss.closetanything.feature.auth

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.core.content.pm.PackageInfoCompat
import com.kokouliss.closetanything.core.data.log.AppLog
import com.kokouliss.closetanything.core.ui.R as CoreR

/** Where a question or a fault goes. */
private const val SUPPORT_EMAIL = "info@anykind-apps.com"

/** The app's public page. The repository is private, so its download link says "Not found" to a friend. */
private const val APP_PAGE_URL = "https://anykind-apps.com/apps/closet-anything/"

/**
 * What the app keeps and how an account is deleted, in English and, after the anchor, in Greek.
 * Null until the page is on the site (checked 30 December 2026: not yet), and Settings shows no row
 * for it meanwhile. It will be https://anykind-apps.com/closet-anything-privacy/, like the siblings'.
 */
internal val PRIVACY_URL: String? = null

/**
 * The build number of the installed app: the number of the GitHub run that built it, "Build N" on
 * the Releases page. 1 for a build made on a computer.
 */
fun buildNumber(context: Context): Long =
    PackageInfoCompat.getLongVersionCode(context.packageManager.getPackageInfo(context.packageName, 0))

/**
 * Remembers which build the person last saw, so the "What's new" list shows once after an update.
 * A fresh install only records the build: there is nothing new to a first-time user.
 */
object WhatsNew {
    private const val PREFERENCES = "whats_new"
    private const val KEY_SEEN = "seen_build"

    fun isUnseen(context: Context): Boolean {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        val seen = preferences.getLong(KEY_SEEN, 0L)
        if (seen == 0L) {
            markSeen(context)
            return false
        }
        return seen < buildNumber(context)
    }

    fun markSeen(context: Context) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit { putLong(KEY_SEEN, buildNumber(context)) }
    }
}

/** What the last updates brought, one line each. Reached from the build row in Settings, and once by itself after an update. */
@Composable
fun WhatsNewDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.feature_auth_whats_new)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                stringArrayResource(R.array.feature_auth_whats_new_items).forEach {
                    Text("•  $it", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(CoreR.string.core_ui_close)) } },
    )
}

/** Opens [uri] in whatever app handles it, or says that none does. */
internal fun openUri(context: Context, uri: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri.toUri()))
    } catch (e: ActivityNotFoundException) {
        AppLog.w("Settings", "No app opens $uri")
        Toast.makeText(context, context.getString(R.string.feature_auth_no_app), Toast.LENGTH_SHORT).show()
    }
}

/** The privacy policy in the browser, at its Greek half when the app shows Greek. */
internal fun openPrivacy(context: Context, page: String) {
    val greek = context.resources.configuration.locales[0]?.language == "el"
    openUri(context, if (greek) "$page#el" else page)
}

/** A new email to the maker, with the build and the phone already in it, so a report says which build it is about. */
internal fun writeToUs(context: Context) {
    val body = context.getString(R.string.feature_auth_write_to_us_body, buildNumber(context), Build.VERSION.RELEASE, "${Build.MANUFACTURER} ${Build.MODEL}")
    val uri = "mailto:$SUPPORT_EMAIL".toUri()
    val send = Intent(Intent.ACTION_SENDTO, uri)
        .putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.feature_auth_write_to_us_subject))
        .putExtra(Intent.EXTRA_TEXT, body)
    try {
        context.startActivity(send)
    } catch (e: ActivityNotFoundException) {
        AppLog.w("Settings", "No mail app")
        Toast.makeText(context, context.getString(R.string.feature_auth_no_app), Toast.LENGTH_SHORT).show()
    }
}

/** The link to the app's page in a message, for a friend. */
internal fun shareApp(context: Context) {
    val text = context.getString(R.string.feature_auth_share_app_text, APP_PAGE_URL)
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, context.getString(R.string.feature_auth_share_app)))
}
