package com.morphdrop.app.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.morphdrop.app.ui.theme.BrutalistRoseDark
import com.morphdrop.app.ui.theme.BrutalistRoseLight
import com.morphdrop.app.ui.theme.MorphDropTheme
import com.morphdrop.app.ui.theme.isNeoBrutalist
import com.morphdrop.app.ui.utils.rememberHapticHelper
import com.morphdrop.app.ui.utils.rememberSoundHelper

/**
 * The one button component. Variants: Primary (filled, 56dp), Secondary
 * (outlined, 48dp), Ghost (text-like, 48dp), Destructive (rose fill for
 * Cancel/Delete — ink border under Neo-Brutalist, error-container fill
 * under the System style). Role.Button semantics, haptic feedback on
 * tap, and a quiet disabled state (flat surface tones — never a
 * gradient). Neo-Brutalist only: 12dp corners, hard offset shadow,
 * Secondary on a surface fill with a 2.5dp ink border. Under the System
 * style the shape is 16dp, there is no hard shadow, and Secondary is
 * the original transparent outline button.
 */
enum class MorphButtonVariant { Primary, Secondary, Ghost, Destructive }

@Composable
fun MorphButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: MorphButtonVariant = MorphButtonVariant.Primary,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    contentDescription: String? = null,
    /**
     * Inner padding of the label row. The default 24dp sides are roomy;
     * a cramped row (the file card's Change / Add More / Remove) can
     * pass tighter padding so its buttons size to their content instead
     * of truncating. Every existing caller keeps the default.
     */
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
) {
    val haptic = rememberHapticHelper()
    val sound = rememberSoundHelper()
    val brutalist = isNeoBrutalist
    val shape = if (brutalist) RoundedCornerShape(12.dp) else RoundedCornerShape(16.dp)
    val minHeight = if (variant == MorphButtonVariant.Primary) 56.dp else 48.dp
    val scheme = MaterialTheme.colorScheme
    val shadowColor = MaterialTheme.brutalistShadowColor
    // Press feedback: sink + shadow compress under Neo-Brutalist,
    // 0.97 scale under System — the same interaction source the
    // Surface click uses, so press and tap stay in sync.
    val interactionSource = remember { MutableInteractionSource() }
    val pressAmount by rememberPressAmount(interactionSource, enabled)

    val containerColor: Color
    val contentColor: Color
    val border: BorderStroke?
    when (variant) {
        MorphButtonVariant.Primary -> {
            // Quiet disabled state: flat surface tones, no gradient, no shout.
            containerColor = if (enabled) scheme.primary else scheme.surfaceVariant
            contentColor = if (enabled) scheme.onPrimary else scheme.onSurfaceVariant
            border = null
        }
        MorphButtonVariant.Secondary -> {
            if (brutalist) {
                containerColor = scheme.surface
                contentColor = if (enabled) scheme.onSurface else scheme.onSurfaceVariant.copy(alpha = 0.38f)
                border = BorderStroke(2.5.dp, if (enabled) scheme.outline else scheme.outlineVariant)
            } else {
                containerColor = Color.Transparent
                contentColor = if (enabled) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.38f)
                border = BorderStroke(1.dp, if (enabled) scheme.outline else scheme.outlineVariant)
            }
        }
        MorphButtonVariant.Ghost -> {
            containerColor = Color.Transparent
            contentColor = if (enabled) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.38f)
            border = null
        }
        MorphButtonVariant.Destructive -> {
            // Rose fill, ink border — the Cancel/Delete action. The rose
            // flips to its darker inverted version in dark theme, and the
            // label stays the surface color so it reads on both.
            if (brutalist) {
                val dark = scheme.surface.luminance() < 0.5f
                containerColor = if (enabled) {
                    if (dark) BrutalistRoseDark else BrutalistRoseLight
                } else {
                    scheme.surfaceVariant
                }
                contentColor = if (enabled) scheme.onSurface else scheme.onSurfaceVariant
                border = BorderStroke(2.5.dp, if (enabled) scheme.outline else scheme.outlineVariant)
            } else {
                containerColor = if (enabled) scheme.errorContainer else scheme.surfaceVariant
                contentColor = if (enabled) scheme.onErrorContainer else scheme.onSurfaceVariant
                border = null
            }
        }
    }

    // Hard offset shadow on the filled, outlined and destructive variants,
    // Neo-Brutalist only; the ghost variant and the disabled state stay flat.
    // The shadow compresses 4dp → 2dp while pressed.
    val shadowModifier = if (brutalist && enabled && variant != MorphButtonVariant.Ghost) {
        Modifier.hardShadow(shape, offset = pressedShadowOffset(pressAmount), color = shadowColor)
    } else {
        Modifier
    }

    Surface(
        onClick = {
            haptic.click()
            sound.tick()
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .then(shadowModifier)
            .pressTransform(pressAmount, brutalist)
            .defaultMinSize(minHeight = minHeight)
            .semantics { role = Role.Button }
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = border,
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Preview(name = "Light", showBackground = true)
@Composable
private fun MorphButtonLightPreview() {
    MorphDropTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MorphButton(text = "Convert", onClick = {}, modifier = Modifier.fillMaxWidth(), leadingIcon = Icons.Default.Check)
            MorphButton(text = "Share", onClick = {}, variant = MorphButtonVariant.Secondary, modifier = Modifier.fillMaxWidth())
            MorphButton(text = "Cancel", onClick = {}, variant = MorphButtonVariant.Destructive, modifier = Modifier.fillMaxWidth())
            MorphButton(text = "Back to home", onClick = {}, variant = MorphButtonVariant.Ghost, modifier = Modifier.fillMaxWidth())
            MorphButton(text = "Disabled", onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MorphButtonDarkPreview() {
    MorphDropTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MorphButton(text = "Convert", onClick = {}, modifier = Modifier.fillMaxWidth())
            MorphButton(text = "Share", onClick = {}, variant = MorphButtonVariant.Secondary, modifier = Modifier.fillMaxWidth())
            MorphButton(text = "Disabled", onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
