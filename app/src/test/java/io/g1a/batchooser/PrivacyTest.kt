package io.g1a.batchooser

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/** The policy in the app, the repository and on the web must agree. */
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

    @Test
    fun theWebPageHasThePublishedPolicy() {
        val page = File("../docs/privacy.html").readText()
        // Every line of the policy but its headings, which the page words itself.
        val policy = File("../PRIVACY.md").readLines()
            .filter { it.isNotBlank() && !it.startsWith("#") }

        assertTrue(policy.isNotEmpty())
        policy.forEach { assertTrue(it, it in page) }
    }
}
