package com.kidzquiz.app

import com.kidzquiz.app.content.PrivacyPolicy
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class PrivacyPolicyTest {
    @Test fun appAndWebPageShowTheSamePolicy() {
        val page = File("../store/privacy-policy.html").readText().substringAfter("</h1>")
        val web = Regex("<(h2|p|li)>(.*?)</\\1>", RegexOption.DOT_MATCHES_ALL).findAll(page).map {
            val text = it.groupValues[2].replace(Regex("<[^>]+>"), "")
            when (it.groupValues[1]) { "h2" -> "# $text"; "li" -> "• $text"; else -> text }
        }.toList()
        assertEquals(web.joinToString("\n"), PrivacyPolicy.blocks.joinToString("\n"))
    }
}
