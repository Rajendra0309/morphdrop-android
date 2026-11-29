package com.morphdrop.app.ui.screens.pdf

import android.content.res.Configuration
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.tooling.preview.Preview
import com.morphdrop.app.ui.components.brutalistShadowColor
import com.morphdrop.app.ui.components.hardShadow
import com.morphdrop.app.ui.theme.MorphDropTheme
import com.morphdrop.app.ui.theme.isNeoBrutalist
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morphdrop.app.R

@Composable
fun AnnotationBottomBar(
    isVisible: Boolean,
    currentTool: AnnotationTool,
    currentColor: Color,
    currentStrokeWidth: Float,
    showAnnotations: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToolSelected: (AnnotationTool) -> Unit,
    onColorSelected: (Color) -> Unit,
    onStrokeWidthSelected: (Float) -> Unit,
    onHide: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSettingsForTool by remember { mutableStateOf<AnnotationTool?>(null) }
    var showFullPalette by remember { mutableStateOf(false) }

    // Neo-Brutalist only: the palette, settings bubble and pill toolbar
    // are paper surfaces with a 2.5dp ink border and a hard shadow, and
    // the selected tool / colour gets an ink border — the blurred
    // elevations and bare primaryContainer discs are gone. Under the
    // System style everything stays as it was.
    val neo = isNeoBrutalist

    val colors = listOf(
        "Pink" to Color(0xFFF48FB1), "Rose" to Color(0xFFF06292), "Crimson" to Color(0xFFE91E63),
        "Maroon" to Color(0xFFC2185B), "Rust" to Color(0xFFBF360C),
        "Orange" to Color(0xFFFF9800), "Amber" to Color(0xFFFFB74D), "Gold" to Color(0xFFFFC107),
        "Yellow" to Color(0xFFFFEB3B), "Lemon" to Color(0xFFFFFF00),
        "Sky blue" to Color(0xFF00B0FF), "Cyan" to Color(0xFF00E5FF), "Mint" to Color(0xFF00E676),
        "Lime" to Color(0xFF76FF03), "Chartreuse" to Color(0xFFC6FF00),
        "Purple" to Color(0xFFAA00FF), "Magenta" to Color(0xFFD500F9), "Black" to Color(0xFF000000),
        "Gray" to Color(0xFF757575), "White" to Color(0xFFFFFFFF)
    )

    val quickColors = listOf(
        "Red" to Color.Red, "Black" to Color.Black, "Blue" to Color.Blue, "Green" to Color.Green
    )
    val strokeWidths = listOf(2f, 4f, 8f, 12f, 24f)

    // Reset settings if tool changes externally
    LaunchedEffect(currentTool) {
        if (showSettingsForTool != currentTool) {
            showSettingsForTool = null
            showFullPalette = false
        }
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Full Palette grid
            AnimatedVisibility(
                visible = showFullPalette && showSettingsForTool != null && showAnnotations,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    color = if (neo) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(28.dp),
                    tonalElevation = if (neo) 0.dp else 8.dp,
                    shadowElevation = if (neo) 0.dp else 8.dp,
                    border = if (neo) BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline) else null,
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .then(
                            if (neo) Modifier.hardShadow(
                                RoundedCornerShape(28.dp),
                                color = MaterialTheme.brutalistShadowColor
                            ) else Modifier
                        )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Choose Color",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // 5-column grid of colors
                        val rows = colors.chunked(5)
                        rows.forEach { rowColors ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                rowColors.forEach { (name, color) ->
                                    ColorDot(
                                        color = color,
                                        name = name,
                                        isSelected = currentColor == color,
                                        onClick = {
                                            onColorSelected(color)
                                            showFullPalette = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Settings Bubble (Colors and Strokes)
            AnimatedVisibility(
                visible = showSettingsForTool != null && showSettingsForTool != AnnotationTool.ERASE && showAnnotations,
                enter = scaleIn(transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)) + fadeIn(),
                exit = scaleOut(transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)) + fadeOut()
            ) {
                Surface(
                    color = if (neo) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(28.dp),
                    tonalElevation = if (neo) 0.dp else 6.dp,
                    shadowElevation = if (neo) 0.dp else 8.dp,
                    border = if (neo) BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline) else null,
                    modifier = Modifier.then(
                        if (neo) Modifier.hardShadow(
                            RoundedCornerShape(28.dp),
                            color = MaterialTheme.brutalistShadowColor
                        ) else Modifier
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).widthIn(min = 260.dp, max = 320.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Brush Size Slider with Live Circular Dot Preview
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Slider(
                                value = currentStrokeWidth,
                                onValueChange = { onStrokeWidthSelected(it) },
                                valueRange = 1f..24f,
                                modifier = Modifier.weight(1f)
                            )

                            // Live circular dot preview
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(28.dp)) {
                                    val radiusPx = (currentStrokeWidth.dp.toPx() / 2f).coerceIn(1.5f, size.minDimension / 2f)
                                    drawCircle(
                                        color = currentColor,
                                        radius = radiusPx,
                                        center = center
                                    )
                                }
                            }
                        }

                        // Quick Stroke Presets (48dp targets)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            strokeWidths.forEach { width ->
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(if (currentStrokeWidth == width) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                        .clickable { onStrokeWidthSelected(width) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size((width * 0.8f).dp.coerceAtLeast(4.dp).coerceAtMost(20.dp))
                                            .clip(CircleShape)
                                            .background(if (currentStrokeWidth == width) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Quick Colors row
                        Row(
                            modifier = Modifier.padding(top = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            quickColors.forEach { (name, color) ->
                                ColorDot(
                                    color = color,
                                    name = name,
                                    isSelected = currentColor == color && !showFullPalette,
                                    onClick = { onColorSelected(color) }
                                )
                            }

                            // Plus icon to expand full palette
                            IconButton(
                                onClick = { showFullPalette = !showFullPalette },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(if (showFullPalette) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "More colors",
                                    modifier = Modifier.size(20.dp),
                                    tint = if (showFullPalette) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Main Pill Toolbar
            Surface(
                color = if (neo) MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                shape = CircleShape,
                tonalElevation = if (neo) 0.dp else 4.dp,
                shadowElevation = if (neo) 0.dp else 8.dp,
                border = if (neo) BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline) else null,
                modifier = Modifier.then(
                    if (neo) Modifier.hardShadow(
                        CircleShape,
                        color = MaterialTheme.brutalistShadowColor
                    ) else Modifier
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToolButton(
                        icon = Icons.Default.Edit,
                        label = "Pen",
                        isSelected = currentTool == AnnotationTool.DRAW,
                        enabled = showAnnotations,
                        onClick = {
                            if (currentTool == AnnotationTool.DRAW) {
                                showSettingsForTool = if (showSettingsForTool == null) AnnotationTool.DRAW else null
                            } else {
                                onToolSelected(AnnotationTool.DRAW)
                                showSettingsForTool = null
                            }
                        }
                    )
                    ToolButton(
                        icon = Icons.Default.HistoryEdu, // Highlighter-like icon
                        label = "Highlighter",
                        isSelected = currentTool == AnnotationTool.HIGHLIGHT,
                        enabled = showAnnotations,
                        onClick = {
                            if (currentTool == AnnotationTool.HIGHLIGHT) {
                                showSettingsForTool = if (showSettingsForTool == null) AnnotationTool.HIGHLIGHT else null
                            } else {
                                onToolSelected(AnnotationTool.HIGHLIGHT)
                                showSettingsForTool = null
                            }
                        }
                    )
                    ToolButton(
                        icon = Icons.Default.AutoFixNormal, // Eraser-like icon
                        label = "Eraser",
                        isSelected = currentTool == AnnotationTool.ERASE,
                        enabled = showAnnotations,
                        onClick = {
                            onToolSelected(AnnotationTool.ERASE)
                            showSettingsForTool = null
                        }
                    )
                    
                    VerticalDivider(modifier = Modifier.height(24.dp).padding(horizontal = 4.dp))
                    
                    IconButton(onClick = onUndo, enabled = canUndo && showAnnotations) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                    }
                    IconButton(onClick = onRedo, enabled = canRedo && showAnnotations) {
                        Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                    }
                    
                    VerticalDivider(modifier = Modifier.height(24.dp).padding(horizontal = 4.dp))
                    
                    IconButton(onClick = onHide) {
                        Icon(
                            if (showAnnotations) Icons.Default.Visibility else Icons.Default.VisibilityOff, 
                            contentDescription = "Hide/Show Annotations"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolButton(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .background(
                if (isSelected && enabled) MaterialTheme.colorScheme.primaryContainer
                else Color.Transparent,
                CircleShape
            )
            .then(
                if (isNeoBrutalist && isSelected && enabled) Modifier.border(
                    BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    CircleShape
                ) else Modifier
            )
    ) {
        Icon(
            icon, 
            contentDescription = label,
            tint = if (isSelected && enabled) MaterialTheme.colorScheme.onPrimaryContainer 
                   else if (enabled) MaterialTheme.colorScheme.onSurface
                   else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        )
    }
}

@Composable
private fun ColorDot(
    color: Color,
    name: String = "",
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val description = if (name.isNotBlank()) {
        stringResource(R.string.pdf_color_description, name)
    } else {
        stringResource(R.string.pdf_color_generic)
    }
    val clickLabel = if (name.isNotBlank()) {
        stringResource(R.string.pdf_color_select_label, name)
    } else {
        stringResource(R.string.pdf_color_select_generic)
    }
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .then(
                if (isNeoBrutalist && isSelected) Modifier.border(
                    BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    CircleShape
                ) else Modifier
            )
            .semantics { contentDescription = description }
            .clickable(onClickLabel = clickLabel) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(color)
                .then(
                    if (color == Color.White || color == MaterialTheme.colorScheme.surface)
                        Modifier.background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), CircleShape)
                    else Modifier
                )
        )
        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = "Selected",
                modifier = Modifier.size(16.dp),
                tint = if (color.luminance() > 0.5f) Color.Black else Color.White
            )
        }
    }
}

private fun Color.luminance(): Float {
    return 0.299f * red + 0.587f * green + 0.114f * blue
}

@Preview(name = "Light Mode", showBackground = true)
@Composable
fun AnnotationBottomBarLightPreview() {
    MorphDropTheme(darkTheme = false) {
        Surface {
            AnnotationBottomBar(
                isVisible = true,
                currentTool = AnnotationTool.DRAW,
                currentColor = Color.Red,
                currentStrokeWidth = 4f,
                showAnnotations = true,
                canUndo = true,
                canRedo = false,
                onUndo = {},
                onRedo = {},
                onToolSelected = {},
                onColorSelected = {},
                onStrokeWidthSelected = {},
                onHide = {}
            )
        }
    }
}

@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun AnnotationBottomBarDarkPreview() {
    MorphDropTheme(darkTheme = true) {
        Surface {
            AnnotationBottomBar(
                isVisible = true,
                currentTool = AnnotationTool.DRAW,
                currentColor = Color.Red,
                currentStrokeWidth = 4f,
                showAnnotations = true,
                canUndo = true,
                canRedo = false,
                onUndo = {},
                onRedo = {},
                onToolSelected = {},
                onColorSelected = {},
                onStrokeWidthSelected = {},
                onHide = {}
            )
        }
    }
}
