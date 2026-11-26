package com.morphdrop.app.domain.model

/**
 * The app's visual style. Separate from [ThemeMode] (light / dark /
 * system): this picks the design language, not the brightness.
 *
 * - NEO_BRUTALIST: the v2.0.0 look — website palette, ink borders, hard
 *   shadows. Default for everyone, on every Android version (a fixed
 *   palette, so it needs no wallpaper colors).
 * - SYSTEM: follow the phone — wallpaper dynamic colors on Android 12+
 *   when the "Match wallpaper" setting is on, otherwise the Ember
 *   palette. On Android 8–11 there is no wallpaper-color API, so SYSTEM
 *   is Ember there by definition.
 */
enum class AppThemeStyle {
    NEO_BRUTALIST,
    SYSTEM
}
