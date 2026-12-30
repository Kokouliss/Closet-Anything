package com.kokouliss.closetanything.core.ui.component

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class LoaderTest {

    @Test
    fun piecesArriveOneAfterTheOtherAndLeaveTogether() {
        // A loop starts with nothing there and ends with nothing there, so it repeats without a jump.
        for (index in 0 until PIECES) assertEquals(0f, arrival(0f, index))
        assertEquals(1f, leaving(1f))
        // Part of the way in, each piece is ahead of the next.
        for (index in 1 until PIECES) assertTrue(arrival(0.3f, index - 1) >= arrival(0.3f, index))
        assertTrue(arrival(0.3f, 1) > arrival(0.3f, 2) && arrival(0.3f, 2) > arrival(0.3f, 3))
        // Nobody leaves before everyone is in place.
        for (step in 0..100) {
            val t = step / 100f
            if (leaving(t) > 0f) for (index in 0 until PIECES) assertEquals(1f, arrival(t, index))
        }
    }

    @Test
    fun aPhoneWithAnimationsOffShowsEverythingInPlace() {
        for (index in 0 until PIECES) assertEquals(1f, arrival(LOADER_AT_REST, index))
        assertEquals(0f, leaving(LOADER_AT_REST))
    }
}
