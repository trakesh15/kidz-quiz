package com.kidzquiz.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import com.kidzquiz.app.model.LevelKey
import com.kidzquiz.app.model.Stickers
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Border colour for each grade, from Grade 1 to Grade 5. */
private val gradeBorders = listOf(
    Color(0xFF4FB477), Color(0xFF3D9BE9), Color(0xFFF2709C), Color(0xFF9B6BE8), Color(0xFFF2B01E),
)

/** A scalloped sticker. Unearned ones are a grey silhouette. The caller supplies any spoken label. */
@Composable
fun StickerBadge(key: LevelKey, earned: Boolean, size: Dp, modifier: Modifier = Modifier) {
    val border = if (earned) gradeBorders[key.grade - 1] else Color(0xFFBDB7C9)
    val fill = if (earned) key.theme.color else LockedGrey
    // Sized from the badge, not the text setting, so the picture always fits.
    val emojiSize = with(LocalDensity.current) { (size * 0.4f).toSp() }
    Box(modifier.size(size).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2
            // One extra pair of scallops for each grade.
            val bumps = 10 + key.grade * 2
            repeat(bumps) {
                val a = 2 * PI * it / bumps
                drawCircle(border, r * 0.2f, center + Offset((cos(a) * r * 0.8).toFloat(), (sin(a) * r * 0.8).toFloat()))
            }
            drawCircle(border, r * 0.84f)
            drawCircle(Color.White, r * 0.76f)
            drawCircle(fill, r * 0.69f)
            if (earned) {
                drawArc(
                    Color.White.copy(alpha = 0.22f), 180f, 180f, true,
                    topLeft = center - Offset(r * 0.69f, r * 0.69f), size = Size(r * 1.38f, r * 1.38f),
                )
            }
        }
        Text(
            Stickers.of(key.theme, key.level).emoji, fontSize = emojiSize, lineHeight = emojiSize * 1.2f,
            modifier = if (earned) Modifier else Modifier.silhouette(Color(0xFF9A93AA)),
        )
    }
}

private fun Modifier.silhouette(color: Color) = drawWithContent {
    drawIntoCanvas {
        it.saveLayer(Rect(Offset.Zero, size), Paint().apply { colorFilter = ColorFilter.tint(color) })
        drawContent()
        it.restore()
    }
}
