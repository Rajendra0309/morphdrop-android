package com.morphdrop.app.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.morphdrop.app.domain.model.ConversionType
import com.morphdrop.app.ui.theme.brutalistCategoryFill
import com.morphdrop.app.ui.theme.chipColors
import com.morphdrop.app.ui.theme.isNeoBrutalist

/** Tools whose output format is chosen per conversion, so no single "to X" label is honest. */
private val MULTI_FORMAT_TOOL_IDS = setOf("image_converter", "image_resize", "heic_to_image", "pdf_to_images")

/**
 * Tools that don't convert one format into another: their input and
 * output types are the same ("ZIP to ZIP"), so a screen reader should
 * announce the name and description instead.
 */
private val DESCRIPTION_TOOL_IDS = setOf(
    "zip_create", "zip_extract", "tar_create", "tar_extract", "sevenz_extract"
)

@Composable
fun ConversionCard(
    conversionType: ConversionType,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    /** Long-press: show the tool-info popup. Null = no long-press. */
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    val (badgeContainer, badgeContent) = conversionType.inputType.chipColors()
    val interactionSource = remember { MutableInteractionSource() }
    // Press feedback: the card sinks 2dp and its hard shadow compresses
    // while held (0.97 scale under System). Reads the same interaction
    // source as the click handler, so the press and the morph never fight.
    val pressAmount by rememberPressAmount(interactionSource)
    // Hold feedback: keep holding past ~250ms and the card nudges a few
    // dp to the side, so the finger feels the long-press land before the
    // tool-info popup grows out of the card. A plain press-release never
    // reaches the delay, so taps stay still.
    val pressed by interactionSource.collectIsPressedAsState()
    var holdNudged by remember { mutableStateOf(false) }
    LaunchedEffect(pressed) {
        if (pressed) {
            kotlinx.coroutines.delay(250)
            holdNudged = true
        } else {
            holdNudged = false
        }
    }
    val holdNudgeX by animateDpAsState(
        targetValue = if (holdNudged) 4.dp else 0.dp,
        animationSpec = tween(150, easing = FastOutSlowInEasing),
        label = "holdNudge"
    )
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() < 0.5f
    // Neo-Brutalist only: pastel fill per category (cream / peach /
    // mint / lemon / peri), ink border, hard offset shadow. Under the
    // System style the card is the original M3 elevated card — same
    // layout and content, no brutalist skin.
    val brutalist = isNeoBrutalist
    val shape = if (brutalist) RoundedCornerShape(12.dp) else RoundedCornerShape(16.dp)
    val fill = if (brutalist) brutalistCategoryFill(conversionType.category, isDark)
        else scheme.surfaceContainerHigh
    // Long-press opens the tool-info popup for every tool now (the
    // quick conversion moved inside the popup), so the accessibility
    // text promises details, not a conversion.
    val longPressSuffix = if (onLongClick != null) {
        ". Long-press for details."
    } else {
        ""
    }

    // Shared-element source: the card morphs into its tool screen
    // (same "tool-<id>" key on the target). The scope params are only
    // passed for the card's canonical instance — the favorites rail
    // copy of a tool has no shared bounds, or the same tool would
    // register the key twice on Home and the morph would pick the
    // wrong card.
    val sharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                rememberSharedContentState(key = "tool-${conversionType.id}"),
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    } else Modifier

    Card(
        modifier = modifier
            .then(sharedModifier)
            .then(
                if (brutalist) Modifier.hardShadow(
                    shape,
                    offset = pressedShadowOffset(pressAmount),
                    color = MaterialTheme.brutalistShadowColor
                ) else Modifier
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .pressTransform(pressAmount, brutalist)
            .graphicsLayer { translationX = holdNudgeX.toPx() }
            .semantics {
                contentDescription =
                    if (conversionType.id == "photo_studio" || conversionType.id == "qr_studio" ||
                        conversionType.id in MULTI_FORMAT_TOOL_IDS ||
                        conversionType.id in DESCRIPTION_TOOL_IDS
                    ) {
                        // Studios are not "X to Y" conversions, and
                        // multi-format tools have no single output type.
                        "${conversionType.name}: ${conversionType.description}" + longPressSuffix
                    } else {
                        "${conversionType.name}: ${conversionType.inputType.displayName} " +
                            "to ${conversionType.outputType.displayName}" + longPressSuffix
                    }
            },
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = fill,
            contentColor = scheme.onSurface
        ),
        border = if (brutalist) BorderStroke(2.5.dp, scheme.outline) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (brutalist) 0.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: format-aware icon + favorite toggle (48dp touch target)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(if (isCompact) 40.dp else 48.dp),
                    shape = if (brutalist) RoundedCornerShape(12.dp) else RoundedCornerShape(14.dp),
                    color = badgeContainer,
                    contentColor = badgeContent,
                    border = if (brutalist) BorderStroke(2.dp, scheme.outline) else null
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = conversionType.icon,
                            contentDescription = null,
                            modifier = Modifier.size(if (isCompact) 22.dp else 26.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (conversionType.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        // Announce the ACTION, not the current state.
                        contentDescription = if (conversionType.isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (conversionType.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Title only — no description text. The cards stay minimal
            // (icon + name + format pills) so the grid holds more tools
            // and scans faster; the description still reaches screen
            // readers through the card's content description above.
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = conversionType.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Signature morph pill: PNG → PDF
            if (conversionType.id == "metadata_editor") {
                FormatChip(
                    format = "ALL FORMATS",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else if (conversionType.id == "zip_create") {
                // Create ZIP takes any file in: a ZIP -> ZIP badge would lie
                // the same way Metadata Editor's JPG -> JPG badge did.
                FormatChip(
                    format = "ALL → ZIP",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else if (conversionType.id == "zip_extract") {
                // Extract produces a folder of files, not another ZIP.
                FormatChip(
                    format = "ZIP → FOLDER",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else if (conversionType.id == "tar_create") {
                FormatChip(
                    format = "ALL → TAR.GZ",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else if (conversionType.id == "tar_extract") {
                FormatChip(
                    format = "TAR / TAR.GZ → FOLDER",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else if (conversionType.id == "sevenz_extract") {
                FormatChip(
                    format = "7Z → FOLDER",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else {
                TransformIndicator(
                    conversionType = conversionType,
                    compact = isCompact
                )
            }
        }
    }
}

/** Tools with their own screens; kept in sync with the NavGraph handlers. */
internal val DEDICATED_SCREEN_TOOL_IDS = setOf(
    "ocr_text_extractor",
    "batch_ocr",
    "batch_pdf",
    "markdown_editor",
    "watermark_pdf",
    "page_numbers_pdf",
    "compress_pdf",
    "rotate_pdf",
    "photo_studio",
    "qr_studio"
)
