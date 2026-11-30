package com.morphdrop.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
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

/**
 * Press feedback shared by every tappable surface (plan §2/§4): under
 * Neo-Brutalist the element sinks 2dp down-right while pressed and its
 * hard shadow compresses 4dp → 2dp, like a real button going in; under
 * the System style it scales to 0.97 instead. The travel is kept small
 * on purpose so the press never fights the card-zoom shared-element
 * morph that starts on release.
 *
 * Callers read [rememberPressAmount] once from the same
 * [InteractionSource] their click handler uses, pass the amount to
 * [pressTransform] on the component, and — for components that draw
 * their own hard shadow — to [pressedShadowOffset].
 */
@Composable
fun rememberPressAmount(
    interactionSource: InteractionSource,
    enabled: Boolean = true
): State<Float> {
    val pressed by interactionSource.collectIsPressedAsState()
    return animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = tween(100, easing = FastOutSlowInEasing),
        label = "pressAmount"
    )
}

/** Hard-shadow offset for a pressed surface: 4dp at rest, 2dp pressed. */
fun pressedShadowOffset(pressAmount: Float): Dp = (4f - 2f * pressAmount).dp

/**
 * The press transform for [pressAmount]: sink 2dp down-right under
 * Neo-Brutalist, scale 0.97 under the System style. A graphics-layer
 * transform, so it never moves layout — the shared-element morph
 * measures the same bounds pressed or not.
 */
fun Modifier.pressTransform(pressAmount: Float, brutalist: Boolean): Modifier =
    graphicsLayer {
        if (brutalist) {
            val sinkPx = 2.dp.toPx() * pressAmount
            translationX = sinkPx
            translationY = sinkPx
        } else {
            val scale = 1f - 0.03f * pressAmount
            scaleX = scale
            scaleY = scale
        }
    }
