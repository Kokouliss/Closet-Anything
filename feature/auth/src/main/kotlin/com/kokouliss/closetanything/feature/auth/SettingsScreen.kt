package com.kokouliss.closetanything.feature.auth

import android.content.Context
import androidx.activity.compose.LocalActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kokouliss.closetanything.core.domain.model.User
import com.kokouliss.closetanything.core.ui.component.AnyKindWordmark
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.BackButton
import com.kokouliss.closetanything.core.ui.component.ChoiceRow
import com.kokouliss.closetanything.core.ui.component.ConfirmDialog
import com.kokouliss.closetanything.core.ui.component.SettingRow
import com.kokouliss.closetanything.core.ui.component.SwitchRow
import com.kokouliss.closetanything.core.ui.component.TextInputDialog
import com.kokouliss.closetanything.core.ui.component.pageWidth
import com.kokouliss.closetanything.core.ui.settings.animationsOff
import com.kokouliss.closetanything.core.ui.settings.saveAnimationsOff
import com.kokouliss.closetanything.core.ui.theme.ClosetAnythingTheme
import kotlinx.coroutines.launch

/**
 * Language tag to the language's own name, which is not translated. Keep in step with the
 * values-xx folders and with app/src/main/res/xml/locales_config.xml.
 */
private val Languages = listOf("en" to "English", "el" to "Ελληνικά")

/** The tag that means "follow the phone's language". */
private const val SYSTEM_LANGUAGE = ""

/** The choices under Appearance: an AppCompatDelegate night mode and its label. */
private val NightModes = listOf(
    AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM to R.string.feature_auth_same_as_phone,
    AppCompatDelegate.MODE_NIGHT_NO to R.string.feature_auth_appearance_light,
    AppCompatDelegate.MODE_NIGHT_YES to R.string.feature_auth_appearance_dark,
)

@Composable
internal fun SettingsRoute(
    onBack: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenHelp: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    nameViewModel: NameViewModel = hiltViewModel(),
) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    val nameState by nameViewModel.state.collectAsStateWithLifecycle()
    val deleteState by viewModel.deleteState.collectAsStateWithLifecycle()
    val verificationSent by viewModel.verificationSent.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()
    // Kept here as well: a choice that looks the same as before, such as Light on a light phone,
    // does not restart the activity.
    var nightMode by remember { mutableIntStateOf(AppCompatDelegate.getDefaultNightMode()) }
    var animationsOff by remember { mutableStateOf(animationsOff(context)) }
    SettingsScreen(
        user = user,
        // Not observed: choosing a language restarts the activity, which reads this again.
        languageTag = AppCompatDelegate.getApplicationLocales()[0]?.language ?: SYSTEM_LANGUAGE,
        nightMode = nightMode,
        onLanguageChange = { tag -> AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag)) },
        onNightModeChange = { mode ->
            nightMode = mode
            saveNightMode(context, mode)
        },
        animationsOff = animationsOff,
        onAnimationsOffChange = { off ->
            animationsOff = off
            saveAnimationsOff(context, off)
        },
        onSignOut = viewModel::signOut,
        deleteState = deleteState,
        onDeleteAccount = {
            scope.launch {
                // Google's account sheet stands in for "are you sure it is you": Firebase wants a
                // fresh sign-in before it deletes an account.
                val result = activity?.let { requestGoogleIdToken(it) }
                if (result != GoogleSignInResult.Cancelled) viewModel.deleteAccount((result as? GoogleSignInResult.Success)?.idToken)
            }
        },
        onDeleteWithPassword = viewModel::deleteAccountWithPassword,
        verificationSent = verificationSent,
        onSendVerification = viewModel::sendVerificationEmail,
        build = buildNumber(context),
        onOpenHelp = onOpenHelp,
        onShareApp = { shareApp(context) },
        onWriteToUs = { writeToUs(context) },
        onOpenPrivacy = PRIVACY_URL?.let { page -> { openPrivacy(context, page) } },
        onOpenLogs = onOpenLogs,
        onBack = onBack,
        onChangeName = nameViewModel::open,
    )
    NameDialog(nameState, user?.name, onSave = nameViewModel::save, onClose = nameViewModel::close)
}

