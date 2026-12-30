package com.kokouliss.closetanything.core.ui.theme

import java.io.DataInputStream
import java.io.File
import kotlin.test.assertTrue
import org.junit.Test

/** Xiaomi phones put their own weight on an adjustable ("variable") font, so the app ships fixed cuts only. */
class FontFilesTest {

    /** The names of the tables in a TrueType file, read from its directory at the start. */
    private fun tables(file: File): List<String> = DataInputStream(file.inputStream()).use { input ->
        input.skipBytes(4)
        val count = input.readUnsignedShort()
        input.skipBytes(6)
        List(count) { ByteArray(4).also(input::readFully).decodeToString().also { input.skipBytes(12) } }
    }

    @Test
    fun noFontFileIsAdjustable() {
        val fonts = File("src/main/res/font").listFiles { file -> file.extension == "ttf" }.orEmpty()
        assertTrue(fonts.isNotEmpty(), "no font files found, the test looks in the wrong folder")
        for (font in fonts) assertTrue("fvar" !in tables(font), "${font.name} is a variable font: cut a fixed file per weight")
    }
}
