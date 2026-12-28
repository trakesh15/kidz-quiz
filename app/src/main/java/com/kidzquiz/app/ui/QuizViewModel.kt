package com.kidzquiz.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kidzquiz.app.content.QuizFactory
import com.kidzquiz.app.data.ProgressStore
import com.kidzquiz.app.model.LevelKey
import com.kidzquiz.app.model.Question
import com.kidzquiz.app.model.Theme
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.random.Random

/** A finished quiz that has been saved. */
data class QuizResult(val score: Int, val isNew: Boolean)

/** Holds one quiz. The seed and answers are saved, so it survives rotation and the app being closed by Android. */
class QuizViewModel(private val store: ProgressStore, private val saved: SavedStateHandle) : ViewModel() {
    private val key = LevelKey(
        saved.get<String>("grade")!!.toInt(), Theme.valueOf(saved.get<String>("theme")!!), saved.get<String>("level")!!.toInt(),
    )
    private val seed: Long = saved["seed"] ?: Random.nextLong().also { saved["seed"] = it }
    val questions: List<Question> = QuizFactory.create(key, seed)

    /** Answers given so far, one per question. */
    private var answers by mutableStateOf<List<String>>(saved.get<ArrayList<String>>("answers").orEmpty())
    var index by mutableStateOf(saved["index"] ?: 0)
        private set
    private var saving = false

    /** Set once the quiz is saved. Kept here, not sent to a callback, so a rotation during the save cannot lose it. */
    var result by mutableStateOf<QuizResult?>(null)
        private set
    var saveFailed by mutableStateOf(false)
        private set

    val question: Question get() = questions[index]
    val given: String? get() = answers.getOrNull(index)
    val score: Int get() = answers.zip(questions).count { (a, q) -> a == q.answer }

    fun answer(text: String) {
        if (given != null) return
        answers = answers + text
        saved["answers"] = ArrayList(answers)
    }

    /** Goes to the next question or, after the last one, saves the quiz. Can be called again if saving failed. */
    fun next() {
        if (given == null || saving || result != null) return
        if (index < questions.lastIndex) {
            index++
            saved["index"] = index
            return
        }
        saving = true
        viewModelScope.launch {
            try {
                result = QuizResult(score, store.recordResult(key, score, System.currentTimeMillis()))
                saveFailed = false
            } catch (_: IOException) {
                saveFailed = true
            } finally {
                saving = false
            }
        }
    }

    companion object {
        fun factory(store: ProgressStore) = viewModelFactory {
            initializer { QuizViewModel(store, createSavedStateHandle()) }
        }
    }
}
