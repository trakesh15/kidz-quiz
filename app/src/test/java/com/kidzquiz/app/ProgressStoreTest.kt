package com.kidzquiz.app

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.kidzquiz.app.data.ProgressStore
import com.kidzquiz.app.data.startAfresh
import com.kidzquiz.app.model.LevelKey
import com.kidzquiz.app.model.Theme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.IOException

class ProgressStoreTest {
    private class InMemory : DataStore<Preferences> {
        override val data = MutableStateFlow(emptyPreferences())
        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences) =
            transform(data.value).also { data.value = it }
    }

    /** Fails to load the given number of times, then works. */
    private class FailsToLoad(times: Int) : DataStore<Preferences> {
        private val working = InMemory()
        private var left = times
        override val data = flow {
            if (left-- > 0) throw IOException("cannot read")
            working.data.collect { emit(it) }
        }
        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences) = working.updateData(transform)
    }

    @get:Rule val folder = TemporaryFolder()

    private val key = LevelKey(2, Theme.SPELLING, 1)

    @Test fun damagedFileStartsAfreshAndCanBeSavedAgain() = runBlocking {
        val file = folder.newFile("progress.preferences_pb").apply { writeBytes(ByteArray(64) { -1 }) }
        val store = ProgressStore(PreferenceDataStoreFactory.create(startAfresh) { file })
        assertNull(store.progress.first().nickname)
        store.saveProfile("Star", 2)
        assertEquals("Star", store.progress.first().nickname)
    }

    @Test fun shortLoadingProblemDoesNotHideProgress() = runTest {
        val data = FailsToLoad(times = 2)
        val store = ProgressStore(data)
        store.saveProfile("Star", 2)
        assertEquals("Star", store.progress.first().nickname)
    }

    @Test fun progressComesBackAfterALongLoadingProblem() = runTest {
        val store = ProgressStore(FailsToLoad(times = 6))
        store.saveProfile("Star", 2)
        assertNull(store.progress.first().nickname)
        assertEquals("Star", store.progress.first { it.nickname != null }.nickname)
    }

    @Test fun failingGivesNoStickerAndKeepsBestScore() = runBlocking {
        val store = ProgressStore(InMemory())
        assertFalse(store.recordResult(key, 6, 100))
        assertFalse(store.recordResult(key, 3, 200))
        val p = store.progress.first()
        assertEquals(6, p.bestScores[key])
        assertTrue(p.stickers.isEmpty())
    }

    @Test fun stickerIsWonOnceAndKeepsItsFirstDate() = runBlocking {
        val store = ProgressStore(InMemory())
        assertTrue(store.recordResult(key, 7, 100))
        assertFalse(store.recordResult(key, 10, 200))
        val p = store.progress.first()
        assertEquals(mapOf(key to 100L), p.stickers)
        assertEquals(10, p.bestScores[key])
    }

    @Test fun changingGradeKeepsProgress() = runBlocking {
        val store = ProgressStore(InMemory())
        store.saveProfile("Star", 2)
        store.recordResult(key, 8, 100)
        store.saveProfile("Star", 5)
        val p = store.progress.first()
        assertEquals(5, p.grade)
        assertEquals(8, p.bestScores[key])
    }
}
