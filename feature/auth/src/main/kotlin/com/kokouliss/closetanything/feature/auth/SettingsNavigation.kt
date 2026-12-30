package com.kokouliss.closetanything.feature.auth

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object SettingsKey : NavKey

/** The log file, under Settings. */
@Serializable
data object LogsKey : NavKey

/** Questions and answers, under Settings. */
@Serializable
data object HelpKey : NavKey

fun EntryProviderScope<NavKey>.settingsEntries(onBack: (NavKey) -> Unit, onOpenLogs: () -> Unit, onOpenHelp: () -> Unit) {
    entry<SettingsKey> { key -> SettingsRoute(onBack = { onBack(key) }, onOpenLogs = onOpenLogs, onOpenHelp = onOpenHelp) }
    entry<LogsKey> { key -> LogsRoute(onBack = { onBack(key) }) }
    entry<HelpKey> { key -> HelpScreen(onBack = { onBack(key) }) }
}
