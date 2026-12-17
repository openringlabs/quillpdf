package com.opensinglabs.quillpdf

import android.app.Application
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import com.opensinglabs.quillpdf.data.local.PaperInkDatabase
import com.opensinglabs.quillpdf.data.model.DocumentEntity
import com.opensinglabs.quillpdf.pdf.PdfEngine
import com.opensinglabs.quillpdf.testing.ShadowPdfDocument
import com.opensinglabs.quillpdf.testing.ShadowPdfRenderer
import com.opensinglabs.quillpdf.testing.ShadowPdfRendererPage
import com.opensinglabs.quillpdf.ui.screens.ReaderScreen
import com.opensinglabs.quillpdf.ui.theme.MyApplicationTheme
import com.opensinglabs.quillpdf.ui.viewmodel.ReaderViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [34],
    qualifiers = "w411dp-h915dp",
    shadows = [
        ShadowPdfDocument::class,
        ShadowPdfRenderer::class,
        ShadowPdfRendererPage::class
    ]
)
class ReaderGestureUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var application: Application
    private lateinit var viewModel: ReaderViewModel
    private var docId: Long = 0L

    @Before
    fun setUp() {
        application = ApplicationProvider.getApplicationContext()
        PdfEngine.init(application)

        val sampleFile = File(application.cacheDir, "gesture_test_sample.pdf")
        if (!sampleFile.exists()) {
            sampleFile.writeText("%PDF-1.4\n%test\n%%EOF\n")
        }

        val db = PaperInkDatabase.getDatabase(application)
        runBlocking {
            docId = db.paperInkDao().insertDocument(
                DocumentEntity(
                    title = "Gesture Test PDF",
                    fileName = "gesture_test_sample.pdf",
                    filePath = sampleFile.absolutePath,
                    pageCount = 8,
                    fileSizeBytes = 1024L,
                    currentPage = 0,
                    isImageBased = false
                )
            )
        }

        viewModel = ReaderViewModel(application)
        viewModel.loadDocument(docId)
    }

    private fun launchReaderScreen() {
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                ReaderScreen(
                    viewModel = viewModel,
                    onBack = {}
                )
            }
        }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.document != null
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun readerScreen_lookAndFeel_displaysReaderListAndZoomControls() {
        launchReaderScreen()

        composeTestRule.onNodeWithTag("vertical_pdf_page_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("zoom_controller_pill").assertIsDisplayed()
        composeTestRule.onNodeWithTag("zoom_reset_button")
            .assertIsDisplayed()
            .assertTextEquals("100%")
        composeTestRule.onNodeWithTag("zoom_out_button").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("zoom_in_button").assertIsEnabled()
    }

    @Test
    fun readerScreen_zoomPillButtons_updateZoomPercentCorrectly() {
        launchReaderScreen()

        composeTestRule.onNodeWithTag("zoom_in_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("zoom_reset_button").assertTextEquals("125%")
        composeTestRule.onNodeWithTag("zoom_out_button").assertIsEnabled()

        composeTestRule.onNodeWithTag("zoom_reset_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("zoom_reset_button").assertTextEquals("100%")
    }

    @Test
    fun readerScreen_doubleTap_togglesZoomBetween100And220Percent() {
        launchReaderScreen()

        composeTestRule.onNodeWithTag("vertical_pdf_page_list").performTouchInput {
            doubleClick(center)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("zoom_reset_button").assertTextEquals("220%")

        composeTestRule.onNodeWithTag("vertical_pdf_page_list").performTouchInput {
            doubleClick(center)
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("zoom_reset_button").assertTextEquals("100%")
    }

    @Test
    fun readerScreen_pinchToZoom_increasesZoomAbove100Percent() {
        launchReaderScreen()

        composeTestRule.onNodeWithTag("vertical_pdf_page_list").performTouchInput {
            val c = center
            pinch(
                start0 = c + Offset(-30f, 0f),
                end0 = c + Offset(-200f, 0f),
                start1 = c + Offset(30f, 0f),
                end1 = c + Offset(200f, 0f)
            )
        }
        composeTestRule.waitForIdle()

        // Verify zoom pill no longer says 100%
        val node = composeTestRule.onNodeWithTag("zoom_reset_button").fetchSemanticsNode()
        val text = node.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }
            .joinToString("") { it.text }
        val percent = text.removeSuffix("%").toIntOrNull() ?: 100
        assertTrue("Pinch outward must zoom above 100%, was $text", percent > 100)
    }

    @Test
    fun readerScreen_unzoomedSwipeUp_scrollsForward() {
        launchReaderScreen()
        val initialPage = viewModel.uiState.value.currentPageIndex

        repeat(3) {
            composeTestRule.onNodeWithTag("vertical_pdf_page_list").performTouchInput {
                swipeUp(startY = bottom * 0.8f, endY = top + (bottom * 0.1f))
            }
            composeTestRule.waitForIdle()
        }

        assertTrue(
            "Swiping up while unzoomed must scroll forward from page $initialPage, got ${viewModel.uiState.value.currentPageIndex}",
            viewModel.uiState.value.currentPageIndex > initialPage
        )
    }

    @Test
    fun readerScreen_zoomedSingleFingerSwipeUp_pansAndScrollsForwardNeverOpposite() {
        launchReaderScreen()

        // Zoom in to 225% via zoom_in_button (100% -> 225%)
        repeat(5) {
            composeTestRule.onNodeWithTag("zoom_in_button").performClick()
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("zoom_reset_button").assertTextEquals("225%")

        val pageAfterZoom = viewModel.uiState.value.currentPageIndex

        // Swipe up repeatedly: first pans to bottom of zoomed viewport, then scrolls LazyColumn forward
        repeat(6) {
            composeTestRule.onNodeWithTag("vertical_pdf_page_list").performTouchInput {
                swipeUp(startY = bottom * 0.8f, endY = bottom * 0.2f)
            }
            composeTestRule.waitForIdle()
        }

        val pageAfterSwipeUp = viewModel.uiState.value.currentPageIndex
        assertTrue(
            "Swiping up when zoomed must pan and scroll forward (expected > $pageAfterZoom, got $pageAfterSwipeUp)",
            pageAfterSwipeUp > pageAfterZoom
        )

        // Now swipe down repeatedly and verify it scrolls backward (not stuck or inverted)
        repeat(6) {
            composeTestRule.onNodeWithTag("vertical_pdf_page_list").performTouchInput {
                swipeDown(startY = bottom * 0.2f, endY = bottom * 0.8f)
            }
            composeTestRule.waitForIdle()
        }

        val pageAfterSwipeDown = viewModel.uiState.value.currentPageIndex
        assertTrue(
            "Swiping down when zoomed must scroll backward (expected < $pageAfterSwipeUp, got $pageAfterSwipeDown)",
            pageAfterSwipeDown < pageAfterSwipeUp
        )
    }

    @Test
    fun readerScreen_longPressTextSelection_copiesSelectedTextToClipboard() {
        val sampleFile = File(application.cacheDir, "gesture_test_sample.pdf")
        PdfEngine.setExtractedPageData(
            sampleFile.absolutePath,
            mapOf(
                0 to PdfEngine.ExtractedPageData(
                    fullText = "Hello PaperInk",
                    spans = listOf(
                        PdfEngine.PositionedTextSpan("Hello", 0.1f, 0.2f, 0.4f, 0.3f),
                        PdfEngine.PositionedTextSpan("PaperInk", 0.45f, 0.2f, 0.85f, 0.3f)
                    )
                )
            )
        )
        viewModel.loadDocument(docId)
        launchReaderScreen()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.getTextSpansForPage(0).isNotEmpty() &&
                composeTestRule
                    .onAllNodes(androidx.compose.ui.test.hasTestTag("pdf_page_box_0"))
                    .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitForIdle()

        // Switch to Select tool and drag across "Hello" -> "PaperInk", then Copy
        composeTestRule.onNodeWithTag("tool_select").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pdf_page_box_0").performTouchInput {
            swipe(
                start = Offset(width * 0.25f, height * 0.25f),
                end = Offset(width * 0.65f, height * 0.25f),
                durationMillis = 200
            )
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("text_selection_toolbar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("select_all_page_text_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("copy_selected_text_button").performClick()
        composeTestRule.waitForIdle()

        val clipboard = application.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val copied = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
        org.junit.Assert.assertEquals("Hello PaperInk", copied)
    }

    @Test
    fun readerScreen_overflowExportSheet_displaysSimpleSharePdfOption() {
        launchReaderScreen()

        composeTestRule.onNodeWithTag("reader_overflow_menu_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("menu_item_share_export").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("export_bottom_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("export_option_share_original").assertIsDisplayed()
        composeTestRule.onNodeWithTag("export_option_share_pdf").assertIsDisplayed()
    }
}
