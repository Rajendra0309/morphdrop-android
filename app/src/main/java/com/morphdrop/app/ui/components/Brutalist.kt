package com.morphdrop.app.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.morphdrop.app.ui.theme.BrutalistInk

/**
 * A hard offset shadow: the shape drawn once, shifted down-right, with no
 * blur — the neo-brutalist signature. Drawn behind the content, so the
 * component's own background covers the middle and the shadow shows only
 * on the right and bottom edges.
 *
 * The shadow is drawn outside the layout bounds, so the parent must not
 * clip its children (Lazy grids and Columns do not clip by default).
 * Disabled components stay flat — callers apply this only when enabled.
 */
fun Modifier.hardShadow(
    shape: Shape,
    offset: Dp = 4.dp,
    color: Color = BrutalistInk
): Modifier = drawBehind {
    val offsetPx = offset.toPx()
    val outline = shape.createOutline(size, layoutDirection, this)
    translate(left = offsetPx, top = offsetPx) {
        drawOutline(outline, color)
    }
}

/**
 * The shadow color for the current theme. It must contrast with the canvas
 * behind the component, not with the component itself: ink on the light
 * canvas, a lighter warm charcoal on the dark canvas (a paper shadow would
 * vanish behind a paper-filled button, and a black one would vanish on the
 * dark canvas).
 */
val MaterialTheme.brutalistShadowColor: Color
    @Composable
    @ReadOnlyComposable
    get() {
        val isDark = colorScheme.surface.luminance() < 0.5f
        return if (isDark) colorScheme.surfaceContainerHighest else colorScheme.outline
    }
