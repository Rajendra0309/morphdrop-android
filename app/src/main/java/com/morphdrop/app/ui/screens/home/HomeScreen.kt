package com.morphdrop.app.ui.screens.home

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import com.morphdrop.app.ui.components.BrutalistFilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.morphdrop.app.MainViewModel
import com.morphdrop.app.domain.model.ConversionType
import com.morphdrop.app.domain.model.LastOpenedPdf
import com.morphdrop.app.ui.components.ConversionCard
import com.morphdrop.app.ui.components.DEDICATED_SCREEN_TOOL_IDS
import com.morphdrop.app.ui.components.ToolInfoPopup
import com.morphdrop.app.ui.components.dashedBorder
import com.morphdrop.app.ui.components.pressTransform
import com.morphdrop.app.ui.components.pressedShadowOffset
import com.morphdrop.app.ui.components.rememberPressAmount
import com.morphdrop.app.ui.components.EmptyState
import com.morphdrop.app.ui.components.MorphDropSearchBar
import com.morphdrop.app.ui.components.MorphScaffold
import com.morphdrop.app.ui.components.TransformIndicator
import com.morphdrop.app.ui.components.brutalistShadowColor
import com.morphdrop.app.ui.components.hardShadow
import com.morphdrop.app.ui.navigation.Screen
import com.morphdrop.app.ui.theme.BrutalistLemonDark
import com.morphdrop.app.ui.theme.BrutalistLemonLight
import com.morphdrop.app.ui.theme.MorphDropTheme
import com.morphdrop.app.ui.theme.isNeoBrutalist
import com.morphdrop.app.ui.util.rememberImeVisible
import com.morphdrop.app.ui.util.TimeUtils
import com.morphdrop.app.util.FileHelper
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onNavigateToConfig: (conversionTypeId: String) -> Unit = {},
    /** Quick conversion with the tool's saved preset, offered inside the tool-info popup. */
    onQuickConvert: (conversionTypeId: String) -> Unit = {},
    onOpenRoute: (String) -> Unit = {},
    onNavigate: (String) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
    mainViewModel: MainViewModel,
    gridColumns: Int = 2,
    hasNavigationRail: Boolean = false,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredTypes by viewModel.filteredConversionTypes.collectAsStateWithLifecycle()
    val favoriteTypes by viewModel.favoriteConversionTypes.collectAsStateWithLifecycle()
    val lastOpenedPdf by mainViewModel.lastOpenedPdf.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val homeScope = rememberCoroutineScope()

    // File shared from another app: the SAME picker as the drop zone,
    // never an auto-picked tool. Always shown, even for one candidate.
    val pendingShared by mainViewModel.pendingSharedFile.collectAsStateWithLifecycle()
    var sharedCandidates by remember { mutableStateOf<List<ConversionType>>(emptyList()) }
    var sharedViewOption by remember { mutableStateOf<PickerViewOption?>(null) }
    var showSharedPicker by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(pendingShared) {
        val shared = pendingShared
        if (shared != null && shared.uris.isNotEmpty()) {
            val first = shared.uris.first()
            val candidates = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                candidateToolsForUri(context, first)
            }
            if (shared.uris.size > 1) {
                // Multi-file share: only tools that accept several files.
                val multi = candidates.filter { it.isMultiFileAllowed }
                if (multi.isEmpty()) {
                    android.widget.Toast.makeText(
                        context,
                        "These files can't be converted together — share them one at a time.",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                    // The rejected share did the full copy already; delete
                    // it instead of leaking it into the cache.
                    com.morphdrop.app.util.SharedFileCleanup.deleteShareCopies(context, shared.uris)
                    mainViewModel.clearPendingSharedFile()
                } else {
                    sharedCandidates = multi
                    sharedViewOption = null
                    showSharedPicker = true
                }
            } else {
                val viewOption = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    viewOptionForUri(context, first)
                }
                sharedCandidates = candidates
                sharedViewOption = viewOption
                showSharedPicker = true
            }
        }
    }
    if (showSharedPicker && pendingShared != null) {
        ToolPickerDialog(
            // A multi-file share is a batch, not the first file: the old
            // code only showed "N files" when the name was blank, and the
            // name is never blank for shares, so it always showed file 1.
            fileName = if (pendingShared!!.uris.size > 1) {
                "${pendingShared!!.uris.size} files"
            } else {
                pendingShared!!.fileName.ifBlank { "Shared file" }
            },
            candidates = sharedCandidates,
            onDismiss = {
                showSharedPicker = false
                // A dismissed share leaves nothing behind: delete the
                // cache copies (sender originals are never touched).
                com.morphdrop.app.util.SharedFileCleanup.deleteShareCopies(context, pendingShared!!.uris)
                mainViewModel.clearPendingSharedFile()
            },
            onPick = { tool ->
                val uris = pendingShared!!.uris
                showSharedPicker = false
                mainViewModel.clearPendingSharedFile()
                onOpenRoute(routeForToolWithUris(tool.id, uris))
            },
            viewOption = sharedViewOption,
            onViewPicked = {
                val uri = pendingShared!!.uris.first()
                val kind = sharedViewOption?.kind
                showSharedPicker = false
                mainViewModel.clearPendingSharedFile()
                if (kind != null) openViewOption(context, kind, uri, onOpenRoute)
            }
        )
    }

    HomeScreenContent(
        searchQuery = searchQuery,
        filteredTypes = filteredTypes,
        favoriteTypes = favoriteTypes,
        lastOpenedPdf = lastOpenedPdf,
        onOpenLastPdf = {
            homeScope.launch {
                val opened = mainViewModel.openLastOpenedPdf(context)
                if (!opened) {
                    Toast.makeText(context, "File no longer available", Toast.LENGTH_SHORT).show()
                }
            }
        },
        onDismissLastPdf = mainViewModel::clearLastOpenedPdf,
        setBottomNavVisible = mainViewModel::setBottomNavVisible,
        searchRequests = mainViewModel.searchRequests.collectAsStateWithLifecycle().value,
        setSearchOpen = mainViewModel::setSearchOpen,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onToggleFavorite = viewModel::onToggleFavorite,
        onNavigateToConfig = onNavigateToConfig,
        onQuickConvert = onQuickConvert,
        onOpenRoute = onOpenRoute,
        onNavigate = onNavigate,
        gridColumns = gridColumns,
        hasNavigationRail = hasNavigationRail,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@OptIn(ExperimentalMaterial3Api::class)
/**
 * Stagger for the Home grid entrance: cards rise 12dp + fade, 30ms
 * apart. Capped at 600ms so a long list never makes the last visible
 * card wait over half a second. Pure, so it is unit-tested directly
 * (see HomeEntranceTest).
 */
fun homeEntranceDelayMs(index: Int): Int = (index * 30).coerceAtMost(600)

/**
 * Collapsible Home sections (Design D): tapping a section header hides
 * or shows its cards. The collapsed set is a plain list so it survives
 * process death via rememberSaveable. Pure, so it is unit-tested
 * directly (see HomeSectionsTest).
 */
fun toggleCollapsed(collapsed: List<String>, section: String): List<String> =
    if (section in collapsed) collapsed - section else collapsed + section

/** File types peeking from the drop zone's corners (Gemini design). */
val DROP_ZONE_CORNER_FORMATS = listOf("PDF", "JPG", "PNG", "DOCX")

/**
 * One Home grid item's entrance: fades + rises 12dp, delayed by its
 * index so the grid staggers in. Items that compose after the entrance
 * has played (scrolled into view later) start visible — no animation.
 * Also carries animateItem, so inserts/removes/reorders glide.
 */
@Composable
private fun LazyGridItemScope.HomeEntranceItem(
    index: Int,
    entranceReady: Boolean,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val risePx = with(density) { 12.dp.roundToPx() }
    AnimatedVisibility(
        visible = entranceReady,
        modifier = Modifier.animateItem(),
        enter = fadeIn(
            animationSpec = tween(
                durationMillis = 300,
                delayMillis = homeEntranceDelayMs(index),
                easing = FastOutSlowInEasing
            )
        ) + slideInVertically(
            animationSpec = tween(
                durationMillis = 300,
                delayMillis = homeEntranceDelayMs(index),
                easing = FastOutSlowInEasing
            )
        ) { risePx },
        exit = fadeOut()
    ) {
        content()
    }
}

@Composable
fun HomeScreenContent(
    searchQuery: String,
    filteredTypes: List<ConversionType>,
    favoriteTypes: List<ConversionType>,
    lastOpenedPdf: LastOpenedPdf? = null,
    onOpenLastPdf: () -> Unit = {},
    onDismissLastPdf: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onNavigateToConfig: (String) -> Unit,
    /** Quick conversion with the tool's saved preset, offered inside the tool-info popup. */
    onQuickConvert: (String) -> Unit = {},
    onOpenRoute: (String) -> Unit = {},
    onNavigate: (String) -> Unit,
    setBottomNavVisible: (Boolean) -> Unit = {},
    searchRequests: Int = 0,
    setSearchOpen: (Boolean) -> Unit = {},
    gridColumns: Int = 2,
    hasNavigationRail: Boolean = false,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    // Saved across navigation: when the user opens a tool and comes back,
    // Home is recomposed from the back-stack entry's saved state, and a
    // plain remember grid state would restart at the top every time.
    val gridState = rememberSaveable(saver = LazyGridState.Saver) {
        LazyGridState()
    }
    // Staggered entrance, first load only: the flag is saveable, so
    // coming back from a tool does not replay it — it plays once per
    // cold start, and items composed later (scrolled into view) start
    // visible.
    var entranceReady by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { entranceReady = true }
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Quick-return header: visible at the top, hidden while scrolling
    // down, and shown again on any upward scroll — not only when the
    // grid reaches the very top.
    //
    // The header follows the finger, not the list. The connection below
    // sees the real scroll deltas (drag and fling) before the grid
    // consumes them, and a flip needs real travel in one direction
    // first (48dp down to hide, 24dp up to show). The previous version
    // instead watched the list's first-visible offset — but the grid's
    // own top-padding animation moves that offset, so the header's
    // motion fed back into the decision and the list jiggled. Input
    // deltas can't do that: a layout change never produces a
    // nested-scroll event.
    val headerVisibleState = remember { mutableStateOf(true) }
    val headerVisible by headerVisibleState
    val headerDensity = LocalDensity.current
    val hideAfterPx = with(headerDensity) { 48.dp.toPx() }
    val showAfterPx = with(headerDensity) { 24.dp.toPx() }
    val headerScrollConnection = remember(headerDensity) {
        object : NestedScrollConnection {
            // Travel in the current direction, in pixels. A direction
            // reversal restarts the count, so the micro-reversals of a
            // finger drag can't flicker the header.
            var travelPx = 0f
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val dy = available.y
                if (dy == 0f) return Offset.Zero
                // Downward scroll moves content up, so dy is negative;
                // flip the sign so downward travel is positive.
                val deltaPx = -dy
                if (travelPx == 0f || (travelPx > 0) == (deltaPx > 0)) {
                    travelPx += deltaPx
                } else {
                    travelPx = deltaPx
                }
                val atTop = gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
                if (headerVisibleState.value && travelPx > hideAfterPx && !atTop) {
                    headerVisibleState.value = false
                    travelPx = 0f
                } else if (!headerVisibleState.value && travelPx < -showAfterPx) {
                    headerVisibleState.value = true
                    travelPx = 0f
                }
                // Consume nothing: the grid still scrolls normally.
                return Offset.Zero
            }
        }
    }
    // The very top always shows the header. This only ever shows it —
    // never hides — so a programmatic jump to the top (filter change,
    // search shortcut) restores the header without any feedback path.
    LaunchedEffect(gridState) {
        snapshotFlow {
            gridState.firstVisibleItemIndex to gridState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            if (index == 0 && offset == 0) headerVisibleState.value = true
        }
    }

    // Bottom search bar (redesign): opened from the permanent search
    // button beside the navbar. While it is open the bar is lemon-filled
    // (active, like the selected tab); it docks above the keyboard while
    // typing, and floats above the navbar once the keyboard closes.
    // Back closes the keyboard first (the IME takes that press), then
    // the bar. Closing the bar clears the query, so the grid never sits
    // filtered with no search field on screen.
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    // Keyboard state drives the bar's dock position (above the keyboard
    // while typing, floating above the pill once it closes) and whether
    // the navbar hides. See rememberImeVisible for why this is not a
    // WindowInsets read.
    val imeVisible = rememberImeVisible()
    fun closeSearch() {
        searchOpen = false
        onSearchQueryChange("")
        keyboardController?.hide()
    }
    BackHandler(enabled = searchOpen && !imeVisible) { closeSearch() }
    // Tool-info popup: long-press a tool card → a centered card with
    // the tool's details. Back dismisses the popup before the search
    // bar (this handler is registered after the search one, so it wins
    // while the popup is open).
    var toolInfoType by remember { mutableStateOf<ConversionType?>(null) }
    BackHandler(enabled = toolInfoType != null) { toolInfoType = null }
    // The search button only bumps a counter in MainViewModel — it holds
    // no callback. This screen watches the counter and toggles its own
    // bar, so the tap works after any navigation (the old
    // effect-registered callback went stale on Home and the button
    // silently did nothing). lastSearchRequest starts at the current
    // count, so entering the screen never toggles the bar by itself.
    var lastSearchRequest by remember { mutableStateOf(searchRequests) }
    LaunchedEffect(searchRequests) {
        if (searchRequests != lastSearchRequest) {
            lastSearchRequest = searchRequests
            if (searchOpen) closeSearch() else searchOpen = true
        }
    }
    LaunchedEffect(searchOpen) {
        // The button reads as active while this screen's bar is open.
        setSearchOpen(searchOpen)
        if (searchOpen) {
            // Let the bar attach first, then focus it and raise the keyboard.
            kotlinx.coroutines.delay(100)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }
    // The navbar hides only while typing: keyboard open + search open.
    // Once the keyboard closes the bar floats above the pill instead.
    LaunchedEffect(searchOpen, imeVisible) {
        setBottomNavVisible(!(searchOpen && imeVisible))
    }
    DisposableEffect(Unit) {
        onDispose {
            setSearchOpen(false)
            setBottomNavVisible(true)
        }
    }

    // Drop-zone file picker: pick any file, then choose the tool for it.
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var pendingFileName by remember { mutableStateOf("") }
    var toolCandidates by remember { mutableStateOf<List<ConversionType>>(emptyList()) }
    var pendingViewOption by remember { mutableStateOf<PickerViewOption?>(null) }
    var showToolPicker by remember { mutableStateOf(false) }

    val dropZonePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            coroutineScope.launch {
                val candidates = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    candidateToolsForUri(context, uri)
                }
                val name = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    FileHelper.getFileName(context, uri)
                }
                val viewOption = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    viewOptionForUri(context, uri)
                }
                if (candidates.size == 1 && viewOption == null) {
                    onOpenRoute(routeForToolWithUri(candidates.first().id, uri))
                } else {
                    pendingUri = uri
                    pendingFileName = name
                    toolCandidates = candidates
                    pendingViewOption = viewOption
                    showToolPicker = true
                }
            }
        }
    }

    if (showToolPicker && pendingUri != null) {
        ToolPickerDialog(
            fileName = pendingFileName.ifBlank { "Selected file" },
            candidates = toolCandidates,
            onDismiss = { showToolPicker = false },
            onPick = { tool ->
                showToolPicker = false
                onOpenRoute(routeForToolWithUri(tool.id, pendingUri!!))
            },
            viewOption = pendingViewOption,
            onViewPicked = {
                showToolPicker = false
                val uri = pendingUri!!
                val kind = pendingViewOption?.kind
                if (kind != null) openViewOption(context, kind, uri, onOpenRoute)
            }
        )
    }

    MorphScaffold(
        modifier = Modifier.imePadding(),
        reserveFloatingNavSpace = !hasNavigationRail
    ) { innerPadding ->
        // Header lives OUTSIDE the grid, above it. That is the search
        // focus fix: in the previous layout the brand item was removed
        // from the grid the moment a query started, shifting the search
        // item to a new index, which destroyed the focused field after
        // the first character on the All view. Here the search bar's
        // composition never changes while typing, and the brand header
        // is the same on every tab.
        val filterSaver = Saver<HomeFilter, String>(
            save = { it.name },
            restore = { HomeFilter.valueOf(it) }
        )
        var selectedFilter by rememberSaveable(stateSaver = filterSaver) {
            mutableStateOf(HomeFilter.ALL)
        }
        // Collapsible sections (Design D): which section headers are
        // folded. A plain list, so it survives process death.
        var collapsedSections by rememberSaveable {
            mutableStateOf<List<String>>(emptyList())
        }
        val favoriteIds = favoriteTypes.map { it.id }.toSet()
        fun matchesFilter(type: ConversionType): Boolean = when (selectedFilter) {
            HomeFilter.ALL -> true
            HomeFilter.FAVORITES -> type.id in favoriteIds
            HomeFilter.CONVERSIONS -> type.category == ConversionType.CATEGORY_CONVERSIONS
            HomeFilter.PDF_TOOLS -> type.category == ConversionType.CATEGORY_PDF_TOOLS
            HomeFilter.IMAGE_TOOLS -> type.category == ConversionType.CATEGORY_IMAGE_TOOLS
            HomeFilter.AUDIO -> type.category == ConversionType.CATEGORY_AUDIO
            HomeFilter.ARCHIVES -> type.category == ConversionType.CATEGORY_ARCHIVES
        }
        val searching = searchQuery.isNotBlank()
        // Search always covers every tool: a query typed while a category
        // chip is selected must still find tools from other categories.
        val visibleTypes = if (searching) {
            filteredTypes
        } else {
            filteredTypes.filter { matchesFilter(it) }
        }

        // A filter or query change starts from the top — but only when
        // it actually changed. On first composition (e.g. coming back
        // from a tool) the saved scroll position must be left alone,
        // or returning would always jump to the top.
        var previousFilter by remember { mutableStateOf<HomeFilter?>(null) }
        var previousQuery by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(selectedFilter, searchQuery) {
            val changed = (previousFilter != null && previousFilter != selectedFilter) ||
                (previousQuery != null && previousQuery != searchQuery)
            previousFilter = selectedFilter
            previousQuery = searchQuery
            if (changed &&
                (gridState.firstVisibleItemIndex > 0 || gridState.firstVisibleItemScrollOffset > 0)
            ) {
                gridState.scrollToItem(0)
            }
        }

        // Header overlays the grid instead of sitting above it: the
        // old expand/shrink AnimatedVisibility resized the grid on
        // every flip, so the cards shifted under the finger mid-scroll
        // (and the search bar clipped half-way through the animation).
        // Now the header slides away intact and the grid's top padding
        // animates with it, so the list glides instead of jumping. The
        // header stays OUTSIDE the grid, so the search-focus fix is
        // untouched.
        //
        // One motion for both: the padding and the header slide/fade
        // share the same duration and easing. They used to run on
        // different specs (200ms tween vs the slide's default spring),
        // so they finished at different times and the gap between the
        // header's bottom edge and the first card opened and closed on
        // every hide/show — the rubber-band jiggle.
        val headerMotionMillis = 250
        val density = LocalDensity.current
        var headerHeightPx by remember {
            mutableStateOf(with(density) { 216.dp.roundToPx() })
        }
        val headerHeightDp = with(density) { headerHeightPx.toDp() }
        // The scrolled slim bar's height, measured the same way as the
        // full header, so the grid padding follows it exactly.
        var slimBarHeightPx by remember {
            mutableStateOf(with(density) { 56.dp.roundToPx() })
        }
        val slimBarHeightDp = with(density) { slimBarHeightPx.toDp() }
        val gridTopPadding by animateDpAsState(
            targetValue = when {
                headerVisible -> headerHeightDp + 8.dp
                // Scrolled, either theme: the slim bar takes the
                // header's place. The System theme gets the same bar
                // (without the black rule) so the app name stays put
                // while scrolling, like Neo-Brutalist.
                else -> slimBarHeightDp + 8.dp
            },
            animationSpec = tween(
                durationMillis = headerMotionMillis,
                easing = FastOutSlowInEasing
            ),
            label = "gridTopPadding"
        )
        // The chip row keeps its scroll position when the header hides
        // and comes back: its state lives outside the AnimatedVisibility,
        // so leaving composition doesn't reset it to "All 42".
        val chipsListState = rememberLazyListState()

        // Blur under the tool-info popup (a RenderEffect, so it only
        // applies on API 31+ — older devices just get the dim scrim).
        // The popup overlay below is a sibling of this Box, so it stays
        // sharp while everything behind it blurs.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (toolInfoType != null) Modifier.blur(12.dp) else Modifier)
        ) {
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(gridColumns),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = gridTopPadding,
                    bottom = innerPadding.calculateBottomPadding() + 48.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(headerScrollConnection)
            ) {
                if (searching) {
                    item(key = "search-count", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "${visibleTypes.size} result${if (visibleTypes.size == 1) "" else "s"} for \"$searchQuery\"" +
                                if (selectedFilter != HomeFilter.ALL) " · searched in all tools" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    if (visibleTypes.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            EmptyState(
                                icon = Icons.Default.SearchOff,
                                title = "No tools match \"$searchQuery\"",
                                body = "Try a different keyword, like \"PDF\" or \"image\".",
                                actionLabel = "Clear search",
                                onAction = { onSearchQueryChange("") }
                            )
                        }
                    } else {
                        itemsIndexed(visibleTypes, key = { _, item -> item.id }) { index, item ->
                            HomeEntranceItem(index, entranceReady) {
                                ConversionCard(
                                    conversionType = item,
                                    onClick = { onNavigateToConfig(item.id) },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        toolInfoType = item
                                    },
                                    onFavoriteToggle = { onToggleFavorite(item.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                )
                            }
                        }
                    }
                } else if (selectedFilter == HomeFilter.FAVORITES) {
                    if (favoriteTypes.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            EmptyState(
                                icon = Icons.Default.Favorite,
                                title = "No favorites yet",
                                body = "Tap a tool's heart to pin it here.",
                                actionLabel = "Browse all tools",
                                onAction = { selectedFilter = HomeFilter.ALL }
                            )
                        }
                    } else {
                        itemsIndexed(favoriteTypes, key = { _, item -> item.id }) { index, item ->
                            HomeEntranceItem(index, entranceReady) {
                                ConversionCard(
                                    conversionType = item,
                                    onClick = { onNavigateToConfig(item.id) },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        toolInfoType = item
                                    },
                                    onFavoriteToggle = { onToggleFavorite(item.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                )
                            }
                        }
                    }
                } else if (selectedFilter != HomeFilter.ALL) {
                    val categoryName = when (selectedFilter) {
                        HomeFilter.CONVERSIONS -> ConversionType.CATEGORY_CONVERSIONS
                        HomeFilter.PDF_TOOLS -> ConversionType.CATEGORY_PDF_TOOLS
                        HomeFilter.AUDIO -> ConversionType.CATEGORY_AUDIO
                        HomeFilter.ARCHIVES -> ConversionType.CATEGORY_ARCHIVES
                        else -> ConversionType.CATEGORY_IMAGE_TOOLS
                    }
                    item(key = "filter-header", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "$categoryName · ${visibleTypes.size} tools",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                        )
                    }
                    itemsIndexed(visibleTypes, key = { _, item -> item.id }) { index, item ->
                        HomeEntranceItem(index, entranceReady) {
                            ConversionCard(
                                conversionType = item,
                                onClick = { onNavigateToConfig(item.id) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    toolInfoType = item
                                },
                                onFavoriteToggle = { onToggleFavorite(item.id) },
                                modifier = Modifier.fillMaxWidth(),
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                            )
                        }
                    }
                } else {
                    // All: continue reading, drop zone, favorites rail, then
                    // the full tool grid grouped by category. The intent
                    // strip and the Recent rail were removed for a cleaner
                    // home — recents live in History, one tap away in the
                    // bottom nav.
                    if (lastOpenedPdf != null) {
                        item(key = "continue-reading", span = { GridItemSpan(maxLineSpan) }) {
                            ContinueReadingCard(
                                lastPdf = lastOpenedPdf,
                                onOpen = onOpenLastPdf,
                                onDismiss = onDismissLastPdf
                            )
                        }
                    }

                    item(key = "drop-zone", span = { GridItemSpan(maxLineSpan) }) {
                        HomeEntranceItem(0, entranceReady) {
                            DropZoneCard(onPickFile = { dropZonePicker.launch(arrayOf("*/*")) })
                        }
                    }

                    if (favoriteTypes.isNotEmpty()) {
                        val favoritesCollapsed = "Favorites" in collapsedSections
                        item(key = "favorites-header", span = { GridItemSpan(maxLineSpan) }) {
                            CollapsibleSectionHeader(
                                title = "Favorites",
                                count = favoriteTypes.size,
                                icon = Icons.Default.Favorite,
                                collapsed = favoritesCollapsed,
                                onToggle = {
                                    collapsedSections = toggleCollapsed(collapsedSections, "Favorites")
                                }
                            )
                        }
                        if (!favoritesCollapsed) {
                            item(key = "favorites-rail", span = { GridItemSpan(maxLineSpan) }) {
                                // The same edge fade the filter chips
                                // have: cards scrolling off an end fade
                                // out instead of being sliced. The 28dp
                                // end padding keeps the last card out
                                // from under the right fade. Drawn with
                                // drawWithContent (not overlay Boxes):
                                // an overlay Box's fillMaxHeight() has
                                // no height to fill inside a grid item
                                // (unbounded height), so it measured 0dp
                                // and the fade was invisible.
                                val favoritesListState = rememberLazyListState()
                                val railBackground = MaterialTheme.colorScheme.background
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .drawWithContent {
                                            drawContent()
                                            val fadeWidthPx = 28.dp.toPx()
                                            // Fade at the right edge: a
                                            // hint the rail scrolls.
                                            drawRect(
                                                brush = Brush.horizontalGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        railBackground
                                                    ),
                                                    startX = size.width - fadeWidthPx,
                                                    endX = size.width
                                                ),
                                                topLeft = Offset(size.width - fadeWidthPx, 0f),
                                                size = Size(fadeWidthPx, size.height)
                                            )
                                            // Fade at the left edge, shown
                                            // only once the rail has moved,
                                            // so the first card is never
                                            // dimmed at rest.
                                            if (favoritesListState.firstVisibleItemIndex > 0 ||
                                                favoritesListState.firstVisibleItemScrollOffset > 0
                                            ) {
                                                drawRect(
                                                    brush = Brush.horizontalGradient(
                                                        colors = listOf(
                                                            railBackground,
                                                            Color.Transparent
                                                        ),
                                                        startX = 0f,
                                                        endX = fadeWidthPx
                                                    ),
                                                    topLeft = Offset(0f, 0f),
                                                    size = Size(fadeWidthPx, size.height)
                                                )
                                            }
                                        }
                                ) {
                                    LazyRow(
                                        state = favoritesListState,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        contentPadding = PaddingValues(start = 0.dp, top = 4.dp, end = 28.dp, bottom = 4.dp)
                                    ) {
                                        items(favoriteTypes.take(6), key = { it.id }) { item ->
                                            ConversionCard(
                                                conversionType = item,
                                                onClick = { onNavigateToConfig(item.id) },
                                                onLongClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    toolInfoType = item
                                                },
                                                onFavoriteToggle = { onToggleFavorite(item.id) },
                                                modifier = Modifier.width(170.dp).animateItem(),
                                                isCompact = true
                                            )
                                        }
                                        if (favoriteTypes.size > 6) {
                                            item {
                                                FavoritesSeeAllCard(
                                                    count = favoriteTypes.size,
                                                    onClick = { selectedFilter = HomeFilter.FAVORITES }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val categories = listOf(
                        ConversionType.CATEGORY_CONVERSIONS,
                        ConversionType.CATEGORY_PDF_TOOLS,
                        ConversionType.CATEGORY_IMAGE_TOOLS,
                        ConversionType.CATEGORY_AUDIO,
                        ConversionType.CATEGORY_ARCHIVES
                    )
                    categories.forEach { categoryName ->
                        val itemsInCategory = visibleTypes.filter { it.category == categoryName }
                        if (itemsInCategory.isNotEmpty()) {
                            val categoryCollapsed = categoryName in collapsedSections
                            item(key = "category-$categoryName", span = { GridItemSpan(maxLineSpan) }) {
                                CollapsibleSectionHeader(
                                    title = categoryName,
                                    count = itemsInCategory.size,
                                    collapsed = categoryCollapsed,
                                    onToggle = {
                                        collapsedSections = toggleCollapsed(collapsedSections, categoryName)
                                    }
                                )
                            }
                            if (!categoryCollapsed) {
                                itemsIndexed(itemsInCategory, key = { _, item -> item.id }) { index, item ->
                                    HomeEntranceItem(index, entranceReady) {
                                        ConversionCard(
                                            conversionType = item,
                                            onClick = { onNavigateToConfig(item.id) },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                toolInfoType = item
                                            },
                                            onFavoriteToggle = { onToggleFavorite(item.id) },
                                            modifier = Modifier.fillMaxWidth(),
                                            sharedTransitionScope = sharedTransitionScope,
                                            animatedVisibilityScope = animatedVisibilityScope,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = headerVisible,
                modifier = Modifier.align(Alignment.TopCenter),
                enter = slideInVertically(
                    initialOffsetY = { -it },
                    animationSpec = tween(
                        durationMillis = headerMotionMillis,
                        easing = FastOutSlowInEasing
                    )
                ) + fadeIn(
                    animationSpec = tween(
                        durationMillis = headerMotionMillis,
                        easing = FastOutSlowInEasing
                    )
                ),
                exit = slideOutVertically(
                    targetOffsetY = { -it },
                    animationSpec = tween(
                        durationMillis = headerMotionMillis,
                        easing = FastOutSlowInEasing
                    )
                ) + fadeOut(
                    animationSpec = tween(
                        durationMillis = headerMotionMillis,
                        easing = FastOutSlowInEasing
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .onGloballyPositioned { headerHeightPx = it.size.height }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                // 16dp of breathing room above the title, under
                                // the status bar (mockup v2). The header height
                                // is measured, so the grid's top padding follows
                                // automatically — no scroll behaviour changes.
                                top = innerPadding.calculateTopPadding() + 16.dp,
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 8.dp
                            )
                    ) {
                        Text(
                            text = "MorphDrop",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 27.sp,
                                letterSpacing = (-0.5).sp,
                                lineHeight = 30.sp
                            ),
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        // "Done." sits on an ink chip with a lemon label,
                        // Neo-Brutalist only — same words, same order, just
                        // the accent. Under the System style it is plain text.
                        val taglineText = if (isNeoBrutalist) {
                            buildAnnotatedString {
                                append("Drop. Transform. ")
                                withStyle(
                                    SpanStyle(
                                        background = MaterialTheme.colorScheme.primary,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    )
                                ) { append(" Done. ") }
                            }
                        } else {
                            AnnotatedString("Drop. Transform. Done.")
                        }
                        Text(
                            text = taglineText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        // No search bar up here any more: search lives in
                        // the bottom bar, opened from the button beside
                        // the navbar. 12dp of air between the tagline
                        // and the chips, now that the bar is gone.
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            LazyRow(
                                state = chipsListState,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(end = 32.dp, top = 4.dp, bottom = 4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                item {
                                    BrutalistFilterChip(
                                        selected = selectedFilter == HomeFilter.ALL,
                                        onClick = { selectedFilter = HomeFilter.ALL },
                                        label = "All ${ConversionType.defaultList.size}",
                                        modifier = Modifier.semantics {
                                            contentDescription = "Show all ${ConversionType.defaultList.size} tools"
                                        }
                                    )
                                }
                                item {
                                    BrutalistFilterChip(
                                        selected = selectedFilter == HomeFilter.FAVORITES,
                                        onClick = { selectedFilter = HomeFilter.FAVORITES },
                                        label = "Favorites",
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Favorite,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        modifier = Modifier.semantics {
                                            contentDescription = "Show favorite tools, ${favoriteTypes.size} pinned"
                                        }
                                    )
                                }
                                val categoryFilters = listOf(
                                    HomeFilter.CONVERSIONS to ConversionType.CATEGORY_CONVERSIONS,
                                    HomeFilter.PDF_TOOLS to ConversionType.CATEGORY_PDF_TOOLS,
                                    HomeFilter.IMAGE_TOOLS to ConversionType.CATEGORY_IMAGE_TOOLS,
                                    HomeFilter.AUDIO to ConversionType.CATEGORY_AUDIO,
                                    HomeFilter.ARCHIVES to ConversionType.CATEGORY_ARCHIVES
                                )
                                categoryFilters.forEach { (filter, categoryName) ->
                                    val count = ConversionType.defaultList.count { it.category == categoryName }
                                    item {
                                        BrutalistFilterChip(
                                            selected = selectedFilter == filter,
                                            onClick = { selectedFilter = filter },
                                            label = "$categoryName $count",
                                            // The new categories keep a lemon
                                            // tint while unselected, as in the
                                            // mockup — Audio and Archives are
                                            // the v1.7.0 additions.
                                            unselectedContainerColor =
                                                if (filter == HomeFilter.AUDIO || filter == HomeFilter.ARCHIVES) {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.surface
                                                },
                                            modifier = Modifier.semantics {
                                                contentDescription = "Filter by $categoryName, $count tools"
                                            }
                                        )
                                    }
                                }
                            }
                            // Fade at the right edge: a hint the chip row
                            // scrolls. The 32dp end padding keeps the last
                            // chip out from under it, so it is never clipped.
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(28.dp)
                                    .height(40.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                MaterialTheme.colorScheme.background
                                            )
                                        )
                                    )
                            )
                            // Fade at the left edge, the same effect: a
                            // chip scrolled off the left edge fades out
                            // instead of being sliced. Shown only once the
                            // row has moved, so the first chip is never
                            // dimmed at rest. A plain if, not
                            // AnimatedVisibility: this Box sits inside a
                            // Column, and the ColumnScope overload of
                            // AnimatedVisibility is ambiguous there.
                            if (chipsListState.firstVisibleItemIndex > 0 ||
                                chipsListState.firstVisibleItemScrollOffset > 0
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .width(28.dp)
                                        .height(40.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.background,
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )
                            }
                        }
                    }
                    // Black rule under the header, Neo-Brutalist only —
                    // the line every other screen already has under its
                    // title. Under the System style the header stays
                    // borderless, as before.
                    if (isNeoBrutalist) {
                        HorizontalDivider(
                            thickness = 2.dp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
            // Scrolled state, both themes: a slim bar with the name and
            // the tagline inline beside it — the collapsed-header look
            // History and Settings already have. The black rule under it
            // stays Neo-Brutalist only; under the System style the bar
            // is borderless, as the header is.
            AnimatedVisibility(
                visible = !headerVisible,
                modifier = Modifier.align(Alignment.TopCenter),
                enter = slideInVertically(
                    initialOffsetY = { -it },
                    animationSpec = tween(
                        durationMillis = headerMotionMillis,
                        easing = FastOutSlowInEasing
                    )
                ) + fadeIn(
                    animationSpec = tween(
                        durationMillis = headerMotionMillis,
                        easing = FastOutSlowInEasing
                    )
                ),
                exit = slideOutVertically(
                    targetOffsetY = { -it },
                    animationSpec = tween(
                        durationMillis = headerMotionMillis,
                        easing = FastOutSlowInEasing
                    )
                ) + fadeOut(
                    animationSpec = tween(
                        durationMillis = headerMotionMillis,
                        easing = FastOutSlowInEasing
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .onGloballyPositioned { slimBarHeightPx = it.size.height }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = innerPadding.calculateTopPadding() + 12.dp,
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 12.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MorphDrop",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Drop. Transform. Done.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    // Black rule under the bar, Neo-Brutalist only.
                    if (isNeoBrutalist) {
                        HorizontalDivider(
                            thickness = 2.dp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
            // Bottom search bar (redesign): lemon-filled while open, so
            // it reads as active. It docks 8dp above the keyboard while
            // typing and floats 16dp above the pill once the keyboard
            // closes (the pill is 64dp + 16dp margin = 80dp tall).
            AnimatedVisibility(
                visible = searchOpen,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(
                        durationMillis = headerMotionMillis,
                        easing = FastOutSlowInEasing
                    )
                ) + fadeIn(
                    animationSpec = tween(
                        durationMillis = headerMotionMillis,
                        easing = FastOutSlowInEasing
                    )
                ),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(
                        durationMillis = headerMotionMillis,
                        easing = FastOutSlowInEasing
                    )
                ) + fadeOut(
                    animationSpec = tween(
                        durationMillis = headerMotionMillis,
                        easing = FastOutSlowInEasing
                    )
                )
            ) {
                MorphDropSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholderText = "Search 42 tools…",
                    focusRequester = focusRequester,
                    highlighted = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            // With the navigation rail (landscape /
                            // tablet) there is no bottom pill to clear,
                            // so the bar sits 16dp above the bottom
                            // instead of floating 96dp up over the cards.
                            bottom = if (imeVisible) 8.dp else if (hasNavigationRail) 16.dp else 96.dp
                        )
                )
            }
        }
        // Tool-info popup overlay: a dim scrim over the blurred Home
        // content, with the popup centered and sharp. Tap outside, the
        // X, or Back closes it. The floating pill stays above the scrim
        // (it is the app's persistent navigation, drawn by MainActivity)
        // — tapping a tab navigates away and dismisses the popup.
        if (toolInfoType != null) {
            val tool = toolInfoType!!
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { toolInfoType = null }
                    ),
                contentAlignment = Alignment.Center
            ) {
                ToolInfoPopup(
                    conversionType = tool,
                    onOpenTool = {
                        toolInfoType = null
                        onNavigateToConfig(tool.id)
                    },
                    onQuickConvert = if (tool.id in DEDICATED_SCREEN_TOOL_IDS) {
                        // Dedicated-screen tools open the same screen
                        // either way, so no second button.
                        null
                    } else {
                        {
                            toolInfoType = null
                            onQuickConvert(tool.id)
                        }
                    },
                    onDismiss = { toolInfoType = null },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                )
            }
        }
    }
}

/** Home grid filter: everything, favorites, or one tool category. */
private enum class HomeFilter {
    ALL, FAVORITES, CONVERSIONS, PDF_TOOLS, IMAGE_TOOLS, AUDIO, ARCHIVES
}

/** Collapsible section header (Design D): title + count + chevron. Tap toggles. */
@Composable
private fun CollapsibleSectionHeader(
    title: String,
    count: Int,
    icon: ImageVector? = null,
    collapsed: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onToggle)
            .padding(top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = "$title ($count)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(
            // Expanded: up chevron (tap collapses). Collapsed: down
            // chevron (tap expands) — as in the Design D mockup.
            imageVector = if (collapsed) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
            contentDescription = if (collapsed) "Expand $title" else "Collapse $title",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** One file-type tile peeking from a drop-zone corner (Gemini design). */
@Composable
private fun CornerFormatTile(
    format: String,
    rotation: Float,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = scheme.surface,
        border = BorderStroke(1.5.dp, scheme.outline),
        modifier = modifier.graphicsLayer { rotationZ = rotation }
    ) {
        Text(
            text = format,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = scheme.onSurface,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}

/** Dashed drop-zone card that opens the system file picker. */
@Composable
private fun DropZoneCard(onPickFile: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() < 0.5f
    // Neo-Brutalist only: lemon fill (the primaryContainer pastel),
    // dashed ink border and a hard offset shadow — the drop zone is
    // the hero of the grid, so it carries the full brutalist
    // treatment. Lemon, not lavender: the tool cards right below it
    // are lavender, and the same fill made the box blend in.
    // Under the System style it is the original soft card:
    // primaryContainer at 0.35 alpha, a 2dp dashed primary border,
    // no shadow. Copy is exactly as before, in both styles.
    val brutalist = isNeoBrutalist
    val shape = RoundedCornerShape(20.dp)
    // Press feedback: sink + shadow compress under Neo-Brutalist,
    // 0.97 scale under System (same shared helper as the tool cards).
    val dropZoneInteractionSource = remember { MutableInteractionSource() }
    val dropZonePressAmount by rememberPressAmount(dropZoneInteractionSource)
    Surface(
        onClick = onPickFile,
        interactionSource = dropZoneInteractionSource,
        shape = shape,
        color = if (brutalist) {
            if (isDark) BrutalistLemonDark else BrutalistLemonLight
        } else {
            scheme.primaryContainer.copy(alpha = 0.35f)
        },
        modifier = Modifier
            .fillMaxWidth()
            .pressTransform(dropZonePressAmount, brutalist)
            .then(
                if (brutalist) Modifier.hardShadow(
                    shape,
                    offset = pressedShadowOffset(dropZonePressAmount),
                    color = MaterialTheme.brutalistShadowColor
                ) else Modifier
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .dashedBorder(
                    if (brutalist) 2.5.dp else 2.dp,
                    if (brutalist) scheme.outline else scheme.primary.copy(alpha = 0.6f),
                    20.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            // File-type tiles peeking from the corners (Gemini design),
            // Neo-Brutalist only — under the System style the drop zone
            // keeps its plain centred look.
            if (brutalist) {
                CornerFormatTile(
                    format = "PDF",
                    rotation = -8f,
                    modifier = Modifier.align(Alignment.TopStart)
                        .padding(start = 12.dp, top = 10.dp)
                )
                CornerFormatTile(
                    format = "JPG",
                    rotation = 7f,
                    modifier = Modifier.align(Alignment.TopEnd)
                        .padding(end = 12.dp, top = 10.dp)
                )
                CornerFormatTile(
                    format = "PNG",
                    rotation = 6f,
                    modifier = Modifier.align(Alignment.BottomStart)
                        .padding(start = 12.dp, bottom = 10.dp)
                )
                CornerFormatTile(
                    format = "DOCX",
                    rotation = -7f,
                    modifier = Modifier.align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 10.dp)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (brutalist) scheme.surface else scheme.primaryContainer,
                    contentColor = if (brutalist) scheme.onSurface else scheme.onPrimaryContainer,
                    border = if (brutalist) BorderStroke(2.dp, scheme.outline) else null,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.UploadFile,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Drop a file",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Pick any file — we'll suggest the right tools",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Trailing rail card shown when more favorites exist than the rail holds. */
@Composable
private fun FavoritesSeeAllCard(count: Int, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    // Neo-Brutalist only: paper fill, ink border, hard offset shadow.
    // Under the System style it is the original low-container card
    // with a primary-colored label.
    val brutalist = isNeoBrutalist
    // Press feedback: sink + shadow compress under Neo-Brutalist,
    // 0.97 scale under System (same shared helper as the tool cards).
    val seeAllInteractionSource = remember { MutableInteractionSource() }
    val seeAllPressAmount by rememberPressAmount(seeAllInteractionSource)
    Card(
        onClick = onClick,
        interactionSource = seeAllInteractionSource,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (brutalist) scheme.surface else scheme.surfaceContainerLow,
            contentColor = scheme.onSurface
        ),
        border = if (brutalist) BorderStroke(2.5.dp, scheme.outline) else null,
        elevation = if (brutalist) CardDefaults.cardElevation(defaultElevation = 0.dp)
            else CardDefaults.cardElevation(),
        modifier = Modifier
            .width(110.dp)
            .pressTransform(seeAllPressAmount, brutalist)
            .then(
                if (brutalist) Modifier.hardShadow(
                    shape,
                    offset = pressedShadowOffset(seeAllPressAmount),
                    color = MaterialTheme.brutalistShadowColor
                ) else Modifier
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "See all $count",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (brutalist) scheme.onSurface else scheme.primary
            )
        }
    }
}

/** Dialog listing candidate tools for a picked file. */
@Composable
private fun ToolPickerDialog(
    fileName: String,
    candidates: List<ConversionType>,
    onDismiss: () -> Unit,
    onPick: (ConversionType) -> Unit,
    /** First row when the file has an in-app viewer (PDF/Markdown). */
    viewOption: PickerViewOption? = null,
    onViewPicked: (() -> Unit)? = null
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = if (isNeoBrutalist) MaterialTheme.colorScheme.surface
                    else MaterialTheme.colorScheme.surfaceContainerLow,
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
                    .heightIn(max = 620.dp)
                    .padding(20.dp)
            ) {
                Text(
                    text = "Convert this file",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = fileName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(16.dp))
                // The list scrolls inside a capped dialog: with 13 tools
                // for a PDF, a plain Column overflowed the screen and the
                // last options were unreachable. A scrollbar thumb plus a
                // "scroll for more" pill make the scrolling discoverable.
                val listState = rememberLazyListState()
                val thumbColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .drawWithContent {
                            drawContent()
                            val info = listState.layoutInfo
                            val total = info.totalItemsCount
                            val visible = info.visibleItemsInfo.size
                            if (total > visible && visible > 0) {
                                val thumbHeight = size.height * visible / total
                                val firstIndex = info.visibleItemsInfo.first().index
                                val thumbY = size.height * firstIndex / total
                                drawRoundRect(
                                    color = thumbColor,
                                    topLeft = Offset(size.width - 4.dp.toPx(), thumbY),
                                    size = Size(4.dp.toPx(), thumbHeight),
                                    cornerRadius = CornerRadius(2.dp.toPx())
                                )
                            }
                        }
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxWidth(),
                        // Bottom clearance so the "Scroll for more" pill
                        // never covers the last row's content.
                        contentPadding = PaddingValues(bottom = 48.dp)
                    ) {
                    if (viewOption != null) {
                        item(key = "view_option") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(role = Role.Button, onClick = { onViewPicked?.invoke() })
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = viewOption.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = viewOption.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = viewOption.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    items(candidates, key = { it.id }) { tool ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.Button, onClick = { onPick(tool) })
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tool.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tool.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                if (tool.id == "metadata_editor" || tool.id in ARCHIVE_EXTRACT_TOOL_IDS) {
                                    // No format badge here: Metadata Editor
                                    // works on any input and keeps it, so
                                    // its static JPG -> JPG badge lies for
                                    // MP4, PDF, CSV and Markdown alike; and
                                    // an extract tool's output is a folder,
                                    // not another archive, so its ZIP -> ZIP
                                    // (or TAR.GZ -> TAR.GZ) badge lies too.
                                    Text(
                                        text = tool.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    TransformIndicator(conversionType = tool, compact = true)
                                }
                            }
                        }
                    }
                    }
                    if (listState.canScrollForward) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Scroll for more",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tools that can handle a picked file, by extension. PDF pages run through
 * the dedicated PDF screens, which host their own pickers and route via
 * ConversionConfig URIs.
 */
private fun candidateToolsForUri(context: android.content.Context, uri: Uri): List<ConversionType> {
    val name = FileHelper.getFileName(context, uri)
    val ext = name.substringAfterLast('.', "").lowercase()
    val mime = context.contentResolver.getType(uri)?.lowercase().orEmpty()
    val ids = when {
        ext in listOf("png", "jpg", "jpeg", "webp", "bmp") ->
            listOf("images_to_pdf", "image_converter", "image_resize", "compress_images", "metadata_editor")
        ext in listOf("heic", "heif") ->
            listOf("heic_to_image", "metadata_editor")
        ext == "pdf" -> listOf(
            "pdf_to_text", "pdf_to_docx", "pdf_to_csv", "pdf_to_excel", "ocr_searchable_pdf", "pdf_to_images", "merge_pdf", "split_pdf", "compress_pdf",
            "protect_pdf", "unlock_pdf", "page_editor", "watermark_pdf",
            "page_numbers_pdf", "rotate_pdf", "metadata_editor"
        )
        ext == "xlsx" -> listOf("excel_to_pdf", "xlsx_to_csv", "metadata_editor")
        ext == "csv" -> listOf("csv_to_pdf", "csv_to_xlsx", "excel_to_pdf", "metadata_editor")
        ext == "xls" -> listOf("excel_to_pdf", "metadata_editor")
        ext == "txt" -> listOf("txt_to_pdf", "metadata_editor")
        ext in listOf("md", "markdown") -> listOf("md_to_pdf", "metadata_editor")
        ext in listOf("mp3", "m4a", "aac", "wav", "ogg", "oga", "opus", "flac") ->
            listOf("audio_converter", "audio_trimmer", "metadata_editor")
        ext in listOf("mp4", "mkv", "mov", "webm", "3gp") ->
            listOf("video_to_audio", "metadata_editor")
        ext == "zip" -> listOf("zip_extract", "metadata_editor")
        com.morphdrop.app.data.archive.ArchiveFormat.detect(name) == com.morphdrop.app.data.archive.ArchiveFormat.TAR ||
            com.morphdrop.app.data.archive.ArchiveFormat.detect(name) == com.morphdrop.app.data.archive.ArchiveFormat.TAR_GZ ->
            listOf("tar_extract", "metadata_editor")
        ext == "7z" -> listOf("sevenz_extract", "metadata_editor")
        // Fallback for unknown extensions: sniff the MIME type.
        mime.startsWith("image/") ->
            listOf("images_to_pdf", "image_converter", "compress_images", "metadata_editor")
        mime == "application/pdf" -> listOf("pdf_to_text", "pdf_to_docx", "pdf_to_images", "merge_pdf", "compress_pdf", "metadata_editor")
        mime.startsWith("audio/") ->
            listOf("audio_converter", "audio_trimmer", "metadata_editor")
        mime.startsWith("video/") ->
            listOf("video_to_audio", "metadata_editor")
        mime.startsWith("text/") -> listOf("txt_to_pdf", "metadata_editor")
        else -> listOf("metadata_editor")
    }
    val byId = ConversionType.defaultList.associateBy { it.id }
    return ids.mapNotNull { byId[it] }
}

/** Archive extract tools: their output is a folder, not another archive. */
private val ARCHIVE_EXTRACT_TOOL_IDS = setOf("zip_extract", "tar_extract", "sevenz_extract")

/** What the picker's "View in the app" row does. Matched on this, never on
 *  the display label, so renaming a label can't silently break the action. */
enum class PickerViewKind { VIEW_PDF, VIEW_MARKDOWN }

/** "View in the app" row for the picker, when the file has a viewer. */
data class PickerViewOption(
    val label: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val kind: PickerViewKind
)

/**
 * Opens a picker view option. One shared implementation for the share dialog
 * and the drop-zone dialog, so the two can never drift apart again.
 * Returns false (with a toast) when the viewer can't be opened.
 */
private fun openViewOption(
    context: android.content.Context,
    kind: PickerViewKind,
    uri: Uri,
    onOpenRoute: (String) -> Unit
) {
    when (kind) {
        PickerViewKind.VIEW_PDF -> {
            val pdfIntent = android.content.Intent(context, com.morphdrop.app.PdfViewerActivity::class.java).apply {
                action = android.content.Intent.ACTION_VIEW
                data = uri
                putExtra("pdf_uri", uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            // Never crash on an un-grantable URI: a grant can die between
            // share and tap even when the copy guard did its job.
            val opened = runCatching { context.startActivity(pdfIntent) }.isSuccess
            if (!opened) {
                android.widget.Toast.makeText(
                    context,
                    "Couldn't open this file — it may no longer be available.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
        PickerViewKind.VIEW_MARKDOWN -> onOpenRoute(
            Screen.MarkdownViewer.createRoute(uri.toString())
        )
    }
}

/**
 * View option for a picked/shared file, by extension first, then MIME.
 * Only PDF and Markdown have in-app viewers; everything else converts.
 */
private fun viewOptionForUri(context: android.content.Context, uri: Uri): PickerViewOption? {
    val name = FileHelper.getFileName(context, uri)
    val ext = name.substringAfterLast('.', "").lowercase()
    val mime = context.contentResolver.getType(uri)?.lowercase().orEmpty()
    return when {
        ext == "pdf" || mime == "application/pdf" -> PickerViewOption(
            label = "View PDF",
            description = "Open in the PDF viewer",
            icon = Icons.Filled.PictureAsPdf,
            kind = PickerViewKind.VIEW_PDF
        )
        ext in listOf("md", "markdown") || mime.contains("markdown") -> PickerViewOption(
            label = "View Markdown",
            description = "Open in the Markdown viewer",
            icon = Icons.Outlined.EditNote,
            kind = PickerViewKind.VIEW_MARKDOWN
        )
        else -> null
    }
}

/** Route that carries the picked URI into the right screen for [toolId]. */
private fun routeForToolWithUri(toolId: String, uri: Uri): String {
    // createRoute() encodes the URI itself — pass it raw.
    val raw = uri.toString()
    return when (toolId) {
        "watermark_pdf" -> Screen.PdfWatermark.createRoute(raw)
        "page_numbers_pdf" -> Screen.PdfPageNumbers.createRoute(raw)
        "compress_pdf" -> Screen.PdfCompress.createRoute(raw)
        "rotate_pdf" -> Screen.PdfRotate.createRoute(raw)
        else -> Screen.ConversionConfig.createRoute(toolId, raw)
    }
}


/**
 * Multi-file route: the config screen splits the uri argument on "|",
 * so multi-file tools get every shared URI. Only tools with
 * [ConversionType.isMultiFileAllowed] are ever offered this route.
 */
private fun routeForToolWithUris(toolId: String, uris: List<Uri>): String {
    if (uris.size == 1) return routeForToolWithUri(toolId, uris.first())
    return Screen.ConversionConfig.createRoute(toolId, uris.joinToString("|") { it.toString() })
}

/**
 * "Pick up where you left off" card: reopens the last-viewed PDF at the
 * exact page the user left off on.
 */
@Composable
private fun ContinueReadingCard(
    lastPdf: LastOpenedPdf,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uri = remember(lastPdf.uri) { runCatching { Uri.parse(lastPdf.uri) }.getOrNull() }
    // Prefer the name stored when the PDF was open; fall back to a live query on IO.
    val fileName by produceState(
        initialValue = lastPdf.displayName.takeIf { it.isNotBlank() } ?: "Document.pdf",
        lastPdf.uri,
        lastPdf.displayName
    ) {
        if (lastPdf.displayName.isBlank() && uri != null) {
            val queried = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching { FileHelper.getFileName(context, uri) }.getOrNull()
            }
            if (!queried.isNullOrBlank()) {
                value = queried
            }
        }
    }
    val relativeTime = remember(lastPdf.timestamp) {
        if (lastPdf.timestamp > 0) TimeUtils.formatRelativeTime(lastPdf.timestamp) else null
    }
    val pageLabel = remember(lastPdf.page, lastPdf.totalPages) {
        if (lastPdf.totalPages > 0) "Page ${lastPdf.page + 1} of ${lastPdf.totalPages}"
        else "Page ${lastPdf.page + 1}"
    }

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription =
                    "Pick up where you left off: $fileName, $pageLabel"
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pick up where you left off",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = fileName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(pageLabel)
                        if (relativeTime != null) append(" • $relativeTime")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "Small Phone", showBackground = true, showSystemUi = true, device = "spec:width=360dp,height=640dp,dpi=480")
@Composable
fun HomeScreenSmallPreview() {
    MorphDropTheme(darkTheme = false) {
        HomeScreenContent(
            searchQuery = "",
            filteredTypes = ConversionType.defaultList,
            favoriteTypes = ConversionType.defaultList.take(2),
            onSearchQueryChange = {},
            onToggleFavorite = {},
            onNavigateToConfig = {},
            onNavigate = {}
        )
    }
}

@Preview(name = "Large Phone", showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun HomeScreenLightPreview() {
    MorphDropTheme(darkTheme = false) {
        HomeScreenContent(
            searchQuery = "",
            filteredTypes = ConversionType.defaultList,
            favoriteTypes = ConversionType.defaultList.take(2),
            onSearchQueryChange = {},
            onToggleFavorite = {},
            onNavigateToConfig = {},
            onNavigate = {}
        )
    }
}

@Preview(name = "Foldable", showBackground = true, showSystemUi = true, device = "spec:width=673dp,height=841dp,dpi=480")
@Composable
fun HomeScreenFoldablePreview() {
    MorphDropTheme(darkTheme = false) {
        HomeScreenContent(
            searchQuery = "",
            filteredTypes = ConversionType.defaultList,
            favoriteTypes = ConversionType.defaultList.take(2),
            onSearchQueryChange = {},
            onToggleFavorite = {},
            onNavigateToConfig = {},
            onNavigate = {}
        )
    }
}

@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, showSystemUi = true, device = Devices.PIXEL_7_PRO)
@Composable
fun HomeScreenDarkPreview() {
    MorphDropTheme(darkTheme = true) {
        HomeScreenContent(
            searchQuery = "",
            filteredTypes = ConversionType.defaultList,
            favoriteTypes = ConversionType.defaultList.take(2),
            onSearchQueryChange = {},
            onToggleFavorite = {},
            onNavigateToConfig = {},
            onNavigate = {}
        )
    }
}
