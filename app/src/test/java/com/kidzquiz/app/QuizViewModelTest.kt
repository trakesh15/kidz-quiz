package com.kidzquiz.app

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.SavedStateHandle
import com.kidzquiz.app.data.ProgressStore
import com.kidzquiz.app.model.LevelKey
import com.kidzquiz.app.model.Theme
import com.kidzquiz.app.ui.QuizResult
import com.kidzquiz.app.ui.QuizViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {
    /** Storage that can be made to fail, or to wait until the test lets it finish. */
    private class Storage : DataStore<Preferences> {
        override val data = MutableStateFlow(emptyPreferences())
        var full = false
        var gate: CompletableDeferred<Unit>? = null
        var saves = 0
        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
            gate?.await()
            if (full) throw IOException("disk full")
            saves++
            return transform(data.value).also { data.value = it }
        }
    }

    private val storage = Storage()
    private val store = ProgressStore(storage)
    private val key = LevelKey(2, Theme.GEOGRAPHY, 1)
    private val saved = SavedStateHandle(mapOf("grade" to "2", "theme" to "GEOGRAPHY", "level" to "1"))

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    /** Answers every question, the first [wrong] of them wrongly, and stops on the last one. */
    private fun QuizViewModel.answerAll(wrong: Int = 0) = repeat(questions.size) { i ->
        answer(if (i < wrong) "not this" else question.answer)
        if (i < questions.lastIndex) next()
    }

    @Test fun cannotSkipAQuestionOrChangeAnAnswer() {
        val quiz = QuizViewModel(store, saved)
        quiz.next()
        assertEquals(0, quiz.index)
        quiz.answer("not this")
        quiz.answer(quiz.question.answer)
        assertEquals("not this", quiz.given)
        assertEquals(0, quiz.score)
    }

    @Test fun finishingSavesTheScoreAndSticker() = runBlocking {
        val quiz = QuizViewModel(store, saved)
        quiz.answerAll(wrong = 2)
        assertNull(quiz.result)
        quiz.next()
        assertEquals(QuizResult(8, isNew = true), quiz.result)
        assertEquals(8, store.progress.first().bestScores[key])
    }

    @Test fun quizIsRestoredFromSavedState() {
        val before = QuizViewModel(store, saved)
        before.answer(before.question.answer)
        before.next()
        before.answer("not this")
        val after = QuizViewModel(store, saved)
        assertEquals(before.questions, after.questions)
        assertEquals(1, after.index)
        assertEquals("not this", after.given)
        assertEquals(1, after.score)
    }

    /** A screen rebuilt during the save must still be able to see the result. */
    @Test fun resultIsKeptWhenTheSaveFinishesLaterAndIsSavedOnce() {
        val quiz = QuizViewModel(store, saved)
        quiz.answerAll()
        val gate = CompletableDeferred<Unit>().also { storage.gate = it }
        quiz.next()
        quiz.next()
        assertNull(quiz.result)
        gate.complete(Unit)
        assertEquals(QuizResult(10, isNew = true), quiz.result)
        quiz.next()
        assertEquals(1, storage.saves)
    }

    @Test fun failedSaveCanBeTriedAgain() {
        val quiz = QuizViewModel(store, saved)
        quiz.answerAll()
        storage.full = true
        quiz.next()
        assertTrue(quiz.saveFailed)
        assertNull(quiz.result)
        storage.full = false
        quiz.next()
        assertFalse(quiz.saveFailed)
        assertEquals(QuizResult(10, isNew = true), quiz.result)
    }
}