@Composable
internal fun SettingsScreen(
    user: User?,
    languageTag: String,
    nightMode: Int,
    onLanguageChange: (String) -> Unit,
    onNightModeChange: (Int) -> Unit,
    animationsOff: Boolean,
    onAnimationsOffChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    deleteState: DeleteState,
    onDeleteAccount: () -> Unit,
    onDeleteWithPassword: (String) -> Unit,
    verificationSent: Boolean,
    onSendVerification: () -> Unit,
    build: Long,
    onOpenHelp: () -> Unit,
    onShareApp: () -> Unit,
    onWriteToUs: () -> Unit,
    onOpenPrivacy: (() -> Unit)?,
    onOpenLogs: () -> Unit,
    onBack: () -> Unit,
    onChangeName: () -> Unit = {},
) {
    val title = stringResource(R.string.feature_auth_settings_title)
    var showWhatsNew by rememberSaveable { mutableStateOf(false) }
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var askPassword by rememberSaveable { mutableStateOf(false) }
    val usesPassword = user?.usesPassword == true
    Scaffold(
        modifier = Modifier.semantics { paneTitle = title },
        topBar = { TopAppBar(title = { Text(title) }, navigationIcon = { BackButton(onBack) }) },
    ) { padding ->
        Column(Modifier.padding(padding).pageWidth().verticalScroll(rememberScrollState())) {
            ListItem(
                headlineContent = { Text(user?.name.orEmpty(), style = MaterialTheme.typography.titleLarge) },
                supportingContent = user?.email?.let { email -> { Text(email) } },
                trailingContent = { AppIcon(AppIcons.Edit, null) },
                modifier = Modifier.clickable(
                    enabled = user != null,
                    role = Role.Button,
                    onClickLabel = stringResource(R.string.feature_auth_change_name),
                    onClick = onChangeName,
                ),
            )
            if (user != null && !user.emailVerified) {
                SettingRow(
                    title = stringResource(R.string.feature_auth_confirm_email),
                    hint = if (verificationSent) stringResource(R.string.feature_auth_confirm_email_sent)
                    else stringResource(R.string.feature_auth_confirm_email_text, user.email.orEmpty()),
                    icon = AppIcons.Mail,
                    enabled = !verificationSent,
                    onClick = onSendVerification,
                )
            }
            HorizontalDivider()

            // One row per choice, showing its value: the family's rule for Settings.
            SectionTitle(stringResource(R.string.feature_auth_look))
            ChoiceRow(
                title = stringResource(R.string.feature_auth_appearance),
                options = NightModes.map { (mode, label) -> mode to stringResource(label) },
                selected = nightMode,
                onSelect = onNightModeChange,
                hint = stringResource(R.string.feature_auth_appearance_hint),
            )
            ChoiceRow(
                title = stringResource(R.string.feature_auth_language),
                options = listOf(SYSTEM_LANGUAGE to stringResource(R.string.feature_auth_same_as_phone)) + Languages,
                selected = languageTag,
                onSelect = onLanguageChange,
            )
            SwitchRow(
                title = stringResource(R.string.feature_auth_animations),
                checked = !animationsOff,
                onCheckedChange = { onAnimationsOffChange(!it) },
                hint = stringResource(R.string.feature_auth_animations_hint),
            )
            HorizontalDivider(Modifier.padding(top = 8.dp))

            SectionTitle(stringResource(R.string.feature_auth_help))
            SettingRow(
                title = stringResource(R.string.feature_auth_help_row),
                hint = stringResource(R.string.feature_auth_help_hint),
                icon = AppIcons.Help,
                onClick = onOpenHelp,
            )
            HorizontalDivider(Modifier.padding(top = 8.dp))

            SectionTitle(stringResource(R.string.feature_auth_about))
            // The first question when a change cannot be seen is which build the phone runs.
            SettingRow(
                title = stringResource(R.string.feature_auth_build, build),
                hint = stringResource(R.string.feature_auth_build_hint),
                icon = AppIcons.Info,
                onClick = { showWhatsNew = true },
            )
            // No row for a page that does not exist yet: a dead link is worse than no link.
            if (onOpenPrivacy != null) {
                SettingRow(
                    title = stringResource(R.string.feature_auth_privacy),
                    hint = stringResource(R.string.feature_auth_privacy_hint),
                    icon = AppIcons.Policy,
                    trailingIcon = AppIcons.OpenInNew,
                    onClick = onOpenPrivacy,
                )
            }
            SettingRow(
                title = stringResource(R.string.feature_auth_write_to_us),
                hint = stringResource(R.string.feature_auth_write_to_us_hint),
                icon = AppIcons.Mail,
                onClick = onWriteToUs,
            )
            SettingRow(
                title = stringResource(R.string.feature_auth_share_app),
                hint = stringResource(R.string.feature_auth_share_app_hint),
                icon = AppIcons.Share,
                onClick = onShareApp,
            )
            HorizontalDivider(Modifier.padding(top = 8.dp))

            SectionTitle(stringResource(R.string.feature_auth_troubleshooting))
            SettingRow(
                title = stringResource(R.string.feature_auth_logs),
                hint = stringResource(R.string.feature_auth_logs_hint),
                icon = AppIcons.BugReport,
                onClick = onOpenLogs,
            )
            HorizontalDivider(Modifier.padding(top = 8.dp))

            SettingRow(
                title = stringResource(R.string.feature_auth_sign_out),
                icon = AppIcons.Logout,
                onClick = { confirmSignOut = true },
            )
            SettingRow(
                title = stringResource(R.string.feature_auth_delete_account),
                hint = if (deleteState == DeleteState.Failed) {
                    stringResource(
                        if (usesPassword) R.string.feature_auth_delete_account_failed_password
                        else R.string.feature_auth_delete_account_failed,
                    )
                } else {
                    null
                },
                icon = AppIcons.Delete,
                destroys = true,
                busy = deleteState == DeleteState.Deleting,
                onClick = { confirmDelete = true },
            )
            // The maker, said once to a screen reader: the wordmark alone would say only "AnyKind".
            val maker = stringResource(R.string.feature_auth_maker)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 24.dp)
                    .clearAndSetSemantics { contentDescription = maker },
            ) {
                AnyKindWordmark()
                Text(
                    maker,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }

    if (showWhatsNew) WhatsNewDialog(onDismiss = { showWhatsNew = false })
    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.feature_auth_delete_account),
            text = stringResource(
                if (usesPassword) R.string.feature_auth_delete_account_confirm_text_password
                else R.string.feature_auth_delete_account_confirm_text,
            ),
            confirmLabel = stringResource(R.string.feature_auth_delete_account),
            onConfirm = {
                confirmDelete = false
                // Firebase wants a fresh proof that it is them: their password, or Google's account sheet.
                if (usesPassword) askPassword = true else onDeleteAccount()
            },
            onDismiss = { confirmDelete = false },
        )
    }
    if (askPassword) {
        TextInputDialog(
            title = stringResource(R.string.feature_auth_confirm_its_you),
            label = stringResource(R.string.feature_auth_password),
            confirmLabel = stringResource(R.string.feature_auth_delete_account),
            onConfirm = { password ->
                askPassword = false
                onDeleteWithPassword(password)
            },
            onDismiss = { askPassword = false },
            maxLength = 128,
            isPassword = true,
        )
    }
    if (confirmSignOut) {
        ConfirmDialog(
            title = stringResource(R.string.feature_auth_sign_out),
            text = stringResource(R.string.feature_auth_sign_out_confirm_text),
            confirmLabel = stringResource(R.string.feature_auth_sign_out),
            destroys = false,
            onConfirm = {
                confirmSignOut = false
                onSignOut()
            },
            onDismiss = { confirmSignOut = false },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
            .semantics { heading() },
    )
}

@PreviewLightDark
@Preview(locale = "el")
@Composable
private fun SettingsScreenPreview() {
    ClosetAnythingTheme {
        SettingsScreen(
            user = User("u1", "Panos", "panos@example.com"),
            languageTag = "el",
            nightMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
            onLanguageChange = {},
            onNightModeChange = {},
            animationsOff = false,
            onAnimationsOffChange = {},
            onSignOut = {},
            deleteState = DeleteState.Idle,
            onDeleteAccount = {},
            onDeleteWithPassword = {},
            verificationSent = false,
            onSendVerification = {},
            build = 12,
            onOpenHelp = {},
            onShareApp = {},
            onWriteToUs = {},
            onOpenPrivacy = {},
            onOpenLogs = {},
            onBack = {},
        )
    }
}
