package com.kokouliss.closetanything.feature.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.kokouliss.closetanything.core.data.log.AppLog
import com.kokouliss.closetanything.core.ui.R as CoreR
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.BackButton
import com.kokouliss.closetanything.core.ui.component.ConfirmDialog
import com.kokouliss.closetanything.core.ui.component.EmptyState
import com.kokouliss.closetanything.core.ui.component.LoadingBox
import com.kokouliss.closetanything.core.ui.component.pageWidth
import com.kokouliss.closetanything.core.ui.component.shareFile
import com.kokouliss.closetanything.core.ui.theme.ClosetAnythingTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The end of the app's log file (see [AppLog]), with a way to share and clear it. */
@Composable
internal fun LogsRoute(onBack: () -> Unit) {
    val context = LocalContext.current
    // Null while the file is read. Bumping the version reads it again.
    var text by remember { mutableStateOf<String?>(null) }
    var version by remember { mutableIntStateOf(0) }
    LaunchedEffect(version) { text = withContext(Dispatchers.IO) { AppLog.tail() } }
    val shareTitle = stringResource(R.string.feature_auth_share_logs)
    LogsScreen(
        text = text,
        path = AppLog.file?.path.orEmpty(),
        onShare = { AppLog.file?.takeIf { it.exists() }?.let { shareFile(context, it, "text/plain", shareTitle) } },
        onClear = {
            AppLog.clear()
            version++
        },
        onBack = onBack,
    )
}

@Composable
internal fun LogsScreen(text: String?, path: String, onShare: () -> Unit, onClear: () -> Unit, onBack: () -> Unit) {
    val title = stringResource(R.string.feature_auth_logs)
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberScrollState()
    // The newest lines are at the end, so the screen opens there.
    LaunchedEffect(scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }
    val hasText = !text.isNullOrEmpty()
    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    IconButton(onClick = onShare, enabled = hasText) {
                        AppIcon(AppIcons.Share, stringResource(R.string.feature_auth_share_logs))
                    }
                    IconButton(onClick = { confirmClear = true }, enabled = hasText) {
                        AppIcon(AppIcons.Delete, stringResource(R.string.feature_auth_clear_logs))
                    }
                },
            )
        },
    ) { padding ->
        when {
            text == null -> LoadingBox(Modifier.padding(padding))
            text.isEmpty() -> EmptyState(
                title = stringResource(R.string.feature_auth_logs_empty_title),
                body = stringResource(R.string.feature_auth_logs_empty_body),
                modifier = Modifier.padding(padding),
            )
            else -> Column(Modifier.padding(padding).pageWidth().verticalScroll(scroll)) {
                Text(
                    stringResource(R.string.feature_auth_logs_location, path),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
                SelectionContainer {
                    Text(
                        text,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    )
                }
            }
        }
    }
    if (confirmClear) {
        ConfirmDialog(
            title = stringResource(R.string.feature_auth_clear_logs),
            text = stringResource(R.string.feature_auth_clear_logs_confirm_text),
            confirmLabel = stringResource(R.string.feature_auth_clear_logs),
            onConfirm = {
                confirmClear = false
                onClear()
            },
            onDismiss = { confirmClear = false },
        )
    }
}

@PreviewLightDark
@Composable
private fun LogsScreenPreview() {
    ClosetAnythingTheme {
        LogsScreen(
            text = "2026-12-17 00:21:49.123 I/App: Started 0.1.9 (build 9) on Android 15 (API 35), Google Pixel 8\n" +
                "2026-12-17 00:21:49.456 I/Auth: Signed in as abc123 via [google.com]\n" +
                "2026-12-17 00:21:52.001 W/Http: GET https://api.themoviedb.org/3/search/movie?api_key=***&query=dune: 401 in 240 ms\n",
            path = "/storage/emulated/0/Android/data/com.kokouliss.closetanything/files/logs/closet-anything.log",
            onShare = {},
            onClear = {},
            onBack = {},
        )
    }
}
