package com.morphdrop.app.ui.screens.conversion

import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.foundation.Canvas
import androidx.compose.material3.Surface
import androidx.compose.ui.geometry.Offset
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.morphdrop.app.domain.model.AudioMatrix
import com.morphdrop.app.domain.model.ConversionType
import com.morphdrop.app.domain.model.FileMetadata
import com.morphdrop.app.domain.model.FileType
import com.morphdrop.app.domain.model.MetadataEditParams
import com.morphdrop.app.ui.components.BrutalistFilterChip
import com.morphdrop.app.ui.components.ErrorBanner
import com.morphdrop.app.ui.components.FormatChip
import com.morphdrop.app.ui.components.brutalistShadowColor
import com.morphdrop.app.ui.components.hardShadow
import com.morphdrop.app.ui.components.ImageWorkbenchGrid
import com.morphdrop.app.ui.components.InteractiveCropDialog
import com.morphdrop.app.ui.components.MorphButton
import com.morphdrop.app.ui.components.MorphButtonVariant
import com.morphdrop.app.ui.components.MorphDropTopAppBar
import com.morphdrop.app.ui.components.MorphScaffold
import com.morphdrop.app.ui.components.PdfPageOrganizerDialog
import com.morphdrop.app.ui.components.TransformIndicator
import com.morphdrop.app.ui.components.WorkbenchImageItem
import com.morphdrop.app.ui.components.dashedBorder
import com.morphdrop.app.ui.screens.conversion.components.MetadataInspectorView
import com.morphdrop.app.ui.theme.MorphDropTheme
import com.morphdrop.app.ui.theme.isNeoBrutalist
import com.morphdrop.app.ui.theme.morphColors
import com.morphdrop.app.util.FileHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

@Composable
fun ConversionConfigScreen(
    initialUri: String? = null,
    /** Long-press quick conversion: auto-start processing once files are picked. */
    autoStart: Boolean = false,
    onNavigateBack: () -> Unit = {},
    onNavigateToProcessing: (conversionTypeId: String, workId: String) -> Unit = { _, _ -> },
    viewModel: ConversionConfigViewModel = hiltViewModel(),
    /** The tool's id, from the route — the shared-element key, so the
     * config screen morphs in from its Home card ("tool-<id>"). */
    toolId: String = "",
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var hasAutoLaunchedPicker by rememberSaveable { mutableStateOf(false) }

    val mimeFilter = when (state.conversionType?.id) {
        "excel_to_pdf" -> arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel", "text/csv")
        "xlsx_to_csv" -> arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
        "csv_to_xlsx", "csv_to_pdf" -> arrayOf("text/csv", "text/comma-separated-values", "text/plain")
        "heic_to_image" -> arrayOf("image/*")
        "text_to_pdf" -> arrayOf("text/plain")
        "md_to_pdf" -> arrayOf("text/markdown", "text/x-markdown", "text/plain")
        "pdf_to_images", "pdf_to_text", "pdf_to_docx", "pdf_to_csv", "pdf_to_excel", "ocr_searchable_pdf", "split_pdf", "compress_pdf", "protect_pdf", "unlock_pdf", "organize_pdf", "merge_pdf" -> arrayOf("application/pdf")
        "images_to_pdf", "compress_images", "image_converter", "image_resize" -> arrayOf("image/*")
        "audio_converter" -> arrayOf("audio/*")
        "audio_trimmer" -> arrayOf("audio/*")
        "video_to_audio" -> arrayOf("video/*")
        "zip_create" -> arrayOf("*/*")
        "zip_extract" -> arrayOf("application/zip", "application/x-zip-compressed")
        "tar_create" -> arrayOf("*/*")
        "tar_extract" -> arrayOf("application/x-tar", "application/gzip", "application/x-gzip", "application/octet-stream")
        "sevenz_extract" -> arrayOf("application/x-7z-compressed", "application/octet-stream")
        else -> arrayOf("*/*")
    }

    val isImageConversion = when (state.conversionType?.id) {
        "images_to_pdf", "compress_images", "image_converter", "image_resize" -> true
        else -> false
    }

    var isAppendingFiles by rememberSaveable { mutableStateOf(false) }
    var activeCropItem by remember { mutableStateOf<WorkbenchImageItem?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.onFilesSelected(context, uris, append = isAppendingFiles)
        }
        isAppendingFiles = false
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.onFilesSelected(context, uris, append = isAppendingFiles)
        }
        isAppendingFiles = false
    }

    // The file picker only opens by itself for a quick conversion
    // (autoStart): "Open tool" and a plain tap on a Home card open the
    // config so the user can see the tool and its options first, and
    // the picker waits for a tap on the file area. Quick convert jumps
    // straight to picking a file, then auto-starts with the saved
    // preset (the effect below).
    LaunchedEffect(autoStart) {
        val hasIncomingUri = !initialUri.isNullOrBlank() || state.hasInitialUri
        if (autoStart && !hasAutoLaunchedPicker && !hasIncomingUri && state.selectedFileUris.isEmpty() && state.workbenchImageItems.isEmpty()) {
            hasAutoLaunchedPicker = true
            if (isImageConversion) {
                imagePicker.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } else {
                filePicker.launch(mimeFilter)
            }
        }
    }

    // Long-press quick conversion: once files are staged and the config is
    // valid, start processing immediately using the saved preset, skipping
    // manual configuration. Fires once, and only when a real preset exists;
    // otherwise the user lands on the normal config screen.
    var autoStartConsumed by rememberSaveable { mutableStateOf(false) }
    val hasPreset by viewModel.hasPreset.collectAsStateWithLifecycle()
    LaunchedEffect(
        autoStart,
        hasPreset,
        state.isConvertEnabled,
        state.conversionType?.id,
        state.isPdfLoading,
        state.workbenchPages.size
    ) {
        if (autoStart && !autoStartConsumed && hasPreset && state.isConvertEnabled) {
            val typeId = state.conversionType?.id
            val isPageBasedPdfType = typeId in listOf("merge_pdf", "merge_pdfs", "split_pdf", "organize_pdf")
            if (isPageBasedPdfType && (state.isPdfLoading || state.workbenchPages.isEmpty())) {
                return@LaunchedEffect
            }
            if (typeId != null && typeId != "metadata_editor") {
                autoStartConsumed = true
                val workId = viewModel.startConversion(context)
                if (workId != null) {
                    onNavigateToProcessing(typeId, workId.toString())
                }
            }
        }
    }

    ConversionConfigScreenContent(
        state = state,
        isFolderOutput = viewModel.isFolderOutput(state.conversionType),
        isImageConversion = isImageConversion,
        onNavigateBack = onNavigateBack,
        onPickFile = { append ->
            isAppendingFiles = append
            if (isImageConversion) {
                imagePicker.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } else {
                filePicker.launch(mimeFilter)
            }
        },
        onOutputFormatChanged = viewModel::onOutputFormatChanged,
        onQualityChanged = viewModel::onQualityChanged,
        onResizeOptionSelected = viewModel::onResizeOptionSelected,
        onStripMetadataChanged = viewModel::onStripMetadataChanged,
        onWorkbenchItemClick = { viewModel.onWorkbenchItemClicked(it) },
        onWorkbenchItemLongClick = { viewModel.onWorkbenchItemLongClicked(it) },
        onSelectAllWorkbenchImages = viewModel::onSelectAllWorkbenchImages,
        onDeselectAllWorkbenchImages = viewModel::onDeselectAllWorkbenchImages,
        onCropWorkbenchImage = { item -> activeCropItem = item },
        onRotateWorkbenchImage = { viewModel.onRotateWorkbenchImage(it) },
        onResetWorkbenchImage = { viewModel.onResetWorkbenchImage(context, it) },
        onApplyWorkbenchEdit = { viewModel.onApplyWorkbenchEdit(it) },
        onCancelWorkbenchEdit = { viewModel.onCancelWorkbenchEdit(context, it) },
        onPageRangeStartChanged = viewModel::onPageRangeStartChanged,
        onPageRangeEndChanged = viewModel::onPageRangeEndChanged,
        onOutputFileNameChanged = viewModel::onOutputFileNameChanged,
        onOutputNamePatternChanged = viewModel::onOutputNamePatternChanged,
        onTargetWidthChanged = viewModel::onTargetWidthChanged,
        onTargetHeightChanged = viewModel::onTargetHeightChanged,
        onPaddingColorChanged = viewModel::onPaddingColorChanged,
        onOcrScriptChanged = viewModel::onOcrScriptChanged,
        onTargetSizeKbChanged = viewModel::onTargetSizeKbChanged,
        onTrimStartChanged = viewModel::onTrimStartChanged,
        onTrimEndChanged = viewModel::onTrimEndChanged,
        onCompressionPresetSelected = viewModel::onCompressionPresetSelected,
        onPdfCompressionPresetSelected = viewModel::onPdfCompressionPresetSelected,
        onAspectRatioPresetSelected = viewModel::onAspectRatioPresetSelected,
        onPreviewUriChanged = viewModel::onPreviewUriChanged,
        onCropRectChanged = viewModel::onCropRectChanged,
        onShowCropDialog = viewModel::setShowCropDialog,
        onShowColorPickerDialog = viewModel::setShowColorPickerDialog,
        onShowOrganizerDialog = viewModel::setShowOrganizerDialog,
        onPdfPasswordChanged = viewModel::onPdfPasswordChanged,
        onAllowPrintingChanged = viewModel::onAllowPrintingChanged,
        onAllowCopyingChanged = viewModel::onAllowCopyingChanged,
        onAllowEditingChanged = viewModel::onAllowEditingChanged,
        onAuthorChange = viewModel::onEditAuthorChanged,
        onTitleChange = viewModel::onEditTitleChanged,
        onSubjectChange = viewModel::onEditSubjectChanged,
        onSoftwareChange = viewModel::onEditSoftwareChanged,
        onCopyrightChange = viewModel::onEditCopyrightChanged,
        onDateCreatedChange = viewModel::onEditDateCreatedChanged,
        onLatitudeChange = viewModel::onEditLatitudeChanged,
        onLongitudeChange = viewModel::onEditLongitudeChanged,
        onCameraMakeChange = viewModel::onEditCameraMakeChanged,
        onCameraModelChange = viewModel::onEditCameraModelChanged,
        onScrubClicked = {
            val workId = viewModel.startMetadataWorker(context, "scrub")
            if (workId != null) {
                onNavigateToProcessing("metadata_editor", workId.toString())
            }
        },
        onApplyEditsClicked = { params ->
            val workId = viewModel.startMetadataWorker(context, "edit", params)
            if (workId != null) {
                onNavigateToProcessing("metadata_editor", workId.toString())
            }
        },
        onConvert = {
            val workId = viewModel.startConversion(context)
            if (workId != null && state.conversionType != null) {
                onNavigateToProcessing(state.conversionType!!.id, workId.toString())
            }
        },
        onClearError = viewModel::clearError,
        onRemoveFiles = viewModel::removeSelectedFiles,
        onReloadMetadata = viewModel::loadMetadata,
        toolId = toolId,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )

    if (activeCropItem != null) {
        InteractiveCropDialog(
            imageUri = activeCropItem!!.workingUri,
            initialRotation = activeCropItem!!.rotationDegrees,
            onDismiss = { activeCropItem = null },
            onCropApplied = { left, top, right, bottom, rotation ->
                val targetId = activeCropItem!!.id
                val sourceUri = activeCropItem!!.workingUri
                coroutineScope.launch {
                    val croppedUri = cropAndSaveImageToCache(context, sourceUri, left, top, right, bottom, rotation)
                    if (croppedUri != null) {
                        viewModel.onImageCropped(targetId, croppedUri)
                    }
                }
                activeCropItem = null
            }
        )
    }

    if (state.showColorPickerDialog) {
        com.morphdrop.app.ui.components.ColorWheelDialog(
            initialColor = state.paddingColor,
            onDismiss = { viewModel.setShowColorPickerDialog(false) },
            onColorSelected = { color ->
                viewModel.onPaddingColorChanged(color)
                viewModel.setShowColorPickerDialog(false)
            }
        )
    }

    if (state.showOrganizerDialog && state.selectedFileUri != null) {
        PdfPageOrganizerDialog(
            pdfUri = state.selectedFileUri!!,
            workbenchPages = state.workbenchPages,
            selectedPageIds = state.selectedWorkbenchPages,
            pageRotations = state.pageRotations,
            toolId = state.conversionType?.id ?: "",
            splitMode = state.splitMode,
            splitEveryN = state.splitEveryN,
            isLoading = state.isPdfLoading,
            onDismiss = { viewModel.setShowOrganizerDialog(false) },
            onToggleSelection = viewModel::togglePageSelection,
            onRotatePage = viewModel::rotatePage,
            onMovePage = viewModel::movePage,
            onSplitModeChanged = viewModel::onSplitModeChanged,
            onSplitEveryNChanged = viewModel::onSplitEveryNChanged,
            onConfirm = { viewModel.setShowOrganizerDialog(false) }
        )
    }
}

