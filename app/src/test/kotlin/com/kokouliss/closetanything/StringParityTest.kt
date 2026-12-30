package com.kokouliss.closetanything

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

/**
 * English and Greek are two drafts of the same app, so every module's values/strings.xml and
 * values-el/strings.xml must name the same strings, plurals and arrays. A key in one and not the
 * other is a word the other language would show in English, or a crash.
 */
class StringParityTest {

    @Test
    fun everyModuleHasTheSameKeysInEnglishAndGreek() {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "settings.gradle.kts").exists() }
        val english = root.walkTopDown()
            .filter { it.name == "strings.xml" && it.parentFile.name == "values" && it.parentFile.parentFile.name == "res" && "/build/" !in it.path }
            .toList()
        assertTrue(english.isNotEmpty(), "No strings.xml found under $root")
        english.forEach { en ->
            val el = File(en.parentFile.parentFile, "values-el/strings.xml")
            assertTrue(el.exists(), "${en.relativeTo(root)} has no Greek file")
            assertEquals(keys(en), keys(el), "${en.relativeTo(root)} and its Greek file name different strings")
        }
    }

    private fun keys(file: File): Set<String> = KEY.findAll(file.readText()).map { it.groupValues[1] + " " + it.groupValues[2] }.toSet()

    private companion object {
        /** The element and the name of each string, plural or array. A name marked as not to be translated is one language's alone. */
        val KEY = Regex("""<(string|plurals|string-array)\s+name="([^"]+)"(?![^>]*translatable="false")""")
    }
}
