package com.morphdrop.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.morphdrop.app.ui.theme.BrutalistLemonDark
import com.morphdrop.app.ui.theme.BrutalistLemonLight
import com.morphdrop.app.ui.theme.isNeoBrutalist

/**
 * MorphDrop search bar. Neo-Brutalist only: a custom field — paper
 * fill, 3dp ink border, 3dp hard offset shadow, 12dp corners, slimmer
 * than the M3 default (48dp tall with a bold placeholder). Under the
 * System style it is the original M3 SearchBar from v1.7.0, with its
 * own default placeholder. Behaviour is identical in both: same query,
 * focus handling, keyboard search action and clear button. There is no
 * suggestions dropdown — the expanded/active params exist only so the
 * existing callers (Home, History) need no change.
 *
 * [highlighted] is the bottom bar's active state: while the bottom
 * search bar is open it fills lemon (the selected tab's highlight in
 * the navbar), so the open bar reads as active at a glance. Under the
 * System style the highlight is the primary container instead.
 */
@Composable
fun MorphDropSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholderText: String = "Search 42 tools…",
    active: Boolean = false,
    onActiveChange: (Boolean) -> Unit = {},
    onSearch: (String) -> Unit = {},
    highlighted: Boolean = false,
    focusRequester: FocusRequester = remember { FocusRequester() }
) {
    if (isNeoBrutalist) {
        BrutalistSearchBar(
            query = query,
            onQueryChange = onQueryChange,
            modifier = modifier,
            placeholderText = placeholderText,
            onSearch = onSearch,
            highlighted = highlighted,
            focusRequester = focusRequester
        )
    } else {
        // The v1.7.0 default placeholder — callers that pass their own
        // (History's "Search history…") keep it; only the Home default
        // maps back to the original text.
        LegacySearchBar(
            query = query,
            onQueryChange = onQueryChange,
            modifier = modifier,
            placeholderText = if (placeholderText == "Search 42 tools…") {
                "Search conversion tools..."
            } else {
                placeholderText
            },
            active = active,
            onActiveChange = onActiveChange,
            onSearch = onSearch,
            highlighted = highlighted,
            focusRequester = focusRequester
        )
    }
}

@Composable
private fun BrutalistSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholderText: String,
    onSearch: (String) -> Unit = {},
    highlighted: Boolean = false,
    focusRequester: FocusRequester = remember { FocusRequester() }
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    // Highlighted (bottom bar open): lemon fill, like the selected tab
    // in the navbar. Dark theme flips to the darker lemon, same as the
    // drop zone's inversion.
    val isDark = scheme.surface.luminance() < 0.5f
    // 4dp hard shadow — the same as the navbar pill and the tool
    // cards, so the bar's shadow matches the pill exactly.
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .hardShadow(shape, offset = 4.dp, color = MaterialTheme.brutalistShadowColor),
        shape = shape,
        color = if (highlighted) {
            if (isDark) BrutalistLemonDark else BrutalistLemonLight
        } else {
            scheme.surface
        },
        border = BorderStroke(3.dp, scheme.outline)
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = scheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
                    .focusRequester(focusRequester),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurface),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                cursorBrush = SolidColor(scheme.onSurface),
                decorationBox = { innerTextField ->
                    if (query.isEmpty()) {
                        Text(
                            text = placeholderText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
            )
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LegacySearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholderText: String,
    active: Boolean = false,
    onActiveChange: (Boolean) -> Unit = {},
    onSearch: (String) -> Unit = {},
    highlighted: Boolean = false,
    focusRequester: FocusRequester = remember { FocusRequester() }
) {
    // The M3 bar draws its OWN shadow (SearchBarDefaults shadow
    // elevation) — adding a second shadow on the modifier stacked on
    // top of it, which is why the bar's shadow looked heavier and
    // dirtier than the navbar pill's single 4dp. So the 4dp comes from
    // the bar's own shadowElevation instead: one shadow, matching the
    // pill exactly.
    SearchBar(
        inputField = {
            SearchBarDefaults.InputField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                expanded = active,
                onExpandedChange = onActiveChange,
                modifier = Modifier.focusRequester(focusRequester),
                placeholder = {
                    Text(
                        text = placeholderText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    AnimatedVisibility(
                        visible = query.isNotEmpty(),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
        },
        expanded = active,
        onExpandedChange = onActiveChange,
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth(),
        colors = SearchBarDefaults.colors(
            containerColor = if (highlighted) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
        )
    ) {
        // Content for search suggestions if needed in future
    }
}
