package com.kokouliss.closetanything.core.data.log

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** The file side of [AppLog]; the logcat mirror needs a phone. */
class AppLogTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val twoMegabytes = 2 * 1024 * 1024

    @Test
    fun aLineHasTimeLevelTagAndMessage() {
        AppLog.start(folder.root)
        AppLog.write('I', "Test", "hello", null)
        val line = AppLog.tail()
        assertTrue(Regex("""\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.\d{3} I/Test: hello\n""").matches(line), line)
    }

    @Test
    fun anErrorBringsItsStackTrace() {
        AppLog.start(folder.root)
        AppLog.write('E', "Test", "broke", IllegalStateException("boom"))
        val text = AppLog.tail()
        assertTrue("E/Test: broke" in text, text)
        assertTrue("java.lang.IllegalStateException: boom" in text, text)
        assertTrue("AppLogTest" in text, text)
    }

    @Test
    fun tailGivesWholeLinesFromTheEnd() {
        AppLog.start(folder.root)
        repeat(3) { AppLog.write('I', "T", "line $it", null) }
        val tail = AppLog.tail(maxChars = 40)
        assertTrue(tail.endsWith("I/T: line 2\n"), tail)
        assertTrue(tail.startsWith("20"), tail)
        assertFalse("line 1" in tail, tail)
    }

    @Test
    fun aFullFileBecomesThePreviousOne() {
        AppLog.start(folder.root)
        AppLog.write('I', "T", "x".repeat(twoMegabytes + 1), null)
        AppLog.write('I', "T", "fresh", null)
        assertTrue(File(folder.root, "closet-anything.previous.log").length() > twoMegabytes)
        assertTrue(AppLog.tail().endsWith("I/T: fresh\n"))
        assertFalse("xxx" in AppLog.tail())
    }

    @Test
    fun clearRemovesBothFiles() {
        AppLog.start(folder.root)
        AppLog.write('I', "T", "x".repeat(twoMegabytes + 1), null)
        AppLog.write('I', "T", "fresh", null)
        AppLog.clear()
        assertEquals(0, folder.root.list().orEmpty().size)
        assertEquals("", AppLog.tail())
    }

    @Test
    fun redactHidesKeysAndTokensInAUrl() {
        assertEquals(
            "https://api.themoviedb.org/3/search/movie?api_key=***&query=dune",
            AppLog.redact("https://api.themoviedb.org/3/search/movie?api_key=abc123&query=dune"),
        )
        assertEquals(
            "https://api.rawg.io/api/games?key=***&search=zelda",
            AppLog.redact("https://api.rawg.io/api/games?key=s3cret&search=zelda"),
        )
        assertEquals("https://x.example/a?q=1&token=***", AppLog.redact("https://x.example/a?q=1&token=t0k3n"))
        assertEquals("https://openlibrary.org/search.json?q=dune", AppLog.redact("https://openlibrary.org/search.json?q=dune"))
    }
}
