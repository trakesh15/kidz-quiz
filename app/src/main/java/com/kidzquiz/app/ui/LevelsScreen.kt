package com.kidzquiz.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidzquiz.app.data.Progress
import com.kidzquiz.app.model.LevelKey
import com.kidzquiz.app.model.Rules
import com.kidzquiz.app.model.Theme

private val names = listOf("Easy", "Getting warmer", "Medium", "Tricky", "Difficult")

@Composable
fun LevelsScreen(progress: Progress, theme: Theme, onBack: () -> Unit, onPlay: (LevelKey) -> Unit) =
    Page(title = "${theme.emoji} ${theme.title}", onBack = onBack) {
        Text(
            "Get ${Rules.PASS_MARK} out of ${Rules.QUESTIONS_PER_QUIZ} right to win the sticker!",
            style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 8.dp),
        )
        Rules.LEVELS.forEach { level ->
            val key = LevelKey(progress.grade, theme, level)
            val open = Rules.isUnlocked(key, progress.bestScores)
            val best = progress.bestScores[key]
            val stars = Rules.stars(best ?: 0)
            val status = when {
                !open -> "Locked. Clear level ${level - 1} first"
                best == null -> "Ready to play"
                else -> "Best score: $best out of 10"
            }
            Surface(
                onClick = { onPlay(key) }, enabled = open, shape = RoundedCornerShape(20.dp),
                color = if (open) MaterialTheme.colorScheme.surface else LockedGrey,
                shadowElevation = if (open) 3.dp else 0.dp,
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    StickerBadge(key, earned = key in progress.stickers, size = 64.dp)
                    Column(Modifier.padding(horizontal = 14.dp).weight(1f)) {
                        Text("Level $level: ${names[level - 1]}", style = MaterialTheme.typography.labelLarge)
                        Text(status, style = MaterialTheme.typography.bodyMedium, color = MutedInk)
                        if (stars > 0) {
                            Text("⭐".repeat(stars), modifier = Modifier.clearAndSetSemantics {
                                contentDescription = if (stars == 1) "1 star" else "$stars stars"
                            })
                        }
                    }
                    if (!open) Text("🔒", fontSize = 24.sp, modifier = Modifier.clearAndSetSemantics {})
                }
            }
        }
    }
