package io.github.roman11x.mokuji.ui.library

import io.github.roman11x.mokuji.R
import io.github.roman11x.mokuji.data.EntryMedia
import io.github.roman11x.mokuji.data.EntryStatus
import io.github.roman11x.mokuji.data.FakeLibraryRepository
import io.github.roman11x.mokuji.data.InvalidTokenException
import io.github.roman11x.mokuji.data.MediaStatus
import io.github.roman11x.mokuji.data.UserLibraryEntry
import io.github.roman11x.mokuji.data.auth.FakeAuthRepository
import io.github.roman11x.mokuji.data.network.AniListException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class LibraryViewModelTest {
    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }


    @Test
    fun `library entries get sorted into the right list`() = runTest {
        val authRepo = FakeAuthRepository(
            initialToken = "token",
            initialId = 1
        )
        val viewModel = LibraryViewModel(
            authRepository = authRepo,
            libraryRepository = FakeLibraryRepository(authRepo = authRepo)
        )


        val expected = userALibrariesEntriesHelper()
        assertEquals(expected, viewModel.uiState.value)
    }

    @Test
    fun `uiState changes to library error`() {
        val authRepo = FakeAuthRepository(
            initialToken = "token",
            initialId = 1
        )
        val viewModel = LibraryViewModel(
            authRepository = authRepo,
            libraryRepository = FakeLibraryRepository(
                authRepo = authRepo,
                isConnected = false
            )
        )
        assertEquals(
            LibraryUiState.Error(R.string.library_error),
            viewModel.uiState.value
        )
    }

    @Test
    fun `uiState changes to Anilist error`() {
        val authRepo = FakeAuthRepository(
            initialToken = "token",
            initialId = 1
        )
        val viewModel = LibraryViewModel(
            authRepository = authRepo,
            libraryRepository = FakeLibraryRepository(
                authRepo = authRepo,
                exception = AniListException("error")
            )
        )

        assertEquals(
            LibraryUiState.Error(R.string.anilist_error),
            viewModel.uiState.value
        )
    }

    @Test
    fun `uiState stays Loading when theres an id but no token`() {
        val authRepo = FakeAuthRepository(initialId = 1)
        val loggedErrors = mutableListOf<Exception>()
        val message = "No Token is Saved"

        val viewModel = LibraryViewModel(
            authRepository = authRepo,
            libraryRepository = FakeLibraryRepository(
                authRepo = authRepo
            ),
            log = { _, exception -> loggedErrors.add(exception) }
        )

        assertEquals(LibraryUiState.Loading, viewModel.uiState.value)
        assertEquals(1, loggedErrors.size)
        assertTrue(loggedErrors.first() is InvalidTokenException)
    }

    @Test
    fun `uiState stays Loading when theres no id`() {
        val authRepo = FakeAuthRepository(initialToken = "token")
        val viewModel = LibraryViewModel(
            authRepository = authRepo,
            libraryRepository = FakeLibraryRepository(
                authRepo = authRepo,
            )
        )

        assertEquals(LibraryUiState.Loading, viewModel.uiState.value)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `user library changes upon relogin`() = runTest {
        val authRepo = FakeAuthRepository(
            initialToken = "token",
            initialId = 1
        )
        val viewModel = LibraryViewModel(
            authRepository = authRepo,
            libraryRepository = FakeLibraryRepository(
                authRepo = authRepo
            )
        )
        val userAContent = userALibrariesEntriesHelper()
        assertEquals(userAContent, viewModel.uiState.value)

        authRepo.clearAuth()
        assertEquals(LibraryUiState.Loading, viewModel.uiState.value)

        authRepo.saveToken("newToken")
        authRepo.saveId(2)
        advanceUntilIdle()

        val userBContent = userBLibraryEntriesHelper()
        assertEquals(userBContent, viewModel.uiState.value)

    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `relogin after network failure loads new user library`() = runTest {

        val authRepo = FakeAuthRepository(
            initialToken = "token",
            initialId = 1
        )
        val libraryRepo = FakeLibraryRepository(
            authRepo = authRepo,
            isConnected = false
        )
        val viewModel = LibraryViewModel(
            authRepository = authRepo,
            libraryRepository = libraryRepo
        )
        assertEquals(
            LibraryUiState.Error(R.string.library_error),
            viewModel.uiState.value
        )


        authRepo.clearAuth()

        libraryRepo.isConnected = true
        authRepo.saveToken("newToken")
        authRepo.saveId(2)
        advanceUntilIdle()

        val userBContent = userBLibraryEntriesHelper()
        assertEquals(userBContent, viewModel.uiState.value)
    }

    private fun userALibrariesEntriesHelper(): LibraryUiState.Content {
        return LibraryUiState.Content(
            readingList = listOf(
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
                )
            ),
            completedList = listOf(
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
                )
            ),
            droppedList = listOf(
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
                )
            ),
            planningList = listOf(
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
                )
            )
        )
    }

    private fun userBLibraryEntriesHelper(): LibraryUiState.Content {
        return LibraryUiState.Content(
            readingList = listOf(
                UserLibraryEntry(
                    id = 101,
                    entryStatus = EntryStatus.CURRENT,
                    progress = 500,
                    repeat = 0,
                    media = EntryMedia(
                        title = "One Piece",
                        coverUrl = "https://example.com/onepiece.jpg",
                        chapters = 1100,
                        mediaStatus = MediaStatus.RELEASING
                    )
                )
            ),
            completedList = listOf(
                UserLibraryEntry(
                    id = 102,
                    entryStatus = EntryStatus.COMPLETED,
                    progress = 700,
                    repeat = 0,
                    media = EntryMedia(
                        title = "Naruto",
                        coverUrl = "https://example.com/naruto.jpg",
                        chapters = 700,
                        mediaStatus = MediaStatus.FINISHED
                    )
                )
            ),
            droppedList = emptyList(),
            planningList = emptyList()
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
}