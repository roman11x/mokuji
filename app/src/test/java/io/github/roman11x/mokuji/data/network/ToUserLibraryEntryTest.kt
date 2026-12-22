package io.github.roman11x.mokuji.data.network

import io.github.roman11x.mokuji.data.EntryMedia
import io.github.roman11x.mokuji.data.EntryStatus
import io.github.roman11x.mokuji.data.MediaStatus
import io.github.roman11x.mokuji.data.UserLibraryEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ToUserLibraryEntryTest {

    @Test
    fun `returns UserLibraryEntry with all fields present`() {
        val libraryEntry = libraryEntryHelper()
        val userMedia = EntryMedia(
            title = "User Preferred",
            coverUrl = "COVER_URL",
            chapters = 100,
            mediaStatus = MediaStatus.FINISHED
        )
        val userLibraryEntry = UserLibraryEntry(
            id = 1,
            entryStatus = EntryStatus.COMPLETED,
            progress = 50,
            repeat = 1,
            media = userMedia
        )

        assertEquals(userLibraryEntry, libraryEntry.toUserLibraryEntry())
    }

    @Test
    fun `entries with no media are discarded`() {
        val libraryEntry = libraryEntryHelper(media = null)
        assertNull(libraryEntry.toUserLibraryEntry())
    }

    @Test
    fun `entries whose media has no title are discarded`() {
        val media = libraryMediaHelper(title = null)
        val libraryEntry = libraryEntryHelper(media = media)
        assertNull(libraryEntry.toUserLibraryEntry())
    }

    @Test
    fun `entries with no status are discarded`() {
        val libraryEntry = libraryEntryHelper(status = null)
        assertNull(libraryEntry.toUserLibraryEntry())
    }

    @Test
    fun `entries with unknown status are discarded`() {
        val libraryEntry = libraryEntryHelper(status = "UNKNOWN")
        assertNull(libraryEntry.toUserLibraryEntry())
    }

    @Test
    fun `media with unknown status get null status`() {
        val media = libraryMediaHelper(status = "UNKNOWN")
        val libraryEntry = libraryEntryHelper(media = media)

        val userMedia = EntryMedia(
            title = "User Preferred",
            coverUrl = "COVER_URL",
            chapters = 100,
            mediaStatus = null
        )
        val userLibraryEntry = UserLibraryEntry(
            id = 1,
            entryStatus = EntryStatus.COMPLETED,
            progress = 50,
            repeat = 1,
            media = userMedia
        )

        assertEquals(userLibraryEntry, libraryEntry.toUserLibraryEntry())
    }

    private fun titleHelper(
        userPreferred: String? = "User Preferred",
        romaji: String? = "Romaji",
        english: String? = "English",
        native: String? = "Native"
    ): Title =
        Title(userPreferred = userPreferred, romaji = romaji, english = english, native = native)


    private fun libraryMediaHelper(
        title: Title? = titleHelper(),
        coverImage: CoverImage? = CoverImage("COVER_URL"),
        chapters: Int? = 100,
        status: String? = "FINISHED"
    ): LibraryMedia =
        LibraryMedia(
            title = title,
            coverImage = coverImage,
            chapters = chapters,
            status = status
        )

    private fun libraryEntryHelper(
        id: Int = 1,
        status: String? = "COMPLETED",
        progress: Int? = 50,
        repeat: Int? = 1,
        media: LibraryMedia? = libraryMediaHelper()
    ): LibraryEntry =
        LibraryEntry(
            id = id,
            status = status,
            progress = progress,
            repeat = repeat,
            media = media
        )
}