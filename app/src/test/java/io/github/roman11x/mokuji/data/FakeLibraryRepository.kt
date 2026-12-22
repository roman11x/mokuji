package io.github.roman11x.mokuji.data

import io.github.roman11x.mokuji.data.auth.AuthRepository
import kotlinx.coroutines.flow.first

/**
 * Fake implementation of [LibraryRepository] used for testing.
 *
 * @param authRepo The [AuthRepository] used to verify token presence.
 * @param exception the [Exception] to be thrown: No Internet, AniList error
 */
class FakeLibraryRepository(
    private val authRepo: AuthRepository,
    private val exception: Exception? = null
) : LibraryRepository {

    override suspend fun getLibrary(userId: Int): List<UserLibraryEntry> {
        authRepo.tokenStream.first() ?: throw InvalidTokenException("No Token is Saved")
        if (exception != null) {
            throw exception
        }
        return defaultFakeUserLibraryEntries
    }


    private val defaultFakeUserLibraryEntries = listOf(
        UserLibraryEntry(
            id = 1,
            entryStatus = EntryStatus.CURRENT,
            progress = 20,
            repeat = 0,
            media = EntryMedia(
                title = "Jujutsu Kaisen",
                coverUrl = "https://example.com/jjk.jpg",
                chapters = 271,
                mediaStatus = MediaStatus.FINISHED
            )
        ),
        UserLibraryEntry(
            id = 2,
            entryStatus = EntryStatus.COMPLETED,
            progress = 66,
            repeat = 0,
            media = EntryMedia(
                title = "BLAME!",
                coverUrl = "https://example.com/blame.jpg",
                chapters = 66,
                mediaStatus = MediaStatus.FINISHED
            )
        ),
        UserLibraryEntry(
            id = 3,
            entryStatus = EntryStatus.REPEATING,
            progress = 10,
            repeat = 1,
            media = EntryMedia(
                title = "Dorohedoro",
                coverUrl = "https://example.com/dorohedoro.jpg",
                chapters = 191,
                mediaStatus = MediaStatus.FINISHED
            )
        ),
        UserLibraryEntry(
            id = 4,
            entryStatus = EntryStatus.DROPPED,
            progress = 5,
            repeat = 0,
            media = EntryMedia(
                title = "Boruto: Two Blue Vortex",
                coverUrl = "https://example.com/boruto.jpg",
                chapters = null,
                mediaStatus = MediaStatus.RELEASING
            )
        ),
        UserLibraryEntry(
            id = 5,
            entryStatus = EntryStatus.PLANNING,
            progress = 0,
            repeat = 0,
            media = EntryMedia(
                title = "Chainsaw Man",
                coverUrl = "https://example.com/csm.jpg",
                chapters = null,
                mediaStatus = MediaStatus.RELEASING
            )
        ),
        UserLibraryEntry(
            id = 6,
            entryStatus = EntryStatus.PAUSED,
            progress = 340,
            repeat = 0,
            media = EntryMedia(
                title = "Tokyo Ghoul",
                coverUrl = "https://example.com/tg.jpg",
                chapters = null,
                mediaStatus = MediaStatus.HIATUS
            )
        )
    )
}
