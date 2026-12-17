package com.opensinglabs.quillpdf.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import com.opensinglabs.quillpdf.ui.components.CompressPdfDialog
import com.opensinglabs.quillpdf.ui.components.PasswordPromptDialog
import androidx.compose.material.icons.filled.Lock
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.opensinglabs.quillpdf.data.model.ReadingMode
import com.opensinglabs.quillpdf.data.model.ToolType
import com.opensinglabs.quillpdf.pdf.PdfEngine
import com.opensinglabs.quillpdf.ui.components.AnnotationCanvas
import com.opensinglabs.quillpdf.ui.components.BugReportDialog
import com.opensinglabs.quillpdf.ui.components.ColorPickerRow
import androidx.compose.material.icons.filled.BugReport
import com.opensinglabs.quillpdf.ui.components.ExportBottomSheet
import com.opensinglabs.quillpdf.ui.components.ReadingModeFilters
import com.opensinglabs.quillpdf.ui.theme.SepiaBackground
import com.opensinglabs.quillpdf.ui.viewmodel.ReaderViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    viewModel: ReaderViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    BackHandler {
        if (uiState.showAiAssistant) {
            viewModel.closeAiAssistant()
        } else {
            onBack()
        }
    }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUserMessage()
        }
    }

    var showExportSheet by remember { mutableStateOf(false) }
    var showThumbnailsSheet by remember { mutableStateOf(false) }
    var showSearchResultsSheet by remember { mutableStateOf(false) }
    var showJumpPageDialog by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showSaveToOriginalConfirm by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showBugReportDialog by remember { mutableStateOf(false) }

    // Zoom & Pan state
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffsetX by remember { mutableFloatStateOf(0f) }
    var panOffsetY by remember { mutableFloatStateOf(0f) }

    // Text Selection state (page index + span index range)
    var selectionPageIndex by remember { mutableStateOf<Int?>(null) }
    var selectionStartSpan by remember { mutableStateOf<Int?>(null) }
    var selectionEndSpan by remember { mutableStateOf<Int?>(null) }
    var isDraggingSelection by remember { mutableStateOf(false) }
    var suppressNextTapClear by remember { mutableStateOf(false) }
    var listCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var selectionCardCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val clearTextSelection = {
        selectionPageIndex = null
        selectionStartSpan = null
        selectionEndSpan = null
        isDraggingSelection = false
        suppressNextTapClear = false
        selectionCardCoordinates = null
    }

    fun isTouchNearSelectionHandle(listOffset: Offset): Boolean {
        val selPage = selectionPageIndex ?: return false
        val startIdx = selectionStartSpan ?: return false
        val endIdx = selectionEndSpan ?: return false
        val listCoords = listCoordinates ?: return false
        val cardCoords = selectionCardCoordinates ?: return false
        if (!listCoords.isAttached || !cardCoords.isAttached) return false
        val spans = uiState.getTextSpansForPage(selPage)
        if (spans.isEmpty()) return false
        val lo = minOf(startIdx, endIdx).coerceIn(0, spans.lastIndex)
        val hi = maxOf(startIdx, endIdx).coerceIn(0, spans.lastIndex)
        val cardPos = cardCoords.localPositionOf(listCoords, listOffset)
        val cardW = cardCoords.size.width.toFloat().coerceAtLeast(1f)
        val cardH = cardCoords.size.height.toFloat().coerceAtLeast(1f)
        val normX = cardPos.x / cardW
        val normY = cardPos.y / cardH
        val distStart = kotlin.math.hypot(normX - spans[lo].normLeft, normY - spans[lo].normBottom)
        val distEnd = kotlin.math.hypot(normX - spans[hi].normRight, normY - spans[hi].normBottom)
        return distStart < 0.09f || distEnd < 0.09f
    }

    val exportSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val thumbnailsSheetState = rememberModalBottomSheetState()
    val searchResultsSheetState = rememberModalBottomSheetState()
    val aiViewModel: com.opensinglabs.quillpdf.ai.AiAssistantViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val aiSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    val verticalLazyListState = rememberLazyListState()

    // Reset zoom, pan, selection, and scroll position when switching to a different document
    LaunchedEffect(uiState.document?.id) {
        zoomScale = 1f
        panOffsetX = 0f
        panOffsetY = 0f
        clearTextSelection()
        if (uiState.document != null) {
            verticalLazyListState.scrollToItem(uiState.currentPageIndex)
        }
    }

    // Clear active text selection when switching to a drawing/editing tool
    LaunchedEffect(uiState.activeTool) {
        if (uiState.activeTool != ToolType.READ && uiState.activeTool != ToolType.SELECT) {
            clearTextSelection()
        }
    }

    // Track scroll position to update current visible page indicator
    LaunchedEffect(verticalLazyListState) {
        snapshotFlow { verticalLazyListState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { pageIdx ->
                viewModel.updateCurrentVisiblePage(pageIdx)
            }
    }

    // Keep AI Assistant continuously synchronized with document text, current page, and OCR extraction when enabled
    LaunchedEffect(uiState.document?.id, uiState.currentPageIndex, uiState.documentText, uiState.isAiFeatureEnabled) {
        if (uiState.isAiFeatureEnabled) {
            val info = viewModel.getDocumentContextInfo()
            if (info.fallbackSnippet.isNotBlank() || info.pagesText.isNotEmpty()) {
                aiViewModel.setDocumentContext(
                    title = info.title,
                    currentPageIndex = info.currentPageIndex,
                    totalPages = info.totalPages,
                    pagesText = info.pagesText,
                    fallbackSnippet = info.fallbackSnippet
                )
            }
        }
    }

    val pageBackground = when (uiState.readingMode) {
        ReadingMode.NORMAL -> Color(0xFFE2E8F0)
        ReadingMode.NIGHT -> Color(0xFF0F172A)
        ReadingMode.SEPIA -> SepiaBackground
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("reader_screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (uiState.isSearchActive) {
                // In-PDF Search Top Bar
                TopAppBar(
                    title = {
                        OutlinedTextField(
                            value = uiState.pdfSearchQuery,
                            onValueChange = { viewModel.setPdfSearchQuery(it) },
                            placeholder = { Text("Search text & notes in PDF...") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("in_pdf_search_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            trailingIcon = {
                                if (uiState.pdfSearchQuery.isNotBlank()) {
                                    IconButton(onClick = { viewModel.setPdfSearchQuery("") }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                                    }
                                }
                            }
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { viewModel.closeSearch() },
                            modifier = Modifier.testTag("close_in_pdf_search_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close search")
                        }
                    },
                    actions = {
                        if (uiState.isSearchingInPdf) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                        } else if (uiState.pdfSearchResults.isNotEmpty()) {
                            Text(
                                text = "${uiState.currentSearchMatchIndex + 1}/${uiState.pdfSearchResults.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = {
                                    val targetPage = viewModel.prevSearchMatch()
                                    if (targetPage != null) {
                                        coroutineScope.launch {
                                            verticalLazyListState.animateScrollToItem(targetPage)
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("prev_search_match_button")
                            ) {
                                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Previous Match")
                            }
                            IconButton(
                                onClick = {
                                    val targetPage = viewModel.nextSearchMatch()
                                    if (targetPage != null) {
                                        coroutineScope.launch {
                                            verticalLazyListState.animateScrollToItem(targetPage)
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("next_search_match_button")
                            ) {
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Next Match")
                            }
                            IconButton(
                                onClick = { showSearchResultsSheet = true },
                                modifier = Modifier.testTag("toggle_search_results_sheet_button")
                            ) {
                                Icon(Icons.Default.FormatListBulleted, contentDescription = "View all matches list")
                            }
                        } else if (uiState.pdfSearchQuery.isNotBlank()) {
                            Text(
                                text = "0 matches",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            } else {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = uiState.document?.title ?: "PDF Reader",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Page ${uiState.currentPageIndex + 1} of ${uiState.totalPages}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clickable { showJumpPageDialog = true }
                                )
                                if (uiState.hasUnsavedChanges) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF16A34A))
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Unsaved Edits",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF16A34A),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("reader_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        // Search in PDF
                        IconButton(
                            onClick = { viewModel.openSearch() },
                            modifier = Modifier.testTag("open_in_pdf_search_button")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Search in PDF")
                        }

                        // Save Button (Non-destructive: saves to database library)
                        Button(
                            onClick = {
                                if (uiState.hasUnsavedChanges) {
                                    viewModel.saveEdits(burnToPdfFile = false)
                                } else {
                                    showSaveToOriginalConfirm = true
                                }
                            },
                            modifier = Modifier
                                .testTag("save_pdf_button")
                                .padding(end = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uiState.hasUnsavedChanges) Color(0xFF16A34A) else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = if (uiState.hasUnsavedChanges) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Save PDF",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (uiState.hasUnsavedChanges) "Save" else "Saved", fontWeight = FontWeight.Bold)
                        }

                        // 3-Dot Overflow Menu for secondary actions (Save to Original, Print, Dark Mode, Compress, Share)
                        Box {
                            IconButton(
                                onClick = { showOverflowMenu = true },
                                modifier = Modifier.testTag("reader_overflow_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More options"
                                )
                            }

                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false }
                            ) {
                                // Save into original PDF file (with confirmation dialog)
                                DropdownMenuItem(
                                    text = { Text("Save into Original PDF File...") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Save,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        showSaveToOriginalConfirm = true
                                    },
                                    modifier = Modifier.testTag("menu_item_save_to_original")
                                )

                                HorizontalDivider()

                                // Compress PDF
                                DropdownMenuItem(
                                    text = { Text("Compress PDF") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        viewModel.setCompressDialogVisible(true)
                                    },
                                    modifier = Modifier.testTag("menu_item_compress_pdf")
                                )

                                // Share & Export
                                DropdownMenuItem(
                                    text = { Text("Share & Export") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        showExportSheet = true
                                    },
                                    modifier = Modifier.testTag("menu_item_share_export")
                                )

                                // Print Document
                                DropdownMenuItem(
                                    text = { Text("Print") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Print,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        viewModel.printCurrentDocument(context)
                                    },
                                    modifier = Modifier.testTag("menu_item_print")
                                )

                                HorizontalDivider()

                                // Reading Mode (Dark Mode / Normal / Sepia)
                                val readingModeLabel = when (uiState.readingMode) {
                                    ReadingMode.NORMAL -> "Dark Mode"
                                    ReadingMode.NIGHT -> "Sepia Mode"
                                    ReadingMode.SEPIA -> "Normal (Day) Mode"
                                }
                                val readingModeIcon = when (uiState.readingMode) {
                                    ReadingMode.NORMAL -> Icons.Default.DarkMode
                                    ReadingMode.NIGHT -> Icons.Default.LightMode
                                    ReadingMode.SEPIA -> Icons.Default.WbSunny
                                }
                                DropdownMenuItem(
                                    text = { Text(readingModeLabel) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = readingModeIcon,
                                            contentDescription = null,
                                            tint = when (uiState.readingMode) {
                                                ReadingMode.NIGHT -> Color(0xFF60A5FA)
                                                ReadingMode.SEPIA -> Color(0xFFF59E0B)
                                                ReadingMode.NORMAL -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        viewModel.cycleReadingMode()
                                    },
                                    modifier = Modifier.testTag("menu_item_reading_mode")
                                )

                                HorizontalDivider()

                                // Experimental AI Assistant Toggle & Quick Launch
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("AI Assistant")
                                                Text(
                                                    text = if (uiState.isAiFeatureEnabled) "Experimental • Enabled" else "Experimental • Tap to enable",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (uiState.isAiFeatureEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Switch(
                                                checked = uiState.isAiFeatureEnabled,
                                                onCheckedChange = { isChecked ->
                                                    viewModel.setAiFeatureEnabled(isChecked)
                                                    if (isChecked) {
                                                        val info = viewModel.getDocumentContextInfo()
                                                        aiViewModel.setDocumentContext(
                                                            title = info.title,
                                                            currentPageIndex = info.currentPageIndex,
                                                            totalPages = info.totalPages,
                                                            pagesText = info.pagesText,
                                                            fallbackSnippet = info.fallbackSnippet
                                                        )
                                                        viewModel.openAiAssistant()
                                                        showOverflowMenu = false
                                                    }
                                                },
                                                modifier = Modifier.testTag("menu_switch_ai_feature")
                                            )
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = "AI Assistant (Experimental)",
                                            tint = if (uiState.isAiFeatureEnabled) com.opensinglabs.quillpdf.ui.theme.OceanBlue else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    onClick = {
                                        if (!uiState.isAiFeatureEnabled) {
                                            viewModel.setAiFeatureEnabled(true)
                                            val info = viewModel.getDocumentContextInfo()
                                            aiViewModel.setDocumentContext(
                                                title = info.title,
                                                currentPageIndex = info.currentPageIndex,
                                                totalPages = info.totalPages,
                                                pagesText = info.pagesText,
                                                fallbackSnippet = info.fallbackSnippet
                                            )
                                            viewModel.openAiAssistant()
                                        } else {
                                            viewModel.openAiAssistant()
                                        }
                                        showOverflowMenu = false
                                    },
                                    modifier = Modifier.testTag("menu_item_ai_feature")
                                )

                                HorizontalDivider()

                                // Report a Bug / Feedback
                                DropdownMenuItem(
                                    text = { Text("Report a Bug / Feedback") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.BugReport,
                                            contentDescription = "Report a Bug",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        showBugReportDialog = true
                                    },
                                    modifier = Modifier.testTag("menu_item_report_bug")
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        bottomBar = {
            // Automatically resizes and gives space to the bottom navigation buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Quick Pen Ink Color Selector Strip (shown when Pen tool is active)
                AnimatedVisibility(
                    visible = uiState.activeTool == ToolType.PEN,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    Surface(
                        tonalElevation = 3.dp,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Brush,
                                    contentDescription = null,
                                    tint = uiState.penColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Pen Ink Color:",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val penSwatches = listOf(
                                    Color(0xFF0F172A) to "Black",
                                    Color(0xFF2563EB) to "Blue",
                                    Color(0xFFDC2626) to "Red",
                                    Color(0xFF16A34A) to "Green",
                                    Color(0xFF9333EA) to "Purple",
                                    Color(0xFFEA580C) to "Orange"
                                )
                                penSwatches.forEach { (swatchColor, label) ->
                                    val isSelected = uiState.penColor == swatchColor
                                    Box(
                                        modifier = Modifier
                                            .size(if (isSelected) 28.dp else 24.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.25f),
                                                shape = CircleShape
                                            )
                                            .clickable { viewModel.setPenColor(swatchColor) }
                                            .testTag("pen_color_${label.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = label,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = { showColorPicker = !showColorPicker },
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("pen_color_expand_palette_button")
                                ) {
                                    Icon(
                                        Icons.Default.Palette,
                                        contentDescription = "More Colors & Thickness",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Color & Stroke Width Picker Drawer (shown for Pen, Highlighter, or Text)
                AnimatedVisibility(
                    visible = showColorPicker && (uiState.activeTool == ToolType.PEN || uiState.activeTool == ToolType.HIGHLIGHTER || uiState.activeTool == ToolType.TEXT),
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    val isHighlighter = uiState.activeTool == ToolType.HIGHLIGHTER
                    ColorPickerRow(
                        selectedColor = if (isHighlighter) uiState.highlighterColor else uiState.penColor,
                        onColorSelected = { color ->
                            if (isHighlighter) {
                                viewModel.setHighlighterColor(color)
                            } else {
                                viewModel.setPenColor(color)
                            }
                        },
                        strokeWidth = uiState.strokeWidth,
                        onStrokeWidthChange = { viewModel.setStrokeWidth(it) },
                        isHighlighter = isHighlighter,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                // Adobe-Style Quick Page Indicator Bar (arrow navigation removed as vertical scroll is active)
                Surface(
                    tonalElevation = 2.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .clickable { showJumpPageDialog = true }
                                .testTag("adobe_page_indicator_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Page ${uiState.currentPageIndex + 1} of ${uiState.totalPages}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clickable { showThumbnailsSheet = true }
                                .testTag("adobe_thumbnails_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.GridView,
                                    contentDescription = "Thumbnails",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Pages Grid",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Annotation Tools Bar (with active ink color display)
                Surface(
                    tonalElevation = 4.dp,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Read / Scroll tool
                        ToolButton(
                            icon = Icons.Default.PanTool,
                            label = "Read",
                            isSelected = uiState.activeTool == ToolType.READ,
                            testTag = "tool_read",
                            onClick = {
                                viewModel.selectTool(ToolType.READ)
                                showColorPicker = false
                            }
                        )

                        // Text Selection & Copy tool
                        ToolButton(
                            icon = Icons.Default.SelectAll,
                            label = "Select",
                            isSelected = uiState.activeTool == ToolType.SELECT,
                            testTag = "tool_select",
                            onClick = {
                                viewModel.selectTool(ToolType.SELECT)
                                showColorPicker = false
                            }
                        )

                        // Pen tool with custom ink color indicator
                        ToolButtonWithColorDot(
                            icon = Icons.Default.Brush,
                            label = "Pen",
                            colorDot = uiState.penColor,
                            isSelected = uiState.activeTool == ToolType.PEN,
                            testTag = "tool_pen",
                            onClick = {
                                if (uiState.activeTool == ToolType.PEN) {
                                    showColorPicker = !showColorPicker
                                } else {
                                    viewModel.selectTool(ToolType.PEN)
                                    showColorPicker = true
                                }
                            }
                        )

                        // Highlighter tool with custom highlight color indicator
                        ToolButtonWithColorDot(
                            icon = Icons.Default.Highlight,
                            label = "Highlight",
                            colorDot = uiState.highlighterColor,
                            isSelected = uiState.activeTool == ToolType.HIGHLIGHTER,
                            testTag = "tool_highlighter",
                            onClick = {
                                if (uiState.activeTool == ToolType.HIGHLIGHTER) {
                                    showColorPicker = !showColorPicker
                                } else {
                                    viewModel.selectTool(ToolType.HIGHLIGHTER)
                                    showColorPicker = true
                                }
                            }
                        )

                        // Text Note tool
                        ToolButton(
                            icon = Icons.Default.TextFields,
                            label = "Text",
                            isSelected = uiState.activeTool == ToolType.TEXT,
                            testTag = "tool_text",
                            onClick = {
                                viewModel.selectTool(ToolType.TEXT)
                                showColorPicker = false
                            }
                        )

                        // Eraser tool
                        ToolButton(
                            icon = Icons.Default.Clear,
                            label = "Eraser",
                            isSelected = uiState.activeTool == ToolType.ERASER,
                            testTag = "tool_eraser",
                            onClick = {
                                viewModel.selectTool(ToolType.ERASER)
                                showColorPicker = false
                            }
                        )

                        // Undo
                        IconButton(
                            onClick = { viewModel.undo() },
                            enabled = uiState.canUndo,
                            modifier = Modifier.testTag("tool_undo")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                        }

                        // Redo
                        IconButton(
                            onClick = { viewModel.redo() },
                            enabled = uiState.canRedo,
                            modifier = Modifier.testTag("tool_redo")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                        }

                        // Clear page
                        IconButton(
                            onClick = { showClearConfirm = true },
                            modifier = Modifier.testTag("tool_clear_page")
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Clear Current Page Annotations")
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (uiState.isAiFeatureEnabled) {
                FloatingActionButton(
                    onClick = {
                        val info = viewModel.getDocumentContextInfo()
                        aiViewModel.setDocumentContext(
                            title = info.title,
                            currentPageIndex = info.currentPageIndex,
                            totalPages = info.totalPages,
                            pagesText = info.pagesText,
                            fallbackSnippet = info.fallbackSnippet
                        )
                        viewModel.openAiAssistant()
                    },
                    containerColor = com.opensinglabs.quillpdf.ui.theme.OceanBlue,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .testTag("ai_assistant_fab")
                        .navigationBarsPadding()
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "PaperInk AI (Experimental - Gemma 4 2B)",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(pageBackground),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.isPasswordRequired) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Password Protected",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "This document is password protected",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Enter the password to view and annotate this PDF.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (uiState.isPageLoading && uiState.document == null) {
                CircularProgressIndicator()
            } else {
                // Continuous Vertical Scrolling List of Pages with Pinch-to-zoom & Pan
                LazyColumn(
                    state = verticalLazyListState,
                    userScrollEnabled = uiState.activeTool != ToolType.SELECT && !isDraggingSelection,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("vertical_pdf_page_list")
                        .graphicsLayer {
                            scaleX = zoomScale
                            scaleY = zoomScale
                            val maxPanX = if (zoomScale > 1f) (zoomScale - 1f) * size.width / 2f else 0f
                            val maxPanY = if (zoomScale > 1f) (zoomScale - 1f) * size.height / 2f else 0f
                            translationX = panOffsetX.coerceIn(-maxPanX, maxPanX)
                            translationY = panOffsetY.coerceIn(-maxPanY, maxPanY)
                        }
                        .pointerInput(uiState.activeTool) {
                            if (uiState.activeTool == ToolType.READ) {
                                detectTapGestures(
                                    onTap = {
                                        if (suppressNextTapClear) {
                                            suppressNextTapClear = false
                                        } else if (selectionPageIndex != null) {
                                            clearTextSelection()
                                        }
                                    },
                                    onDoubleTap = {
                                        if (zoomScale > 1.2f) {
                                            zoomScale = 1f
                                            panOffsetX = 0f
                                            panOffsetY = 0f
                                        } else {
                                            zoomScale = 2.2f
                                        }
                                    }
                                )
                            }
                        }
                        .onGloballyPositioned { listCoordinates = it }
                        .pointerInput(uiState.activeTool) {
                            if (uiState.activeTool == ToolType.READ) {
                                awaitEachGesture {
                                    var isMultiTouch = false
                                    var panAccumulated = Offset.Zero
                                    var hasPassedSlop = false
                                    val touchSlop = viewConfiguration.touchSlop

                                    val firstDown = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                    val isHandleTouch = isTouchNearSelectionHandle(firstDown.position)

                                    do {
                                        // Use PointerEventPass.Initial so we intercept before LazyColumn's
                                        // internal scrollable modifier consumes 1-finger drag when zoomed in.
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val downPointers = event.changes.filter { it.pressed }

                                        if (downPointers.size >= 2) {
                                            isMultiTouch = true
                                            val zoom = event.calculateZoom()
                                            val pan = event.calculatePan()

                                            if (zoom != 1f) {
                                                val newScale = (zoomScale * zoom).coerceIn(1f, 5f)
                                                zoomScale = newScale
                                                if (newScale <= 1f) {
                                                    panOffsetX = 0f
                                                    panOffsetY = 0f
                                                }
                                            }

                                            if (zoomScale > 1f && pan != Offset.Zero) {
                                                // Convert local (scaled) pointer delta back to screen pixels for 1:1 tracking
                                                val screenPanX = pan.x * zoomScale
                                                val screenPanY = pan.y * zoomScale
                                                val maxPanX = (zoomScale - 1f) * size.width / 2f
                                                val maxPanY = (zoomScale - 1f) * size.height / 2f
                                                panOffsetX = (panOffsetX + screenPanX).coerceIn(-maxPanX, maxPanX)
                                                panOffsetY = (panOffsetY + screenPanY).coerceIn(-maxPanY, maxPanY)
                                            }

                                            event.changes.forEach { it.consume() }
                                        } else if (downPointers.size == 1 && !isMultiTouch && !isDraggingSelection && !isHandleTouch && zoomScale > 1.05f) {
                                            // Convert local (scaled) pointer delta to screen pixels so panning matches finger speed 1:1
                                            val pan = event.calculatePan()
                                            val screenPan = pan * zoomScale

                                            if (!hasPassedSlop) {
                                                panAccumulated += screenPan
                                                if (panAccumulated.getDistance() > touchSlop) {
                                                    hasPassedSlop = true
                                                }
                                            }

                                            if (hasPassedSlop && screenPan != Offset.Zero) {
                                                val maxPanX = (zoomScale - 1f) * size.width / 2f
                                                val maxPanY = (zoomScale - 1f) * size.height / 2f

                                                panOffsetX = (panOffsetX + screenPan.x).coerceIn(-maxPanX, maxPanX)

                                                val desiredPanY = panOffsetY + screenPan.y
                                                val clampedPanY = desiredPanY.coerceIn(-maxPanY, maxPanY)
                                                val excessY = desiredPanY - clampedPanY
                                                panOffsetY = clampedPanY

                                                if (excessY != 0f) {
                                                    // Negate excessY: dragging finger UP (negative pan.y -> negative excessY)
                                                    // must pass a positive delta to dispatchRawDelta to scroll forward (down),
                                                    // and divide by zoomScale so list scroll matches 1:1 finger speed.
                                                    verticalLazyListState.dispatchRawDelta(-excessY / zoomScale)
                                                }
                                                event.changes.forEach { it.consume() }
                                            }
                                        }
                                    } while (event.changes.any { it.pressed })
                                }
                            }
                        },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(
                        count = uiState.totalPages,
                        key = { "${uiState.document?.id ?: "doc"}_$it" }
                    ) { pageIdx ->
                        val pageMatches = uiState.getSearchMatchesForPage(pageIdx)
                        val isCurrentMatch = uiState.isSearchActive && uiState.currentMatch?.pageIndex == pageIdx
                        val activeMatchId = if (uiState.isSearchActive) uiState.currentMatch?.matchId else null
                        val pageSpans = uiState.getTextSpansForPage(pageIdx)
                        val selectedRange = if (selectionPageIndex == pageIdx && selectionStartSpan != null && selectionEndSpan != null) {
                            minOf(selectionStartSpan!!, selectionEndSpan!!)..maxOf(selectionStartSpan!!, selectionEndSpan!!)
                        } else null
                        PdfPageCard(
                            documentKey = uiState.document?.id ?: uiState.document?.filePath,
                            pageIndex = pageIdx,
                            readingMode = uiState.readingMode,
                            activeTool = uiState.activeTool,
                            selectedColor = uiState.activeColor,
                            strokeWidthDp = uiState.strokeWidth,
                            strokes = uiState.getStrokesForPage(pageIdx),
                            textNotes = uiState.getTextsForPage(pageIdx),
                            textSpans = pageSpans,
                            selectedSpanRange = selectedRange,
                            searchMatches = pageMatches,
                            activeMatchId = activeMatchId,
                            searchQuery = uiState.pdfSearchQuery,
                            isCurrentSearchMatch = isCurrentMatch,
                            onSelectSearchMatch = { match ->
                                viewModel.jumpToSearchMatchById(match.matchId)
                            },
                            onStartTextSelection = { spanIdx ->
                                selectionPageIndex = pageIdx
                                selectionStartSpan = spanIdx
                                selectionEndSpan = spanIdx
                                isDraggingSelection = true
                                suppressNextTapClear = true
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onUpdateStartTextSelection = { spanIdx ->
                                if (selectionPageIndex == pageIdx && selectionStartSpan != spanIdx) {
                                    selectionStartSpan = spanIdx
                                    suppressNextTapClear = false
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            onUpdateTextSelection = { spanIdx ->
                                if (selectionPageIndex == pageIdx && selectionEndSpan != spanIdx) {
                                    selectionEndSpan = spanIdx
                                    suppressNextTapClear = false
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            onEndTextSelectionDrag = {
                                isDraggingSelection = false
                            },
                            onBeginHandleDrag = {
                                isDraggingSelection = true
                            },
                            onSelectionCardPositioned = { coords ->
                                if (selectionPageIndex == pageIdx) {
                                    selectionCardCoordinates = coords
                                }
                            },
                            onAddStroke = { viewModel.addStroke(pageIdx, it) },
                            onDeleteStroke = { viewModel.deleteStroke(pageIdx, it) },
                            onAddTextNote = { viewModel.addTextNote(pageIdx, it) },
                            onDeleteTextNote = { viewModel.deleteTextNote(pageIdx, it) },
                            onUpdateTextNote = { viewModel.updateTextNote(pageIdx, it) },
                            loadBitmap = { viewModel.getPageBitmap(pageIdx) }
                        )
                    }
                }
            }

            // Floating Text Selection & Copy Action Pill
            val activeSelectionPage = selectionPageIndex
            val activeStart = selectionStartSpan
            val activeEnd = selectionEndSpan
            val selectedSpans = if (activeSelectionPage != null && activeStart != null && activeEnd != null) {
                val spans = uiState.getTextSpansForPage(activeSelectionPage)
                val lo = minOf(activeStart, activeEnd).coerceIn(0, (spans.size - 1).coerceAtLeast(0))
                val hi = maxOf(activeStart, activeEnd).coerceIn(0, (spans.size - 1).coerceAtLeast(0))
                if (spans.isNotEmpty()) spans.subList(lo, hi + 1) else emptyList()
            } else {
                emptyList()
            }
            val selectedText = selectedSpans.joinToString(" ") { it.text.trim() }.trim()

            if (selectedText.isNotEmpty() && activeSelectionPage != null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                        .testTag("text_selection_toolbar")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        TextButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("PDF Text", selectedText))
                                clearTextSelection()
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Copied to clipboard")
                                }
                            },
                            modifier = Modifier.testTag("copy_selected_text_button")
                        ) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = "Copy",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy", fontWeight = FontWeight.SemiBold)
                        }

                        TextButton(
                            onClick = {
                                val pageSpansCount = uiState.getTextSpansForPage(activeSelectionPage).size
                                if (pageSpansCount > 0) {
                                    selectionStartSpan = 0
                                    selectionEndSpan = pageSpansCount - 1
                                }
                            },
                            modifier = Modifier.testTag("select_all_page_text_button")
                        ) {
                            Icon(
                                Icons.Default.SelectAll,
                                contentDescription = "Select All",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Select All")
                        }

                        IconButton(
                            onClick = { clearTextSelection() },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("clear_selection_button")
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Clear selection",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Subtle Automatic OCR Progress Pill (replaces intrusive prompt banner)
            if (uiState.isOcrScanning) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp, bottom = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Recognizing text (${uiState.ocrCurrentPage}/${uiState.totalPages})...",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // Floating Quick Zoom Controller Pill
            ZoomControllerPill(
                zoomScaleProvider = { zoomScale },
                onZoomChange = { newScale ->
                    zoomScale = newScale
                    if (newScale <= 1f) {
                        panOffsetX = 0f
                        panOffsetY = 0f
                    }
                },
                onResetZoom = {
                    zoomScale = 1f
                    panOffsetX = 0f
                    panOffsetY = 0f
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 16.dp)
            )

            // Saving / Exporting Overlay
            if (uiState.isExporting) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                    tonalElevation = 8.dp,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Saving changes to PDF...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }

    // Export Bottom Sheet
    if (showExportSheet) {
        ExportBottomSheet(
            sheetState = exportSheetState,
            docTitle = uiState.document?.title ?: "Document",
            currentPage = uiState.currentPageIndex,
            onDismiss = { showExportSheet = false },
            onPrintClicked = { viewModel.printCurrentDocument(context) },
            onShareOriginalPdf = { viewModel.shareOriginalPdf(context) },
            onShareAnnotatedPdf = { viewModel.shareAnnotatedPdf(context) },
            onExportPageImage = { viewModel.exportCurrentPageImage(context) },
            onCompressClicked = {
                showExportSheet = false
                viewModel.setCompressDialogVisible(true)
            }
        )
    }

    // Thumbnails Grid Sheet
    if (showThumbnailsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showThumbnailsSheet = false },
            sheetState = thumbnailsSheetState,
            modifier = Modifier
                .testTag("thumbnails_bottom_sheet")
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Document Pages (${uiState.totalPages})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 85.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.totalPages) { pIdx ->
                        val isCurrent = pIdx == uiState.currentPageIndex
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (isCurrent) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .height(110.dp)
                                .clickable {
                                    showThumbnailsSheet = false
                                    coroutineScope.launch {
                                        verticalLazyListState.animateScrollToItem(pIdx)
                                    }
                                }
                                .testTag("thumbnail_page_$pIdx")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Page ${pIdx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // PaperInk AI Assistant Bottom Sheet (Gemma 4 2B)
    if (uiState.showAiAssistant) {
        com.opensinglabs.quillpdf.ui.components.AiAssistantBottomSheet(
            viewModel = aiViewModel,
            sheetState = aiSheetState,
            onDismissRequest = { viewModel.closeAiAssistant() }
        )
    }

    // Jump to Page Dialog
    if (showJumpPageDialog) {
        var pageInput by remember { mutableStateOf((uiState.currentPageIndex + 1).toString()) }

        AlertDialog(
            onDismissRequest = { showJumpPageDialog = false },
            title = { Text("Jump to Page") },
            text = {
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { pageInput = it },
                    label = { Text("Page Number (1 - ${uiState.totalPages})") },
                    singleLine = true,
                    modifier = Modifier.testTag("jump_page_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val num = pageInput.toIntOrNull()
                        if (num != null && num in 1..uiState.totalPages) {
                            coroutineScope.launch {
                                verticalLazyListState.animateScrollToItem(num - 1)
                            }
                        }
                        showJumpPageDialog = false
                    },
                    modifier = Modifier.testTag("confirm_jump_page_button")
                ) {
                    Text("Go")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpPageDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Clear Annotations Confirmation Dialog
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear Page Annotations?") },
            text = { Text("Remove all highlights, ink, and notes from Page ${uiState.currentPageIndex + 1}? (You can undo this immediately).") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearPageAnnotations(uiState.currentPageIndex)
                        showClearConfirm = false
                    },
                    modifier = Modifier.testTag("confirm_clear_page_button")
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Bug Report & Feedback Dialog
    if (showBugReportDialog) {
        BugReportDialog(
            onDismiss = { showBugReportDialog = false },
            initialCategory = "PDF Viewer"
        )
    }

    // Save Changes to Original PDF Confirmation Dialog
    if (showSaveToOriginalConfirm) {
        AlertDialog(
            onDismissRequest = { showSaveToOriginalConfirm = false },
            title = { Text("Save Changes to Original PDF?") },
            text = {
                val docTitle = uiState.document?.title ?: "Document"
                Text("This will permanently burn all pen strokes, highlights, and annotations directly into the original PDF file on your device for '$docTitle'.\n\nAre you sure you want to overwrite the original file?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSaveToOriginalConfirm = false
                        viewModel.saveToOriginalPdfConfirmed()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("confirm_save_to_original_button")
                ) {
                    Text("Save & Overwrite")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveToOriginalConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Compress PDF Dialog
    if (uiState.showCompressDialog) {
        CompressPdfDialog(
            docTitle = uiState.document?.title ?: "Document",
            originalSizeBytes = uiState.document?.fileSizeBytes ?: 0L,
            pageCount = uiState.document?.pageCount ?: 1,
            isCompressing = uiState.isCompressing,
            compressionResult = uiState.compressionResult,
            onDismiss = { viewModel.setCompressDialogVisible(false) },
            onCompress = { level, isGrayscale, revertIfLarger -> viewModel.compressDocument(level, isGrayscale, revertIfLarger) },
            onShareResult = { result -> viewModel.shareCompressedPdf(context, result) },
            onExportSave = { result -> viewModel.exportCompressedPdf(result) }
        )
    }

    // Password Prompt Dialog
    if (uiState.isPasswordRequired) {
        PasswordPromptDialog(
            docTitle = uiState.document?.title ?: "Protected PDF",
            errorMessage = uiState.passwordErrorMessage,
            onDismiss = onBack,
            onUnlock = { password ->
                viewModel.unlockDocumentWithPassword(password)
            }
        )
    }
}

@Composable
private fun PdfPageCard(
    documentKey: Any? = null,
    pageIndex: Int,
    readingMode: ReadingMode,
    activeTool: ToolType,
    selectedColor: Color,
    strokeWidthDp: Float,
    strokes: List<com.opensinglabs.quillpdf.data.model.StrokeAnnotation>,
    textNotes: List<com.opensinglabs.quillpdf.data.model.TextAnnotation>,
    textSpans: List<PdfEngine.PositionedTextSpan> = emptyList(),
    selectedSpanRange: IntRange? = null,
    searchMatches: List<com.opensinglabs.quillpdf.data.model.PdfSearchMatch> = emptyList(),
    activeMatchId: Long? = null,
    searchQuery: String = "",
    isCurrentSearchMatch: Boolean = false,
    onSelectSearchMatch: (com.opensinglabs.quillpdf.data.model.PdfSearchMatch) -> Unit = {},
    onStartTextSelection: (Int) -> Unit = {},
    onUpdateStartTextSelection: (Int) -> Unit = {},
    onUpdateTextSelection: (Int) -> Unit = {},
    onEndTextSelectionDrag: () -> Unit = {},
    onBeginHandleDrag: () -> Unit = {},
    onSelectionCardPositioned: (LayoutCoordinates) -> Unit = {},
    onAddStroke: (com.opensinglabs.quillpdf.data.model.StrokeAnnotation) -> Unit,
    onDeleteStroke: (Long) -> Unit,
    onAddTextNote: (com.opensinglabs.quillpdf.data.model.TextAnnotation) -> Unit,
    onDeleteTextNote: (Long) -> Unit,
    onUpdateTextNote: (com.opensinglabs.quillpdf.data.model.TextAnnotation) -> Unit,
    loadBitmap: suspend () -> Bitmap?
) {
    var retryTrigger by remember { mutableStateOf(0) }
    var isLoading by remember(documentKey, pageIndex) { mutableStateOf(true) }
    var pageBitmap by remember(documentKey, pageIndex) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(documentKey, pageIndex, retryTrigger) {
        isLoading = true
        var bmp = loadBitmap()
        // If initial load returned null or recycled bitmap (e.g. during heavy background OCR or rotation),
        // give it a brief grace period to recover from renderer lock contention before showing error
        if (bmp == null || bmp.isRecycled) {
            kotlinx.coroutines.delay(120)
            bmp = loadBitmap()
        }
        pageBitmap = if (bmp != null && !bmp.isRecycled) bmp else null
        isLoading = false
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Search Match Banner if matches exist on this page
        if (searchMatches.isNotEmpty()) {
            val highlightedSnippet = remember(searchMatches, searchQuery) {
                val raw = searchMatches.firstOrNull()?.snippet ?: ""
                buildAnnotatedString {
                    val q = searchQuery.trim().lowercase()
                    if (q.isBlank()) {
                        append(raw)
                    } else {
                        var curr = 0
                        val lower = raw.lowercase()
                        while (curr < raw.length) {
                            val idx = lower.indexOf(q, curr)
                            if (idx < 0) {
                                append(raw.substring(curr))
                                break
                            }
                            append(raw.substring(curr, idx))
                            pushStyle(
                                SpanStyle(
                                    background = Color(0xFFFDE047),
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF78350F)
                                )
                            )
                            append(raw.substring(idx, idx + q.length))
                            pop()
                            curr = idx + q.length
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isCurrentSearchMatch) Color(0xFFFEF3C7) else MaterialTheme.colorScheme.surfaceVariant,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isCurrentSearchMatch) Color(0xFFF59E0B) else Color(0xFFCBD5E1)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { searchMatches.firstOrNull()?.let { onSelectSearchMatch(it) } }
                    .padding(bottom = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = if (isCurrentSearchMatch) Color(0xFFD97706) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("${searchMatches.size} match${if (searchMatches.size > 1) "es" else ""}: \"")
                            append(highlightedSnippet)
                            append("\"")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCurrentSearchMatch) Color(0xFF92400E) else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isCurrentSearchMatch) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Page Header Label
        Surface(
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            color = if (isCurrentSearchMatch) Color(0xFFF59E0B) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
            modifier = Modifier.padding(bottom = 2.dp)
        ) {
            Text(
                text = "Page ${pageIndex + 1}${if (isCurrentSearchMatch) " • Active Search Match" else ""}",
                style = MaterialTheme.typography.labelSmall,
                color = if (isCurrentSearchMatch) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isCurrentSearchMatch) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(4.dp)),
            shape = RoundedCornerShape(4.dp),
            color = Color.White,
            border = if (isCurrentSearchMatch) androidx.compose.foundation.BorderStroke(2.5.dp, Color(0xFFF59E0B)) else null
        ) {
            val bitmap = pageBitmap
            if (bitmap != null) {
                val aspectRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
                var draggingStartHandle by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspectRatio)
                        .testTag("pdf_page_box_$pageIndex")
                        .then(
                            if (selectedSpanRange != null) {
                                Modifier.onGloballyPositioned { onSelectionCardPositioned(it) }
                            } else {
                                Modifier
                            }
                        )
                        .pointerInput(activeTool, textSpans, selectedSpanRange) {
                            if (activeTool == ToolType.SELECT && textSpans.isNotEmpty()) {
                                detectTapGestures(
                                    onTap = { offset ->
                                        val normX = (offset.x / size.width).coerceIn(0f, 1f)
                                        val normY = (offset.y / size.height).coerceIn(0f, 1f)
                                        val hitIdx = findNearestSpanIndex(textSpans, normX, normY)
                                        if (hitIdx != null) {
                                            onStartTextSelection(hitIdx)
                                            onEndTextSelectionDrag()
                                        }
                                    }
                                )
                            }
                        }
                        .pointerInput(activeTool, textSpans, selectedSpanRange) {
                            if (activeTool == ToolType.SELECT && textSpans.isNotEmpty()) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        val normX = (offset.x / size.width).coerceIn(0f, 1f)
                                        val normY = (offset.y / size.height).coerceIn(0f, 1f)
                                        // Check if grabbing near the Start handle vs End handle vs starting fresh selection
                                        val range = selectedSpanRange
                                        if (range != null) {
                                            val startSpan = textSpans[range.first.coerceIn(0, textSpans.lastIndex)]
                                            val endSpan = textSpans[range.last.coerceIn(0, textSpans.lastIndex)]
                                            val distStart = kotlin.math.hypot(normX - startSpan.normLeft, normY - startSpan.normBottom)
                                            val distEnd = kotlin.math.hypot(normX - endSpan.normRight, normY - endSpan.normBottom)
                                            if (distStart < 0.08f && distStart <= distEnd) {
                                                draggingStartHandle = true
                                                return@detectDragGestures
                                            } else if (distEnd < 0.08f) {
                                                draggingStartHandle = false
                                                return@detectDragGestures
                                            }
                                        }
                                        draggingStartHandle = false
                                        val hitIdx = findNearestSpanIndex(textSpans, normX, normY)
                                        if (hitIdx != null) {
                                            onStartTextSelection(hitIdx)
                                        }
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val normX = (change.position.x / size.width).coerceIn(0f, 1f)
                                        val normY = (change.position.y / size.height).coerceIn(0f, 1f)
                                        val hitIdx = findNearestSpanIndex(textSpans, normX, normY, maxDistance = 0.30f)
                                        if (hitIdx != null) {
                                            if (draggingStartHandle) {
                                                onUpdateStartTextSelection(hitIdx)
                                            } else {
                                                onUpdateTextSelection(hitIdx)
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        draggingStartHandle = false
                                        onEndTextSelectionDrag()
                                    },
                                    onDragCancel = {
                                        draggingStartHandle = false
                                        onEndTextSelectionDrag()
                                    }
                                )
                            } else if (activeTool == ToolType.READ && textSpans.isNotEmpty()) {
                                if (selectedSpanRange != null) {
                                    // Allow dragging start or end selection handles in READ mode without scrolling the PDF
                                    var activeHandleDrag = false
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            val normX = (offset.x / size.width).coerceIn(0f, 1f)
                                            val normY = (offset.y / size.height).coerceIn(0f, 1f)
                                            val startSpan = textSpans[selectedSpanRange.first.coerceIn(0, textSpans.lastIndex)]
                                            val endSpan = textSpans[selectedSpanRange.last.coerceIn(0, textSpans.lastIndex)]
                                            val distStart = kotlin.math.hypot(normX - startSpan.normLeft, normY - startSpan.normBottom)
                                            val distEnd = kotlin.math.hypot(normX - endSpan.normRight, normY - endSpan.normBottom)
                                            if (distStart < 0.09f && distStart <= distEnd) {
                                                draggingStartHandle = true
                                                activeHandleDrag = true
                                                onBeginHandleDrag()
                                            } else if (distEnd < 0.09f) {
                                                draggingStartHandle = false
                                                activeHandleDrag = true
                                                onBeginHandleDrag()
                                            } else {
                                                activeHandleDrag = false
                                            }
                                        },
                                        onDrag = { change, _ ->
                                            if (!activeHandleDrag) return@detectDragGestures
                                            change.consume()
                                            val normX = (change.position.x / size.width).coerceIn(0f, 1f)
                                            val normY = (change.position.y / size.height).coerceIn(0f, 1f)
                                            val hitIdx = findNearestSpanIndex(textSpans, normX, normY, maxDistance = 0.30f)
                                            if (hitIdx != null) {
                                                if (draggingStartHandle) {
                                                    onUpdateStartTextSelection(hitIdx)
                                                } else {
                                                    onUpdateTextSelection(hitIdx)
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            activeHandleDrag = false
                                            draggingStartHandle = false
                                            onEndTextSelectionDrag()
                                        },
                                        onDragCancel = {
                                            activeHandleDrag = false
                                            draggingStartHandle = false
                                            onEndTextSelectionDrag()
                                        }
                                    )
                                } else {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = { offset ->
                                            draggingStartHandle = false
                                            val normX = (offset.x / size.width).coerceIn(0f, 1f)
                                            val normY = (offset.y / size.height).coerceIn(0f, 1f)
                                            val hitIdx = findNearestSpanIndex(textSpans, normX, normY)
                                            if (hitIdx != null) {
                                                onStartTextSelection(hitIdx)
                                            }
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val normX = (change.position.x / size.width).coerceIn(0f, 1f)
                                            val normY = (change.position.y / size.height).coerceIn(0f, 1f)
                                            val hitIdx = findNearestSpanIndex(textSpans, normX, normY, maxDistance = 0.30f)
                                            if (hitIdx != null) {
                                                onUpdateTextSelection(hitIdx)
                                            }
                                        },
                                        onDragEnd = { onEndTextSelectionDrag() },
                                        onDragCancel = { onEndTextSelectionDrag() }
                                    )
                                }
                            }
                        }
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "PDF Page ${pageIndex + 1}",
                        modifier = Modifier.fillMaxSize(),
                        colorFilter = ReadingModeFilters.getColorFilter(readingMode)
                    )

                    // Text Selection Highlight Overlay + Start/End Teardrop Handles
                    if (selectedSpanRange != null && textSpans.isNotEmpty()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val canvasW = size.width
                            val canvasH = size.height
                            val lo = selectedSpanRange.first.coerceIn(0, textSpans.lastIndex)
                            val hi = selectedSpanRange.last.coerceIn(0, textSpans.lastIndex)
                            val highlightColor = Color(0xFF2563EB).copy(alpha = 0.28f)
                            val handleColor = Color(0xFF2563EB)

                            for (idx in lo..hi) {
                                val span = textSpans[idx]
                                val left = span.normLeft * canvasW
                                val top = span.normTop * canvasH
                                val w = ((span.normRight - span.normLeft) * canvasW).coerceAtLeast(10f)
                                val h = ((span.normBottom - span.normTop) * canvasH).coerceAtLeast(12f)
                                drawRoundRect(
                                    color = highlightColor,
                                    topLeft = Offset(left, top),
                                    size = Size(w, h),
                                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                                )
                            }

                            // Draw Start Handle (vertical stem + anchor circle at bottom-left)
                            val firstSpan = textSpans[lo]
                            val startX = firstSpan.normLeft * canvasW
                            val startTopY = firstSpan.normTop * canvasH
                            val startBotY = firstSpan.normBottom * canvasH
                            val handleRadius = 7.dp.toPx()
                            val strokeW = 2.dp.toPx()
                            drawLine(
                                color = handleColor,
                                start = Offset(startX, startTopY),
                                end = Offset(startX, startBotY + handleRadius),
                                strokeWidth = strokeW
                            )
                            drawCircle(
                                color = handleColor,
                                radius = handleRadius,
                                center = Offset(startX - handleRadius * 0.45f, startBotY + handleRadius * 1.15f)
                            )

                            // Draw End Handle (vertical stem + anchor circle at bottom-right)
                            val lastSpan = textSpans[hi]
                            val endX = lastSpan.normRight * canvasW
                            val endTopY = lastSpan.normTop * canvasH
                            val endBotY = lastSpan.normBottom * canvasH
                            drawLine(
                                color = handleColor,
                                start = Offset(endX, endTopY),
                                end = Offset(endX, endBotY + handleRadius),
                                strokeWidth = strokeW
                            )
                            drawCircle(
                                color = handleColor,
                                radius = handleRadius,
                                center = Offset(endX + handleRadius * 0.45f, endBotY + handleRadius * 1.15f)
                            )
                        }
                    }

                    // Search Highlight Layer on PDF Page
                    if (searchMatches.isNotEmpty()) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(searchMatches) {
                                    detectTapGestures { offset ->
                                        val normX = offset.x / size.width
                                        val normY = offset.y / size.height
                                        val clicked = searchMatches.firstOrNull { m ->
                                            m.rects.any { r ->
                                                normX in (r.left - 0.04f)..(r.right + 0.04f) &&
                                                normY in (r.top - 0.04f)..(r.bottom + 0.04f)
                                            }
                                        }
                                        if (clicked != null) {
                                            onSelectSearchMatch(clicked)
                                        }
                                    }
                                }
                        ) {
                            val canvasW = size.width
                            val canvasH = size.height

                            for (match in searchMatches) {
                                val isActive = match.matchId == activeMatchId
                                val fillColor = if (isActive) Color(0xFFF59E0B).copy(alpha = 0.55f) else Color(0xFFFFEB3B).copy(alpha = 0.40f)
                                val strokeColor = if (isActive) Color(0xFFD97706) else Color(0xFFF59E0B).copy(alpha = 0.70f)
                                val strokeWidthPx = if (isActive) 2.5.dp.toPx() else 1.2.dp.toPx()

                                for (rect in match.rects) {
                                    val left = rect.left * canvasW
                                    val top = rect.top * canvasH
                                    val right = rect.right * canvasW
                                    val bottom = rect.bottom * canvasH
                                    val w = (right - left).coerceAtLeast(14f)
                                    val h = (bottom - top).coerceAtLeast(12f)

                                    drawRoundRect(
                                        color = fillColor,
                                        topLeft = androidx.compose.ui.geometry.Offset(left, top),
                                        size = androidx.compose.ui.geometry.Size(w, h),
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                    )
                                    drawRoundRect(
                                        color = strokeColor,
                                        topLeft = androidx.compose.ui.geometry.Offset(left, top),
                                        size = androidx.compose.ui.geometry.Size(w, h),
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidthPx)
                                    )
                                }
                            }
                        }
                    }

                    // Interactive Drawing & Annotation Layer for this page
                    AnnotationCanvas(
                        toolType = activeTool,
                        selectedColor = selectedColor,
                        strokeWidthDp = strokeWidthDp,
                        strokes = strokes,
                        textNotes = textNotes,
                        onAddStroke = onAddStroke,
                        onDeleteStroke = onDeleteStroke,
                        onAddTextNote = onAddTextNote,
                        onDeleteTextNote = onDeleteTextNote,
                        onUpdateTextNote = onUpdateTextNote,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(480.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp), strokeWidth = 2.5.dp)
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Retry loading page",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { retryTrigger++ }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Page ${pageIndex + 1} could not be rendered",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(onClick = { retryTrigger++ }) {
                            Text("Tap to Retry")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun ToolButtonWithColorDot(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    colorDot: Color,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp))
                // Color indicator dot
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colorDot)
                        .border(
                            1.dp,
                            if (isSelected) Color.White else Color.Black.copy(alpha = 0.3f),
                            CircleShape
                        )
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

private fun findNearestSpanIndex(
    spans: List<PdfEngine.PositionedTextSpan>,
    normX: Float,
    normY: Float,
    maxDistance: Float = 0.14f
): Int? {
    if (spans.isEmpty()) return null
    // Direct hit check with generous touch padding
    val padX = 0.02f
    val padY = 0.025f
    spans.forEachIndexed { index, span ->
        if (normX in (span.normLeft - padX)..(span.normRight + padX) &&
            normY in (span.normTop - padY)..(span.normBottom + padY)
        ) {
            return index
        }
    }
    // Nearest span fallback within maxDistance
    var bestIdx: Int? = null
    var bestDist = maxDistance
    spans.forEachIndexed { index, span ->
        val cx = (span.normLeft + span.normRight) * 0.5f
        val cy = (span.normTop + span.normBottom) * 0.5f
        val dist = kotlin.math.hypot(normX - cx, normY - cy)
        if (dist < bestDist) {
            bestDist = dist
            bestIdx = index
        }
    }
    return bestIdx
}

@Composable
private fun ZoomControllerPill(
    zoomScaleProvider: () -> Float,
    onZoomChange: (Float) -> Unit,
    onResetZoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentScale = zoomScaleProvider()
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        ),
        modifier = modifier.testTag("zoom_controller_pill")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            IconButton(
                onClick = {
                    val newScale = (zoomScaleProvider() - 0.25f).coerceIn(1f, 4f)
                    onZoomChange(newScale)
                },
                enabled = currentScale > 1f,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("zoom_out_button")
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Zoom Out", modifier = Modifier.size(18.dp))
            }

            Text(
                text = "${(currentScale * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (currentScale > 1f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .clickable { onResetZoom() }
                    .padding(horizontal = 6.dp)
                    .testTag("zoom_reset_button")
            )

            IconButton(
                onClick = {
                    val newScale = (zoomScaleProvider() + 0.25f).coerceIn(1f, 4f)
                    onZoomChange(newScale)
                },
                enabled = currentScale < 4f,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("zoom_in_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Zoom In", modifier = Modifier.size(18.dp))
            }
        }
    }
}
