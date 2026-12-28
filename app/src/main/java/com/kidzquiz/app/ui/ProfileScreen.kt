package com.kidzquiz.app.ui

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kidzquiz.app.data.Progress
import com.kidzquiz.app.model.Rules

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    progress: Progress, saveFailed: Boolean, onBack: (() -> Unit)?, onPrivacy: () -> Unit, onSave: (String, Int) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(progress.nickname.orEmpty()) }
    // 0 means not chosen yet, so a new player has to pick.
    var grade by rememberSaveable { mutableIntStateOf(if (progress.nickname == null) 0 else progress.grade) }
    val focus = LocalFocusManager.current
    val isNew = progress.nickname == null

    Page(title = if (isNew) "Welcome to Kidz Quiz!" else "Your player", onBack = onBack) {
        Text(
            if (isNew) "Answer questions, clear levels and win stickers!" else "Changing grade keeps all your stickers.",
            style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
        )
        OutlinedTextField(
            name, { name = it.take(12) },
            label = { Text("Your nickname") }, singleLine = true,
            supportingText = { Text("A fun name, not your full name") },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
        )
        Text("Which grade are you in?", style = MaterialTheme.typography.titleLarge)
        FlowRow(
            Modifier.padding(vertical = 12.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, androidx.compose.ui.Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Rules.GRADES.forEach { g ->
                FilterChip(
                    selected = grade == g, onClick = { grade = g; focus.clearFocus() },
                    label = { Text((if (grade == g) "✓ " else "") + "Grade $g", style = MaterialTheme.typography.labelLarge) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Purple, selectedLabelColor = Color.White),
                    modifier = Modifier.heightIn(min = 52.dp),
                )
            }
        }
        if (saveFailed) SaveError("We couldn't save your player.")
        BigButton(
            if (isNew) "Let's play!" else "Save", { onSave(name.trim(), grade) },
            enabled = name.isNotBlank() && grade in Rules.GRADES,
        )
        TextButton(onPrivacy, Modifier.heightIn(min = 48.dp)) { Text("Privacy") }
    }
}
