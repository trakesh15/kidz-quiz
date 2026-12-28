package com.kidzquiz.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kidzquiz.app.model.LevelKey
import com.kidzquiz.app.model.Rules
import com.kidzquiz.app.model.Theme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import java.io.IOException

data class Progress(
    val nickname: String? = null,
    val grade: Int = 1,
    val bestScores: Map<LevelKey, Int> = emptyMap(),
    /** When each sticker was won, in milliseconds. */
    val stickers: Map<LevelKey, Long> = emptyMap(),
)

/** Starts afresh if the saved file is damaged. Without this, every later save would fail too. */
internal val startAfresh = ReplaceFileCorruptionHandler { emptyPreferences() }

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("progress", startAfresh)

class ProgressStore(private val store: DataStore<Preferences>) {

    constructor(context: Context) : this(context.applicationContext.dataStore)

    val progress: Flow<Progress> = store.data
        .retryWhen { error, attempt ->
            if (error !is IOException) return@retryWhen false
            // Show the app without progress rather than a blank screen, but keep trying to load it.
            if (attempt == QUICK_RETRIES) emit(emptyPreferences())
            delay(if (attempt < QUICK_RETRIES) 200 else 2000)
            true
        }
        .map(::read)

    /** Throws an [IOException] if the phone cannot save, for example because it is full. */
    suspend fun saveProfile(nickname: String, grade: Int) {
        store.edit {
            it[NICKNAME] = nickname
            it[GRADE] = grade
        }
    }

    /**
     * Saves a finished quiz. Returns true if it won a sticker the child did not have yet.
     * Throws an [IOException] if the phone cannot save.
     */
    suspend fun recordResult(key: LevelKey, score: Int, now: Long): Boolean {
        var isNew = false
        store.edit {
            it[bestKey(key)] = maxOf(score, it[bestKey(key)] ?: 0)
            isNew = Rules.passed(score) && it[stickerKey(key)] == null
            if (isNew) it[stickerKey(key)] = now
        }
        return isNew
    }

    private fun read(p: Preferences): Progress = Progress(
        nickname = p[NICKNAME],
        grade = p[GRADE] ?: 1,
        bestScores = allKeys.mapNotNull { k -> p[bestKey(k)]?.let { k to it } }.toMap(),
        stickers = allKeys.mapNotNull { k -> p[stickerKey(k)]?.let { k to it } }.toMap(),
    )

    private companion object {
        const val QUICK_RETRIES = 3L
        val NICKNAME = stringPreferencesKey("nickname")
        val GRADE = intPreferencesKey("grade")
        fun id(k: LevelKey) = "${k.grade}_${k.theme.name}_${k.level}"
        fun bestKey(k: LevelKey) = intPreferencesKey("best_${id(k)}")
        fun stickerKey(k: LevelKey) = longPreferencesKey("sticker_${id(k)}")
        val allKeys = Rules.GRADES.flatMap { g -> Theme.entries.flatMap { t -> Rules.LEVELS.map { LevelKey(g, t, it) } } }
    }
}
