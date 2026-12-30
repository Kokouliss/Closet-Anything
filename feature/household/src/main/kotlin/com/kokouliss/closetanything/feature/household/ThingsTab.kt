package com.kokouliss.closetanything.feature.household

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.kokouliss.closetanything.core.domain.model.Match
import com.kokouliss.closetanything.core.domain.model.Season
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.ThingFilter
import com.kokouliss.closetanything.core.domain.model.find
import com.kokouliss.closetanything.core.domain.model.folded
import com.kokouliss.closetanything.core.domain.model.isLent
import com.kokouliss.closetanything.core.domain.model.locationIn
import com.kokouliss.closetanything.core.ui.component.AppButton
import com.kokouliss.closetanything.core.ui.component.AppFilterChip
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.EmptyState
import com.kokouliss.closetanything.core.ui.component.PieceMark

/** Every thing in the house on one page: typed words and chips narrow it, and each row says where the thing is. */
@Composable
internal fun ThingsTab(
    state: HouseholdUiState.Ready,
    query: String,
    onQuery: (String) -> Unit,
    filter: ThingFilter,
    onFilter: (ThingFilter) -> Unit,
    onOpenThing: (Thing) -> Unit,
    onAddToList: (thingIds: List<String>) -> Unit,
    onShowRooms: () -> Unit,
) {
    if (state.things.isEmpty()) {
        EmptyState(
            title = stringResource(R.string.feature_household_things_empty_title),
            body = stringResource(R.string.feature_household_things_none_body),
        ) {
            AppButton(onClick = onShowRooms) { Text(stringResource(R.string.feature_household_tab_rooms)) }
        }
        return
    }
    val hits = remember(state.things, query, filter) { state.things.find(query, filter) }
    val places = remember(state.things, state.rooms, state.spaces) {
        state.things.associate { it.id to it.locationIn(state.rooms, state.spaces, state.things).asPath() }
    }
    val narrowed = query.isNotBlank() || filter.isOn
    val clear = {
        onQuery("")
        onFilter(ThingFilter())
    }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { onQuery(it.take(MAX_QUERY_LENGTH)) },
            placeholder = { Text(stringResource(R.string.feature_household_search_hint)) },
            leadingIcon = { AppIcon(AppIcons.Search, null) },
            trailingIcon = if (query.isEmpty()) {
                null
            } else {
                { IconButton(onClick = { onQuery("") }) { AppIcon(AppIcons.Close, stringResource(R.string.feature_household_clear_search)) } }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        FilterChips(state, filter, onFilter)
        if (hits.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.feature_household_nothing_matches),
                body = stringResource(R.string.feature_household_nothing_matches_body),
            ) {
                AppButton(onClick = clear) { Text(stringResource(R.string.feature_household_clear_search)) }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                if (narrowed) {
                    item(key = "to-list") {
                        TextButton(
                            onClick = { onAddToList(hits.filter { !it.thing.isBox }.map { it.thing.id }) },
                            modifier = Modifier.animateItem().padding(horizontal = 8.dp),
                        ) {
                            AppIcon(AppIcons.Checklist, null, Modifier.padding(end = 8.dp))
                            Text(stringResource(R.string.feature_household_add_these_to_list))
                        }
                    }
                }
                items(hits, key = { it.thing.id }) { hit ->
                    val thing = hit.thing
                    // Where it is, then why it is on the page or who has it.
                    val why = when (hit.match) {
                        Match.NOTE -> stringResource(R.string.feature_household_match_note, thing.note.orEmpty())
                        Match.TAG -> stringResource(
                            R.string.feature_household_match_tag,
                            thing.tags.firstOrNull { query.trim().folded() in it.folded() }.orEmpty(),
                        )
                        else -> thing.lentTo?.let { stringResource(R.string.feature_household_with, it) }
                    }
                    ThingRow(
                        thing = thing,
                        onClick = { onOpenThing(thing) },
                        modifier = Modifier.animateItem(),
                        supporting = listOfNotNull(places[thing.id], why).joinToString("\n"),
                        owner = state.household.members.firstOrNull { it.id == thing.ownerId },
                    )
                }
            }
        }
    }
}

private const val MAX_QUERY_LENGTH = 60

/** Only the chips that can narrow something: nobody is offered "Lent out" while nothing is. */
@Composable
private fun FilterChips(state: HouseholdUiState.Ready, filter: ThingFilter, onFilter: (ThingFilter) -> Unit) {
    val things = state.things
    val seasons = Season.entries.filter { season -> filter.season == season || things.any { it.season == season } }
    val owners = state.household.members.filter { member -> filter.ownerId == member.id || things.any { it.ownerId == member.id } }
    val lent = filter.lent || things.any { it.isLent }
    if (!lent && seasons.isEmpty() && owners.isEmpty()) return
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (lent) {
            AppFilterChip(filter.lent, { onFilter(filter.copy(lent = !filter.lent)) }, stringResource(R.string.feature_household_filter_lent))
        }
        seasons.forEach { season ->
            AppFilterChip(
                selected = filter.season == season,
                onClick = { onFilter(filter.copy(season = season.takeIf { filter.season != it })) },
                label = stringResource(season.label),
            )
        }
        owners.forEach { member ->
            AppFilterChip(
                selected = filter.ownerId == member.id,
                onClick = { onFilter(filter.copy(ownerId = member.id.takeIf { filter.ownerId != it })) },
                label = member.name,
                leading = { PieceMark(member.piece, size = 16.dp) },
            )
        }
    }
}
