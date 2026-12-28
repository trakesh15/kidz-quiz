package com.kidzquiz.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kidzquiz.app.data.Progress
import com.kidzquiz.app.data.ProgressStore
import com.kidzquiz.app.model.LevelKey
import com.kidzquiz.app.model.Theme
import kotlinx.coroutines.launch
import java.io.IOException

private const val KEY_ROUTE = "{grade}/{theme}/{level}"
private fun LevelKey.route() = "$grade/${theme.name}/$level"
private fun NavBackStackEntry.text(name: String) = arguments?.getString(name).orEmpty()
private fun NavBackStackEntry.levelKey() =
    LevelKey(text("grade").toInt(), Theme.valueOf(text("theme")), text("level").toInt())

/** Returns false if the phone could not save. */
private suspend fun ProgressStore.trySaveProfile(name: String, grade: Int): Boolean =
    try {
        saveProfile(name, grade)
        true
    } catch (_: IOException) {
        false
    }

@Composable
fun KidzQuizApp(store: ProgressStore) {
    val loaded by remember(store) { store.progress }.collectAsState(initial = null)
    val progress: Progress = loaded ?: return Box(Modifier.fillMaxSize().background(Cream))
    val scope = rememberCoroutineScope()
    val nav = rememberNavController()
    // Ignores taps on a screen that is already fading out, so a double tap goes back only once.
    fun back(from: NavBackStackEntry): () -> Unit = {
        if (from.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) && nav.previousBackStackEntry != null) nav.popBackStack()
    }
    val openPrivacy: () -> Unit = { nav.navigate("privacy") { launchSingleTop = true } }
    val start = remember { if (progress.nickname == null) "welcome" else "home" }

    NavHost(nav, startDestination = start) {
        composable("welcome") {
            var failed by remember { mutableStateOf(false) }
            ProfileScreen(progress, failed, onBack = null, onPrivacy = openPrivacy) { name, grade ->
                scope.launch {
                    failed = !store.trySaveProfile(name, grade)
                    if (!failed) nav.navigate("home") { popUpTo("welcome") { inclusive = true }; launchSingleTop = true }
                }
            }
        }
        composable("profile") { entry ->
            var failed by remember { mutableStateOf(false) }
            ProfileScreen(progress, failed, onBack = back(entry), onPrivacy = openPrivacy) { name, grade ->
                scope.launch {
                    failed = !store.trySaveProfile(name, grade)
                    if (!failed) nav.popBackStack("home", inclusive = false)
                }
            }
        }
        composable("privacy") { entry -> PrivacyScreen(back(entry)) }
        composable("home") {
            HomeScreen(
                progress,
                onTheme = { nav.navigate("levels/${it.name}") { launchSingleTop = true } },
                onStickers = { nav.navigate("stickers") { launchSingleTop = true } },
                onProfile = { nav.navigate("profile") { launchSingleTop = true } },
            )
        }
        composable("levels/{theme}") { entry ->
            LevelsScreen(progress, Theme.valueOf(entry.text("theme")), back(entry)) {
                nav.navigate("quiz/${it.route()}") { launchSingleTop = true }
            }
        }
        composable("stickers") { entry -> StickerBookScreen(progress, back(entry)) }
        composable("quiz/$KEY_ROUTE") { entry ->
            val key = entry.levelKey()
            QuizScreen(key, viewModel<QuizViewModel>(factory = QuizViewModel.factory(store)), onLeave = back(entry)) { score, isNew ->
                nav.navigate("result/${key.route()}/$score/$isNew") {
                    popUpTo("quiz/$KEY_ROUTE") { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
        composable("result/$KEY_ROUTE/{score}/{isNew}") { entry ->
            val key = entry.levelKey()
            fun play(next: LevelKey) = nav.navigate("quiz/${next.route()}") {
                popUpTo("result/$KEY_ROUTE/{score}/{isNew}") { inclusive = true }
                launchSingleTop = true
            }
            ResultScreen(
                key, entry.text("score").toInt(), entry.text("isNew").toBoolean(),
                onPlay = ::play, onLevels = back(entry),
                onStickers = { nav.navigate("stickers") { launchSingleTop = true } },
            )
        }
    }
}
