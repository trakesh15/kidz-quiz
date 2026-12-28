package com.kidzquiz.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kidzquiz.app.data.ProgressStore
import com.kidzquiz.app.ui.KidzQuizApp
import com.kidzquiz.app.ui.KidzQuizTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // The app is always light, so the bars need dark icons even when the phone is in dark mode.
        // Android 7 cannot darken the navigation icons, so it gets a dark bar behind them instead.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.argb(0x80, 0x1B, 0x1B, 0x1B)),
        )
        super.onCreate(savedInstanceState)
        val store = ProgressStore(this)
        setContent { KidzQuizTheme { KidzQuizApp(store) } }
    }
}
