package com.kidzquiz.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidzquiz.app.data.Progress
import com.kidzquiz.app.model.Theme

@Composable
fun HomeScreen(progress: Progress, onTheme: (Theme) -> Unit, onStickers: () -> Unit, onProfile: () -> Unit) =
    Page(title = "Hi, ${progress.nickname.orEmpty()}! 👋") {
        TextButton(onProfile, Modifier.heightIn(min = 48.dp)) { Text("Grade ${progress.grade} · Change") }
        Theme.entries.forEach { theme ->
            val won = progress.stickers.keys.count { it.grade == progress.grade && it.theme == theme }
            Surface(
                onClick = { onTheme(theme) }, color = theme.color, contentColor = Color.White,
                shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            ) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(theme.emoji, fontSize = 44.sp, modifier = Modifier.clearAndSetSemantics {})
                    Column(Modifier.padding(start = 16.dp).weight(1f)) {
                        Text(theme.title, style = MaterialTheme.typography.titleLarge)
                        Text("$won of 5 stickers", style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(
                            progress = { won / 5f }, color = Gold, trackColor = Color.White.copy(alpha = 0.3f),
                            drawStopIndicator = {},
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 8.dp).clearAndSetSemantics {},
                        )
                    }
                }
            }
        }
        BigButton("⭐ My Sticker Book", onStickers, Modifier.padding(top = 8.dp))
    }
