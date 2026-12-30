package com.kokouliss.closetanything.core.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** A setting as one row: its name, what it is set to or does, and an icon that says what a tap does. */
@Composable
fun SettingRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    hint: String? = null,
    @DrawableRes icon: Int? = null,
    @DrawableRes trailingIcon: Int? = null,
    enabled: Boolean = true,
    role: Role = Role.Button,
    /** Red title and icon, for a row that deletes something. */
    destroys: Boolean = false,
    /** A spinner at the end while the row's work runs; the row cannot be tapped then. */
    busy: Boolean = false,
) {
    Row(
        modifier.fillMaxWidth().clickable(enabled = enabled && !busy, role = role, onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val quiet = MaterialTheme.colorScheme.onSurfaceVariant
        val strong = if (destroys) MaterialTheme.colorScheme.error else Color.Unspecified
        // Decoration: the title next to it says the same.
        icon?.let { AppIcon(it, null, Modifier.padding(end = 16.dp), tint = if (destroys) strong else quiet) }
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = strong)
            value?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary) }
            hint?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = quiet, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
        }
        if (busy) CircularProgressIndicator(Modifier.size(24.dp)) else trailingIcon?.let { AppIcon(it, null, tint = quiet) }
    }
}

/** A setting with one choice out of a few: a row that shows the choice, and a menu with the others. */
@Composable
fun <T> ChoiceRow(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    hint: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        SettingRow(
            title = title,
            value = options.firstOrNull { it.first == selected }?.second.orEmpty(),
            hint = hint,
            icon = icon,
            trailingIcon = AppIcons.ArrowDropDown,
            role = Role.DropdownList,
            onClick = { expanded = true },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, label) ->
                val isSelected = value == selected
                DropdownMenuItem(
                    text = { Text(label) },
                    trailingIcon = if (isSelected) ({ AppIcon(AppIcons.Check, null) }) else null,
                    modifier = Modifier.semantics { this.selected = isSelected },
                    onClick = {
                        expanded = false
                        onSelect(value)
                    },
                )
            }
        }
    }
}

/** A yes or no setting: one row with a switch. The whole row is the control. */
@Composable
fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    @DrawableRes icon: Int? = null,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch) {
                haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                onCheckedChange(it)
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val quiet = MaterialTheme.colorScheme.onSurfaceVariant
        icon?.let { AppIcon(it, null, Modifier.padding(end = 16.dp), tint = quiet) }
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            hint?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = quiet) }
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}
