package com.morphdrop.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import com.morphdrop.app.ui.theme.isNeoBrutalist

sealed class NavItem(val route: String, val icon: ImageVector, val label: String) {
    object Home : NavItem("home", Icons.Default.Home, "Home")
    object History : NavItem("history", Icons.Default.History, "History")
    object Settings : NavItem("settings", Icons.Default.Settings, "Settings")
}

@Composable
fun MorphDropBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    showSearchIcon: Boolean = false,
    isSearchActive: Boolean = false,
    onSearchClick: () -> Unit = {}
) {
    val items = listOf(
        NavItem.Home,
        NavItem.History,
        NavItem.Settings
    )
    // Neo-Brutalist only: paper fill, ink border, hard offset shadow.
    // Under the System style the pill is the original floating bar —
    // surfaceContainerHigh with the soft 4dp elevation, no border.
    val brutalist = isNeoBrutalist
    // Press feedback for the search button beside the pill: sink +
    // shadow compress under Neo-Brutalist, 0.97 scale under System.
    val searchInteractionSource = remember { MutableInteractionSource() }
    val searchPressAmount by rememberPressAmount(searchInteractionSource)

    // The pill's selected background is a thumb the user can HOLD and
    // DRAG — the thumb rides the finger 1:1 while dragging (no lag),
    // and snaps to the nearest tab on release, like the iOS liquid-glass
    // picker. Taps on the tabs still work. The tabs have different
    // widths (the selected one shows a label), so each tab's position
    // and width are measured; the thumb stretches between them as it
    // slides. The thumb is driven declaratively (animateFloatAsState):
    // it snaps to the finger while dragging and glides on release, so
    // a fast drag can never leave it stuck or trailing behind.
    val currentIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val density = LocalDensity.current
    // The inner Row's horizontal padding, in px. The tabs are measured
    // relative to the Row, but the thumb is positioned relative to the
    // outer Box, so a tab's x in Box coordinates is its x in the Row
    // plus this padding. (Measured from screenshots: without it the
    // thumb sat ~8dp left of the tab and the icon/text were off-centre
    // inside the yellow thumb, the same on Home, History and Settings.)
    val pillPaddingPx = with(density) { 8.dp.roundToPx() }
    // Measured (x, width) of each tab in px, relative to the pill.
    val tabRects = remember { mutableStateListOf(0f to 0f, 0f to 0f, 0f to 0f) }
    // The finger's x (px) while dragging, tracked synchronously in a
    // plain state — no coroutine per delta, so it never lags or sticks.
    var fingerXPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    // The thumb's width at a given x, interpolated between the widths
    // of the two tabs its left edge is between — so it stretches and
    // shrinks smoothly instead of jumping.
    fun thumbWidthAt(x: Float): Float {
        val rects = tabRects.toList()
        if (rects.any { it.second <= 0f }) return 0f
        // Sort by physical left edge so interpolation works identically in LTR and RTL.
        val ordered = rects.sortedBy { it.first }
        val idx = ordered.indexOfLast { it.first <= x }.coerceAtLeast(0)
        return if (idx >= ordered.lastIndex) ordered.last().second else {
            val span = ordered[idx + 1].first - ordered[idx].first
            if (span <= 0f) ordered[idx].second else {
                val f = ((x - ordered[idx].first) / span).coerceIn(0f, 1f)
                ordered[idx].second + (ordered[idx + 1].second - ordered[idx].second) * f
            }
        }
    }
    // The tab under the thumb's centre — the icon/text colours follow
    // this while dragging, so they switch as the thumb crosses a tab.
    // The centre uses the thumb's real (interpolated) width: using the
    // settled tab's width instead biased the centre right and made the
    // leftmost tab nearly unreachable from a swipe.
    // (A plain value, so it always reads the fresh currentIndex.)
    val thumbTabIndex: Int = run {
        val rects = tabRects.toList()
        if (rects.any { it.second <= 0f }) currentIndex else if (isDragging) {
            val center = fingerXPx + thumbWidthAt(fingerXPx) / 2f
            rects.indices.minByOrNull {
                kotlin.math.abs((rects[it].first + rects[it].second / 2f) - center)
            } ?: currentIndex
        } else currentIndex
    }
    // While dragging the thumb rides the finger exactly (snap spec, no
    // lag); on release it glides to the tab it settled on.
    val thumbSpec = if (isDragging) snap<Float>() else tween<Float>(150, easing = FastOutSlowInEasing)
    val thumbX by animateFloatAsState(
        targetValue = if (isDragging) fingerXPx else tabRects.getOrNull(thumbTabIndex)?.first ?: 0f,
        animationSpec = thumbSpec,
        label = "thumbX"
    )
    val thumbWidthPx by animateFloatAsState(
        targetValue = if (isDragging) thumbWidthAt(fingerXPx) else tabRects.getOrNull(thumbTabIndex)?.second ?: 0f,
        animationSpec = thumbSpec,
        label = "thumbWidth"
    )
    val pillDragState = remember {
        DraggableState { delta ->
            val minX = tabRects.minOfOrNull { it.first } ?: 0f
            val maxX = tabRects.maxOfOrNull { it.first } ?: 0f
            fingerXPx = (fingerXPx + delta).coerceIn(minX, maxX)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 16.dp)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Main Navigation Pill — paper fill, ink border, hard offset shadow
        // under Neo-Brutalist. The blurred shadowElevation is gone there;
        // under the System style the original soft elevation is back.
        Surface(
            shape = RoundedCornerShape(100.dp),
            color = if (brutalist) MaterialTheme.colorScheme.surface
                else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.98f),
            tonalElevation = 0.dp,
            shadowElevation = if (brutalist) 0.dp else 4.dp,
            border = if (brutalist) BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline) else null,
            modifier = Modifier
                .height(64.dp)
                .wrapContentWidth()
                .draggable(
                    state = pillDragState,
                    orientation = Orientation.Horizontal,
                    onDragStarted = {
                        isDragging = true
                        fingerXPx = tabRects.getOrNull(currentIndex)?.first ?: 0f
                    },
                    onDragStopped = {
                        // Settle on the tab under the finger (read from
                        // the finger itself, not the composition-time
                        // value, which can be a frame stale after a
                        // fast final delta). The thumb is already
                        // gliding there; switch the screen now.
                        val target = run {
                            val rects = tabRects.toList()
                            if (rects.any { it.second <= 0f }) currentIndex else {
                                val center = fingerXPx + thumbWidthAt(fingerXPx) / 2f
                                rects.indices.minByOrNull {
                                    kotlin.math.abs((rects[it].first + rects[it].second / 2f) - center)
                                } ?: currentIndex
                            }
                        }
                        isDragging = false
                        if (target != currentIndex) {
                            onNavigate(items[target].route)
                        }
                    }
                )
                .then(
                    if (brutalist) Modifier.hardShadow(
                        RoundedCornerShape(100.dp),
                        color = MaterialTheme.brutalistShadowColor
                    ) else Modifier
                )
        ) {
            // wrapContentWidth, NOT fillMaxSize: a full-width Box
            // stretched the pill across the screen and pushed the
            // search button off the edge.
            Box(modifier = Modifier.wrapContentWidth().fillMaxHeight()) {
                // The sliding thumb — the selected tab's background,
                // riding on the finger. Tabs are 48dp tall in a 64dp
                // pill, so it sits at y = 8dp.
                if (tabRects[currentIndex].second > 0f) {
                    Box(
                        modifier = Modifier
                            .absoluteOffset {
                                IntOffset(
                                    thumbX.roundToInt(),
                                    with(density) { 8.dp.roundToPx() }
                                )
                            }
                            .width(with(density) { thumbWidthPx.toDp() })
                            .height(48.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            .then(
                                if (brutalist) Modifier.border(
                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                                    CircleShape
                                ) else Modifier
                            )
                    )
                }
                Row(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { i, item ->
                        val isSelected = currentRoute == item.route
                        val isCurrent = thumbTabIndex == i

                        val contentColor by animateColorAsState(
                            targetValue = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = tween(400),
                            label = "contentColor"
                        )

                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .defaultMinSize(minWidth = 48.dp)
                                .clip(CircleShape)
                                .onGloballyPositioned { coords ->
                                    tabRects[i] = coords.boundsInParent().left + pillPaddingPx to coords.size.width.toFloat()
                                }
                                .selectable(
                                    selected = isSelected,
                                    onClick = { onNavigate(item.route) },
                                    role = Role.Tab,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                )
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = if (isSelected) null else item.label,
                                    tint = contentColor,
                                    modifier = Modifier.size(24.dp)
                                )

                                AnimatedVisibility(
                                    visible = isSelected,
                                    enter = fadeIn() + expandHorizontally(),
                                    exit = fadeOut() + shrinkHorizontally()
                                ) {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = contentColor,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Side Search Icon (Dynamic)
        AnimatedVisibility(
            visible = showSearchIcon,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally()
        ) {
            Row {
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    onClick = onSearchClick,
                    interactionSource = searchInteractionSource,
                    shape = CircleShape,
                    // Active while a search bar is open: the same lemon
                    // fill as the selected tab and the open bar, so the
                    // button reads as switched on instead of idle.
                    color = if (isSearchActive) MaterialTheme.colorScheme.primaryContainer
                        else if (brutalist) MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.98f),
                    tonalElevation = 0.dp,
                    shadowElevation = if (brutalist) 0.dp else 4.dp,
                    border = if (brutalist) BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline) else null,
                    modifier = Modifier
                        .size(64.dp)
                        .pressTransform(searchPressAmount, brutalist)
                        .then(
                            if (brutalist) Modifier.hardShadow(
                                CircleShape,
                                offset = pressedShadowOffset(searchPressAmount),
                                color = MaterialTheme.brutalistShadowColor
                            ) else Modifier
                        )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

// Utility to handle route matching if routes have parameters in future
private fun NavItem.itemRoute(): String = this.route

/**
 * Vertical navigation rail for large screens (tablets, Chromebooks, unfolded
 * foldables). Mirrors the bottom pill's destinations and search action.
 */
@Composable
fun MorphDropNavigationRail(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    showSearchIcon: Boolean = false,
    isSearchActive: Boolean = false,
    onSearchClick: () -> Unit = {}
) {
    val items = listOf(
        NavItem.Home,
        NavItem.History,
        NavItem.Settings
    )
    // Neo-Brutalist only: the app mark and search button carry ink
    // borders. Under the System style they are the original plain tiles.
    val brutalist = isNeoBrutalist
    // Press feedback for the rail search button (same shared helper).
    val railSearchInteractionSource = remember { MutableInteractionSource() }
    val railSearchPressAmount by rememberPressAmount(railSearchInteractionSource)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 0.dp,
        modifier = modifier.fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 24.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // App mark
            val markShape = if (brutalist) RoundedCornerShape(12.dp) else RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(markShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .then(
                        if (brutalist) Modifier.border(
                            BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                            markShape
                        ) else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "M",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.size(8.dp))

            // Search action (scroll-aware, same behavior as the bottom pill's)
            AnimatedVisibility(
                visible = showSearchIcon,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        onClick = onSearchClick,
                        interactionSource = railSearchInteractionSource,
                        shape = CircleShape,
                        // Active while a search bar is open: the same
                        // lemon fill as the selected tab and the open bar.
                        color = if (isSearchActive) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.secondaryContainer,
                        border = if (brutalist) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline) else null,
                        modifier = Modifier
                            .size(56.dp)
                            .pressTransform(railSearchPressAmount, brutalist)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.size(8.dp))
                }
            }

            items.forEach { item ->
                val isSelected = currentRoute == item.route

                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    animationSpec = tween(400),
                    label = "railPillColor"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(400),
                    label = "railContentColor"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .selectable(
                            selected = isSelected,
                            onClick = { onNavigate(item.route) },
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        )
                        .padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 64.dp, height = 40.dp)
                            .clip(CircleShape)
                            .background(containerColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}
