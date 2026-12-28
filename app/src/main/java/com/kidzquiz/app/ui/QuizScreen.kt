package com.kidzquiz.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kidzquiz.app.model.LevelKey
import com.kidzquiz.app.model.Question
import com.kidzquiz.app.model.Theme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(levelKey: LevelKey, quiz: QuizViewModel, onLeave: () -> Unit, onFinished: (Int, Boolean) -> Unit) {
    var askLeave by rememberSaveable { mutableStateOf(false) }
    BackHandler { askLeave = true }
    val speaker = if (levelKey.theme == Theme.SPELLING) rememberSpeaker() else null
    val scroll = rememberScrollState()
    LaunchedEffect(quiz.index) { if (quiz.given == null) scroll.scrollTo(0) }
    val result = quiz.result
    LaunchedEffect(result) { if (result != null) onFinished(result.score, result.isNew) }
    val color = levelKey.theme.color
    val question = quiz.question
    val given = quiz.given

    Page(onBack = { askLeave = true }, scroll = scroll) {
        // Wraps onto two lines when the text size is large.
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Question ${quiz.index + 1} of ${quiz.questions.size}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(end = 16.dp))
            Text("✓ ${quiz.score} right", style = MaterialTheme.typography.labelLarge, color = RightGreen)
        }
        LinearProgressIndicator(
            progress = { (quiz.index + if (given == null) 0 else 1) / quiz.questions.size.toFloat() },
            color = color, trackColor = LockedGrey, drawStopIndicator = {},
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp).heightIn(min = 10.dp).clearAndSetSemantics {},
        )
        Surface(color = Color.White, shape = RoundedCornerShape(24.dp), shadowElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    question.prompt, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { contentDescription = question.prompt.replace("_", " blank ") },
                )
                val word = question.spokenWord
                if (speaker != null && word != null) {
                    // Always shown, so the answers never move when the voice finishes loading.
                    OutlinedButton(
                        { speaker.speak?.invoke(word) }, Modifier.padding(top = 10.dp).heightIn(min = 48.dp),
                        enabled = speaker.speak != null,
                    ) { Text(if (speaker.failed) "🔇 No sound here" else "🔊 Hear the word") }
                }
            }
        }
        Column(Modifier.padding(vertical = 12.dp)) {
            when (question) {
                is Question.Choice -> question.options.forEach { Option(it, question.answer, given) { quiz.answer(it) } }
                is Question.Tiles -> key(quiz.index) { Tiles(question, given, color, quiz::answer) }
            }
        }
        if (given != null) {
            Feedback(question, given == question.answer)
            // Small screens would otherwise hide the feedback and this button.
            val nextButton = remember { BringIntoViewRequester() }
            LaunchedEffect(quiz.index, quiz.saveFailed) { nextButton.bringIntoView() }
            if (quiz.saveFailed) SaveError("We couldn't save your result.")
            BigButton(
                when {
                    quiz.saveFailed -> "Try again"
                    quiz.index == quiz.questions.lastIndex -> "See my result"
                    else -> "Next question"
                },
                quiz::next,
                Modifier.bringIntoViewRequester(nextButton),
            )
        }
    }

    if (askLeave) {
        AlertDialog(
            onDismissRequest = { askLeave = false },
            title = { Text("Stop this quiz?") },
            text = { Text("Your answers in this quiz won't be saved.", style = MaterialTheme.typography.bodyLarge) },
            confirmButton = { TextButton({ askLeave = false }) { Text("Keep playing") } },
            dismissButton = { TextButton({ askLeave = false; onLeave() }) { Text("Stop") } },
        )
    }
}

@Composable
private fun Option(text: String, answer: String, given: String?, onClick: () -> Unit) {
    val isRight = given != null && text == answer
    val isWrongPick = given == text && text != answer
    val (fill, edge) = when {
        isRight -> RightPale to RightGreen
        isWrongPick -> WrongPale to WrongRed
        else -> Color.White to Color(0xFFCFC8DE)
    }
    Surface(
        onClick = onClick, enabled = given == null, color = fill, contentColor = Ink,
        shape = RoundedCornerShape(18.dp), border = BorderStroke(2.dp, edge),
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
    ) {
        Row(
            Modifier.heightIn(min = 58.dp).padding(horizontal = 18.dp, vertical = 12.dp),
            Arrangement.SpaceBetween, Alignment.CenterVertically,
        ) {
            Text(text, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            if (isRight) Text("✓ Right answer", color = RightGreen, style = MaterialTheme.typography.bodyMedium)
            if (isWrongPick) Text("✗ Your answer", color = WrongRed, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Tiles(question: Question.Tiles, given: String?, color: Color, onAnswer: (String) -> Unit) {
    // Positions of the tapped tiles, in order.
    var picked by rememberSaveable { mutableStateOf(listOf<Int>()) }
    val built = given ?: picked.map { question.tiles[it] }.joinToString("")
    val edge = when (given) { null -> color; question.answer -> RightGreen; else -> WrongRed }
    val gap = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)

    FlowRow(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            contentDescription = if (built.isEmpty()) "Your word is empty" else "Your word: ${built.toList().joinToString(" ")}"
        },
        horizontalArrangement = gap, verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(question.answer.length) { i ->
            Surface(color = Color.White, border = BorderStroke(2.dp, edge), shape = RoundedCornerShape(10.dp)) {
                Text(
                    built.getOrNull(i)?.toString() ?: " ", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(min = 38.dp).padding(vertical = 8.dp).clearAndSetSemantics {},
                )
            }
        }
    }
    if (given != null) return
    FlowRow(
        Modifier.fillMaxWidth().padding(vertical = 18.dp),
        horizontalArrangement = gap, verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        question.tiles.forEachIndexed { i, letter ->
            val used = i in picked
            Surface(
                onClick = { if (picked.size < question.answer.length) picked = picked + i },
                enabled = !used, color = if (used) LockedGrey else color,
                contentColor = if (used) MutedInk else Color.White, shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    letter.toString(), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(min = 50.dp).padding(vertical = 11.dp),
                )
            }
        }
    }
    OutlinedButton(
        { picked = picked.dropLast(1) }, Modifier.fillMaxWidth().heightIn(min = 52.dp), enabled = picked.isNotEmpty(),
    ) { Text("⌫ Undo last letter") }
    BigButton("Check my word", { onAnswer(built) }, enabled = built.length == question.answer.length)
}

@Composable
private fun Feedback(question: Question, right: Boolean) = Surface(
    color = if (right) RightPale else WrongPale, contentColor = Ink, shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
) {
    Column(Modifier.padding(16.dp)) {
        Text(
            if (right) "✓ Well done!" else "✗ Not quite. The answer is ${question.answer}.",
            style = MaterialTheme.typography.labelLarge, color = if (right) RightGreen else WrongRed,
        )
        Text(question.explanation, style = MaterialTheme.typography.bodyMedium)
    }
}
