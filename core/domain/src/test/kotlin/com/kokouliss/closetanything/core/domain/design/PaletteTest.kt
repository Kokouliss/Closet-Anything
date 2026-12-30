package com.kokouliss.closetanything.core.domain.design

import com.kokouliss.closetanything.core.domain.design.Palette.Dark
import com.kokouliss.closetanything.core.domain.design.Palette.Light
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The palette is chosen by hand, so this keeps a later change of one colour readable. */
class PaletteTest {

    private fun assertReadable(text: Long, paper: Long, atLeast: Double = 4.5) {
        val ratio = Palette.contrast(text, paper)
        assertTrue(ratio >= atLeast, "${text.toString(16)} on ${paper.toString(16)} is $ratio")
    }

    @Test
    fun lightTextPairsKeepAtLeast4_5to1() = with(Light) {
        for (paper in listOf(BACKGROUND, SURFACE, SURFACE_2)) {
            assertReadable(INK, paper)
            assertReadable(MUTED, paper)
            assertReadable(LEAD_TEXT, paper)
        }
        assertReadable(LEAD_TEXT, LEAD_SOFT)
        assertReadable(ON_LEAD, LEAD)
        assertReadable(DANGER, SURFACE)
        assertReadable(DANGER, DANGER_SOFT)
    }

    @Test
    fun darkTextPairsKeepAtLeast4_5to1() = with(Dark) {
        for (paper in listOf(BACKGROUND, SURFACE, SURFACE_2)) {
            assertReadable(INK, paper)
            assertReadable(MUTED, paper)
            assertReadable(LEAD_TEXT, paper)
        }
        assertReadable(LEAD_TEXT, LEAD_SOFT)
        assertReadable(ON_LEAD, LEAD)
        assertReadable(DANGER, SURFACE)
        assertReadable(DANGER, DANGER_SOFT)
    }

    @Test
    fun outlinesFillsAndPiecesKeepAtLeast3to1() {
        assertReadable(Light.OUTLINE, Light.SURFACE, 3.0)
        assertReadable(Light.LEAD, Light.BACKGROUND, 3.0)
        assertReadable(Dark.OUTLINE, Dark.SURFACE, 3.0)
        assertReadable(Dark.LEAD, Dark.SURFACE, 3.0)
        for (piece in Light.PIECES) for (paper in listOf(Light.BACKGROUND, Light.SURFACE)) assertReadable(piece, paper, 3.0)
        for (piece in Dark.PIECES) for (paper in listOf(Dark.BACKGROUND, Dark.SURFACE, Dark.SURFACE_2)) assertReadable(piece, paper, 3.0)
    }

    @Test
    fun thereAreSixPiecesByDayAndByNight() {
        assertEquals(6, Light.PIECES.size)
        assertEquals(6, Dark.PIECES.size)
    }

    @Test
    fun contrastOfBlackOnWhiteIs21() {
        assertTrue(Palette.contrast(0xFF000000, 0xFFFFFFFF) > 20.9)
    }
}
