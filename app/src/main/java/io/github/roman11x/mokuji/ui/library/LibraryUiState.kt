package io.github.roman11x.mokuji.ui.library

import io.github.roman11x.mokuji.data.UserLibraryEntry

/**
 * Represents the UI state for the library screen.
 */
sealed interface LibraryUiState {
    /**
     * Displayed while the user ID is pending or the library request is in flight.
     */
    object Loading : LibraryUiState

    /**
     * Displayed when the user's library entries are successfully fetched and categorized.
     *
     * @property readingList Manga currently being read or repeated
     * @property completedList Manga that have been finished.
     * @property droppedList Manga that have been dropped.
     * @property planningList Manga planned to be read in the future.
     */
    data class Content(
        val readingList: List<UserLibraryEntry>,
        val completedList: List<UserLibraryEntry>,
        val droppedList: List<UserLibraryEntry>,
        val planningList: List<UserLibraryEntry>
    ) : LibraryUiState

    /**
     * Displayed when loading the library fails (e.g., network or AniList API errors).
     *
     * @property messageId String resource ID of the error message to display.
     */
    data class Error(val messageId: Int) : LibraryUiState
}