private suspend fun cropAndSaveImageToCache(
    context: Context,
    sourceUri: Uri,
    left: Int,
    top: Int,
    right: Int,
    bottom: Int,
    rotation: Int
): Uri? = withContext(Dispatchers.IO) {
    try {
        var bitmap: android.graphics.Bitmap? = null
        FileHelper.readFileFromUri(context, sourceUri).use {
            bitmap = android.graphics.BitmapFactory.decodeStream(it)
        }
        if (bitmap == null) return@withContext null
        
        var current = bitmap!!
        if (rotation % 360 != 0) {
            val matrix = android.graphics.Matrix().apply { postRotate(rotation.toFloat()) }
            val rotated = android.graphics.Bitmap.createBitmap(current, 0, 0, current.width, current.height, matrix, true)
            if (rotated != current) {
                current.recycle()
                current = rotated
            }
        }
        
        val safeLeft = left.coerceIn(0, (current.width - 1).coerceAtLeast(0))
        val safeTop = top.coerceIn(0, (current.height - 1).coerceAtLeast(0))
        val safeRight = right.coerceIn(safeLeft + 1, current.width.coerceAtLeast(1))
        val safeBottom = bottom.coerceIn(safeTop + 1, current.height.coerceAtLeast(1))
        
        val cropped = android.graphics.Bitmap.createBitmap(current, safeLeft, safeTop, safeRight - safeLeft, safeBottom - safeTop)
        if (cropped != current) {
            current.recycle()
        }
        
        val destFile = File(context.cacheDir, "cropped_img_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg")
        destFile.outputStream().use { out ->
            cropped.compress(android.graphics.Bitmap.CompressFormat.JPEG, 95, out)
        }
        cropped.recycle()
        
        Uri.fromFile(destFile)
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversionConfigScreenContent(
    state: ConversionConfigState,
    isFolderOutput: Boolean,
    isImageConversion: Boolean,
    onNavigateBack: () -> Unit,
    onPickFile: (Boolean) -> Unit,
    onOutputFormatChanged: (String) -> Unit,
    onQualityChanged: (Int) -> Unit,
    onResizeOptionSelected: (String) -> Unit,
    onStripMetadataChanged: (Boolean) -> Unit,
    onWorkbenchItemClick: (WorkbenchImageItem) -> Unit,
    onWorkbenchItemLongClick: (WorkbenchImageItem) -> Unit,
    onSelectAllWorkbenchImages: () -> Unit,
    onDeselectAllWorkbenchImages: () -> Unit,
    onCropWorkbenchImage: (WorkbenchImageItem) -> Unit,
    onRotateWorkbenchImage: (WorkbenchImageItem) -> Unit,
    onResetWorkbenchImage: (WorkbenchImageItem) -> Unit,
    onApplyWorkbenchEdit: (WorkbenchImageItem) -> Unit,
    onCancelWorkbenchEdit: (WorkbenchImageItem) -> Unit,
    onPageRangeStartChanged: (String) -> Unit,
    onPageRangeEndChanged: (String) -> Unit,
    onOutputFileNameChanged: (String) -> Unit,
    onOutputNamePatternChanged: (String) -> Unit,
    onTargetWidthChanged: (String) -> Unit,
    onTargetHeightChanged: (String) -> Unit,
    onPaddingColorChanged: (Int) -> Unit,
    onOcrScriptChanged: (String) -> Unit = {},
    onTargetSizeKbChanged: (String) -> Unit,
    onCompressionPresetSelected: (String) -> Unit,
    onPdfCompressionPresetSelected: (String) -> Unit,
    onAspectRatioPresetSelected: (String) -> Unit,
    onPreviewUriChanged: (Uri) -> Unit,
    onCropRectChanged: (Int, Int, Int, Int) -> Unit,
    onShowCropDialog: (Boolean) -> Unit,
    onShowColorPickerDialog: (Boolean) -> Unit,
    onShowOrganizerDialog: (Boolean) -> Unit,
    onPdfPasswordChanged: (String) -> Unit,
    onAllowPrintingChanged: (Boolean) -> Unit,
    onAllowCopyingChanged: (Boolean) -> Unit,
    onAllowEditingChanged: (Boolean) -> Unit,
    onAuthorChange: (String) -> Unit = {},
    onTitleChange: (String) -> Unit = {},
    onSubjectChange: (String) -> Unit = {},
    onSoftwareChange: (String) -> Unit = {},
    onCopyrightChange: (String) -> Unit = {},
    onDateCreatedChange: (String) -> Unit = {},
    onLatitudeChange: (String) -> Unit = {},
    onLongitudeChange: (String) -> Unit = {},
    onCameraMakeChange: (String) -> Unit = {},
    onCameraModelChange: (String) -> Unit = {},
    onScrubClicked: () -> Unit = {},
    onApplyEditsClicked: (MetadataEditParams) -> Unit = {},
    onClearError: () -> Unit = {},
    onRemoveFiles: () -> Unit = {},
    onReloadMetadata: (Context, Uri) -> Unit = { _, _ -> },
    onTrimStartChanged: (String) -> Unit = {},
    onTrimEndChanged: (String) -> Unit = {},
    onConvert: () -> Unit,
    toolId: String = "",
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    var showAdvancedSettings by remember { mutableStateOf(false) }
    val metaContext = LocalContext.current
    // Shared-element target: the whole content area morphs in from the
    // Home card that was tapped (same "tool-<id>" key as the card).
    val sharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null && toolId.isNotBlank()) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                rememberSharedContentState(key = "tool-$toolId"),
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    } else Modifier

    MorphScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MorphDropTopAppBar(
                title = state.conversionType?.name ?: "Configure",
                scrollBehavior = scrollBehavior,
                showBackArrow = true,
                onBackClick = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .then(sharedModifier)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Inline error, dismissible — sits with the content it relates to.
                AnimatedVisibility(visible = state.errorMessage != null) {
                    ErrorBanner(
                        message = state.errorMessage ?: "",
                        onDismiss = onClearError
                    )
                }

            // Image Workbench Grid OR Document Preview Card
            if (isImageConversion && state.workbenchImageItems.isNotEmpty()) {
                ImageWorkbenchGrid(
                    items = state.workbenchImageItems,
                    expandedItemId = state.expandedImageId,
                    onItemClick = onWorkbenchItemClick,
                    onItemLongClick = onWorkbenchItemLongClick,
                    onSelectAll = onSelectAllWorkbenchImages,
                    onDeselectAll = onDeselectAllWorkbenchImages,
                    onCropClick = onCropWorkbenchImage,
                    onRotateClick = onRotateWorkbenchImage,
                    onResetClick = onResetWorkbenchImage,
                    onApplyEdit = onApplyWorkbenchEdit,
                    onCancelEdit = onCancelWorkbenchEdit
                )

                MorphButton(
                    text = "Add More Images",
                    onClick = { onPickFile(true) },
                    variant = MorphButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Default.Add
                )
            } else {
                FileDropZone(
                    state = state,
                    onPickFile = onPickFile,
                    onRemoveFiles = onRemoveFiles
                )
            }

            // Metadata Inspector & Editor View
            // Contextual media-location permission: asked ONLY here inside the
            // metadata tool (never at app launch). Android 10+ redacts GPS data
            // from photo/video EXIF unless ACCESS_MEDIA_LOCATION is granted.
            val isMetadataTool = state.conversionType?.id == "metadata_editor"
            var mediaLocationGranted by remember {
                mutableStateOf(hasMediaLocationPermission(metaContext))
            }
            val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
            androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
                val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                    if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                        mediaLocationGranted = hasMediaLocationPermission(metaContext)
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }
            var locationBannerDismissed by rememberSaveable { mutableStateOf(false) }
            val mediaLocationLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                mediaLocationGranted = granted
                if (granted) {
                    // Re-read metadata now that EXIF location is unredacted.
                    state.selectedFileUri?.let { onReloadMetadata(metaContext, it) }
                }
            }
            val showLocationBanner = isMetadataTool &&
                state.selectedFileUri != null &&
                !locationBannerDismissed &&
                !mediaLocationGranted &&
                android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q &&
                isPhotoOrVideoFile(state.selectedFileName)
            androidx.compose.animation.AnimatedVisibility(visible = showLocationBanner) {
                MediaLocationPermissionBanner(
                    onAllow = {
                        mediaLocationLauncher.launch(android.Manifest.permission.ACCESS_MEDIA_LOCATION)
                    },
                    onDismiss = { locationBannerDismissed = true }
                )
            }
            if (state.conversionType?.id in ConversionConfigViewModel.ARCHIVE_EXTRACT_TOOL_IDS && state.selectedFileUri != null) {
                ArchivePreviewView(
                    entries = state.archiveEntries,
                    isLoading = state.isArchivePreviewLoading,
                    error = state.archivePreviewError
                )
            }
            if (state.conversionType?.id == "metadata_editor" && state.selectedFileUri != null) {
                MetadataInspectorView(
                    metadata = state.fileMetadata,
                    isLoading = state.isMetadataLoading,
                    editAuthor = state.editAuthor,
                    editTitle = state.editTitle,
                    editSubject = state.editSubject,
                    editSoftware = state.editSoftware,
                    editCopyright = state.editCopyright,
                    editDateCreated = state.editDateCreated,
                    editLatitude = state.editLatitude,
                    editLongitude = state.editLongitude,
                    editCameraMake = state.editCameraMake,
                    editCameraModel = state.editCameraModel,
                    gpsError = state.gpsError,
                    onAuthorChange = onAuthorChange,
                    onTitleChange = onTitleChange,
                    onSubjectChange = onSubjectChange,
                    onSoftwareChange = onSoftwareChange,
                    onCopyrightChange = onCopyrightChange,
                    onDateCreatedChange = onDateCreatedChange,
                    onLatitudeChange = onLatitudeChange,
                    onLongitudeChange = onLongitudeChange,
                    onCameraMakeChange = onCameraMakeChange,
                    onCameraModelChange = onCameraModelChange,
                    onScrubClicked = onScrubClicked,
                    onApplyEditsClicked = onApplyEditsClicked
                )
            }

            // Options
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Output Format
                if (state.availableOutputFormats.size > 1) {
                    ConfigSection(title = "Output Format") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.availableOutputFormats.forEach { format ->
                                val isSelected = state.outputFormat == format
                                BrutalistFilterChip(
                                    selected = isSelected,
                                    onClick = { onOutputFormatChanged(format) },
                                    label = format.uppercase()
                                )
                            }
                        }
                    }
                }

                // Batch rename pattern (multi-file image conversions)
                if ((isImageConversion && state.conversionType?.id != "images_to_pdf") ||
                    state.conversionType?.id == "heic_to_image"
                ) {
                    ConfigSection(title = "Batch Rename (optional)") {
                        NamePatternField(
                            value = state.outputNamePattern,
                            onValueChange = onOutputNamePatternChanged
                        )
                    }
                }

                // OCR to Searchable PDF: recognition language.
                if (state.conversionType?.id == "ocr_searchable_pdf") {
                    ConfigSection(title = "Text Language") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BrutalistFilterChip(
                                selected = state.ocrScript == "LATIN",
                                onClick = { onOcrScriptChanged("LATIN") },
                                label = "Latin (English)"
                            )
                            BrutalistFilterChip(
                                selected = state.ocrScript == "DEVANAGARI",
                                onClick = { onOcrScriptChanged("DEVANAGARI") },
                                label = "Devanagari (Hindi)"
                            )
                        }
                        Text(
                            text = "Pick the script the scan is written in. The text layer " +
                                "uses a matching font when the device provides one.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Audio Converter: state its output limits up front, so a
                // user picking an MP3 is never surprised by the result.
                if (state.conversionType?.id == "audio_converter") {
                    ConfigSection(title = "About Audio Converter") {
                        Text(
                            text = "Converts MP3, M4A, WAV, OGG, Opus and FLAC audio to " +
                                "WAV or M4A, on-device. MP3 output is not available: " +
                                "Android has no MP3 encoder, so an MP3 converts to " +
                                "M4A or WAV instead.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Audio Trimmer: start/end in seconds, with the probed
                // duration shown so the user is not trimming blind.
                if (state.conversionType?.id == "audio_trimmer") {
                    ConfigSection(title = "Trim Range") {
                        if (state.audioDurationMs > 0) {
                            Text(
                                text = "Duration: " + AudioMatrix.formatDuration(state.audioDurationMs),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedTextField(
                            value = state.trimStartSeconds,
                            onValueChange = onTrimStartChanged,
                            label = { Text("Start (seconds)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            )
                        )
                        OutlinedTextField(
                            value = state.trimEndSeconds,
                            onValueChange = onTrimEndChanged,
                            label = { Text("End (seconds, empty = end of file)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            )
                        )
                        if (state.trimErrorMessage != null) {
                            Text(
                                text = state.trimErrorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Text(
                            text = "Cuts land on the nearest frame at or after the start " +
                                "time. Trimmed audio is saved as WAV or M4A — never MP3.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // The dedicated Resize tool leads with its resize controls
                // instead of hiding them under Advanced Settings.
                if (state.conversionType?.id == "image_resize") {
                    ConfigSection(title = "Resize Options") {
                        ResizeOptionsContent(
                            state = state,
                            onResizeOptionSelected = onResizeOptionSelected,
                            onTargetWidthChanged = onTargetWidthChanged,
                            onTargetHeightChanged = onTargetHeightChanged
                        )
                        Text(
                            text = "Exact size keeps the whole image and fills the rest " +
                                "with the padding colour; percentages scale proportionally.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // The Compress tool leads with quality and target size.
                if (state.conversionType?.id == "compress_images") {
                    ConfigSection(title = "Quick Size Presets") {
                        // Exam/application portals commonly cap uploads at
                        // these sizes; a preset fills the target size below.
                        val sizePresets = listOf(
                            "Exam 100KB" to "Exam · 100 KB",
                            "Exam 200KB" to "Exam · 200 KB",
                            "Under 500KB" to "Under 500 KB",
                            "Under 1MB" to "Under 1 MB"
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            sizePresets.chunked(2).forEach { rowPresets ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rowPresets.forEach { (id, label) ->
                                        BrutalistFilterChip(
                                            selected = state.compressionPreset == id,
                                            onClick = { onCompressionPresetSelected(id) },
                                            label = label
                                        )
                                    }
                                }
                            }
                        }
                    }
                    ConfigSection(title = "Compression Quality: ${state.quality}%") {
                        Slider(
                            value = state.quality.toFloat(),
                            onValueChange = { onQualityChanged(it.toInt()) },
                            valueRange = 0f..100f
                        )
                    }
                    Text(
                        text = "Output format: ${state.outputFormat.uppercase()}. " +
                            "Portals usually ask for JPG — the format can be changed " +
                            "in the Output Format section.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ConfigSection(title = "Target Size (optional)") {
                        OutlinedTextField(
                            value = state.targetSizeKb,
                            onValueChange = onTargetSizeKbChanged,
                            label = { Text("Max size (KB)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }
                }

                // Advanced Settings ExpandableCard for Image Tools
                if (isImageConversion) {
                    MorphButton(
                        text = if (showAdvancedSettings) "Hide Advanced Settings" else "Show Advanced Settings",
                        onClick = { showAdvancedSettings = !showAdvancedSettings },
                        variant = MorphButtonVariant.Secondary,
                        modifier = Modifier.fillMaxWidth()
                    )

                    AnimatedVisibility(visible = showAdvancedSettings) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            // Quality Slider (Compress shows it in the main config)
                            if (state.conversionType?.id != "compress_images") {
                                ConfigSection(title = "Compression Quality: ${state.quality}%") {
                                    Slider(
                                        value = state.quality.toFloat(),
                                        onValueChange = { onQualityChanged(it.toInt()) },
                                        valueRange = 0f..100f
                                    )
                                }
                            }

                            // Resize Options (the Resize tool shows them in the main config)
                            if (state.conversionType?.id != "image_resize") {
                                ConfigSection(title = "Resize Options") {
                                    ResizeOptionsContent(
                                        state = state,
                                        onResizeOptionSelected = onResizeOptionSelected,
                                        onTargetWidthChanged = onTargetWidthChanged,
                                        onTargetHeightChanged = onTargetHeightChanged
                                    )
                                }
                            }

                            // Strip Metadata Checkbox
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onStripMetadataChanged(!state.stripMetadata) }
                                    .padding(vertical = 4.dp)
                            ) {
                                Checkbox(
                                    checked = state.stripMetadata,
                                    onCheckedChange = { onStripMetadataChanged(it) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Strip Metadata",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Removes EXIF tags, location, and camera details from converted image.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Compress PDF Level
                if (state.conversionType?.id == "compress_pdf") {
                    ConfigSection(title = "Compression Level") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val pdfPresets = listOf(
                                    "Extreme" to "Extreme",
                                    "Recommended" to "Rec.",
                                    "Low" to "Low"
                                )
                                pdfPresets.forEach { (id, label) ->
                                    BrutalistFilterChip(
                                        selected = state.compressionPreset == id,
                                        onClick = { onPdfCompressionPresetSelected(id) },
                                        label = label,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Page Range — optional; blank means "all pages". Validated inline
                // against the loaded page count only when the user types.
                AnimatedVisibility(visible = state.showPageRange) {
                    val totalPages = state.pdfPageCount
                    val startError = pageFieldError(state.pageRangeStart, "Start page", totalPages)
                    val endError = pageFieldError(state.pageRangeEnd, "End page", totalPages)
                    val orderError = if (startError == null && endError == null &&
                        state.pageRangeStart.isNotBlank() && state.pageRangeEnd.isNotBlank()
                    ) {
                        val s = state.pageRangeStart.toInt()
                        val e = state.pageRangeEnd.toInt()
                        if (s > e) "Start page must not be after end page" else null
                    } else null

                    ConfigSection(title = "Page Range (Optional)") {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = state.pageRangeStart,
                                onValueChange = onPageRangeStartChanged,
                                label = { Text("From Page") },
                                placeholder = { Text("1") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                isError = startError != null || orderError != null,
                                supportingText = {
                                    (startError ?: orderError)?.let {
                                        Text(it, color = MaterialTheme.colorScheme.error)
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            OutlinedTextField(
                                value = state.pageRangeEnd,
                                onValueChange = onPageRangeEndChanged,
                                label = { Text("To Page") },
                                placeholder = { Text("All") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                isError = endError != null || orderError != null,
                                supportingText = {
                                    (endError ?: orderError)?.let {
                                        Text(it, color = MaterialTheme.colorScheme.error)
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                        Text(
                            text = if (totalPages > 0) {
                                "This document has $totalPages pages. Leave empty to convert all pages."
                            } else {
                                "Leave empty to convert all pages."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Security Cockpit
                if (state.conversionType?.id == "protect_pdf") {
                    SecurityCockpit(
                        password = state.pdfPassword,
                        onPasswordChange = onPdfPasswordChanged,
                        allowPrinting = state.allowPrinting,
                        onAllowPrintingChange = onAllowPrintingChanged,
                        allowCopying = state.allowCopying,
                        onAllowCopyingChange = onAllowCopyingChanged,
                        allowEditing = state.allowEditing,
                        onAllowEditingChange = onAllowEditingChanged
                    )
                } else if (state.conversionType?.id == "unlock_pdf") {
                    UnlockCockpit(
                        password = state.pdfPassword,
                        onPasswordChange = onPdfPasswordChanged
                    )
                }

                // Dynamic Output Label: "Output Folder Name" if folder output, "Output File Name" if single file
                val nameLabel = if (isFolderOutput) "Output Folder Name" else "Output File Name"
                ConfigSection(title = nameLabel) {
                    OutlinedTextField(
                        value = state.outputFileName,
                        onValueChange = onOutputFileNameChanged,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Sticky bottom Convert CTA — always reachable, no scroll needed.
        if (state.conversionType?.id != "metadata_editor") {
            val brutalist = isNeoBrutalist
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = if (brutalist) 0.dp else 3.dp
            ) {
                Column {
                    // Hard ink rule under the content, Neo-Brutalist only —
                    // the same divider the top app bar carries.
                    if (brutalist) {
                        HorizontalDivider(
                            thickness = 2.dp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    // The visible label names the format that will actually be
                    // produced when the tool offers a choice (e.g. "Convert to
                    // WEBP"); single-format tools keep the plain label, and the
                    // accessibility description always names the target.
                    // Archive tools don't convert anything, so they name the
                    // action instead: "Extract", "Create ZIP", "Create TAR.GZ".
                    val toolId = state.conversionType?.id
                    val archiveLabel = when (toolId) {
                        in ConversionConfigViewModel.ARCHIVE_EXTRACT_TOOL_IDS -> "Extract"
                        "zip_create" -> "Create ZIP"
                        "tar_create" -> "Create TAR.GZ"
                        else -> null
                    }
                    val convertTarget = state.conversionType?.let {
                        if (state.availableOutputFormats.size > 1) {
                            state.outputFormat.uppercase()
                        } else {
                            it.outputType.displayName
                        }
                    }
                    MorphButton(
                        text = archiveLabel
                            ?: if (state.availableOutputFormats.size > 1 && convertTarget != null) {
                                "Convert to $convertTarget"
                            } else {
                                "Convert"
                            },
                        onClick = onConvert,
                        enabled = state.isConvertEnabled,
                        variant = MorphButtonVariant.Primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentDescription = archiveLabel
                            ?: convertTarget?.let { "Convert to $it" }
                    )
                }
            }
        }
    }
}
}

/** Returns a validation message for a page-range field, or null when valid. */
private fun pageFieldError(value: String, label: String, totalPages: Int): String? {
    // The page range is optional: blank means "all pages", so never an error.
    if (value.isBlank()) return null
    val n = value.toIntOrNull() ?: return "Enter a page number"
    if (n < 1) return "Must be at least 1"
    if (totalPages > 0 && n > totalPages) return "Document has $totalPages pages"
    return null
}

/**
 * Dashed drop-zone input card with two states:
 * - empty: tappable dashed area prompting file selection
 * - filled: preview (image / themed Excel / generic icon), file name + size,
 *   format chip, and Change / Add-more / Remove actions.
 */
@Composable
private fun FileDropZone(
    state: ConversionConfigState,
    onPickFile: (Boolean) -> Unit,
    onRemoveFiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val hasFile = state.selectedFileUris.isNotEmpty()
    val ext = state.selectedFileName.substringAfterLast('.', "").lowercase()
    val isExcel = state.conversionType?.id == "excel_to_pdf" || ext in listOf("xlsx", "xls", "csv")
    val brutalist = isNeoBrutalist
    val cardShape = RoundedCornerShape(if (brutalist) 12.dp else 24.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (brutalist) Modifier.hardShadow(cardShape, color = MaterialTheme.brutalistShadowColor)
                else Modifier
            ),
        shape = cardShape,
        color = if (brutalist) scheme.surface else scheme.surfaceContainerLow,
        border = if (brutalist) BorderStroke(3.dp, scheme.outline) else null
    ) {
        Column {
            // Preview area — or the empty drop-zone prompt.
            if (!hasFile) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(16.dp)
                        .dashedBorder(2.dp, if (brutalist) scheme.outline else scheme.primary.copy(alpha = 0.6f), 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button, onClick = { onPickFile(false) }),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (brutalist) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = scheme.surface,
                                border = BorderStroke(2.dp, scheme.outline),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.UploadFile,
                                        contentDescription = null,
                                        modifier = Modifier.size(28.dp),
                                        tint = scheme.primary
                                    )
                                }
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.UploadFile,
                                contentDescription = null,
                                modifier = Modifier.size(44.dp),
                                tint = scheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isExcel) "Select Excel Spreadsheet (.xlsx, .xls, .csv)"
                            else if (state.conversionType?.isMultiFileAllowed == true) "Tap to choose files"
                            else "Tap to choose a file",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.conversionType?.let {
                                "Accepted: ${it.inputType.displayName}"
                            } ?: "Your file never leaves this device",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(
                            RoundedCornerShape(
                                topStart = if (brutalist) 12.dp else 24.dp,
                                topEnd = if (brutalist) 12.dp else 24.dp
                            )
                        )
                ) {
                    if (isExcel) {
                        ExcelPreviewCard(
                            fileName = state.selectedFileName,
                            isExcelToPdf = state.conversionType?.id == "excel_to_pdf"
                        )
                    } else if (state.selectedPreviewUri != null) {
                        AsyncImage(
                            model = state.selectedPreviewUri,
                            contentDescription = "Selected file preview",
                            modifier = Modifier
                                .fillMaxSize()
                                .background(if (brutalist) scheme.surface else scheme.surfaceContainerHigh),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(if (brutalist) scheme.surface else scheme.surfaceContainerHigh),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // Several files staged (e.g. Create ZIP): the
                            // name field reads "N files selected", which
                            // is not a filename — don't run it through
                            // the per-file icon/label helpers.
                            val fileCount = state.selectedFileUris.size
                            Icon(
                                imageVector = if (fileCount > 1) Icons.AutoMirrored.Filled.InsertDriveFile
                                else getContentIconForFileName(state.selectedFileName),
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = scheme.primary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (fileCount > 1) "$fileCount files"
                                else getContentLabelForFileName(state.selectedFileName),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.selectedFileName.ifBlank { "No File Selected" },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hasFile) {
                            Text(
                                text = FileHelper.formatFileSize(state.selectedFileSize),
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                    if (state.conversionType?.id == "metadata_editor" && state.fileMetadata != null) {
                        if (state.fileMetadata.fileType != null) {
                            FormatChip(fileType = state.fileMetadata.fileType)
                        } else {
                            FormatChip(
                                format = state.fileMetadata.fileExtension,
                                containerColor = scheme.primaryContainer,
                                contentColor = scheme.onPrimaryContainer
                            )
                        }
                    } else if (state.conversionType != null) {
                        // Real formats, not the tool definition: the
                        // definition says MP3 -> WAV for every audio job,
                        // even when the file is M4A and the user picked M4A.
                        // Compound extensions included: "packed.tar.gz"
                        // is TAR.GZ, not GZ. The filename is the
                        // authority here — the metadata extension is a
                        // plain substringAfterLast('.'), so it says "gz".
                        val realInput = FileHelper.displayFormatOfFileName(state.selectedFileName)
                            .takeIf { it.isNotBlank() }
                            ?: state.fileMetadata?.fileExtension?.takeIf { it.isNotBlank() }
                            ?: state.conversionType!!.inputType.displayName
                        val realOutput = state.outputFormat
                            .takeIf { it.isNotBlank() }
                            ?: state.conversionType!!.outputType.displayName
                        // Archive tools don't convert one format into
                        // another, so "ZIP -> ZIP" is a lie the picker
                        // fix never reached: show what the tool does.
                        when (state.conversionType!!.id) {
                            in ConversionConfigViewModel.ARCHIVE_EXTRACT_TOOL_IDS -> FormatChip(
                                format = "$realInput → FOLDER"
                            )
                            in ConversionConfigViewModel.ARCHIVE_CREATE_TOOL_IDS -> FormatChip(
                                format = "ALL → $realOutput"
                            )
                            else -> TransformIndicator(
                                inputFormat = realInput,
                                outputFormat = realOutput,
                                compact = true
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // "Change" used to squeeze to "Cha": the row is
                    // Change + Add More + Remove, and each button carried
                    // a 20dp icon + 24dp side padding. Dropping the icons
                    // and tightening the side padding to 12dp on this row
                    // only lets all three size to their content. The
                    // "Select File" state (one button, full width) keeps
                    // its icon and roomy padding.
                    MorphButton(
                        text = if (hasFile) "Change" else "Select File",
                        onClick = { onPickFile(false) },
                        variant = MorphButtonVariant.Secondary,
                        modifier = Modifier.weight(1f),
                        leadingIcon = if (hasFile) null else Icons.Default.UploadFile,
                        contentPadding = if (hasFile) {
                            PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                        } else {
                            PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                        }
                    )
                    // Add More is for every multi-file tool, not just
                    // Merge PDF: without it, Create ZIP / Create TAR.GZ
                    // (and Batch OCR, Compress Images) could only ever
                    // hold the one file the picker returned, even though
                    // the ViewModel and the worker both handle a list.
                    // The picker itself may return one file on some
                    // devices, so accumulating one tap at a time is the
                    // path that works everywhere.
                    if (state.conversionType?.isMultiFileAllowed == true && hasFile) {
                        MorphButton(
                            text = "Add More",
                            onClick = { onPickFile(true) },
                            variant = MorphButtonVariant.Secondary,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                    if (hasFile) {
                        MorphButton(
                            text = "Remove",
                            onClick = onRemoveFiles,
                            variant = MorphButtonVariant.Ghost,
                            contentDescription = "Remove selected file"
                        )
                    }
                }

                // Staged files, so the user can see what will actually
                // go into the archive (including same-name collisions).
                if (state.selectedFileUris.size > 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        state.selectedFileNames.take(5).forEach { name ->
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (state.selectedFileNames.size > 5) {
                            Text(
                                text = "and ${state.selectedFileNames.size - 5} more",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResizeOptionsContent(
    state: ConversionConfigState,
    onResizeOptionSelected: (String) -> Unit,
    onTargetWidthChanged: (String) -> Unit,
    onTargetHeightChanged: (String) -> Unit
) {
    val resizeOptions = listOf("Original", "50%", "25%", "Custom")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        resizeOptions.forEach { option ->
            BrutalistFilterChip(
                selected = state.resizeOption == option,
                onClick = { onResizeOptionSelected(option) },
                label = option
            )
        }
    }

    if (state.resizeOption == "Custom") {
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = state.targetWidth,
                onValueChange = onTargetWidthChanged,
                label = { Text("Width (px)") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            OutlinedTextField(
                value = state.targetHeight,
                onValueChange = onTargetHeightChanged,
                label = { Text("Height (px)") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
        }
    }
}

@Composable
private fun NamePatternField(value: String, onValueChange: (String) -> Unit) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("Name pattern") },
            placeholder = { Text("e.g. Holiday_{n}") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Used when converting several files at once. " +
                "{name} = original name, {n} = number, {date} = date.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * One option group. Neo-Brutalist only: the group becomes a paper card
 * (ink border, hard shadow) — the options inside sit on its surface.
 * Under the System style this is the original bare title + content, so
 * the inner cards of ArchivePreview / Security / Unlock keep their own
 * shells there (they go transparent here, see those composables).
 */
@Composable
private fun ConfigSection(title: String, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    if (isNeoBrutalist) {
        val shape = RoundedCornerShape(12.dp)
        Surface(
            shape = shape,
            color = scheme.surface,
            border = BorderStroke(2.5.dp, scheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .hardShadow(shape, color = MaterialTheme.brutalistShadowColor)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                content()
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

/**
 * Archive contents, listed before extracting: entry names and sizes,
 * the first 10 with a "+ N more" line. Folders show as a trailing "/"
 * and no size. A corrupt or unsupported archive shows its plain
 * message here instead of a list.
 */
@Composable
private fun ArchivePreviewView(
    entries: List<com.morphdrop.app.data.archive.ArchiveEntryInfo>?,
    isLoading: Boolean,
    error: String?
) {
    ConfigSection(title = "Contents") {
        // The section card is the shell under Neo-Brutalist: this inner
        // card goes transparent (and unpadded) there so the border and
        // shadow appear exactly once. Under System it is the original card.
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isNeoBrutalist) Color.Transparent
                else MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(
                modifier = Modifier.padding(if (isNeoBrutalist) 0.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when {
                    isLoading -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp))
                            Text(
                                text = "Reading archive…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    error != null -> {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    entries != null -> {
                        val shown = entries.take(10)
                        shown.forEach { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (entry.isDirectory) "${entry.name.trimEnd('/')}/" else entry.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!entry.isDirectory) {
                                    Text(
                                        text = com.morphdrop.app.util.FileHelper.formatFileSize(entry.sizeBytes),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                        if (entries.size > shown.size) {
                            Text(
                                text = "and ${entries.size - shown.size} more",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${entries.size} ${if (entries.size == 1) "entry" else "entries"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SecurityCockpit(
    password: String,
    onPasswordChange: (String) -> Unit,
    allowPrinting: Boolean,
    onAllowPrintingChange: (Boolean) -> Unit,
    allowCopying: Boolean,
    onAllowCopyingChange: (Boolean) -> Unit,
    allowEditing: Boolean,
    onAllowEditingChange: (Boolean) -> Unit
) {
    ConfigSection(title = "Security Cockpit") {
        // Transparent inner card under Neo-Brutalist — the section card
        // is the shell (see ArchivePreviewView).
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isNeoBrutalist) Color.Transparent
                else MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(
                modifier = Modifier.padding(if (isNeoBrutalist) 0.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                var passwordVisible by remember { mutableStateOf(false) }
                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = { Text("PDF Password") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = null)
                        }
                    }
                )

                val strength = calculatePasswordStrength(password)
                val strengthColor = when {
                    strength <= 0f -> MaterialTheme.colorScheme.outline
                    strength <= 0.3f -> MaterialTheme.colorScheme.error
                    strength <= 0.7f -> MaterialTheme.morphColors.warning
                    else -> MaterialTheme.morphColors.success
                }
                val strengthLabel = when {
                    strength <= 0f -> "No Password"
                    strength <= 0.3f -> "Weak"
                    strength <= 0.7f -> "Medium"
                    else -> "Strong"
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Password Strength", style = MaterialTheme.typography.labelMedium)
                        Text(strengthLabel, style = MaterialTheme.typography.labelMedium, color = strengthColor, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { strength },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = strengthColor,
                        trackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                }

                Text("Permissions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                
                PermissionToggle(
                    label = "Allow Printing",
                    icon = Icons.Default.Print,
                    checked = allowPrinting,
                    onCheckedChange = onAllowPrintingChange
                )
                PermissionToggle(
                    label = "Allow Copying",
                    icon = Icons.Default.ContentCopy,
                    checked = allowCopying,
                    onCheckedChange = onAllowCopyingChange
                )
                PermissionToggle(
                    label = "Allow Editing",
                    icon = Icons.Default.Edit,
                    checked = allowEditing,
                    onCheckedChange = onAllowEditingChange
                )
            }
        }
    }
}

@Composable
private fun UnlockCockpit(
    password: String,
    onPasswordChange: (String) -> Unit
) {
    ConfigSection(title = "Unlock Settings") {
        // Transparent inner card under Neo-Brutalist — the section card
        // is the shell (see ArchivePreviewView).
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isNeoBrutalist) Color.Transparent
                else MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            Column(
                modifier = Modifier.padding(if (isNeoBrutalist) 0.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                var passwordVisible by remember { mutableStateOf(false) }
                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = { Text("PDF Password") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = null)
                        }
                    }
                )
                Text(
                    text = "Please provide the current password to permanently unlock this PDF.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PermissionToggle(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun isPreviewableImage(fileName: String): Boolean {
    val ext = fileName.substringAfterLast('.', "").lowercase()
    return ext in listOf("jpg", "jpeg", "png", "webp", "bmp", "heic", "gif")
}

@Composable
private fun ExcelPreviewCard(
    fileName: String,
    isExcelToPdf: Boolean = true,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val ext = fileName.substringAfterLast('.', "").uppercase().ifBlank { "XLSX" }
    val isCsv = ext == "CSV"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        // Subtle spreadsheet grid in theme outline tones — no gradients.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 28.dp.toPx()
            val gridColor = scheme.outlineVariant
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f,
                    alpha = 0.6f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f,
                    alpha = 0.6f
                )
                y += step
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = scheme.secondaryContainer,
                contentColor = scheme.onSecondaryContainer,
                border = if (isNeoBrutalist) BorderStroke(2.dp, scheme.outline) else null,
                modifier = Modifier
                    .size(72.dp)
                    .then(
                        if (isNeoBrutalist) {
                            Modifier.hardShadow(
                                RoundedCornerShape(18.dp),
                                color = MaterialTheme.brutalistShadowColor
                            )
                        } else Modifier
                    )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.TableChart,
                        contentDescription = "Spreadsheet",
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isCsv) "Delimited Data Table" else "Microsoft Excel Spreadsheet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer,
                border = if (isNeoBrutalist) BorderStroke(1.5.dp, scheme.outline) else null
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = ext,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isExcelToPdf) "• Ready for PDF conversion" else "• Spreadsheet selected",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

private fun getContentIconForFileName(fileName: String): androidx.compose.ui.graphics.vector.ImageVector {
    val ext = FileHelper.displayFormatOfFileName(fileName).lowercase()
    return when (ext) {
        "pdf" -> Icons.Outlined.PictureAsPdf
        "mp4", "mkv", "avi", "mov", "3gp", "webm", "m4v" -> Icons.Outlined.Movie
        "mp3", "flac", "wav", "aac", "ogg", "m4a", "opus", "oga" -> Icons.Outlined.AudioFile
        "xlsx", "xls", "csv" -> Icons.Outlined.TableChart
        "txt", "md", "markdown" -> Icons.AutoMirrored.Outlined.Article
        "zip", "tar.gz", "7z" -> Icons.Outlined.Archive
        else -> Icons.AutoMirrored.Filled.InsertDriveFile
    }
}

private fun getContentLabelForFileName(fileName: String): String {
    val ext = FileHelper.displayFormatOfFileName(fileName).lowercase()
    return when (ext) {
        "pdf" -> "PDF Document"
        "mp4", "mkv", "avi", "mov", "3gp", "webm", "m4v" -> "Video File"
        "mp3", "flac", "wav", "aac", "ogg", "m4a", "opus", "oga" -> "Audio File"
        "xlsx", "xls", "csv" -> "Spreadsheet"
        "txt", "md", "markdown" -> "Text Document"
        "zip" -> "ZIP Archive"
        "tar.gz" -> "TAR.GZ Archive"
        "7z" -> "7z Archive"
        "" -> "File"
        else -> "${ext.uppercase()} File"
    }
}

private fun calculatePasswordStrength(password: String): Float {
    if (password.isEmpty()) return 0f
    var score = 0f
    if (password.length >= 8) score += 0.25f
    if (password.any { it.isDigit() }) score += 0.25f
    if (password.any { it.isUpperCase() }) score += 0.25f
    if (password.any { !it.isLetterOrDigit() }) score += 0.25f
    return score
}

@Preview(name = "Light Mode - Image Conversion", showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun ConversionConfigScreenLightPreview() {
    MorphDropTheme(darkTheme = false) {
        ConversionConfigScreenContent(
            state = ConversionConfigState(
                conversionType = ConversionType.defaultList.first(),
                selectedFileUris = listOf(Uri.parse("content://mock")),
                selectedFileNames = listOf("Sample_Image.jpg"),
                selectedFileSize = 1024L * 1024L * 2,
                availableOutputFormats = listOf("png", "jpg", "webp"),
                outputFormat = "png",
                showQualitySlider = true,
                quality = 85,
                showPageRange = false,
                outputFileName = "Sample_Image_Converted",
                isConvertEnabled = true,
                selectedPreviewUri = Uri.parse("content://mock")
            ),
            isFolderOutput = false,
            isImageConversion = true,
            onNavigateBack = {},
            onPickFile = {},
            onOutputFormatChanged = {},
            onQualityChanged = {},
            onResizeOptionSelected = {},
            onStripMetadataChanged = {},
            onWorkbenchItemClick = {},
            onWorkbenchItemLongClick = {},
            onSelectAllWorkbenchImages = {},
            onDeselectAllWorkbenchImages = {},
            onCropWorkbenchImage = {},
            onRotateWorkbenchImage = {},
            onResetWorkbenchImage = {},
            onApplyWorkbenchEdit = {},
            onCancelWorkbenchEdit = {},
            onPageRangeStartChanged = {},
            onPageRangeEndChanged = {},
            onOutputFileNameChanged = {},
            onOutputNamePatternChanged = {},
            onTargetWidthChanged = {},
            onTargetHeightChanged = {},
            onPaddingColorChanged = {},
            onTargetSizeKbChanged = {},
            onCompressionPresetSelected = {},
            onPdfCompressionPresetSelected = {},
            onAspectRatioPresetSelected = {},
            onPreviewUriChanged = {},
            onCropRectChanged = { _, _, _, _ -> },
            onShowCropDialog = {},
            onShowColorPickerDialog = {},
            onShowOrganizerDialog = {},
            onPdfPasswordChanged = {},
            onAllowPrintingChanged = {},
            onAllowCopyingChanged = {},
            onAllowEditingChanged = {},
            onConvert = {}
        )
    }
}

@Preview(name = "Dark Mode - Image Conversion", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun ConversionConfigScreenDarkPreview() {
    MorphDropTheme(darkTheme = true) {
        ConversionConfigScreenContent(
            state = ConversionConfigState(
                conversionType = ConversionType.defaultList.first(),
                selectedFileUris = listOf(Uri.parse("content://mock")),
                selectedFileNames = listOf("Sample_Image.jpg"),
                selectedFileSize = 1024L * 1024L * 2,
                availableOutputFormats = listOf("png", "jpg", "webp"),
                outputFormat = "png",
                showQualitySlider = true,
                quality = 85,
                showPageRange = false,
                outputFileName = "Sample_Image_Converted",
                isConvertEnabled = true,
                selectedPreviewUri = Uri.parse("content://mock")
            ),
            isFolderOutput = false,
            isImageConversion = true,
            onNavigateBack = {},
            onPickFile = {},
            onOutputFormatChanged = {},
            onQualityChanged = {},
            onResizeOptionSelected = {},
            onStripMetadataChanged = {},
            onWorkbenchItemClick = {},
            onWorkbenchItemLongClick = {},
            onSelectAllWorkbenchImages = {},
            onDeselectAllWorkbenchImages = {},
            onCropWorkbenchImage = {},
            onRotateWorkbenchImage = {},
            onResetWorkbenchImage = {},
            onApplyWorkbenchEdit = {},
            onCancelWorkbenchEdit = {},
            onPageRangeStartChanged = {},
            onPageRangeEndChanged = {},
            onOutputFileNameChanged = {},
            onOutputNamePatternChanged = {},
            onTargetWidthChanged = {},
            onTargetHeightChanged = {},
            onPaddingColorChanged = {},
            onTargetSizeKbChanged = {},
            onCompressionPresetSelected = {},
            onPdfCompressionPresetSelected = {},
            onAspectRatioPresetSelected = {},
            onPreviewUriChanged = {},
            onCropRectChanged = { _, _, _, _ -> },
            onShowCropDialog = {},
            onShowColorPickerDialog = {},
            onShowOrganizerDialog = {},
            onPdfPasswordChanged = {},
            onAllowPrintingChanged = {},
            onAllowCopyingChanged = {},
            onAllowEditingChanged = {},
            onConvert = {}
        )
    }
}

@Preview(name = "Light Mode - Metadata Editor", showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun ConversionConfigScreen_MetadataEditor_LightPreview() {
    val metaType = ConversionType.defaultList.firstOrNull { it.id == "metadata_editor" } ?: ConversionType.defaultList.first()
    MorphDropTheme(darkTheme = false) {
        ConversionConfigScreenContent(
            state = ConversionConfigState(
                conversionType = metaType,
                selectedFileUris = listOf(Uri.parse("content://mock")),
                selectedFileNames = listOf("IMG_20240512_143000.jpg"),
                selectedFileSize = 3450000L,
                fileMetadata = FileMetadata(
                    fileName = "IMG_20240512_143000.jpg",
                    fileSize = 3450000L,
                    fileSizeFormatted = "3.4 MB",
                    mimeType = "image/jpeg",
                    fileExtension = "jpg",
                    fileType = FileType.JPG,
                    cameraMake = "Google",
                    cameraModel = "Pixel 7 Pro",
                    author = "MorphDrop User",
                    title = "Golden Gate Bridge",
                    hasMetadata = true,
                    isScrubbable = true,
                    isEditable = true
                ),
                editAuthor = "MorphDrop User",
                editTitle = "Golden Gate Bridge",
                outputFileName = "IMG_20240512_143000_edited",
                isConvertEnabled = true
            ),
            isFolderOutput = false,
            isImageConversion = false,
            onNavigateBack = {},
            onPickFile = {},
            onOutputFormatChanged = {},
            onQualityChanged = {},
            onResizeOptionSelected = {},
            onStripMetadataChanged = {},
            onWorkbenchItemClick = {},
            onWorkbenchItemLongClick = {},
            onSelectAllWorkbenchImages = {},
            onDeselectAllWorkbenchImages = {},
            onCropWorkbenchImage = {},
            onRotateWorkbenchImage = {},
            onResetWorkbenchImage = {},
            onApplyWorkbenchEdit = {},
            onCancelWorkbenchEdit = {},
            onPageRangeStartChanged = {},
            onPageRangeEndChanged = {},
            onOutputFileNameChanged = {},
            onOutputNamePatternChanged = {},
            onTargetWidthChanged = {},
            onTargetHeightChanged = {},
            onPaddingColorChanged = {},
            onTargetSizeKbChanged = {},
            onCompressionPresetSelected = {},
            onPdfCompressionPresetSelected = {},
            onAspectRatioPresetSelected = {},
            onPreviewUriChanged = {},
            onCropRectChanged = { _, _, _, _ -> },
            onShowCropDialog = {},
            onShowColorPickerDialog = {},
            onShowOrganizerDialog = {},
            onPdfPasswordChanged = {},
            onAllowPrintingChanged = {},
            onAllowCopyingChanged = {},
            onAllowEditingChanged = {},
            onConvert = {}
        )
    }
}

@Preview(name = "Dark Mode - Metadata Editor", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun ConversionConfigScreen_MetadataEditor_DarkPreview() {
    val metaType = ConversionType.defaultList.firstOrNull { it.id == "metadata_editor" } ?: ConversionType.defaultList.first()
    MorphDropTheme(darkTheme = true) {
        ConversionConfigScreenContent(
            state = ConversionConfigState(
                conversionType = metaType,
                selectedFileUris = listOf(Uri.parse("content://mock")),
                selectedFileNames = listOf("IMG_20240512_143000.jpg"),
                selectedFileSize = 3450000L,
                fileMetadata = FileMetadata(
                    fileName = "IMG_20240512_143000.jpg",
                    fileSize = 3450000L,
                    fileSizeFormatted = "3.4 MB",
                    mimeType = "image/jpeg",
                    fileExtension = "jpg",
                    fileType = FileType.JPG,
                    cameraMake = "Google",
                    cameraModel = "Pixel 7 Pro",
                    author = "MorphDrop User",
                    title = "Golden Gate Bridge",
                    hasMetadata = true,
                    isScrubbable = true,
                    isEditable = true
                ),
                editAuthor = "MorphDrop User",
                editTitle = "Golden Gate Bridge",
                outputFileName = "IMG_20240512_143000_edited",
                isConvertEnabled = true
            ),
            isFolderOutput = false,
            isImageConversion = false,
            onNavigateBack = {},
            onPickFile = {},
            onOutputFormatChanged = {},
            onQualityChanged = {},
            onResizeOptionSelected = {},
            onStripMetadataChanged = {},
            onWorkbenchItemClick = {},
            onWorkbenchItemLongClick = {},
            onSelectAllWorkbenchImages = {},
            onDeselectAllWorkbenchImages = {},
            onCropWorkbenchImage = {},
            onRotateWorkbenchImage = {},
            onResetWorkbenchImage = {},
            onApplyWorkbenchEdit = {},
            onCancelWorkbenchEdit = {},
            onPageRangeStartChanged = {},
            onPageRangeEndChanged = {},
            onOutputFileNameChanged = {},
            onOutputNamePatternChanged = {},
            onTargetWidthChanged = {},
            onTargetHeightChanged = {},
            onPaddingColorChanged = {},
            onTargetSizeKbChanged = {},
            onCompressionPresetSelected = {},
            onPdfCompressionPresetSelected = {},
            onAspectRatioPresetSelected = {},
            onPreviewUriChanged = {},
            onCropRectChanged = { _, _, _, _ -> },
            onShowCropDialog = {},
            onShowColorPickerDialog = {},
            onShowOrganizerDialog = {},
            onPdfPasswordChanged = {},
            onAllowPrintingChanged = {},
            onAllowCopyingChanged = {},
            onAllowEditingChanged = {},
            onConvert = {}
        )
    }
}
/** True when the app may read unredacted EXIF GPS on this device (no runtime ask below Android 10). */
private fun hasMediaLocationPermission(context: Context): Boolean {
    if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) return true
    return androidx.core.content.ContextCompat.checkSelfPermission(
        context,
        android.Manifest.permission.ACCESS_MEDIA_LOCATION
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
}

private fun isPhotoOrVideoFile(fileName: String): Boolean {
    val ext = fileName.substringAfterLast('.', "").lowercase()
    return ext in setOf(
        "jpg", "jpeg", "png", "heic", "heif", "webp", "bmp", "gif",
        "tiff", "tif", "dng", "arw", "cr2", "nef", "rw2",
        "mp4", "mkv", "mov", "avi", "3gp", "webm", "m4v"
    )
}

/**
 * Inline, dismissible rationale shown ONLY inside the metadata tool — never at
 * app launch. Explains why media-location access is useful (GPS from photo EXIF)
 * and lets the user skip it without losing anything else.
 */
@Composable
private fun MediaLocationPermissionBanner(
    onAllow: () -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val brutalist = isNeoBrutalist
    val shape = RoundedCornerShape(16.dp)
    Card(
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (brutalist) scheme.surface else scheme.secondaryContainer.copy(alpha = 0.55f)
        ),
        border = if (brutalist) BorderStroke(2.5.dp, scheme.outline) else null,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (brutalist) Modifier.hardShadow(shape, color = MaterialTheme.brutalistShadowColor)
                else Modifier
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (brutalist) scheme.surface else scheme.secondary.copy(alpha = 0.16f),
                border = if (brutalist) BorderStroke(2.dp, scheme.outline) else null,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = scheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "See photo location",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Allow access to media location so GPS data saved inside your photos and videos can be shown here. Optional — everything else works without it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MorphButton(
                        text = "Allow",
                        onClick = onAllow,
                        variant = MorphButtonVariant.Primary,
                        modifier = Modifier.height(40.dp)
                    )
                    MorphButton(
                        text = "Not now",
                        onClick = onDismiss,
                        variant = MorphButtonVariant.Secondary,
                        modifier = Modifier.height(40.dp)
                    )
                }
            }
        }
    }
}
