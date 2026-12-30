package com.kokouliss.closetanything.feature.household

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kokouliss.closetanything.core.domain.model.ImageData
import com.kokouliss.closetanything.core.domain.model.MAX_NAME_LENGTH
import com.kokouliss.closetanything.core.domain.model.MAX_NOTE_LENGTH
import com.kokouliss.closetanything.core.domain.model.MAX_QUANTITY
import com.kokouliss.closetanything.core.domain.model.Season
import com.kokouliss.closetanything.core.domain.model.Thing
import com.kokouliss.closetanything.core.domain.model.ThingDraft
import com.kokouliss.closetanything.core.domain.model.lentDays
import com.kokouliss.closetanything.core.domain.model.parseTags
import com.kokouliss.closetanything.core.domain.model.twins
import com.kokouliss.closetanything.core.ui.R as CoreR
import com.kokouliss.closetanything.core.ui.component.AppButton
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.ChoiceRow
import com.kokouliss.closetanything.core.ui.component.SwitchRow

/** The fields of a thing. They start from the stored thing and are kept while the screen is open. */
@Composable
internal fun ThingForm(state: ThingUiState.Ready, photo: ImageData?, actions: ThingActions, onLend: () -> Unit) {
    val thing = state.thing
    var name by rememberSaveable { mutableStateOf(thing?.name.orEmpty()) }
    var note by rememberSaveable { mutableStateOf(thing?.note.orEmpty()) }
    var quantity by rememberSaveable { mutableStateOf(thing?.quantity?.toString() ?: "1") }
    var tags by rememberSaveable { mutableStateOf(thing?.tags?.joinToString(", ").orEmpty()) }
    var ownerId by rememberSaveable { mutableStateOf(thing?.ownerId) }
    var season by rememberSaveable { mutableStateOf(thing?.season) }
    var isBox by rememberSaveable { mutableStateOf(false) }
    // A picture chosen for a new thing, kept here until the thing exists.
    var pendingPhoto by rememberSaveable { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    // Where the camera writes. Made when the camera is asked for, and saved: the camera app can push this one out of memory.
    var captureUri by rememberSaveable { mutableStateOf<String?>(null) }
    val onPhotoPicked = { uri: Uri? ->
        if (uri != null) {
            if (thing == null) pendingPhoto = uri.toString() else actions.setPhoto(uri.toString())
        }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        onPhotoPicked(captureUri?.takeIf { saved }?.let(Uri::parse))
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia(), onPhotoPicked)
    val takePhoto = {
        try {
            val uri = captureUri(context)
            captureUri = uri.toString()
            camera.launch(uri)
        } catch (e: ActivityNotFoundException) {
            // No camera app: the gallery button is right next to it.
        }
    }
    val choosePhoto = { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }

    val count = quantity.trim().toIntOrNull()
    val draft = ThingDraft(name.trim(), note.trim().takeIf { it.isNotEmpty() }, count ?: 1, parseTags(tags), ownerId, season)
    val stored = thing?.let { ThingDraft(it.name, it.note, it.quantity, it.tags, it.ownerId, it.season) }
    val canSave = draft.name.isNotEmpty() && count != null && count in 1..MAX_QUANTITY && (stored == null || draft != stored)
    val twin = remember(name, state.things) { state.things.twins(name, exceptId = thing?.id).firstOrNull() }
    val field = Modifier.fillMaxWidth().padding(horizontal = 16.dp)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PhotoBox(
            bitmap = if (thing == null) rememberBitmap(pendingPhoto) else rememberBitmap(photo ?: thing.thumbnail),
            hasPhoto = if (thing == null) pendingPhoto != null else thing.thumbnail != null,
            onTakePhoto = takePhoto,
            onChoosePhoto = choosePhoto,
            onRemovePhoto = { if (thing == null) pendingPhoto = null else actions.removePhoto() },
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(MAX_NAME_LENGTH) },
            label = { Text(stringResource(R.string.feature_household_thing_name)) },
            // Not an error: two of a thing is fine. It only says where the other one is.
            supportingText = twin?.let { { Text(stringResource(R.string.feature_household_twin, state.places[it.id].orEmpty())) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = field,
        )
        if (thing != null && !thing.isBox) LentCard(thing, onLend = onLend, onBack = { actions.lend(null) }, modifier = field)
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(MAX_NOTE_LENGTH) },
            label = { Text(stringResource(R.string.feature_household_thing_note)) },
            supportingText = { Text(stringResource(R.string.feature_household_thing_note_hint)) },
            minLines = 2,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = field,
        )
        OutlinedTextField(
            value = quantity,
            onValueChange = { quantity = it.filter(Char::isDigit).take(3) },
            label = { Text(stringResource(R.string.feature_household_thing_quantity)) },
            isError = count == null || count < 1,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = field,
        )
        OutlinedTextField(
            value = tags,
            onValueChange = { tags = it.take(TAGS_FIELD_LENGTH) },
            label = { Text(stringResource(R.string.feature_household_thing_tags)) },
            supportingText = { Text(stringResource(R.string.feature_household_thing_tags_hint)) },
            singleLine = true,
            modifier = field,
        )
        // The household's own words, one tap each, so the same thing is not tagged three ways.
        val unused = state.knownTags - draft.tags.toSet()
        if (unused.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                unused.forEach { tag ->
                    SuggestionChip(
                        onClick = { tags = (draft.tags + tag).joinToString(", ").take(TAGS_FIELD_LENGTH) },
                        label = { Text(tag) },
                    )
                }
            }
        }
        Column {
            ChoiceRow(
                title = stringResource(R.string.feature_household_whose),
                options = listOf<Pair<String?, String>>(null to stringResource(R.string.feature_household_whose_everyone)) +
                    state.members.map { it.id to it.name },
                selected = ownerId,
                onSelect = { ownerId = it },
                icon = AppIcons.Person,
            )
            ChoiceRow(
                title = stringResource(R.string.feature_household_season),
                options = listOf<Pair<Season?, String>>(null to stringResource(R.string.feature_household_season_any)) +
                    Season.entries.map { it to stringResource(it.label) },
                selected = season,
                onSelect = { season = it },
                icon = AppIcons.Calendar,
            )
            if (state.canBeBox) {
                SwitchRow(
                    title = stringResource(R.string.feature_household_is_box),
                    hint = stringResource(R.string.feature_household_is_box_hint),
                    checked = isBox,
                    onCheckedChange = { isBox = it },
                    icon = AppIcons.Box,
                )
            }
        }
        Row(field, horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), verticalAlignment = Alignment.CenterVertically) {
            if (thing == null) {
                TextButton(onClick = { actions.save(draft, isBox, pendingPhoto, true) }, enabled = canSave) {
                    Text(stringResource(R.string.feature_household_save_and_another))
                }
            }
            AppButton(onClick = { actions.save(draft, isBox, pendingPhoto, false) }, enabled = canSave) {
                Text(stringResource(if (thing == null) R.string.feature_household_add else CoreR.string.core_ui_save))
            }
        }
    }
}

