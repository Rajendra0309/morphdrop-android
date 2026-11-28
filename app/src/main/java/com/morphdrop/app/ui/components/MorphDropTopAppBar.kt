package com.morphdrop.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.lerp
import com.morphdrop.app.ui.theme.isNeoBrutalist

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MorphDropTopAppBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior,
    showBackArrow: Boolean = false,
    onBackClick: () -> Unit = {},
    showTagline: Boolean = false,
    hasActions: Boolean = false,
    /**
     * Brand styling (heavy title + tagline). Pass explicitly instead of
     * relying on fragile `title == "MorphDrop"` string comparison.
     */
    isBrand: Boolean = false,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {}
) {
    val collapsedFraction = scrollBehavior.state.collapsedFraction
    val density = LocalDensity.current

    // Smooth alpha for the tagline (fades out early)
    val taglineAlpha = (1f - (collapsedFraction * 4f)).coerceIn(0f, 1f)

    val titleWeight = if (isBrand) FontWeight.Black else FontWeight.Bold

    // We need to calculate the offset to keep the title exactly in the screen center
    // when the bar is collapsed.
    // Nav Icon area: 48dp (if present)
    // Actions area: variable (48dp per action)

    // The bar itself stays flat (no elevation, no shadow). Under
    // Neo-Brutalist the edge is a hard 2dp ink rule under the bar — a
    // clean line between the header and the content, instead of a
    // blurred shadow. Under the System style there is no rule.
    Column(modifier = modifier) {
        LargeTopAppBar(
            modifier = Modifier,
            title = {
            // Expanded state: standard slot behavior
            // Collapsed state: absolute centering using negative translation
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                // Left Expanded Title (Fades out)
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .padding(start = if (showBackArrow) 0.dp else 4.dp)
                        .graphicsLayer { 
                            alpha = (1f - collapsedFraction * 2.5f).coerceIn(0f, 1f)
                        }
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = titleWeight,
                        fontSize = 32.sp,
                        lineHeight = 38.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    
                    if (showTagline && isBrand && taglineAlpha > 0.01f) {
                        Text(
                            text = "Drop. Transform. Done.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = taglineAlpha),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Centered Collapsed Title (Fades in)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { 
                            alpha = if (collapsedFraction > 0.6f) (collapsedFraction - 0.6f) * 2.5f else 0f

                            // Absolute Screen Centering Logic:
                            // The LargeTopAppBar title slot is horizontally biased by the nav icon area.
                            // graphicsLayer.translationX is in PIXELS, so convert dp -> px with
                            // LocalDensity (the old code used raw dp values here, drifting
                            // off-center on high-density screens).
                            val leftPx = with(density) { (if (showBackArrow) 48.dp else 16.dp).toPx() }
                            val rightPx = with(density) { (if (hasActions || showBackArrow) 48.dp else 0.dp).toPx() }

                            // Shift to reach absolute horizontal screen center
                            translationX = (rightPx - leftPx) / 2f
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = titleWeight,
                        fontSize = 19.sp, 
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.offset(y = (-3.5).dp) // Exactly aligned with arrow center
                    )
                }
            }
        },
        navigationIcon = {
            if (showBackArrow) {
                // Neo-Brutalist only: the back arrow sits in a paper
                // circle with a 2.5dp ink border and a hard offset
                // shadow — the plain M3 arrow is gone. Under the System
                // style it stays the plain IconButton.
                if (isNeoBrutalist) {
                    Surface(
                        onClick = onBackClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(40.dp)
                            .hardShadow(
                                CircleShape,
                                // 2dp, not the 4dp default: on a 40dp
                                // circle the full offset reads as a black
                                // blob, not a shadow.
                                offset = 2.dp,
                                color = MaterialTheme.brutalistShadowColor
                            )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                } else {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        },
        actions = { 
            // Wrap actions to maintain layout balance
            Row(verticalAlignment = Alignment.CenterVertically) {
                actions()
                if (showBackArrow && !hasActions) {
                   // Spacer for balance if only back arrow is present
                   Spacer(modifier = Modifier.width(48.dp))
                }
            }
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground
        )
        )
        if (isNeoBrutalist) {
            HorizontalDivider(
                thickness = 2.dp,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
