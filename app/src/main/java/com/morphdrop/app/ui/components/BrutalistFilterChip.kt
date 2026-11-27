package com.morphdrop.app.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.morphdrop.app.ui.theme.isNeoBrutalist

/**
 * Home filter chip in the neo-brutalist skin: pill shape, 2dp ink
 * border, paper fill, 1.5dp hard offset shadow; selected = ink fill
 * with a paper label, bold throughout. The shadow and border are
 * deliberately lighter than the cards' (4dp/2.5dp) — a full-strength
 * slab under a small pill reads as a heavy black block. The
 * Audio/Archives chips keep a lemon tint while unselected — they are
 * the newest categories. Selection behaviour and semantics are the M3
 * FilterChip's, unchanged.
 *
 * Neo-Brutalist only: under the System style this is a plain M3
 * FilterChip (default colors, border and label weight) — the
 * unselectedContainerColor tint is ignored there too.
 */
@Composable
fun BrutalistFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    /** Fill while unselected — lemon for the new Audio/Archives chips. */
    unselectedContainerColor: Color = MaterialTheme.colorScheme.surface
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    val brutalist = isNeoBrutalist
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                fontWeight = if (brutalist) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1
            )
        },
        leadingIcon = leadingIcon,
        modifier = if (brutalist) {
            modifier.hardShadow(
                shape = shape,
                offset = 1.5.dp,
                color = MaterialTheme.brutalistShadowColor
            )
        } else {
            modifier
        },
        shape = shape,
        colors = if (brutalist) {
            FilterChipDefaults.filterChipColors(
                containerColor = unselectedContainerColor,
                labelColor = scheme.onSurface,
                iconColor = scheme.onSurface,
                selectedContainerColor = scheme.primary,
                selectedLabelColor = scheme.onPrimary,
                selectedLeadingIconColor = scheme.onPrimary
            )
        } else {
            FilterChipDefaults.filterChipColors()
        },
        border = if (brutalist) {
            FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = scheme.outline,
                selectedBorderColor = scheme.outline,
                borderWidth = 2.dp,
                selectedBorderWidth = 2.dp
            )
        } else {
            FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected
            )
        }
    )
}
