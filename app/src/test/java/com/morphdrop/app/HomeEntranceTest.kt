package com.morphdrop.app

import com.morphdrop.app.ui.screens.home.homeEntranceDelayMs
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The Home grid entrance staggers 30ms per card and caps at 600ms, so
 * the last visible card never waits over half a second.
 */
class HomeEntranceTest {

    @Test
    fun `first card has no delay`() {
        assertEquals(0, homeEntranceDelayMs(0))
    }

    @Test
    fun `delay grows 30ms per card`() {
        assertEquals(30, homeEntranceDelayMs(1))
        assertEquals(90, homeEntranceDelayMs(3))
        assertEquals(270, homeEntranceDelayMs(9))
    }

    @Test
    fun `delay caps at 600ms for long lists`() {
        assertEquals(600, homeEntranceDelayMs(20))
        assertEquals(600, homeEntranceDelayMs(41))
    }
}
