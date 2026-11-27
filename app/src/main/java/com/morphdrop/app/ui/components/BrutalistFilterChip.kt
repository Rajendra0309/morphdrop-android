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

/**
 * Home filter chip in the neo-brutalist skin: pill shape, 2.5dp ink
 * border, paper fill, hard offset shadow; selected = ink fill with a
 * paper label, bold throughout. The Audio/Archives chips keep a lemon
 * tint while unselected — they are the newest categories. Selection
 * behaviour and semantics are the M3 FilterChip's, unchanged.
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
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        },
        leadingIcon = leadingIcon,
        modifier = modifier.hardShadow(
            shape = shape,
            offset = 2.5.dp,
            color = MaterialTheme.brutalistShadowColor
        ),
        shape = shape,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = unselectedContainerColor,
            labelColor = scheme.onSurface,
            iconColor = scheme.onSurface,
            selectedContainerColor = scheme.primary,
            selectedLabelColor = scheme.onPrimary,
            selectedLeadingIconColor = scheme.onPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = scheme.outline,
            selectedBorderColor = scheme.outline,
            borderWidth = 2.5.dp,
            selectedBorderWidth = 2.5.dp
        )
    )
}
