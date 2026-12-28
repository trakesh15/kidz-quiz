package com.kidzquiz.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidzquiz.app.model.LevelKey
import com.kidzquiz.app.model.Rules
import com.kidzquiz.app.model.Stickers
import com.kidzquiz.app.model.Theme
import kotlin.random.Random

@Composable
fun ResultScreen(
    key: LevelKey, score: Int, isNew: Boolean,
    onPlay: (LevelKey) -> Unit, onLevels: () -> Unit, onStickers: () -> Unit,
) = Box(Modifier.fillMaxSize()) {
    val passed = Rules.passed(score)
    val stars = Rules.stars(score)
    Page(title = if (passed) "Level cleared! 🎉" else "Good try! 💪") {
        if (passed) {
            val pop = remember { Animatable(0.3f) }
            LaunchedEffect(Unit) { pop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
            StickerBadge(key, earned = true, size = 190.dp, modifier = Modifier.padding(vertical = 8.dp).scale(pop.value))
            Text(
                (if (isNew) "You won the " else "You already have the ") + "${Stickers.of(key.theme, key.level).name} sticker!",
                style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
            )
            Text("⭐".repeat(stars), fontSize = 36.sp, modifier = Modifier.padding(8.dp).clearAndSetSemantics {
                contentDescription = if (stars == 1) "1 star" else "$stars stars"
            })
        }
        Text("You got $score out of ${Rules.QUESTIONS_PER_QUIZ} right.", style = MaterialTheme.typography.bodyLarge)
        if (!passed) {
            Text(
                "You need ${Rules.PASS_MARK} to win the sticker. Practice makes you stronger!",
                style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 12.dp),
            )
        }
        if (passed && key.level < Rules.LEVELS.last) {
            BigButton("Play level ${key.level + 1}", { onPlay(key.copy(level = key.level + 1)) }, Modifier.padding(top = 10.dp))
        }
        BigButton(if (passed) "Play again" else "Try again", { onPlay(key) }, color = key.theme.color)
        if (passed) BigButton("⭐ My Sticker Book", onStickers, color = Ink)
        BigButton("Back to levels", onLevels, color = MutedInk)
    }
    if (isNew) Confetti()
}

@Composable
private fun Confetti() {
    val pieces = remember { List(60) { Triple(Random.nextFloat(), Random.nextFloat(), Random.nextInt(360)) } }
    val colors = remember { Theme.entries.map { it.color } + Gold + Purple }
    val fall = remember { Animatable(0f) }
    LaunchedEffect(Unit) { fall.animateTo(1f, tween(3200, easing = LinearEasing)) }
    if (fall.value < 1f) {
        Canvas(Modifier.fillMaxSize()) {
            pieces.forEachIndexed { i, (x, delay, turn) ->
                val at = Offset(x * size.width, (fall.value * 2.2f - delay) * size.height)
                rotate(turn + fall.value * 540f, at) { drawRect(colors[i % colors.size], at, Size(9.dp.toPx(), 15.dp.toPx())) }
            }
        }
    }
}