// Ten tags of thirty letters, with their commas.
private const val TAGS_FIELD_LENGTH = 340

/** Where the thing is when it is not at home: who has it and since when, or the button to lend it. */
@Composable
private fun LentCard(thing: Thing, onLend: () -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val lentTo = thing.lentTo
    if (lentTo == null) {
        OutlinedButton(onClick = onLend, modifier = modifier) {
            AppIcon(AppIcons.SwapHoriz, null, Modifier.padding(end = 8.dp))
            Text(stringResource(R.string.feature_household_lend))
        }
        return
    }
    val days = remember(thing.lentAtMillis) { thing.lentDays(System.currentTimeMillis()) ?: 0 }
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier,
    ) {
        Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                Text(stringResource(R.string.feature_household_lent_to, lentTo), style = MaterialTheme.typography.titleMedium)
                Text(
                    if (days == 0) stringResource(R.string.feature_household_lent_today) else pluralStringResource(R.plurals.feature_household_lent_days, days, days),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            TextButton(onClick = onBack) { Text(stringResource(R.string.feature_household_its_back)) }
        }
    }
}

/** The photo at the top of the form, or the buttons to take or choose one. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhotoBox(
    bitmap: ImageBitmap?,
    hasPhoto: Boolean,
    onTakePhoto: () -> Unit,
    onChoosePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap,
                    contentDescription = stringResource(R.string.feature_household_photo),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else if (!hasPhoto) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppIcon(AppIcons.Image, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Hint(stringResource(R.string.feature_household_photo_hint))
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onTakePhoto) {
                AppIcon(AppIcons.Camera, null, Modifier.padding(end = 8.dp))
                Text(stringResource(R.string.feature_household_take_photo))
            }
            OutlinedButton(onClick = onChoosePhoto) {
                AppIcon(AppIcons.Image, null, Modifier.padding(end = 8.dp))
                Text(stringResource(R.string.feature_household_choose_photo))
            }
            if (hasPhoto) {
                TextButton(onClick = onRemovePhoto) { Text(stringResource(R.string.feature_household_remove_photo)) }
            }
        }
    }
}
