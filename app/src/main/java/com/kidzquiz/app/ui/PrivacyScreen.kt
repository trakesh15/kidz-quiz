package com.kidzquiz.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kidzquiz.app.content.PrivacyPolicy

/** Shows the policy as plain text, so it works offline and never opens a website. */
@Composable
fun PrivacyScreen(onBack: () -> Unit) = Page(title = "Privacy Policy", onBack = onBack) {
    PrivacyPolicy.blocks.forEach { block ->
        if (block.startsWith("# ")) {
            Text(
                block.removePrefix("# "), style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 4.dp).semantics { heading() },
            )
        } else {
            Text(
                block, style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth().padding(start = if (block.startsWith("• ")) 12.dp else 0.dp, top = 4.dp, bottom = 4.dp),
            )
        }
    }
}
