package com.kokouliss.closetanything

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import com.kokouliss.closetanything.core.data.log.AppLog
import com.kokouliss.closetanything.core.ui.theme.Motion
import com.kokouliss.closetanything.core.domain.model.Arrival
import kotlinx.coroutines.delay
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.kokouliss.closetanything.core.domain.repository.AuthRepository
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.EmptyState
import com.kokouliss.closetanything.core.ui.component.LoadingBox
import com.kokouliss.closetanything.core.ui.theme.ClosetAnythingTheme
import com.kokouliss.closetanything.core.ui.theme.pageChange
import com.kokouliss.closetanything.core.ui.theme.rememberReducedMotion
import com.kokouliss.closetanything.feature.auth.FirstNamePrompt
import com.kokouliss.closetanything.feature.auth.HelpKey
import com.kokouliss.closetanything.feature.auth.LogsKey
import com.kokouliss.closetanything.feature.auth.SettingsKey
import com.kokouliss.closetanything.feature.auth.SignInRoute
import com.kokouliss.closetanything.feature.auth.settingsEntries
import com.kokouliss.closetanything.feature.household.HouseholdsKey
import com.kokouliss.closetanything.feature.household.Notice
import com.kokouliss.closetanything.feature.household.SpaceKey
import com.kokouliss.closetanything.feature.household.householdEntries
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal enum class AuthState { Loading, SignedOut, SignedIn }

@HiltViewModel
internal class AppViewModel @Inject constructor(private val authRepository: AuthRepository) : ViewModel() {
    val authState: StateFlow<AuthState> = authRepository.currentUser
        .map { user -> if (user == null) AuthState.SignedOut else AuthState.SignedIn }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AuthState.Loading)

    /** Each time the app comes back, for example from the mail app after tapping the confirmation link. */
    fun onAppStart() {
        viewModelScope.launch { authRepository.refreshEmailVerification() }
    }
}

/** The big states of the app, one screen each. */
private enum class Screen { Loading, SignedOut, Main }

/** [opened] on a fresh start of the app, not after a rotation. */
@Composable
internal fun ClosetAnythingApp(
    opened: Boolean,
    /** What opened the app from outside, an invite link or a scanned label, handled once the person is signed in. */
    arrival: Arrival?,
    onArrivalHandled: () -> Unit,
    viewModel: AppViewModel = hiltViewModel(),
) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    LifecycleStartEffect(Unit) {
        viewModel.onAppStart()
        onStopOrDispose {}
    }
    LaunchedEffect(authState) { AppLog.i("App", "Auth $authState") }
    // Just opened, the app shows one whole loop of the loader, however fast it knows who is signed
    // in: Firebase answers from its cache within a frame or two. The screen fades in over the loop's
    // last part, where the knobs fade too. Not with animations off.
    val still = rememberReducedMotion()
    var opening by remember { mutableStateOf(opened && !still) }
    if (opening) LaunchedEffect(Unit) {
        delay((Motion.LOADER_LOOP - Motion.LONG).toLong())
        opening = false
    }
    val screen = when {
        opening || authState == AuthState.Loading -> Screen.Loading
        authState == AuthState.SignedOut -> Screen.SignedOut
        else -> Screen.Main
    }
    Crossfade(screen, animationSpec = tween(Motion.LONG), label = "screen") { current ->
        when (current) {
            Screen.Loading -> Surface { LoadingBox() }
            Screen.SignedOut -> SignInRoute()
            Screen.Main -> {
                SignedInNavigation(arrival, onArrivalHandled)
                FirstNamePrompt()
            }
        }
    }
}

/** Puts [page] on top, once: a second quick tap finds it there already. */
internal fun MutableList<NavKey>.open(page: NavKey) {
    if (lastOrNull() != page) add(page)
}

/**
 * Takes [page] off the top. Nothing happens when it already left, as on a second quick tap on Back
 * while the page slides away, or when it is the only one: NavDisplay crashes on an empty stack.
 */
internal fun MutableList<NavKey>.close(page: NavKey) {
    if (size > 1 && last() == page) removeAt(lastIndex)
}

@Composable
private fun SignedInNavigation(arrival: Arrival?, onArrivalHandled: () -> Unit) {
    val backStack = rememberNavBackStack(HouseholdsKey)
    val current = backStack.lastOrNull()
    LaunchedEffect(current) { AppLog.i("Nav", "Screen ${current?.let { it::class.simpleName }}") }
    // A message from a screen that closed itself, shown once by the screen now on top.
    var notice by rememberSaveable { mutableStateOf<Notice?>(null) }
    // A scanned label opens its place on top of whatever page is showing.
    LaunchedEffect(arrival) {
        val label = (arrival as? Arrival.Scanned)?.label ?: return@LaunchedEffect
        backStack.open(SpaceKey(label.householdId, label.spaceId, label.boxId, fromLabel = true))
        onArrivalHandled()
    }

    // Deeper comes in from the right, back from the left, also under a back swipe.
    val slide = !rememberReducedMotion()
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.close(backStack.last()) },
        transitionSpec = { pageChange(forward = true, slide) },
        popTransitionSpec = { pageChange(forward = false, slide) },
        predictivePopTransitionSpec = { pageChange(forward = false, slide) },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            householdEntries(
                onOpen = backStack::open,
                onOpenSettings = { backStack.open(SettingsKey) },
                onBack = backStack::close,
                onGone = { page, message ->
                    notice = message
                    backStack.close(page)
                },
                notice = notice,
                onNoticeShown = { notice = null },
                inviteCode = (arrival as? Arrival.Invite)?.code,
                onInviteHandled = onArrivalHandled,
                startNotices = { host -> StartNotices(host) },
            )
            settingsEntries(onBack = backStack::close, onOpenLogs = { backStack.open(LogsKey) }, onOpenHelp = { backStack.open(HelpKey) })
        },
    )
}

/** Shown by builds made without `app/google-services.json`, instead of crashing on the first Firebase call. */
@Composable
internal fun SetupNeededScreen() {
    Surface {
        EmptyState(
            title = stringResource(R.string.setup_needed_title),
            body = stringResource(R.string.setup_needed_body),
        )
    }
}

@PreviewLightDark
@Composable
private fun SetupNeededScreenPreview() {
    ClosetAnythingTheme { SetupNeededScreen() }
}
