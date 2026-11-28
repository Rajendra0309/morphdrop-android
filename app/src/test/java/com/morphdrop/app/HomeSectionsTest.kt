package com.morphdrop.app

import com.morphdrop.app.ui.screens.home.DROP_ZONE_CORNER_FORMATS
import com.morphdrop.app.ui.screens.home.toggleCollapsed
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Collapsible Home sections: toggling adds a section to the collapsed
 * set, toggling again removes it, and the drop zone keeps its four
 * corner file types.
 */
class HomeSectionsTest {

    @Test
    fun `toggling a section collapses it`() {
        assertEquals(listOf("Conversions"), toggleCollapsed(emptyList(), "Conversions"))
    }

    @Test
    fun `toggling a collapsed section expands it`() {
        assertEquals(emptyList<String>(), toggleCollapsed(listOf("Conversions"), "Conversions"))
    }

    @Test
    fun `toggling one section leaves the others alone`() {
        assertEquals(
            listOf("Favorites", "Audio"),
            toggleCollapsed(listOf("Favorites"), "Audio")
        )
        assertEquals(
            listOf("Audio"),
            toggleCollapsed(listOf("Favorites", "Audio"), "Favorites")
        )
    }

    @Test
    fun `drop zone has four corner file types`() {
        assertEquals(listOf("PDF", "JPG", "PNG", "DOCX"), DROP_ZONE_CORNER_FORMATS)
    }
}
