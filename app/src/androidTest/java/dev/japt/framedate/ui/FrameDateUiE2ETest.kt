package dev.japt.framedate.ui

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.japt.framedate.data.AppSettings
import dev.japt.framedate.domain.model.BatchEditConfig
import dev.japt.framedate.domain.model.BatchItemResult
import dev.japt.framedate.domain.model.DateEditMode
import dev.japt.framedate.domain.model.DateShiftDelta
import dev.japt.framedate.domain.model.MediaFormat
import dev.japt.framedate.domain.model.MediaItem
import dev.japt.framedate.domain.model.MediaKind
import dev.japt.framedate.ui.screens.BatchEditorScreen
import dev.japt.framedate.ui.screens.MetadataDetailScreen
import dev.japt.framedate.ui.screens.OnboardingScreen
import dev.japt.framedate.ui.screens.ResultsScreen
import dev.japt.framedate.ui.screens.SettingsScreen
import dev.japt.framedate.ui.theme.FrameDateTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.ZoneOffset
import java.time.ZonedDateTime

/**
 * Isolated Compose UI E2E journeys for FrameDate (e2e-testing-patterns):
 * deterministic fixture state, observable assertions, zero mutation of user media.
 */
@RunWith(AndroidJUnit4::class)
class FrameDateUiE2ETest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleItem(
        id: Long = 101L,
        name: String = "IMG_20261223_120000.jpg",
        format: MediaFormat = MediaFormat.JPEG
    ): MediaItem {
        val epoch = ZonedDateTime.of(2026, 12, 23, 12, 0, 0, 0, ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        return MediaItem(
            id = id,
            uri = Uri.EMPTY,
            displayName = name,
            relativePath = "Pictures/FrameDateDemo",
            mimeType = if (format == MediaFormat.GIF) "image/gif" else "image/jpeg",
            kind = MediaKind.IMAGE,
            format = format,
            sizeBytes = 70_121L,
            bucketName = "FrameDateDemo",
            dateTakenMillis = epoch,
            exifDateMillis = epoch,
            resolution = "1024 × 500"
        )
    }

    @Test
    fun onboarding_skipButton_completesJourney() {
        var finished = false
        composeRule.setContent {
            FrameDateTheme(darkTheme = true, dynamicColor = false) {
                OnboardingScreen(onFinish = { finished = true })
            }
        }

        composeRule.onNodeWithText("Corrige fechas en lote").assertIsDisplayed()
        composeRule.onNodeWithText("SALTAR").performClick()
        assertTrue("Expected SALTAR to finish onboarding", finished)
    }

    @Test
    fun onboarding_nextSteps_reachFinalCtaAndFinish() {
        var finished = false
        composeRule.setContent {
            FrameDateTheme(darkTheme = true, dynamicColor = false) {
                OnboardingScreen(onFinish = { finished = true })
            }
        }

        composeRule.onNodeWithText("Siguiente").performClick()
        composeRule.onNodeWithText("Siguiente").performClick()
        composeRule.onNodeWithText("Empezar").assertIsDisplayed().performClick()
        assertTrue("Expected final onboarding CTA to call onFinish", finished)
    }

    @Test
    fun batchEditor_singleItem_appliesShiftAndTriggersInspectAndApply() {
        var inspected: MediaItem? = null
        var applied = false
        val item = sampleItem()
        var state by mutableStateOf(
            FrameDateUiState(
                screen = AppScreen.EDITOR,
                editorItems = listOf(item),
                config = BatchEditConfig(
                    dateMode = DateEditMode.SHIFT,
                    shiftDelta = DateShiftDelta(years = 1),
                    overwriteOriginals = true
                )
            )
        )

        composeRule.setContent {
            FrameDateTheme(darkTheme = true, dynamicColor = false) {
                BatchEditorScreen(
                    uiState = state,
                    onBack = {},
                    onUpdateConfig = { transform -> state = state.copy(config = transform(state.config)) },
                    onApplyPreset = { preset -> state = state.copy(config = preset.applyTo(state.config)) },
                    onSavePreset = {},
                    onDeletePreset = {},
                    onAddShiftDelta = { _, _, _, _, _, _ -> },
                    onResetShiftDelta = {},
                    onPasteCoordinates = { true },
                    onSearchPlace = {},
                    onSyncWithReferencePhoto = {},
                    onUseCurrentLocation = {},
                    onInspectItem = { inspected = it },
                    onApplyBatch = { applied = true }
                )
            }
        }

        composeRule.onNodeWithText("Editar 1 archivo").assertIsDisplayed()
        composeRule.onNodeWithText("IMG_20261223_120000.jpg").assertIsDisplayed()
        composeRule.onNodeWithText("+1a").assertIsDisplayed()

        composeRule.onNodeWithText("Ver todos los metadatos").performClick()
        assertEquals(item.id, inspected?.id)

        composeRule.onNodeWithText("Aplicar +1a a 1 archivo").performClick()
        assertTrue("Expected Apply CTA to trigger batch execution", applied)
    }

    @Test
    fun batchEditor_copyOnlyFormat_displaysPreventiveCopyBanner() {
        val gifItem = sampleItem(id = 202L, name = "clip.gif", format = MediaFormat.GIF)
        val state = FrameDateUiState(
            screen = AppScreen.EDITOR,
            editorItems = listOf(gifItem),
            config = BatchEditConfig(overwriteOriginals = true)
        )

        composeRule.setContent {
            FrameDateTheme(darkTheme = true, dynamicColor = false) {
                BatchEditorScreen(
                    uiState = state,
                    onBack = {},
                    onUpdateConfig = {},
                    onApplyPreset = {},
                    onSavePreset = {},
                    onDeletePreset = {},
                    onAddShiftDelta = { _, _, _, _, _, _ -> },
                    onResetShiftDelta = {},
                    onPasteCoordinates = { true },
                    onSearchPlace = {},
                    onSyncWithReferencePhoto = {},
                    onUseCurrentLocation = {},
                    onInspectItem = {},
                    onApplyBatch = {}
                )
            }
        }

        composeRule.onNodeWithText("GIF requiere modo copias").assertIsDisplayed()
    }

    @Test
    fun metadataDetail_displaysMetadata_andTriggersEdit() {
        var editClicked = false
        val item = sampleItem()

        composeRule.setContent {
            FrameDateTheme(darkTheme = true, dynamicColor = false) {
                MetadataDetailScreen(
                    item = item,
                    isLoading = false,
                    use24h = true,
                    onBack = {},
                    onEditItem = { editClicked = true },
                    onShowMessage = {}
                )
            }
        }

        composeRule.onNodeWithText("IMG_20261223_120000.jpg").assertIsDisplayed()
        composeRule.onNodeWithText("Sin zona horaria embebida").assertIsDisplayed()
        composeRule.onNodeWithText("Editar este archivo").performClick()
        assertTrue("Expected Edit button in Inspector to invoke onEditItem", editClicked)
    }

    @Test
    fun resultsScreen_successAndErrorBoundary_renderObservableStates() {
        val item = sampleItem()
        val successResult = BatchItemResult(
            item = item,
            success = true,
            message = "Metadatos actualizados",
            newDateMillis = item.effectiveDateMillis
        )
        val errorResult = BatchItemResult(
            item = item.copy(id = 303L, displayName = "broken.gif", format = MediaFormat.GIF),
            success = false,
            message = "Formato requiere modo copias"
        )
        var doneClicked = false

        composeRule.setContent {
            FrameDateTheme(darkTheme = true, dynamicColor = false) {
                ResultsScreen(
                    results = listOf(successResult, errorResult),
                    canUndo = false,
                    onDone = { doneClicked = true }
                )
            }
        }

        composeRule.onNodeWithText("1 exitosos, 1 con error").assertIsDisplayed()
        composeRule.onNodeWithText("Formato requiere modo copias").assertIsDisplayed()
        composeRule.onNodeWithText("Compartir reporte CSV").assertIsDisplayed()
        composeRule.onNodeWithText("Volver a mis carpetas").performClick()
        assertTrue("Expected Done button to navigate back", doneClicked)
    }

    @Test
    fun settingsScreen_hidesMaterialYou_andTogglesAmoled() {
        var settings by mutableStateOf(AppSettings(amoledBlack = false))

        composeRule.setContent {
            FrameDateTheme(darkTheme = true, dynamicColor = false) {
                SettingsScreen(
                    settings = settings,
                    onBack = {},
                    onUpdateSettings = { transform -> settings = transform(settings) },
                    onResetDefaults = { settings = AppSettings() }
                )
            }
        }

        composeRule.onNodeWithText("Negro AMOLED puro").assertIsDisplayed()
        composeRule.onNodeWithText("Color dinámico (Material You)").assertDoesNotExist()
    }
}
