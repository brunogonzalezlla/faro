package io.github.brunogonzalezlla.faro.ui.screens

import androidx.activity.compose.BackHandler
import io.github.brunogonzalezlla.faro.ui.components.faroClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import io.github.brunogonzalezlla.faro.NameRules
import io.github.brunogonzalezlla.faro.R
import io.github.brunogonzalezlla.faro.ui.components.FaroGlyph
import io.github.brunogonzalezlla.faro.ui.components.faroFocus
import io.github.brunogonzalezlla.faro.ui.requestFocusUntilLanded
import io.github.brunogonzalezlla.faro.ui.theme.FaroType
import io.github.brunogonzalezlla.faro.ui.theme.LocalFaroColors

/**
 * Pick the name the iPhone shows: text on the left, a vertical list on the right
 * (four common rooms, localised, plus "Other…" with the keyboard).
 */
@Composable
fun NamePicker(current: String?, onPicked: (String) -> Unit, onBack: () -> Unit) {
    val colors = LocalFaroColors.current
    val presets = listOf(R.string.name_living_room, R.string.name_bedroom, R.string.name_kitchen, R.string.name_office)
        .map { stringResource(it) }
    var typing by rememberSaveable { mutableStateOf(false) }
    val firstRow = remember { FocusRequester() }

    BackHandler { if (typing) typing = false else onBack() }
    LaunchedEffect(typing) { if (!typing) firstRow.requestFocusUntilLanded() }

    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 96.dp, vertical = 72.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 64.dp)) {
            FaroGlyph(modifier = Modifier.size(60.dp))
            Spacer(Modifier.height(28.dp))
            Text(stringResource(R.string.first_run_title), style = FaroType.title, color = colors.text)
            Spacer(Modifier.height(14.dp))
            Text(stringResource(R.string.first_run_subtitle), style = FaroType.body, color = colors.secondaryText)
        }
        Column(
            modifier = Modifier.width(380.dp).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        ) {
            presets.forEachIndexed { i, name ->
                NameRow(
                    text = name,
                    selected = name == current,
                    onClick = { onPicked(name) },
                    modifier = if (i == 0) Modifier.focusRequester(firstRow) else Modifier,
                )
            }
            if (typing) {
                OtherNameField(initial = current?.takeIf { it !in presets } ?: "", onDone = { typed ->
                    NameRules.sanitize(typed)?.let(onPicked)
                })
            } else {
                NameRow(
                    text = stringResource(R.string.name_other),
                    selected = current != null && current !in presets,
                    onClick = { typing = true },
                )
            }
        }
    }
}

@Composable
private fun NameRow(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalFaroColors.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .faroFocus(shape, fill = colors.buttonFill, focusedFill = colors.buttonFocusedFill, scale = 1.04f)
            .faroClickable(onClick)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = FaroType.row, color = colors.text, modifier = Modifier.weight(1f))
        if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accent)
    }
}

@Composable
private fun OtherNameField(initial: String, onDone: (String) -> Unit) {
    val colors = LocalFaroColors.current
    var value by rememberSaveable { mutableStateOf(initial) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocusUntilLanded() }
    Box(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = { value = it },
            singleLine = true,
            placeholder = { Text(stringResource(R.string.name_other_hint), color = colors.secondaryText) },
            textStyle = FaroType.row.copy(color = colors.text),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.secondaryText,
                cursorColor = colors.accent,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone(value) }),
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
        )
    }
}
