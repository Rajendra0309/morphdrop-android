package com.morphdrop.app.ui.screens.settings

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import com.morphdrop.app.R
import com.morphdrop.app.domain.model.AppThemeStyle
import com.morphdrop.app.domain.model.ThemeMode
import com.morphdrop.app.ui.components.MorphButton
import com.morphdrop.app.ui.components.MorphButtonVariant
import com.morphdrop.app.ui.components.MorphDropTopAppBar
import com.morphdrop.app.ui.components.brutalistShadowColor
import com.morphdrop.app.ui.components.hardShadow
import com.morphdrop.app.ui.theme.MorphDropTheme
import com.morphdrop.app.ui.theme.isNeoBrutalist

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.calculateCacheSize(context)
    }

    SettingsScreenContent(
        state = uiState,
        onSetThemeMode = viewModel::setThemeMode,
        onSetAppThemeStyle = viewModel::setAppThemeStyle,
        onSetDynamicColorEnabled = viewModel::setDynamicColorEnabled,
        onSetHapticsEnabled = viewModel::setHapticsEnabled,
        onSetSoundEnabled = viewModel::setSoundEnabled,
        onClearCache = {
            viewModel.clearCache(context)
            Toast.makeText(context, "Cache cleared successfully", Toast.LENGTH_SHORT).show()
        },
        onOutputFolderChange = viewModel::updateOutputFolderName,
        onCheckForUpdates = onCheckForUpdates,
        onStarGithub = {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Rajendra0309/morphdrop-android"))
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Could not open browser", Toast.LENGTH_SHORT).show()
            }
        },
        onOpenDeveloperProfile = {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Rajendra0309"))
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Could not open browser", Toast.LENGTH_SHORT).show()
            }
        },
        onReportBug = {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:morphdrop88@gmail.com"))
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Email morphdrop88@gmail.com", Toast.LENGTH_SHORT).show()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenContent(
    state: SettingsUiState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAppThemeStyle: (AppThemeStyle) -> Unit,
    onSetDynamicColorEnabled: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onOutputFolderChange: (String) -> Unit,
    onCheckForUpdates: () -> Unit,
    onStarGithub: () -> Unit,
    onOpenDeveloperProfile: () -> Unit = {},
    onReportBug: () -> Unit
) {
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showEditFolderDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var tempFolderName by remember { mutableStateOf(state.defaultOutputDirectory) }

    // Privacy Policy Dialog
    if (showPrivacyDialog) {
        // Dark-mode check: the badge was a fixed light-mint chip with
        // dark-green text in both themes — on the dark dialog it glowed
        // like a light tile. It now follows the theme like every other
        // icon container in Settings.
        val badgeIsDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        val badgeGreen = if (badgeIsDark) Color(0xFF81C784) else Color(0xFF2E7D32)
        val badgeBg = if (badgeIsDark) Color(0xFF2E7D32).copy(alpha = 0.25f)
                      else Color(0xFFC8E6C9).copy(alpha = 0.6f)
        AlertDialog(
            modifier = Modifier.then(
                if (isNeoBrutalist) Modifier.border(
                    BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline),
                    RoundedCornerShape(24.dp)
                ) else Modifier
            ),
            shape = if (isNeoBrutalist) RoundedCornerShape(24.dp) else RoundedCornerShape(28.dp),
            containerColor = if (isNeoBrutalist) MaterialTheme.colorScheme.surface
                             else MaterialTheme.colorScheme.surfaceContainerHigh,
            onDismissRequest = { showPrivacyDialog = false },
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Privacy Policy",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = CircleShape,
                        color = badgeBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = badgeGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "100% On-Device & Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            text = {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isNeoBrutalist) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = if (isNeoBrutalist) BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                             else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isNeoBrutalist) Modifier.hardShadow(
                                RoundedCornerShape(20.dp),
                                color = MaterialTheme.brutalistShadowColor
                            ) else Modifier
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrivacyHighlightItem(
                            icon = Icons.Default.CloudOff,
                            title = "Zero Cloud Uploads",
                            description = "All conversions, OCR, and PDF edits run strictly in local device memory. Nothing is ever uploaded to external servers."
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        PrivacyHighlightItem(
                            icon = Icons.Default.NoAccounts,
                            title = "Zero Telemetry & Tracking",
                            description = "No advertising SDKs, analytics tracking, or user identification frameworks exist in this app."
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        PrivacyHighlightItem(
                            icon = Icons.Default.Lock,
                            title = "Minimal Permissions",
                            description = "No network, contacts, or location permissions required for document operations."
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        PrivacyHighlightItem(
                            icon = Icons.Default.Code,
                            title = "Open Source Transparency",
                            description = "Fully verifiable, transparent code published under the Apache License 2.0."
                        )
                    }
                }
            },
            confirmButton = {
                MorphButton(
                    text = "Understood",
                    onClick = { showPrivacyDialog = false }
                )
            }
        )
    }

    // About MorphDrop Dialog
    if (showAboutDialog) {
        // Same dark-mode fix as the Privacy badge: the "100% Offline"
        // green was fixed light-theme green in both themes.
        val offlineGreen = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) Color(0xFF81C784) else Color(0xFF2E7D32)
        AlertDialog(
            modifier = Modifier.then(
                if (isNeoBrutalist) Modifier.border(
                    BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline),
                    RoundedCornerShape(24.dp)
                ) else Modifier
            ),
            shape = if (isNeoBrutalist) RoundedCornerShape(24.dp) else RoundedCornerShape(28.dp),
            containerColor = if (isNeoBrutalist) MaterialTheme.colorScheme.surface
                             else MaterialTheme.colorScheme.surfaceContainerHigh,
            onDismissRequest = { showAboutDialog = false },
            icon = {
                Image(
                    painter = painterResource(id = R.drawable.ic_morphdrop_logo),
                    contentDescription = "MorphDrop Logo",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
            },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "MorphDrop",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = if (isNeoBrutalist) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline) else null
                    ) {
                        Text(
                            text = "${state.appVersion} • Build ${state.buildNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "A privacy-first, on-device document productivity toolkit and file converter for Android.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    // Developer & License Card (Matching M3 Surface Card design)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isNeoBrutalist) MaterialTheme.colorScheme.surface
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = if (isNeoBrutalist) BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                                 else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isNeoBrutalist) Modifier.hardShadow(
                                    RoundedCornerShape(20.dp),
                                    color = MaterialTheme.brutalistShadowColor
                                ) else Modifier
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Developer Info Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    SubcomposeAsyncImage(
                                        model = "https://avatars.githubusercontent.com/u/103703747",
                                        contentDescription = "Rajendra Guttedar",
                                        contentScale = ContentScale.Crop,
                                        loading = {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        },
                                        error = {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                    )

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column {
                                        Text(
                                            text = "CREATED BY",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            letterSpacing = 0.5.sp
                                        )
                                        Text(
                                            text = "Rajendra Guttedar",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Surface(
                                    onClick = {
                                        onOpenDeveloperProfile()
                                        showAboutDialog = false
                                    },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                    shadowElevation = 0.5.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Profile",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                            // License & Security Tags Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Apache License 2.0",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Text(
                                    text = "•",
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    style = MaterialTheme.typography.labelSmall
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = offlineGreen,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "100% Offline",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = offlineGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                MorphButton(
                    text = "Close",
                    onClick = { showAboutDialog = false }
                )
            },
            dismissButton = {
                MorphButton(
                    text = "GitHub",
                    onClick = {
                        onStarGithub()
                        showAboutDialog = false
                    },
                    variant = MorphButtonVariant.Secondary,
                    leadingIcon = Icons.Default.Star
                )
            }
        )
    }

    // Clear Cache Dialog
    if (showClearCacheDialog) {
        AlertDialog(
            modifier = Modifier.then(
                if (isNeoBrutalist) Modifier.border(
                    BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline),
                    RoundedCornerShape(24.dp)
                ) else Modifier
            ),
            shape = if (isNeoBrutalist) RoundedCornerShape(24.dp) else RoundedCornerShape(28.dp),
            containerColor = if (isNeoBrutalist) MaterialTheme.colorScheme.surface
                             else MaterialTheme.colorScheme.surfaceContainerHigh,
            onDismissRequest = { showClearCacheDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CleaningServices,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Clear Temporary Cache") },
            text = {
                Text(
                    "Are you sure you want to clear temporary cached files (${state.cacheSizeFormatted})? This will safely free storage space without touching your converted files."
                )
            },
            confirmButton = {
                MorphButton(
                    text = "Clear Cache",
                    onClick = {
                        onClearCache()
                        showClearCacheDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Edit Output Folder Dialog
    if (showEditFolderDialog) {
        AlertDialog(
            modifier = Modifier.then(
                if (isNeoBrutalist) Modifier.border(
                    BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline),
                    RoundedCornerShape(24.dp)
                ) else Modifier
            ),
            shape = if (isNeoBrutalist) RoundedCornerShape(24.dp) else RoundedCornerShape(28.dp),
            containerColor = if (isNeoBrutalist) MaterialTheme.colorScheme.surface
                             else MaterialTheme.colorScheme.surfaceContainerHigh,
            onDismissRequest = { showEditFolderDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Edit Output Folder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Files will be saved in your device's Downloads directory under this folder:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = tempFolderName,
                        onValueChange = { tempFolderName = it },
                        label = { Text("Folder Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                MorphButton(
                    text = "Save",
                    onClick = {
                        onOutputFolderChange(tempFolderName)
                        showEditFolderDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showEditFolderDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MorphDropTopAppBar(
                title = "Settings",
                scrollBehavior = scrollBehavior,
                showBackArrow = false
            )
        }
    ) { innerPadding ->
        // On large screens (navigation rail instead of the bottom pill) the
        // content is centered at a readable width with less bottom padding.
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val isExpanded = maxWidth >= 840.dp
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(
                        top = 8.dp,
                        bottom = if (isExpanded) 32.dp else 128.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // App Brand Hero Header Card (With official MorphDrop app logo)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isNeoBrutalist) MaterialTheme.colorScheme.surface
                                     else MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = if (isNeoBrutalist) BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isNeoBrutalist) Modifier.hardShadow(
                            RoundedCornerShape(24.dp),
                            color = MaterialTheme.brutalistShadowColor
                        ) else Modifier
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_morphdrop_logo),
                        contentDescription = "MorphDrop Logo",
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "MorphDrop",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = if (isNeoBrutalist) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline) else null
                    ) {
                        Text(
                            text = "${state.appVersion} • Build ${state.buildNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Trust Badges Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TrustBadge(label = "100% Offline")
                        TrustBadge(label = "Zero Telemetry")
                        TrustBadge(label = "Open Source")
                    }
                }
            }

            val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()
            val isDark = when (state.themeMode) {
                ThemeMode.SYSTEM -> isSystemDark
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }

            // Appearance Section with Material 3 Horizontal Segmented Theme Selector
            SettingsSection(title = "Appearance") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 14.dp)
                    ) {
                        ThemedIconContainer(
                            icon = Icons.Default.Palette,
                            containerColor = if (isDark) Color(0xFF7C4DFF).copy(alpha = 0.20f) else Color(0xFFEDE7F6),
                            contentColor = if (isDark) Color(0xFFB388FF) else Color(0xFF651FFF)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "App Theme",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = when (state.themeMode) {
                                    ThemeMode.SYSTEM -> "Adapts to system preferences"
                                    ThemeMode.LIGHT -> "Always in light mode"
                                    ThemeMode.DARK -> "Always in dark mode"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Material 3 Horizontal Pill Segmented Selector (With mobile phone icon for System)
                    SegmentedThemeSelector(
                        selectedTheme = state.themeMode,
                        onSelectTheme = onSetThemeMode
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Design style",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = when (state.appThemeStyle) {
                            AppThemeStyle.NEO_BRUTALIST -> "Bold colors, thick borders, hard shadows"
                            AppThemeStyle.SYSTEM -> "Follows your phone — wallpaper colors on supported devices"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SegmentedAppThemeSelector(
                        selectedStyle = state.appThemeStyle,
                        onSelectStyle = onSetAppThemeStyle
                    )
                }

                // Wallpaper colors (dynamic color) — only under the System
                // design style, and only on supported Android versions; the
                // version check stays internal, no version text is shown to
                // the user. Under Neo-Brutalist the palette is fixed by design.
                if (state.appThemeStyle == AppThemeStyle.SYSTEM && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                    SettingsItem(
                        title = "Wallpaper colors",
                        description = "Match app colors to your wallpaper",
                        icon = Icons.Default.Wallpaper,
                        containerColor = if (isDark) Color(0xFF00BCD4).copy(alpha = 0.20f) else Color(0xFFE0F7FA),
                        contentColor = if (isDark) Color(0xFF4DD0E1) else Color(0xFF00838F),
                        trailingContent = {
                            Switch(
                                checked = state.dynamicColorEnabled,
                                onCheckedChange = onSetDynamicColorEnabled
                            )
                        },
                        onClick = { onSetDynamicColorEnabled(!state.dynamicColorEnabled) }
                    )
                }
            }

            // Feedback Section — haptics + sound, two separate toggles.
            // Haptics on by default, sound off: a short tick only, never
            // a tune. The switches write straight to DataStore; the
            // helpers read the values back through the theme locals.
            SettingsSection(title = "Feedback") {
                SettingsItem(
                    title = "Haptics",
                    description = "Light vibration on taps and buttons",
                    icon = Icons.Default.Vibration,
                    containerColor = if (isDark) Color(0xFF7C4DFF).copy(alpha = 0.20f) else Color(0xFFEDE7F6),
                    contentColor = if (isDark) Color(0xFFB388FF) else Color(0xFF651FFF),
                    trailingContent = {
                        Switch(
                            checked = state.hapticsEnabled,
                            onCheckedChange = onSetHapticsEnabled
                        )
                    },
                    onClick = { onSetHapticsEnabled(!state.hapticsEnabled) }
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )

                SettingsItem(
                    title = "Sound",
                    description = "Short tick on taps — off by default",
                    icon = Icons.Default.VolumeUp,
                    containerColor = if (isDark) Color(0xFF00BCD4).copy(alpha = 0.20f) else Color(0xFFE0F7FA),
                    contentColor = if (isDark) Color(0xFF4DD0E1) else Color(0xFF00838F),
                    trailingContent = {
                        Switch(
                            checked = state.soundEnabled,
                            onCheckedChange = onSetSoundEnabled
                        )
                    },
                    onClick = { onSetSoundEnabled(!state.soundEnabled) }
                )
            }

            // General & Storage Section
            SettingsSection(title = "General & Storage") {
                SettingsItem(
                    title = "Output Folder",
                    description = "Downloads > ${state.defaultOutputDirectory.substringAfterLast("/")}",
                    icon = Icons.Default.Folder,
                    containerColor = if (isDark) Color(0xFF2196F3).copy(alpha = 0.20f) else Color(0xFFE3F2FD),
                    contentColor = if (isDark) Color(0xFF64B5F6) else Color(0xFF1976D2),
                    trailingContent = {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = {
                        tempFolderName = state.defaultOutputDirectory
                        showEditFolderDialog = true
                    }
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )

                val isCacheClean = state.cacheSizeFormatted == "0 B"
                SettingsItem(
                    title = "Clear Temporary Cache",
                    description = "Free up memory from temporary files",
                    icon = Icons.Default.CleaningServices,
                    containerColor = if (isDark) Color(0xFFFF9800).copy(alpha = 0.20f) else Color(0xFFFFF3E0),
                    contentColor = if (isDark) Color(0xFFFFB74D) else Color(0xFFF57C00),
                    trailingContent = {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isCacheClean) MaterialTheme.colorScheme.surfaceContainerHighest
                                   else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                            border = if (isNeoBrutalist) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline) else null
                        ) {
                            Text(
                                text = if (isCacheClean) "0.0 MB" else state.cacheSizeFormatted,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isCacheClean) MaterialTheme.colorScheme.onSurfaceVariant
                                       else MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    },
                    onClick = { showClearCacheDialog = true }
                )
            }

            // Support & About Section
            SettingsSection(title = "Support & About") {
                SettingsItem(
                    title = "Star on GitHub",
                    description = "Support project development",
                    icon = Icons.Default.Star,
                    containerColor = if (isDark) Color(0xFFFFC107).copy(alpha = 0.20f) else Color(0xFFFFF8E1),
                    contentColor = if (isDark) Color(0xFFFFD54F) else Color(0xFFFFA000),
                    trailingContent = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = onStarGithub
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )

                SettingsItem(
                    title = "Report an Issue",
                    description = "Send feedback or bug reports",
                    icon = Icons.Default.BugReport,
                    containerColor = if (isDark) Color(0xFFF44336).copy(alpha = 0.20f) else Color(0xFFFFEBEE),
                    contentColor = if (isDark) Color(0xFFEF5350) else Color(0xFFD32F2F),
                    trailingContent = {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = onReportBug
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )

                SettingsItem(
                    title = "Check for Updates",
                    description = "Current version ${state.appVersion}",
                    icon = Icons.Default.SystemUpdate,
                    containerColor = if (isDark) Color(0xFF4CAF50).copy(alpha = 0.20f) else Color(0xFFE8F5E9),
                    contentColor = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32),
                    trailingContent = {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = onCheckForUpdates
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )

                SettingsItem(
                    title = "Privacy Policy",
                    description = "100% offline document processing",
                    icon = Icons.Default.Shield,
                    containerColor = if (isDark) Color(0xFF00E676).copy(alpha = 0.20f) else Color(0xFFE0F2F1),
                    contentColor = if (isDark) Color(0xFF69F0AE) else Color(0xFF00897B),
                    trailingContent = {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = { showPrivacyDialog = true }
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )

                SettingsItem(
                    title = "About MorphDrop",
                    description = "${state.appVersion} • Created by Rajendra Guttedar",
                    icon = Icons.Default.Info,
                    containerColor = if (isDark) Color(0xFF00BCD4).copy(alpha = 0.20f) else Color(0xFFE0F7FA),
                    contentColor = if (isDark) Color(0xFF4DD0E1) else Color(0xFF0097A7),
                    trailingContent = {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = { showAboutDialog = true }
                )
            }

            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp,
            modifier = Modifier.padding(bottom = 8.dp, start = 6.dp)
        )
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isNeoBrutalist) MaterialTheme.colorScheme.surface
                                 else if (isDark) MaterialTheme.colorScheme.surfaceContainer
                                 else MaterialTheme.colorScheme.surfaceContainerLow
            ),
            border = if (isNeoBrutalist) BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline)
                     else BorderStroke(
                         width = 1.dp,
                         color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.25f else 0.40f)
                     ),
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isNeoBrutalist) Modifier.hardShadow(
                        RoundedCornerShape(24.dp),
                        color = MaterialTheme.brutalistShadowColor
                    ) else Modifier
                )
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun ThemedIconContainer(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(containerColor)
            .then(
                if (isNeoBrutalist) Modifier.border(
                    BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    RoundedCornerShape(13.dp)
                ) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun SettingsItem(
    title: String,
    description: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    trailingContent: @Composable () -> Unit = {},
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ThemedIconContainer(
            icon = icon,
            containerColor = containerColor,
            contentColor = contentColor
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        trailingContent()
    }
}

@Composable
private fun SegmentedThemeSelector(
    selectedTheme: ThemeMode,
    onSelectTheme: (ThemeMode) -> Unit
) {
    val options = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)
    SwipeableSegmentedControl(
        options = listOf(
            "System" to Icons.Default.PhoneAndroid,
            "Light" to Icons.Default.LightMode,
            "Dark" to Icons.Default.DarkMode
        ),
        selectedIndex = options.indexOf(selectedTheme).coerceAtLeast(0),
        onSelect = { onSelectTheme(options[it]) }
    )
}

@Composable
private fun SegmentedAppThemeSelector(
    selectedStyle: AppThemeStyle,
    onSelectStyle: (AppThemeStyle) -> Unit
) {
    val options = listOf(AppThemeStyle.NEO_BRUTALIST, AppThemeStyle.SYSTEM)
    SwipeableSegmentedControl(
        options = listOf(
            "Neo-Brutalist" to Icons.Default.Palette,
            "System" to Icons.Default.PhoneAndroid
        ),
        selectedIndex = options.indexOf(selectedStyle).coerceAtLeast(0),
        onSelect = { onSelectStyle(options[it]) }
    )
}

// A segmented pill whose selected background is a thumb the user can
// HOLD and DRAG — it follows the finger and settles on the nearest
// segment when released, like the iOS liquid-glass picker (and the
// Flipkart category strip he showed). Taps on a segment still work:
// the thumb glides there. The old version only jumped to the next
// option on release, which is not what he asked for.
@Composable
private fun SwipeableSegmentedControl(
    options: List<Pair<String, ImageVector>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val count = options.size
    Surface(
        shape = CircleShape,
        color = if (isNeoBrutalist) MaterialTheme.colorScheme.surface
               else if (isDark) MaterialTheme.colorScheme.surfaceContainerLowest
               else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
        border = if (isNeoBrutalist) BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                 else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.35f else 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .then(
                if (isNeoBrutalist) Modifier.hardShadow(
                    CircleShape,
                    color = MaterialTheme.brutalistShadowColor
                ) else Modifier
            )
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val padPx = with(density) { 3.dp.toPx() }
            val gapPx = with(density) { 4.dp.toPx() }
            val segmentWidthPx = (constraints.maxWidth - 2 * padPx - (count - 1) * gapPx) / count
            val stepPx = segmentWidthPx + gapPx
            val minX = padPx
            val maxX = padPx + (count - 1) * stepPx
            // The thumb's x (px, from the pill's left edge). An
            // Animatable so taps and releases glide; drags snap it
            // straight to the finger.
            val thumbX = remember { Animatable(padPx + selectedIndex * stepPx) }
            var isDragging by remember { mutableStateOf(false) }
            // The segment under the thumb's centre — the content colours
            // follow this, so they switch as the thumb crosses a
            // midpoint mid-drag.
            val currentIndex by remember {
                derivedStateOf {
                    ((thumbX.value - padPx) / stepPx).roundToInt().coerceIn(0, count - 1)
                }
            }
            // Follow a selection made elsewhere (or a width change) by
            // gliding the thumb to the selected segment.
            LaunchedEffect(selectedIndex, stepPx) {
                if (!isDragging) {
                    thumbX.animateTo(
                        padPx + selectedIndex * stepPx,
                        tween(300, easing = FastOutSlowInEasing)
                    )
                }
            }
            val dragState = remember(stepPx) {
                DraggableState { delta ->
                    scope.launch {
                        thumbX.snapTo((thumbX.value + delta).coerceIn(minX, maxX))
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .draggable(
                        state = dragState,
                        orientation = Orientation.Horizontal,
                        onDragStarted = { isDragging = true },
                        onDragStopped = {
                            val target = ((thumbX.value - padPx) / stepPx)
                                .roundToInt().coerceIn(0, count - 1)
                            thumbX.animateTo(
                                padPx + target * stepPx,
                                tween(250, easing = FastOutSlowInEasing)
                            )
                            if (target != selectedIndex) onSelect(target)
                            isDragging = false
                        }
                    )
            ) {
                // The sliding thumb: the selected segment's background,
                // riding on the finger. Pill is 46dp tall with 3dp
                // padding, so the thumb is 40dp tall at y = 3dp.
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                thumbX.value.roundToInt(),
                                with(density) { 3.dp.roundToPx() }
                            )
                        }
                        .width(with(density) { segmentWidthPx.toDp() })
                        .height(40.dp)
                        .background(
                            color = if (isDark) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.secondaryContainer,
                            shape = CircleShape
                        )
                        .border(
                            width = if (isNeoBrutalist) 2.dp else if (isDark) 1.dp else 0.dp,
                            color = if (isNeoBrutalist) MaterialTheme.colorScheme.outline
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                            shape = CircleShape
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    options.forEachIndexed { i, (title, icon) ->
                        val isCurrent = currentIndex == i
                        val contentColor by animateColorAsState(
                            targetValue = if (isCurrent) {
                                if (isDark) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSecondaryContainer
                            } else MaterialTheme.colorScheme.onSurfaceVariant,
                            label = "segmentContent"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable {
                                    scope.launch {
                                        thumbX.animateTo(
                                            padPx + i * stepPx,
                                            tween(300, easing = FastOutSlowInEasing)
                                        )
                                    }
                                    onSelect(i)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = contentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    color = contentColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrustBadge(label: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        border = if (isNeoBrutalist) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline) else null
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun PrivacyHighlightItem(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(20.dp)
                .padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "Light Mode", showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun SettingsScreenLightPreview() {
    MorphDropTheme(darkTheme = false) {
        SettingsScreenContent(
            state = SettingsUiState(
                themeMode = ThemeMode.SYSTEM,
                defaultOutputDirectory = "Downloads/MorphDrop",
                cacheSizeFormatted = "7.3 MB",
                appVersion = "v1.4.0"
            ),
            onSetThemeMode = {},
            onSetAppThemeStyle = {},
            onSetDynamicColorEnabled = {},
            onSetHapticsEnabled = {},
            onSetSoundEnabled = {},
            onClearCache = {},
            onOutputFolderChange = {},
            onCheckForUpdates = {},
            onStarGithub = {},
            onReportBug = {}
        )
    }
}

@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun SettingsScreenDarkPreview() {
    MorphDropTheme(darkTheme = true) {
        SettingsScreenContent(
            state = SettingsUiState(
                themeMode = ThemeMode.DARK,
                defaultOutputDirectory = "Downloads/MorphDrop",
                cacheSizeFormatted = "7.3 MB",
                appVersion = "v1.4.0"
            ),
            onSetThemeMode = {},
            onSetAppThemeStyle = {},
            onSetDynamicColorEnabled = {},
            onSetHapticsEnabled = {},
            onSetSoundEnabled = {},
            onClearCache = {},
            onOutputFolderChange = {},
            onCheckForUpdates = {},
            onStarGithub = {},
            onReportBug = {}
        )
    }
}
