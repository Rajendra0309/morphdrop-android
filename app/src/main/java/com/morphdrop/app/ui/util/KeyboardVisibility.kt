package com.morphdrop.app.ui.util

import android.view.ViewTreeObserver
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Whether the software keyboard (IME) is currently visible.
 *
 * Read from the view's root window insets on every layout pass. The
 * Compose WindowInsets companion APIs for this (WindowInsets.ime,
 * WindowInsets.isImeVisible, WindowInsets.imeAnimationTarget) are
 * hidden/deprecated in the Compose version this project builds against
 * (BOM 2026.02.01) and do not resolve, so they cannot be used here.
 * This uses only stable androidx.core APIs and only *reads* insets —
 * it never installs an insets listener of its own, so Compose's own
 * insets dispatch (imePadding, the bottom nav) is untouched.
 */
@Composable
fun rememberImeVisible(): Boolean {
    val view = LocalView.current
    var imeVisible by remember { mutableStateOf(false) }
    DisposableEffect(view) {
        val listener = ViewTreeObserver.OnGlobalLayoutListener {
            val insets = ViewCompat.getRootWindowInsets(view)
            imeVisible = insets?.isVisible(WindowInsetsCompat.Type.ime()) == true
        }
        view.viewTreeObserver.addOnGlobalLayoutListener(listener)
        // Initial read — the keyboard may already be open.
        listener.onGlobalLayout()
        onDispose {
            view.viewTreeObserver.removeOnGlobalLayoutListener(listener)
        }
    }
    return imeVisible
}
