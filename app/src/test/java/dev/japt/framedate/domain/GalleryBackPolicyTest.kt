package dev.japt.framedate.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class GalleryBackPolicyTest {

    @Test
    fun `selection has highest back priority over search and folder`() {
        assertEquals(
            GalleryBackAction.CLEAR_SELECTION,
            GalleryBackPolicy.resolve(
                hasSelection = true,
                isSearchOpen = true,
                searchQuery = "Boda",
                openedFolderPath = "DCIM/Camera"
            )
        )
    }

    @Test
    fun `search has priority over opened folder when nothing is selected`() {
        assertEquals(
            GalleryBackAction.CLOSE_SEARCH,
            GalleryBackPolicy.resolve(
                hasSelection = false,
                isSearchOpen = true,
                searchQuery = "",
                openedFolderPath = "DCIM/Camera"
            )
        )
        assertEquals(
            GalleryBackAction.CLOSE_SEARCH,
            GalleryBackPolicy.resolve(
                hasSelection = false,
                isSearchOpen = false,
                searchQuery = "WA0001",
                openedFolderPath = "DCIM/Camera"
            )
        )
    }

    @Test
    fun `closes opened folder when no selection and no search`() {
        assertEquals(
            GalleryBackAction.CLOSE_FOLDER,
            GalleryBackPolicy.resolve(
                hasSelection = false,
                isSearchOpen = false,
                searchQuery = "",
                openedFolderPath = "Pictures/FrameDate_Demo"
            )
        )
    }

    @Test
    fun `exits app on root gallery with clean state`() {
        assertEquals(
            GalleryBackAction.EXIT_APP,
            GalleryBackPolicy.resolve(
                hasSelection = false,
                isSearchOpen = false,
                searchQuery = "",
                openedFolderPath = null
            )
        )
    }
}
