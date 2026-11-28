package com.morphdrop.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                .then(
                    if (brutalist) Modifier.hardShadow(
                        RoundedCornerShape(100.dp),
                        color = MaterialTheme.brutalistShadowColor
                    ) else Modifier
                )
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = currentRoute == item.route
                    
                    val containerColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        animationSpec = tween(400),
                        label = "pillColor"
                    )
                    
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(400),
                        label = "contentColor"
                    )

                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .defaultMinSize(minWidth = 48.dp)
                            .clip(CircleShape)
                            .background(containerColor)
                            .then(
                                if (brutalist && isSelected) Modifier.border(
                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                                    CircleShape
                                ) else Modifier
                            )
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
                        .then(
                            if (brutalist) Modifier.hardShadow(
                                CircleShape,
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
                        shape = CircleShape,
                        // Active while a search bar is open: the same
                        // lemon fill as the selected tab and the open bar.
                        color = if (isSearchActive) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.secondaryContainer,
                        border = if (brutalist) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline) else null,
                        modifier = Modifier.size(56.dp)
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
