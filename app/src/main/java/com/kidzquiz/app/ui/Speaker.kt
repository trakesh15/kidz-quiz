package com.kidzquiz.app.ui

import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/** [speak] is null until a voice is ready. [failed] means this device has no English voice. */
class Speaker(val speak: ((String) -> Unit)?, val failed: Boolean)

@Composable
fun rememberSpeaker(): Speaker {
    val context = LocalContext.current.applicationContext
    var ready by remember { mutableStateOf<TextToSpeech?>(null) }
    var failed by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            val tts = engine
            if (status == TextToSpeech.SUCCESS && tts != null) {
                val locale = Locale.getDefault().takeIf { it.language == "en" } ?: Locale.US
                val ok = listOf(locale, Locale.US).any { tts.setLanguage(it) >= TextToSpeech.LANG_AVAILABLE }
                if (ok) {
                    tts.setSpeechRate(0.8f)
                    ready = tts
                }
            }
            failed = ready == null
        }
        onDispose { ready = null; engine.shutdown() }
    }
    val speak: ((String) -> Unit)? = ready?.let { tts -> { word -> tts.speak(word, TextToSpeech.QUEUE_FLUSH, null, "word") } }
    return Speaker(speak, failed)
}
