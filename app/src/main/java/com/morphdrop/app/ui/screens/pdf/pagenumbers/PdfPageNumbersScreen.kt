package com.morphdrop.app.ui.screens.pdf.pagenumbers

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.morphdrop.app.ui.theme.MorphDropTheme
import com.morphdrop.app.PdfViewerActivity
import com.morphdrop.app.domain.model.FileType
import com.morphdrop.app.domain.model.PageNumberConfig
import com.morphdrop.app.domain.model.PageNumberFormat
import com.morphdrop.app.domain.model.PageNumberPosition
import com.morphdrop.app.ui.components.FormatChip
import com.morphdrop.app.ui.components.dashedBorder
import com.morphdrop.app.ui.components.MorphDropTopAppBar
import com.morphdrop.app.ui.components.MorphButton
import com.morphdrop.app.ui.screens.processing.ProcessingScreenContent
import com.morphdrop.app.ui.screens.processing.ProcessingUiState
import com.morphdrop.app.ui.screens.result.OutputFileItem
import com.morphdrop.app.ui.screens.result.ResultScreenContent
import com.morphdrop.app.ui.screens.result.ResultUiState
import com.morphdrop.app.util.FileHelper
import com.morphdrop.app.ui.components.brutalistShadowColor
import com.morphdrop.app.ui.components.hardShadow
import com.morphdrop.app.ui.theme.isNeoBrutalist

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfPageNumbersScreen(
    initialUri: Uri? = null,
    onNavigateBack: () -> Unit,
    viewModel: PdfPageNumbersViewModel = hiltViewModel(),
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(initialUri) {
        if (initialUri != null && state.selectedUri == null) {
            viewModel.onPdfSelected(initialUri)
        }
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            viewModel.onPdfSelected(uri)
        }
    }

    var hasAutoLaunchedPicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!hasAutoLaunchedPicker && initialUri == null && state.selectedUri == null) {
            hasAutoLaunchedPicker = true
            pdfPickerLauncher.launch(arrayOf("application/pdf"))
        }
    }

    when {
        state.isProcessing -> {
            val processingScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
            ProcessingScreenContent(
                state = ProcessingUiState(
                    progress = 50f,
                    currentStage = "Adding page numbers...",
                    fileName = state.fileName
                ),
                scrollBehavior = processingScrollBehavior,
                onCancel = viewModel::cancelProcessing
            )
        }
        state.isSuccess && state.resultUri != null -> {
            val resultScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
            ResultScreenContent(
                state = ResultUiState(
                    title = "Page Numbers Added Successfully!",
                    subtitle = "1 file created • ${FileHelper.formatFileSize(state.resultFileSize)}",
                    outputFiles = listOf(
                        OutputFileItem(
                            id = state.resultUri.toString(),
                            fileName = state.resultFileName,
                            fileSizeFormatted = FileHelper.formatFileSize(state.resultFileSize),
                            extension = "pdf",
                            uri = state.resultUri
                        )
                    )
                ),
                scrollBehavior = resultScrollBehavior,
                onDone = onNavigateBack,
                onShareFile = { file ->
                    file.uri?.let { uri ->
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Numbered PDF"))
                    }
                },
                onOpenFile = { file ->
                    file.uri?.let { uri ->
                        val intent = Intent(context, PdfViewerActivity::class.java).apply {
                            data = uri
                        }
                        context.startActivity(intent)
                    }
                },
                onOpenFolder = {
                    state.resultUri?.let { uri ->
                        val intent = Intent(context, PdfViewerActivity::class.java).apply {
                            data = uri
                        }
                        context.startActivity(intent)
                    }
                },
                onShareAll = {
                    state.resultUri?.let { uri ->
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Numbered PDF"))
                    }
                }
            )
        }
        else -> {
            PdfPageNumbersContent(
                state = state,
                onNavigateBack = onNavigateBack,
                onPickPdfClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                onSetActivePreviewTab = viewModel::setActivePreviewTab,
                onUpdateConfig = viewModel::updateConfig,
                onCustomRangeChanged = viewModel::onCustomRangeTextChanged,
                onApplyPageNumbers = viewModel::applyPageNumbers,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PdfPageNumbersContent(
    state: PdfPageNumbersUiState,
    onNavigateBack: () -> Unit = {},
    onPickPdfClick: () -> Unit = {},
    onSetActivePreviewTab: (Int) -> Unit = {},
    onUpdateConfig: ((PageNumberConfig) -> PageNumberConfig) -> Unit = {},
    onCustomRangeChanged: (String) -> Unit = {},
    onApplyPageNumbers: () -> Unit = {},
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    // Shared-element target: the whole content area morphs in from the
    // Home card that was tapped (same "tool-<key>" key as the card).
    val sharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                rememberSharedContentState(key = "tool-page_numbers_pdf"),
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    } else Modifier

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MorphDropTopAppBar(
                title = "Add Page Numbers",
                scrollBehavior = scrollBehavior,
                showBackArrow = true,
                onBackClick = onNavigateBack,
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(sharedModifier)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Error banner if any
            AnimatedVisibility(visible = state.errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.errorMessage ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            val currentBitmap = if (state.activePreviewTab == 0) state.firstPageBitmap else state.lastPageBitmap
            val isCoverSkipped = state.activePreviewTab == 0 && state.config.skipFirstPage
            val isLastSkipped = state.activePreviewTab == 1 && state.config.skipLastPage

            // Unified Hero Document Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isNeoBrutalist) Modifier.hardShadow(
                            RoundedCornerShape(24.dp),
                            color = MaterialTheme.brutalistShadowColor
                        ) else Modifier
                    ),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isNeoBrutalist) MaterialTheme.colorScheme.surface
                                     else MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = if (isNeoBrutalist) BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline) else null
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    ) {
                        if (state.selectedUri != null && currentBitmap != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                val pageAspectRatio = (currentBitmap.width.toFloat() / currentBitmap.height.toFloat()).coerceIn(0.4f, 2.5f)

                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight(0.92f)
                                        .aspectRatio(pageAspectRatio)
                                        .shadow(6.dp, RoundedCornerShape(4.dp))
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                                    contentAlignment = Alignment.Center
                                ) {
                                    androidx.compose.foundation.Image(
                                        bitmap = currentBitmap.asImageBitmap(),
                                        contentDescription = "PDF Preview Page",
                                        contentScale = ContentScale.FillBounds,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    if (isCoverSkipped) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.65f),
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Text(
                                                text = "Cover Page (Unnumbered)",
                                                color = MaterialTheme.colorScheme.inverseOnSurface,
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    } else if (isLastSkipped) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.65f),
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Text(
                                                text = "Last Page (Unnumbered)",
                                                color = MaterialTheme.colorScheme.inverseOnSurface,
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    } else {
                                        val pageNumToDisplay = if (state.activePreviewTab == 0) {
                                            state.config.startNumber
                                        } else {
                                            state.config.startNumber + state.pageCount - 1
                                        }

                                        PageNumberOverlayLayer(
                                            config = state.config,
                                            displayedPage = pageNumToDisplay,
                                            totalPages = state.pageCount
                                        )
                                    }
                                }
                            }
                        } else if (state.selectedUri != null && state.isPreviewLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(36.dp))
                            }
                        } else {
                            // Empty state matches the generic config
                            // screens: a dashed drop zone, not a solid
                            // placeholder panel.
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                                    .dashedBorder(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), 16.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(role = Role.Button, onClick = onPickPdfClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.UploadFile,
                                        contentDescription = null,
                                        modifier = Modifier.size(44.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Tap to choose a file",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Accepted: PDF",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (state.selectedUri != null && state.pageCount > 1) {
                        PrimaryTabRow(
                            selectedTabIndex = state.activePreviewTab,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Tab(
                                selected = state.activePreviewTab == 0,
                                onClick = { onSetActivePreviewTab(0) },
                                text = { Text("First Page") }
                            )
                            Tab(
                                selected = state.activePreviewTab == 1,
                                onClick = { onSetActivePreviewTab(1) },
                                text = { Text("Last Page") }
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (state.selectedUri != null) state.fileName else "No File Selected",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (state.selectedUri != null) {
                                        "${FileHelper.formatFileSize(state.fileSize)} • ${state.pageCount} pages"
                                    } else {
                                        "Tap to select a PDF to add page numbers"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FormatChip(fileType = FileType.PDF)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = onPickPdfClick,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (state.selectedUri != null) "Change PDF Document" else "Select PDF Document")
                        }
                    }
                }
            }

            // Configuration Panel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isNeoBrutalist) Modifier.hardShadow(
                            RoundedCornerShape(20.dp),
                            color = MaterialTheme.brutalistShadowColor
                        ) else Modifier
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isNeoBrutalist) MaterialTheme.colorScheme.surface
                                     else MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = if (isNeoBrutalist) BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline) else null
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Position & Format",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Position selector (6 visual chips)
                    Text("Position", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PageNumberPosition.entries.forEach { pos ->
                            val isSelected = state.config.position == pos
                            FilterChip(
                                selected = isSelected,
                                onClick = { onUpdateConfig { it.copy(position = pos) } },
                                label = {
                                    Text(
                                        when (pos) {
                                            PageNumberPosition.BOTTOM_CENTER -> "Bottom Center"
                                            PageNumberPosition.BOTTOM_RIGHT -> "Bottom Right"
                                            PageNumberPosition.BOTTOM_LEFT -> "Bottom Left"
                                            PageNumberPosition.TOP_CENTER -> "Top Center"
                                            PageNumberPosition.TOP_RIGHT -> "Top Right"
                                            PageNumberPosition.TOP_LEFT -> "Top Left"
                                        }
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Format selector
                    Text("Format Style", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PageNumberFormat.entries.forEach { fmt ->
                            val isSelected = state.config.format == fmt
                            FilterChip(
                                selected = isSelected,
                                onClick = { onUpdateConfig { it.copy(format = fmt) } },
                                label = {
                                    Text(
                                        when (fmt) {
                                            PageNumberFormat.PAGE_X -> "Page 1"
                                            PageNumberFormat.NUMBER_ONLY -> "1"
                                            PageNumberFormat.PAGE_X_OF_Y -> "Page 1 of N"
                                            PageNumberFormat.X_OF_Y -> "1/N"
                                            PageNumberFormat.CUSTOM -> "Custom"
                                        }
                                    )
                                }
                            )
                        }
                    }

                    // Custom format input field
                    if (state.config.format == PageNumberFormat.CUSTOM) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = state.config.customTemplate,
                            onValueChange = { tmpl -> onUpdateConfig { it.copy(customTemplate = tmpl) } },
                            label = { Text("Template (e.g. - {page} -)") },
                            supportingText = { Text("Use {page} and {total} as variables") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Font Size Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Font Size", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("${state.config.fontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = state.config.fontSizeSp,
                        onValueChange = { sz -> onUpdateConfig { it.copy(fontSizeSp = sz) } },
                        valueRange = 8f..28f,
                        steps = 9
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Margin Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Margin from Edge", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("${state.config.marginDp.toInt()} dp", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = state.config.marginDp,
                        onValueChange = { m -> onUpdateConfig { it.copy(marginDp = m) } },
                        valueRange = 8f..48f,
                        steps = 7
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Starting Page Number Input
                    OutlinedTextField(
                        value = state.config.startNumber.toString(),
                        onValueChange = { str ->
                            val num = str.filter { it.isDigit() }.toIntOrNull() ?: 1
                            onUpdateConfig { it.copy(startNumber = num.coerceIn(1, 9999)) }
                        },
                        label = { Text("Start Numbering At") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Color picker row
                    Text("Font Color", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    val colorPalette = listOf(
                        0xFF000000 to "Black",
                        0xFF424242 to "Dark Gray",
                        0xFF757575 to "Gray",
                        0xFF0D47A1 to "Blue",
                        0xFFD32F2F to "Red",
                        0xFF1B5E20 to "Green"
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        colorPalette.forEach { (c, _) ->
                            val isSelected = state.config.fontColor == c
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(c))
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray,
                                        shape = CircleShape
                                    )
                                    .clickable { onUpdateConfig { it.copy(fontColor = c) } }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Skip first page toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Skip First Page (Cover)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("Numbering begins on page 2", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = state.config.skipFirstPage,
                            onCheckedChange = { sk -> onUpdateConfig { it.copy(skipFirstPage = sk) } }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Skip last page toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Skip Last Page", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("Leave appendix or back cover clean", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = state.config.skipLastPage,
                            onCheckedChange = { sk -> onUpdateConfig { it.copy(skipLastPage = sk) } }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Custom page range
                    OutlinedTextField(
                        value = state.customRangeText,
                        onValueChange = onCustomRangeChanged,
                        label = { Text("Custom Target Pages (optional, e.g. 2-8)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Apply Button
                Spacer(modifier = Modifier.height(16.dp))
            }
            // Sticky bottom CTA, like the generic config screens: always
            // reachable, same button component and padding.
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                MorphButton(
                    text = if (state.isProcessing) "Adding Page Numbers..." else "Add Page Numbers",
                    onClick = onApplyPageNumbers,
                    enabled = !state.isProcessing && state.selectedUri != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun PageNumberOverlayLayer(
    config: PageNumberConfig,
    displayedPage: Int,
    totalPages: Int
) {
    val alignment = when (config.position) {
        PageNumberPosition.TOP_LEFT -> Alignment.TopStart
        PageNumberPosition.TOP_CENTER -> Alignment.TopCenter
        PageNumberPosition.TOP_RIGHT -> Alignment.TopEnd
        PageNumberPosition.BOTTOM_LEFT -> Alignment.BottomStart
        PageNumberPosition.BOTTOM_CENTER -> Alignment.BottomCenter
        PageNumberPosition.BOTTOM_RIGHT -> Alignment.BottomEnd
    }

    val pageText = when (config.format) {
        PageNumberFormat.PAGE_X -> "Page $displayedPage"
        PageNumberFormat.NUMBER_ONLY -> "$displayedPage"
        PageNumberFormat.PAGE_X_OF_Y -> "Page $displayedPage of $totalPages"
        PageNumberFormat.X_OF_Y -> "$displayedPage/$totalPages"
        PageNumberFormat.CUSTOM -> {
            config.customTemplate
                .replace("{page}", "$displayedPage")
                .replace("{total}", "$totalPages")
        }
    }

    val marginScaled = (config.marginDp * 0.45f).coerceIn(4f, 24f).dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(marginScaled),
        contentAlignment = alignment
    ) {
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.padding(2.dp)
        ) {
            Text(
                text = pageText,
                fontSize = (config.fontSizeSp * 0.75f).sp,
                fontWeight = FontWeight.Bold,
                color = Color(config.fontColor),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
            )
        }
    }
}

// ----------------------------------------------------
// COMPOSE PREVIEWS FOR ANDROID STUDIO
// ----------------------------------------------------

@Preview(name = "Page Numbers - Empty Light", showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun PdfPageNumbersScreenEmptyLightPreview() {
    MorphDropTheme(darkTheme = false) {
        PdfPageNumbersContent(
            state = PdfPageNumbersUiState()
        )
    }
}

@Preview(name = "Page Numbers - Empty Dark", showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PdfPageNumbersScreenEmptyDarkPreview() {
    MorphDropTheme(darkTheme = true) {
        PdfPageNumbersContent(
            state = PdfPageNumbersUiState()
        )
    }
}

@Preview(name = "Page Numbers - Selected Light", showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun PdfPageNumbersScreenSelectedLightPreview() {
    MorphDropTheme(darkTheme = false) {
        PdfPageNumbersContent(
            state = PdfPageNumbersUiState(
                selectedUri = Uri.parse("content://dummy/report.pdf"),
                fileName = "Project_Documentation.pdf",
                fileSize = 3_420_000L,
                pageCount = 12
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Page Numbers - Result Light", showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun PdfPageNumbersScreenResultLightPreview() {
    MorphDropTheme(darkTheme = false) {
        ResultScreenContent(
            state = ResultUiState(
                title = "Page Numbers Added Successfully!",
                subtitle = "1 file created • 3.2 MB",
                outputFiles = listOf(
                    OutputFileItem(
                        id = "1",
                        fileName = "Project_Documentation_numbered.pdf",
                        fileSizeFormatted = "3.2 MB",
                        extension = "pdf",
                        uri = null
                    )
                )
            ),
            scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState()),
            onDone = {},
            onOpenFile = {},
            onShareFile = {},
            onOpenFolder = {},
            onShareAll = {}
        )
    }
}
