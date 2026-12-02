package com.morphdrop.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedVisibility
import com.morphdrop.app.domain.model.ConversionType
import com.morphdrop.app.ui.theme.brutalistCategoryFill
import com.morphdrop.app.ui.theme.chipColors
import com.morphdrop.app.ui.theme.isNeoBrutalist

/**
 * Tool-info popup: long-pressing a Home tool card grows this centered
 * card out of it, showing the tool's icon, name, description (the one
 * every [ConversionType] already carries — no new copy) and its
 * input → output formats. The rest of the screen sits blurred + dimmed
 * behind it (see HomeScreen's overlay); only this card stays sharp.
 *
 * Tap outside, the X, or Back closes it. "Open tool" opens the config
 * screen like a tap — no file picker, the user sees the tool and its
 * options first. "Quick convert" (only for tools that go through the
 * config screen — dedicated-screen tools open the same screen either
 * way) jumps straight to the file picker and, once files are picked,
 * starts the conversion with the tool's saved preset.
 */
@Composable
fun ToolInfoPopup(
    conversionType: ConversionType,
    onOpenTool: () -> Unit,
    /** Null for dedicated-screen tools, where quick convert == open. */
    onQuickConvert: (() -> Unit)?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Grow-in: the popup scales up from the card it came from instead
    // of just appearing. Plays once, on first composition.
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
            initialScale = 0.92f,
            animationSpec = tween(250, easing = FastOutSlowInEasing)
        ) + fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)),
        modifier = modifier
    ) {
        val (badgeContainer, badgeContent) = conversionType.inputType.chipColors()
        val scheme = MaterialTheme.colorScheme
        val isDark = scheme.surface.luminance() < 0.5f
        val brutalist = isNeoBrutalist
        val shape = RoundedCornerShape(20.dp)
        // A centered card: cards near the bottom edge have no room for
        // an anchored popover, so the popup never anchors to the card.
        Card(
            shape = shape,
            colors = CardDefaults.cardColors(
                containerColor = if (brutalist) brutalistCategoryFill(conversionType.category, isDark)
                    else scheme.surfaceContainerHigh,
                contentColor = scheme.onSurface
            ),
            border = if (brutalist) BorderStroke(2.5.dp, scheme.outline) else null,
            elevation = CardDefaults.cardElevation(defaultElevation = if (brutalist) 0.dp else 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                // Swallow taps inside the popup so they never reach the
                // dismiss-on-tap scrim behind it.
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .then(
                    if (brutalist) Modifier.hardShadow(
                        shape,
                        color = MaterialTheme.brutalistShadowColor
                    ) else Modifier
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = if (brutalist) RoundedCornerShape(12.dp) else RoundedCornerShape(14.dp),
                        color = badgeContainer,
                        contentColor = badgeContent,
                        border = if (brutalist) BorderStroke(2.dp, scheme.outline) else null
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = conversionType.icon,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = conversionType.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = scheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = conversionType.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurface
                )

                TransformIndicator(conversionType = conversionType)

                Spacer(modifier = Modifier.height(4.dp))

                MorphButton(
                    text = "Open tool",
                    onClick = onOpenTool,
                    modifier = Modifier.fillMaxWidth()
                )
                if (onQuickConvert != null) {
                    MorphButton(
                        text = "Quick convert",
                        onClick = onQuickConvert,
                        variant = MorphButtonVariant.Secondary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
