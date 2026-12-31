package com.kernoeb.fff3.ui.control

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kernoeb.fff3.R
import com.kernoeb.fff3.protocol.Rgb
import com.kernoeb.fff3.ui.theme.toColor

/** Enter a hex code (`#FF6A00`, `F60`) or decimal RGB (`255,106,0`) and apply or save it. */
@Composable
fun CustomColourField(
    onApply: (Rgb) -> Unit,
    onSave: (Rgb) -> Unit,
    modifier: Modifier = Modifier,
) {
    var input by rememberSaveable { mutableStateOf("") }
    val parsed = Rgb.parse(input)
    val previewDescription = stringResource(R.string.control_custom_colour_preview)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text(stringResource(R.string.control_custom_colour_label)) },
                placeholder = { Text(stringResource(R.string.control_custom_colour_placeholder)) },
                supportingText = if (input.isNotBlank() && parsed == null) {
                    { Text(stringResource(R.string.control_custom_colour_invalid)) }
                } else {
                    null
                },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .drawBehind { if (parsed != null) drawCircle(parsed.toColor()) }
                    .semantics { contentDescription = previewDescription },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { parsed?.let(onApply) }, enabled = parsed != null) {
                Text(stringResource(R.string.control_custom_colour_apply))
            }
            OutlinedButton(onClick = { parsed?.let(onSave) }, enabled = parsed != null) {
                Text(stringResource(R.string.control_custom_colour_save))
            }
        }
    }
}
