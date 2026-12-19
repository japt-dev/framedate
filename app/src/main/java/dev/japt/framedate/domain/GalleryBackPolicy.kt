package dev.japt.framedate.domain

enum class GalleryBackAction {
    CLEAR_SELECTION,
    CLOSE_SEARCH,
    CLOSE_FOLDER,
    EXIT_APP
}

object GalleryBackPolicy {

    /**
     * Resolves the highest-priority Back action in GalleryScreen:
     * 1. Active multi-selection -> clear selection
     * 2. Active search bar or query -> close and clear search
     * 3. Inside an opened folder -> return to folders list
     * 4. Otherwise -> let Android handle system Back (exit app)
     */
    fun resolve(
        hasSelection: Boolean,
        isSearchOpen: Boolean,
        searchQuery: String,
        openedFolderPath: String?
    ): GalleryBackAction {
        return when {
            hasSelection -> GalleryBackAction.CLEAR_SELECTION
            isSearchOpen || searchQuery.isNotEmpty() -> GalleryBackAction.CLOSE_SEARCH
            openedFolderPath != null -> GalleryBackAction.CLOSE_FOLDER
            else -> GalleryBackAction.EXIT_APP
        }
    }
}
