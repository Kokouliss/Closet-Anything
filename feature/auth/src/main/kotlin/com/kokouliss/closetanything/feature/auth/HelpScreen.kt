package com.kokouliss.closetanything.feature.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.kokouliss.closetanything.core.ui.component.BackButton
import com.kokouliss.closetanything.core.ui.component.pageWidth
import com.kokouliss.closetanything.core.ui.theme.ClosetAnythingTheme

/** Each question with its answer, in the order a new person meets them. The answers name the app's own buttons, so change both together. */
private val Questions = listOf(
    R.string.feature_auth_help_q_add to R.string.feature_auth_help_a_add,
    R.string.feature_auth_help_q_find to R.string.feature_auth_help_a_find,
    R.string.feature_auth_help_q_box to R.string.feature_auth_help_a_box,
    R.string.feature_auth_help_q_label to R.string.feature_auth_help_a_label,
    R.string.feature_auth_help_q_lent to R.string.feature_auth_help_a_lent,
    R.string.feature_auth_help_q_list to R.string.feature_auth_help_a_list,
    R.string.feature_auth_help_q_deleted to R.string.feature_auth_help_a_deleted,
    R.string.feature_auth_help_q_join to R.string.feature_auth_help_a_join,
    R.string.feature_auth_help_q_stored to R.string.feature_auth_help_a_stored,
    R.string.feature_auth_help_q_wrong to R.string.feature_auth_help_a_wrong,
)

/** All of it on one page, open: ten short answers read faster than ten rows to tap. */
@Composable
internal fun HelpScreen(onBack: () -> Unit) {
    val title = stringResource(R.string.feature_auth_help)
    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        topBar = { TopAppBar(title = { Text(title) }, navigationIcon = { BackButton(onBack) }) },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .pageWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
        ) {
            Questions.forEach { (question, answer) ->
                Text(
                    stringResource(question),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 24.dp).semantics { heading() },
                )
                Text(
                    stringResource(answer),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun HelpScreenPreview() {
    ClosetAnythingTheme { HelpScreen(onBack = {}) }
}
