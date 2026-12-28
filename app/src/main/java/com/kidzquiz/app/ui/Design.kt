package com.kidzquiz.app.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidzquiz.app.model.Theme

val Purple = Color(0xFF5B3FD6)
val Ink = Color(0xFF2B2350)
val Cream = Color(0xFFFFF8EC)
val Gold = Color(0xFFFFC93C)
val RightGreen = Color(0xFF15703A)
val RightPale = Color(0xFFDDF5E4)
val WrongRed = Color(0xFFB3261E)
val WrongPale = Color(0xFFFCE4E1)
val LockedGrey = Color(0xFFE4E0EA)
val MutedInk = Color(0xFF5E5875)

/** Dark enough for white text to be easy to read. */
val Theme.color: Color
    get() = when (this) {
        Theme.MATH -> Color(0xFFC2410C)
        Theme.GEOGRAPHY -> Color(0xFF0F766E)
        Theme.SPELLING -> Color(0xFFA21C6B)
    }

@Composable
fun KidzQuizTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = lightColorScheme(
        primary = Purple, onPrimary = Color.White, background = Cream, onBackground = Ink,
        surface = Color.White, onSurface = Ink, onSurfaceVariant = MutedInk, error = WrongRed,
    ),
    typography = Typography(
        headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold),
        titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
        bodyLarge = TextStyle(fontSize = 18.sp, lineHeight = 25.sp),
        bodyMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp),
        labelLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold),
    ),
    content = content,
)

/** Scrolling page that keeps clear of the status bar, keyboard and screen edges. */
@Composable
fun Page(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    scroll: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) = Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(scroll).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            if (onBack != null) {
                Row(Modifier.fillMaxWidth()) {
                    TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) { Text("← Back") }
                }
            }
            if (title != null) Heading(title)
            content()
        }
    }
}

@Composable
fun Heading(text: String) = Text(
    text, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center,
    modifier = Modifier.padding(vertical = 8.dp).semantics { heading() },
)

@Composable
fun BigButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    color: Color = Purple, enabled: Boolean = true,
) = Button(
    onClick, modifier.fillMaxWidth().padding(vertical = 6.dp).heightIn(min = 56.dp), enabled,
    shape = RoundedCornerShape(20.dp),
    colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
) { Text(text, textAlign = TextAlign.Center) }

/** Tells the child, and screen readers, that something could not be saved. */
@Composable
fun SaveError(what: String) = Text(
    "$what Ask a grown-up to check that the phone has free space, then try again.",
    style = MaterialTheme.typography.bodyLarge, color = WrongRed, textAlign = TextAlign.Center,
    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
)
