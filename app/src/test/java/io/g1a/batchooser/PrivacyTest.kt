package io.g1a.batchooser

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/** The policy in the app and the one published from the repository must agree. */
class PrivacyTest {
    @Test
    fun theAppShowsThePublishedPolicy() {
        // Unit tests run in the module's directory.
        val inApp = File("src/main/res/values/strings.xml").readText()
            .substringAfter("<string name=\"about_privacy\">")
            .substringBefore("</string>")
            .replace("\\n", "\n")

        assertTrue(inApp.isNotBlank())
        assertTrue(inApp in File("../PRIVACY.md").readText())
    }
}
