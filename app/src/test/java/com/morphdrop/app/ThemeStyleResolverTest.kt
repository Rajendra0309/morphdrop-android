package com.morphdrop.app

import com.morphdrop.app.domain.model.AppThemeStyle
import com.morphdrop.app.domain.model.isBrutalistStyle
import com.morphdrop.app.ui.theme.ResolvedThemeScheme
import com.morphdrop.app.ui.theme.resolveThemeScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeStyleResolverTest {

    @Test
    fun `only neo brutalist carries the brutalist skin`() {
        assertTrue(AppThemeStyle.NEO_BRUTALIST.isBrutalistStyle())
        assertFalse(AppThemeStyle.SYSTEM.isBrutalistStyle())
    }

    @Test
    fun `neo brutalist wins over wallpaper colors on supported devices`() {
        assertEquals(
            ResolvedThemeScheme.NEO_BRUTALIST_LIGHT,
            resolveThemeScheme(
                style = AppThemeStyle.NEO_BRUTALIST,
                darkTheme = false,
                dynamicColorEnabled = true,
                supportsDynamicColor = true
            )
        )
        assertEquals(
            ResolvedThemeScheme.NEO_BRUTALIST_DARK,
            resolveThemeScheme(
                style = AppThemeStyle.NEO_BRUTALIST,
                darkTheme = true,
                dynamicColorEnabled = true,
                supportsDynamicColor = true
            )
        )
    }

    @Test
    fun `system with wallpaper colors on android 12 plus uses dynamic`() {
        assertEquals(
            ResolvedThemeScheme.DYNAMIC_LIGHT,
            resolveThemeScheme(
                style = AppThemeStyle.SYSTEM,
                darkTheme = false,
                dynamicColorEnabled = true,
                supportsDynamicColor = true
            )
        )
        assertEquals(
            ResolvedThemeScheme.DYNAMIC_DARK,
            resolveThemeScheme(
                style = AppThemeStyle.SYSTEM,
                darkTheme = true,
                dynamicColorEnabled = true,
                supportsDynamicColor = true
            )
        )
    }

    @Test
    fun `system below android 12 falls back to ember even with wallpaper colors on`() {
        assertEquals(
            ResolvedThemeScheme.EMBER_LIGHT,
            resolveThemeScheme(
                style = AppThemeStyle.SYSTEM,
                darkTheme = false,
                dynamicColorEnabled = true,
                supportsDynamicColor = false
            )
        )
        assertEquals(
            ResolvedThemeScheme.EMBER_DARK,
            resolveThemeScheme(
                style = AppThemeStyle.SYSTEM,
                darkTheme = true,
                dynamicColorEnabled = true,
                supportsDynamicColor = false
            )
        )
    }

    @Test
    fun `system without wallpaper colors uses ember`() {
        assertEquals(
            ResolvedThemeScheme.EMBER_LIGHT,
            resolveThemeScheme(
                style = AppThemeStyle.SYSTEM,
                darkTheme = false,
                dynamicColorEnabled = false,
                supportsDynamicColor = true
            )
        )
        assertEquals(
            ResolvedThemeScheme.EMBER_DARK,
            resolveThemeScheme(
                style = AppThemeStyle.SYSTEM,
                darkTheme = true,
                dynamicColorEnabled = false,
                supportsDynamicColor = true
            )
        )
    }
}
