package com.kidzquiz.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kidzquiz.app.data.Progress
import com.kidzquiz.app.model.LevelKey
import com.kidzquiz.app.model.Rules
import com.kidzquiz.app.model.Stickers
import com.kidzquiz.app.model.Theme
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StickerBookScreen(progress: Progress, onBack: () -> Unit) {
    var shown by remember { mutableStateOf<LevelKey?>(null) }
    val won = progress.stickers.keys.count { it.grade == progress.grade }

    Page(title = "⭐ My Sticker Book", onBack = onBack) {
        Text("Grade ${progress.grade}: $won of 15 stickers", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Theme.entries.forEach { theme ->
            Text(
                "${theme.emoji} ${theme.title}", style = MaterialTheme.typography.titleLarge, color = theme.color,
                modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Rules.LEVELS.forEach { level ->
                    val key = LevelKey(progress.grade, theme, level)
                    val earned = key in progress.stickers
                    val name = Stickers.of(theme, level).name
                    Surface(
                        onClick = { shown = key }, color = Color.Transparent, shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.width(96.dp).semantics {
                            contentDescription = if (earned) "$name sticker, won" else "Sticker not won yet, level $level"
                        },
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            StickerBadge(key, earned, 88.dp)
                            Text("Level $level", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    shown?.let { key ->
        val date = progress.stickers[key]
        val sticker = Stickers.of(key.theme, key.level)
        AlertDialog(
            onDismissRequest = { shown = null },
            confirmButton = { TextButton({ shown = null }) { Text("Close") } },
            icon = { StickerBadge(key, date != null, 150.dp) },
            title = { Text(if (date != null) sticker.name else "Mystery sticker", textAlign = TextAlign.Center) },
            text = {
                Text(
                    if (date != null) "Won on ${DateFormat.getDateInstance(DateFormat.LONG).format(Date(date))}\n${key.theme.title}, Grade ${key.grade}, Level ${key.level}"
                    else "Clear ${key.theme.title} Level ${key.level} to win this one!",
                    style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                )
            },
        )
    }
}
